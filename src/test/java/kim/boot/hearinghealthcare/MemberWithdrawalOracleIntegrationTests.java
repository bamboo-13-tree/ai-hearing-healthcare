package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import javax.sql.DataSource;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.service.*;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "spring.jpa.hibernate.ddl-auto=validate", "spring.jpa.open-in-view=false",
        "spring.sql.init.mode=never", "spring.data.jpa.repositories.bootstrap-mode=default",
        "spring.datasource.hikari.connection-timeout=5000"})
class MemberWithdrawalOracleIntegrationTests {
    private static final String USER = "HEARINGHEALTHCARE_TEST";
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        String password = System.getenv("HEARING_TEST_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("HEARING_TEST_DB_PASSWORD must be set for test-only Oracle");
        }
        registry.add("spring.datasource.url", () -> "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        registry.add("spring.datasource.username", () -> USER);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.datasource.driver-class-name", () -> "oracle.jdbc.OracleDriver");
    }

    @Autowired DataSource dataSource;
    @Autowired PlatformTransactionManager tx;
    @Autowired PasswordEncoder encoder;
    @Autowired MemberService memberService;
    @Autowired MemberRepository members;
    @Autowired ProductRepository products;
    @Autowired HearingAidRepository aids;
    @Autowired HearingAidSettingRepository settings;
    @Autowired HearingAidUsageLogRepository usages;
    @Autowired HearingAidStatusLogRepository statuses;
    @Autowired HearingTestRepository tests;
    @Autowired HearingTestResultRepository results;
    @Autowired UserFeedbackRepository feedbacks;
    @Autowired MlAnalysisResultRepository analyses;
    @Autowired RecommendationRepository recommendations;
    @Autowired InquiryRepository inquiries;
    @Autowired InquiryAnswerRepository answers;
    @Autowired NoticeRepository notices;
    @Autowired FaqRepository faqs;
    @Autowired CompanyInfoRepository companies;
    @Autowired HearingAidSettingService settingService;
    @Autowired HearingAidUsageLogService usageService;
    @Autowired HearingAidStatusLogService statusService;
    @Autowired HearingTestService testService;
    @Autowired UserFeedbackService feedbackService;
    @Autowired InquiryService inquiryService;
    @Autowired NoticeService noticeService;
    @Autowired FaqService faqService;
    @Autowired CompanyInfoService companyService;
    @Autowired JsonMapper mapper;

    private final List<FixtureRow> fixtures = new ArrayList<>();
    private List<Long> baseline;

    @BeforeEach
    void verifyTestSchema() throws Exception {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT USER, SYS_CONTEXT('USERENV','CURRENT_SCHEMA'), SYS_CONTEXT('USERENV','CON_NAME') FROM DUAL");
             var result = statement.executeQuery()) {
            assertTrue(result.next());
            assertEquals(USER, result.getString(1));
            assertEquals(USER, result.getString(2));
            assertEquals("FREEPDB1", result.getString(3));
        }
        baseline = counts();
    }

    @AfterEach
    void cleanupAndVerify() {
        if (baseline == null) return;
        independent().executeWithoutResult(status -> {
            for (FixtureRow row : fixtures.reversed()) {
                if (row.repository().existsById(row.id())) {
                    row.repository().deleteById(row.id());
                    row.repository().flush();
                }
            }
        });
        independent().executeWithoutResult(status -> assertRows(fixtures, false));
        assertEquals(baseline, counts());
    }

    @Test
    void emptyMemberCommitsAndAdminCannotWithdraw() {
        Long owner = independent().execute(status -> member("USER"));
        Long admin = independent().execute(status -> member("ADMIN"));
        assertReason("UNAUTHENTICATED", () -> memberService.withdraw(null));
        assertReason("FORBIDDEN", () -> memberService.withdraw(admin));
        memberService.withdraw(owner);
        independent().executeWithoutResult(status -> {
            assertFalse(members.existsById(owner));
            assertTrue(members.existsById(admin));
        });
        assertReason("UNAUTHENTICATED", () -> memberService.withdraw(owner));
    }

    @Test
    void fullGraphCommitsAndPreservesOtherOwnerAndPublicData() {
        var common = independent().execute(status -> commonData());
        Long owner = independent().execute(status -> member("USER"));
        List<FixtureRow> target = independent().execute(status -> graph(owner, common.admin(), common.product()));
        Long other = independent().execute(status -> member("USER"));
        List<FixtureRow> protectedRows = independent().execute(status -> graph(other, common.admin(), common.product()));
        memberService.withdraw(owner);
        independent().executeWithoutResult(status -> {
            assertRows(target, false);
            assertRows(protectedRows, true);
            assertTrue(members.existsById(other));
            assertFalse(members.existsById(owner));
            assertTrue(members.existsById(common.admin()));
            assertEquals("fixture", products.findById(common.product()).orElseThrow().getManufacturer());
            assertEquals("public notice", noticeService.get(null, common.notice()).title());
            assertEquals("public question", faqService.get(null, common.faq()).question());
            assertEquals("public section", companyService.get(null, common.company()).title());
            assertEquals(other, aids.findById(findId(protectedRows, aids)).orElseThrow().getMemberId());
            assertEquals(common.admin(), answers.findById(findId(protectedRows, answers)).orElseThrow().getMemberId());
            assertEquals(common.admin(), statuses.findById(findId(protectedRows, statuses)).orElseThrow().getFaultVerifiedBy());
        });
    }

    @Test
    void intermediateFailureRollsBackFlushedDeletes() {
        var common = independent().execute(status -> commonData());
        Long owner = independent().execute(status -> member("USER"));
        List<FixtureRow> target = independent().execute(status -> graph(owner, common.admin(), common.product()));
        HearingAidSettingRepository failing = mock(HearingAidSettingRepository.class,
                delegatesTo(settings));
        doAnswer(invocation -> {
            assertFalse(recommendations.existsById(findId(target, recommendations)));
            assertFalse(analyses.existsById(findId(target, analyses)));
            assertFalse(feedbacks.existsById(findId(target, feedbacks)));
            assertFalse(usages.existsById(findId(target, usages)));
            assertFalse(statuses.existsById(findId(target, statuses)));
            assertTrue(settings.existsById(findId(target, settings)));
            throw new IllegalStateException("withdrawal fixture failure");
        }).when(failing).deleteAll(any(Iterable.class));
        MemberService failingService = new MemberService(members, encoder, recommendations, analyses, feedbacks,
                usages, statuses, failing, aids, results, tests, answers, inquiries);
        var failure = assertThrows(IllegalStateException.class, () ->
                independent().executeWithoutResult(status -> failingService.withdraw(owner)));
        assertEquals("withdrawal fixture failure", failure.getMessage());
        independent().executeWithoutResult(status -> {
            assertTrue(members.existsById(owner));
            assertRows(target, true);
        });
    }

    @Test
    void unexpectedExternalReferencePreventsDeletionAndRollsBack() {
        var common = independent().execute(status -> commonData());
        Long owner = independent().execute(status -> member("USER"));
        List<FixtureRow> target = independent().execute(status -> graph(owner, common.admin(), common.product()));
        Long guard = independent().execute(status -> {
            Notice row = new Notice();
            row.setMemberId(owner);
            row.setTitle("fixture external reference");
            row.setContent("fixture");
            row.setStatus("PUBLISHED");
            row.setCreatedAt(now());
            row.setUpdatedAt(now());
            return remember(notices, notices.saveAndFlush(row).getNoticeId());
        });
        assertReason("RESOURCE_IN_USE", () -> memberService.withdraw(owner));
        independent().executeWithoutResult(status -> {
            assertRows(target, true);
            assertTrue(members.existsById(owner));
            assertTrue(notices.existsById(guard));
        });
    }

    @Test
    void concurrentChildRegistrationAndUpdatesWaitForWithdrawal() throws Exception {
        var common = independent().execute(status -> commonData());
        Long owner = independent().execute(status -> member("USER"));
        List<FixtureRow> target = independent().execute(status -> graph(owner, common.admin(), common.product()));
        Long aid = findId(target, aids);
        Long usage = findId(target, usages);
        Long statusId = findId(target, statuses);
        CountDownLatch deleted = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch attempting = new CountDownLatch(3);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            Future<?> withdrawal = pool.submit(() -> independent().executeWithoutResult(status -> {
                memberService.withdraw(owner);
                deleted.countDown();
                await(release);
            }));
            assertTrue(deleted.await(10, TimeUnit.SECONDS));
            Future<?> create = pool.submit(() -> {
                attempting.countDown();
                assertReason("UNAUTHENTICATED", () -> independent().executeWithoutResult(transaction -> {
                    settingService.create(owner, aid,
                            new HearingAidSettingCreateRequest(BigDecimal.TEN, BigDecimal.TEN, null, null, now()));
                    transaction.setRollbackOnly();
                }));
            });
            Future<?> update = pool.submit(() -> {
                attempting.countDown();
                assertReason("UNAUTHENTICATED", () -> independent().executeWithoutResult(transaction -> {
                    usageService.patch(owner, aid, usage,
                            HearingAidUsageLogPatchRequest.fromJson(mapper.createObjectNode().put("memo", "changed")));
                    transaction.setRollbackOnly();
                }));
            });
            Future<?> adminUpdate = pool.submit(() -> {
                attempting.countDown();
                assertReason("RESOURCE_NOT_FOUND", () -> independent().executeWithoutResult(transaction -> {
                    statusService.correct(common.admin(), aid, statusId,
                            HearingAidStatusLogPatchRequest.fromJson(mapper.createObjectNode().put("device_status", "NORMAL")));
                    transaction.setRollbackOnly();
                }));
            });
            assertTrue(attempting.await(10, TimeUnit.SECONDS));
            assertThrows(TimeoutException.class, () -> create.get(300, TimeUnit.MILLISECONDS));
            assertThrows(TimeoutException.class, () -> update.get(300, TimeUnit.MILLISECONDS));
            assertThrows(TimeoutException.class, () -> adminUpdate.get(300, TimeUnit.MILLISECONDS));
            release.countDown();
            withdrawal.get(15, TimeUnit.SECONDS);
            create.get(15, TimeUnit.SECONDS);
            update.get(15, TimeUnit.SECONDS);
            adminUpdate.get(15, TimeUnit.SECONDS);
            independent().executeWithoutResult(status -> {
                assertFalse(members.existsById(owner));
                assertRows(target, false);
                assertTrue(settings.findByHearingAidIdOrderBySettingAtDescSettingIdDesc(aid).isEmpty());
            });
        } finally {
            release.countDown();
            pool.shutdownNow();
            assertTrue(pool.awaitTermination(35, TimeUnit.SECONDS));
        }
    }

    private CommonData commonData() {
        Long admin = member("ADMIN");
        Product product = new Product();
        product.setManufacturer("fixture");
        product.setProductName(token());
        product.setModelName(token());
        product.setHearingAidType("RIC");
        product.setStatus("ACTIVE");
        product.setCreatedAt(now());
        product.setUpdatedAt(now());
        Long productId = remember(products, products.saveAndFlush(product).getProductId());
        Long notice = remember(notices, noticeService.create(admin,
                new NoticeCreateRequest("public notice", "fixture", null)).noticeId());
        Long faq = remember(faqs, faqService.create(admin,
                new FaqCreateRequest("OTHER", "public question", "fixture", 0, null)).faqId());
        Long company = remember(companies, companyService.create(admin,
                new CompanyInfoCreateRequest("public section", "fixture", 0, null)).companyInfoId());
        return new CommonData(admin, productId, notice, faq, company);
    }

    private List<FixtureRow> graph(Long owner, Long admin, Long product) {
        int start = fixtures.size();
        HearingAid aid = new HearingAid();
        aid.setMemberId(owner);
        aid.setProductId(product);
        aid.setEarSide("LEFT");
        aid.setStatus("ACTIVE");
        aid.setCreatedAt(now());
        aid.setUpdatedAt(now());
        Long aidId = remember(aids, aids.saveAndFlush(aid).getHearingAidId());
        LocalDateTime base = now().minusDays(1);
        Long setting = remember(settings, settingService.create(owner, aidId,
                new HearingAidSettingCreateRequest(BigDecimal.TEN, BigDecimal.TEN, "fixture", null, base)).getSettingId());
        Long usage = remember(usages, usageService.create(owner, aidId,
                new HearingAidUsageLogCreateRequest(setting, base.plusHours(1), base.plusHours(2), "QUIET", null, null)).getUsageLogId());
        Long status = remember(statuses, statusService.create(owner, aidId,
                new HearingAidStatusLogCreateRequest(null, "ABNORMAL", "E1", "fixture", base)).getStatusLogId());
        statusService.verify(admin, aidId, status, new HearingAidStatusVerificationRequest("FAULT", "fixture"));
        Long test = remember(tests, testService.create(owner,
                new HearingTestCreateRequest("ONLINE", LocalDate.now(ZONE), "fixture", null, null)).hearingTestId());
        remember(results, testService.createResult(owner, test,
                new HearingTestResultCreateRequest("LEFT", 1000, BigDecimal.TEN, "AIR", null, null)).hearingTestResultId());
        remember(feedbacks, feedbackService.create(owner,
                new UserFeedbackCreateRequest(aidId, setting, usage, 5, "fixture", LocalDate.now(ZONE))).feedbackId());
        Long analysis = analysis(owner, aidId, "HEARING_AID_SETTING_RECOMMENDATION");
        analysis(owner, null, "HEARING_CHANGE_PREDICTION");
        Recommendation recommendation = new Recommendation();
        recommendation.setAnalysisId(analysis);
        recommendation.setHearingAidId(aidId);
        recommendation.setSettingId(setting);
        recommendation.setRecommendationKey(token() + token());
        recommendation.setVolumeLevel(BigDecimal.TEN);
        recommendation.setNoiseReductionLevel(BigDecimal.TEN);
        recommendation.setCreatedAt(now());
        remember(recommendations, recommendations.saveAndFlush(recommendation).getRecommendationId());
        Long inquiry = remember(inquiries, inquiryService.create(owner,
                new InquiryCreateRequest("OTHER", "fixture", "fixture")).inquiryId());
        remember(answers, inquiryService.createAnswer(admin, inquiry,
                new InquiryAnswerRequest("fixture")).answerId());
        return List.copyOf(fixtures.subList(start, fixtures.size()));
    }

    private Long analysis(Long owner, Long aid, String type) {
        MlAnalysisResult row = new MlAnalysisResult();
        row.setMemberId(owner);
        row.setHearingAidId(aid);
        row.setAnalysisType(type);
        row.setLearningType("SUPERVISED");
        row.setAnalysisKey(token() + token());
        row.setModelVersion("v1");
        row.setInputData("{\"fixture\":1}");
        row.setResultData("{\"score\":0.5}");
        row.setDataSource("SYNTHETIC");
        row.setAnalyzedAt(now());
        row.setCreatedAt(now());
        return remember(analyses, analyses.saveAndFlush(row).getAnalysisId());
    }

    private Long member(String role) {
        String login = "withdraw_" + token();
        Member row = new Member();
        row.setLoginId(login);
        row.setPasswordHash(encoder.encode("Withdrawal fixture only!"));
        row.setMemberName("fixture");
        row.setEmail(login + "@example.test");
        row.setRole(role);
        row.setCreatedAt(now());
        row.setUpdatedAt(now());
        return remember(members, members.saveAndFlush(row).getMemberId());
    }

    private Long remember(JpaRepository<?, Long> repository, String id) {
        return remember(repository, Long.valueOf(id));
    }

    private Long remember(JpaRepository<?, Long> repository, Long id) {
        fixtures.add(new FixtureRow(repository, id));
        return id;
    }

    private static Long findId(List<FixtureRow> rows, JpaRepository<?, Long> repository) {
        return rows.stream().filter(row -> row.repository() == repository).findFirst().orElseThrow().id();
    }

    private static void assertRows(List<FixtureRow> rows, boolean exists) {
        for (FixtureRow row : rows) assertEquals(exists, row.repository().existsById(row.id()));
    }

    private List<Long> counts() {
        return independent().execute(status -> List.of(members.count(), products.count(), aids.count(),
                settings.count(), usages.count(), statuses.count(), tests.count(), results.count(),
                feedbacks.count(), analyses.count(), recommendations.count(), notices.count(), faqs.count(),
                companies.count(), inquiries.count(), answers.count()));
    }

    private TransactionTemplate independent() {
        TransactionTemplate template = new TransactionTemplate(tx);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setTimeout(30);
        return template;
    }

    private static void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(15, TimeUnit.SECONDS));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }

    private static void assertReason(String reason, org.junit.jupiter.api.function.Executable action) {
        assertEquals(reason, assertThrows(ResponseStatusException.class, action).getReason());
    }

    private static String token() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static LocalDateTime now() {
        return LocalDateTime.now(ZONE).truncatedTo(ChronoUnit.MICROS);
    }

    private record FixtureRow(JpaRepository<?, Long> repository, Long id) {}
    private record CommonData(Long admin, Long product, Long notice, Long faq, Long company) {}
}
