package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import jakarta.persistence.EntityManager;
import kim.boot.hearinghealthcare.entity.CompanyInfo;
import kim.boot.hearinghealthcare.entity.Faq;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.HearingAidSetting;
import kim.boot.hearinghealthcare.entity.HearingAidStatusLog;
import kim.boot.hearinghealthcare.entity.HearingAidUsageLog;
import kim.boot.hearinghealthcare.entity.HearingTest;
import kim.boot.hearinghealthcare.entity.HearingTestResult;
import kim.boot.hearinghealthcare.entity.Inquiry;
import kim.boot.hearinghealthcare.entity.InquiryAnswer;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.MlAnalysisResult;
import kim.boot.hearinghealthcare.entity.Notice;
import kim.boot.hearinghealthcare.entity.Product;
import kim.boot.hearinghealthcare.entity.Recommendation;
import kim.boot.hearinghealthcare.entity.UserFeedback;
import kim.boot.hearinghealthcare.repository.CompanyInfoRepository;
import kim.boot.hearinghealthcare.repository.FaqRepository;
import kim.boot.hearinghealthcare.repository.HearingAidRepository;
import kim.boot.hearinghealthcare.repository.HearingAidSettingRepository;
import kim.boot.hearinghealthcare.repository.HearingAidStatusLogRepository;
import kim.boot.hearinghealthcare.repository.HearingAidUsageLogRepository;
import kim.boot.hearinghealthcare.repository.HearingTestRepository;
import kim.boot.hearinghealthcare.repository.HearingTestResultRepository;
import kim.boot.hearinghealthcare.repository.InquiryAnswerRepository;
import kim.boot.hearinghealthcare.repository.InquiryRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.MlAnalysisResultRepository;
import kim.boot.hearinghealthcare.repository.NoticeRepository;
import kim.boot.hearinghealthcare.repository.ProductRepository;
import kim.boot.hearinghealthcare.repository.RecommendationRepository;
import kim.boot.hearinghealthcare.repository.UserFeedbackRepository;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.jpa.open-in-view=false",
                "spring.sql.init.mode=never",
                "spring.data.jpa.repositories.bootstrap-mode=default"
        })
class RepositoryExecutionIntegrationTests {

    private static final String TEST_DB_URL =
            "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String TEST_DB_USERNAME = "HEARINGHEALTHCARE_TEST";
    private static final LocalDateTime BASE_TIME =
            LocalDateTime.of(2026, 1, 10, 9, 0, 0, 123456000);

    @DynamicPropertySource
    static void configureTestDataSource(DynamicPropertyRegistry registry) {
        String password = System.getenv("HEARING_TEST_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "HEARING_TEST_DB_PASSWORD must be set for the test-only Oracle schema");
        }

        registry.add("spring.datasource.url", () -> TEST_DB_URL);
        registry.add("spring.datasource.username", () -> TEST_DB_USERNAME);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.datasource.driver-class-name", () -> "oracle.jdbc.OracleDriver");
    }

    @Autowired private DataSource dataSource;
    @Autowired private EntityManager entityManager;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private MemberRepository memberRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private HearingAidRepository hearingAidRepository;
    @Autowired private HearingAidSettingRepository settingRepository;
    @Autowired private HearingAidUsageLogRepository usageRepository;
    @Autowired private HearingAidStatusLogRepository statusRepository;
    @Autowired private HearingTestRepository hearingTestRepository;
    @Autowired private HearingTestResultRepository hearingTestResultRepository;
    @Autowired private UserFeedbackRepository feedbackRepository;
    @Autowired private MlAnalysisResultRepository analysisRepository;
    @Autowired private RecommendationRepository recommendationRepository;
    @Autowired private NoticeRepository noticeRepository;
    @Autowired private FaqRepository faqRepository;
    @Autowired private InquiryRepository inquiryRepository;
    @Autowired private InquiryAnswerRepository answerRepository;
    @Autowired private CompanyInfoRepository companyInfoRepository;

    @Test
    void executesCrudForAllEntitiesAndAllGeneralQueryMethods() {
        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Fixture fixture = createFixture();
            entityManager.flush();
            entityManager.clear();

            assertAllEntitiesStored(fixture);
            assertEquals(38, executeAllGeneralQueryMethods(fixture));
            updateAllEntities(fixture);
            deleteAllEntitiesInForeignKeyOrder(fixture);
        });
    }

    @Test
    void verifiesAllUsageOverlapCases() {
        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Fixture fixture = createFixture();
            entityManager.flush();

            Long aidId = fixture.hearingAid.getHearingAidId();
            LocalDateTime start = fixture.usageLog.getStartedAt();
            LocalDateTime end = fixture.usageLog.getEndedAt();

            assertTrue(overlaps(aidId, start, end));
            assertTrue(overlaps(aidId, start.plusMinutes(30), end.plusMinutes(30)));
            assertTrue(overlaps(aidId, start.minusMinutes(30), end.minusMinutes(30)));
            assertTrue(overlaps(aidId, start.minusMinutes(30), end.plusMinutes(30)));
            assertTrue(overlaps(aidId, start.plusMinutes(10), end.minusMinutes(10)));
            assertFalse(overlaps(aidId, start.minusHours(1), start));
            assertFalse(overlaps(aidId, end, end.plusHours(1)));
            assertFalse(overlaps(aidId, end.plusHours(1), end.plusHours(2)));

            assertFalse(usageRepository
                    .existsByHearingAidIdAndUsageLogIdNotAndStartedAtLessThanAndEndedAtGreaterThan(
                            aidId,
                            fixture.usageLog.getUsageLogId(),
                            end,
                            start));

            HearingAidUsageLog otherLog = newUsageLog(
                    fixture.hearingAid,
                    fixture.setting,
                    start.plusMinutes(15),
                    end.plusMinutes(15));
            usageRepository.saveAndFlush(otherLog);
            assertTrue(usageRepository
                    .existsByHearingAidIdAndUsageLogIdNotAndStartedAtLessThanAndEndedAtGreaterThan(
                            aidId,
                            fixture.usageLog.getUsageLogId(),
                            end,
                            start));

            assertFalse(overlaps(
                    fixture.otherHearingAid.getHearingAidId(),
                    start,
                    end));
        });
    }

    @Test
    void executesAllPessimisticLockMethodsInWriteTransaction() {
        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Fixture f = createFixture();
            entityManager.flush();
            entityManager.clear();

            int executed = 0;
            assertTrue(memberRepository.findLockedByMemberId(f.member.getMemberId()).isPresent()); executed++;
            assertTrue(productRepository.findLockedByProductId(f.product.getProductId()).isPresent()); executed++;
            assertTrue(hearingAidRepository.findLockedByHearingAidId(f.hearingAid.getHearingAidId()).isPresent()); executed++;
            assertTrue(settingRepository.findLockedBySettingId(f.setting.getSettingId()).isPresent()); executed++;
            assertTrue(usageRepository.findLockedByUsageLogId(f.usageLog.getUsageLogId()).isPresent()); executed++;
            assertTrue(statusRepository.findLockedByStatusLogId(f.statusLog.getStatusLogId()).isPresent()); executed++;
            assertTrue(hearingTestRepository.findLockedByHearingTestId(f.hearingTest.getHearingTestId()).isPresent()); executed++;
            assertTrue(feedbackRepository.findLockedByFeedbackId(f.feedback.getFeedbackId()).isPresent()); executed++;
            assertTrue(analysisRepository.findLockedByAnalysisId(f.analysis.getAnalysisId()).isPresent()); executed++;
            assertTrue(noticeRepository.findLockedByNoticeId(f.notice.getNoticeId()).isPresent()); executed++;
            assertTrue(faqRepository.findLockedByFaqId(f.faq.getFaqId()).isPresent()); executed++;
            assertTrue(inquiryRepository.findLockedByInquiryId(f.inquiry.getInquiryId()).isPresent()); executed++;
            assertTrue(answerRepository.findLockedByInquiryId(f.inquiry.getInquiryId()).isPresent()); executed++;
            assertTrue(companyInfoRepository.findLockedByCompanyInfoId(f.companyInfo.getCompanyInfoId()).isPresent()); executed++;

            assertEquals(14, executed);
            assertTrue(memberRepository.findLockedByMemberId(Long.MAX_VALUE).isEmpty());
        });
    }

    @Test
    void verifiesIndependentTransactionsWaitAndReleaseAfterCommitAndRollback() throws Exception {
        verifyTestSchemaConnection();
        Member member = createCommittedConcurrencyMember();
        try {
            verifyLockReleaseAfterCommit(member.getMemberId());
            verifyLockReleaseAndDataRestoreAfterRollback(member.getMemberId());
        } finally {
            deleteCommittedConcurrencyMember(member.getMemberId());
        }
    }

    private Fixture createFixture() {
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        Fixture f = new Fixture();

        f.member = newMember("repo_" + token, "repo_" + token + "@example.test");
        f.otherMember = newMember("other_" + token, "other_" + token + "@example.test");
        memberRepository.save(f.member);
        memberRepository.save(f.otherMember);

        f.product = new Product();
        f.product.setManufacturer("테스트제조사");
        f.product.setProductName("테스트상품");
        f.product.setModelName("MODEL-" + token);
        f.product.setHearingAidType("BTE");
        f.product.setDescription("한글 CLOB 상품 설명 ".repeat(100));
        f.product.setStatus("ACTIVE");
        f.product.setCreatedAt(BASE_TIME);
        f.product.setUpdatedAt(BASE_TIME);
        productRepository.save(f.product);

        f.hearingAid = newHearingAid(f.member, f.product, "주 보청기");
        f.otherHearingAid = newHearingAid(f.otherMember, f.product, "다른 보청기");
        hearingAidRepository.save(f.hearingAid);
        hearingAidRepository.save(f.otherHearingAid);

        f.setting = new HearingAidSetting();
        f.setting.setHearingAidId(f.hearingAid.getHearingAidId());
        f.setting.setVolumeLevel(new BigDecimal("45.25"));
        f.setting.setNoiseReductionLevel(new BigDecimal("30.50"));
        f.setting.setProgramName("대화");
        f.setting.setMemo(null);
        f.setting.setSettingAt(BASE_TIME);
        f.setting.setCreatedAt(BASE_TIME);
        settingRepository.save(f.setting);

        f.usageLog = newUsageLog(
                f.hearingAid,
                f.setting,
                BASE_TIME.plusHours(1),
                BASE_TIME.plusHours(2));
        usageRepository.save(f.usageLog);

        f.statusLog = new HearingAidStatusLog();
        f.statusLog.setHearingAidId(f.hearingAid.getHearingAidId());
        f.statusLog.setBatteryLevel(new BigDecimal("88.50"));
        f.statusLog.setDeviceStatus("NORMAL");
        f.statusLog.setErrorCode(null);
        f.statusLog.setSymptom("정상 동작");
        f.statusLog.setDataSource("MANUAL");
        f.statusLog.setMeasuredAt(BASE_TIME.plusHours(3));
        f.statusLog.setCreatedAt(BASE_TIME);
        f.statusLog.setUpdatedAt(BASE_TIME);
        f.statusLog.setVerifiedFaultStatus("UNVERIFIED");
        statusRepository.save(f.statusLog);

        f.hearingTest = new HearingTest();
        f.hearingTest.setMemberId(f.member.getMemberId());
        f.hearingTest.setTestType("PROFESSIONAL");
        f.hearingTest.setTestDate(LocalDate.of(2026, 1, 10));
        f.hearingTest.setTestProvider("테스트기관");
        f.hearingTest.setResultSummary("한글 청력검사 CLOB 요약 ".repeat(100));
        f.hearingTest.setDataSource("MANUAL");
        f.hearingTest.setMemo(null);
        f.hearingTest.setCreatedAt(BASE_TIME);
        f.hearingTest.setUpdatedAt(BASE_TIME);
        hearingTestRepository.save(f.hearingTest);

        f.hearingTestResult = new HearingTestResult();
        f.hearingTestResult.setHearingTestId(f.hearingTest.getHearingTestId());
        f.hearingTestResult.setEarSide("LEFT");
        f.hearingTestResult.setFrequencyHz(1000);
        f.hearingTestResult.setHearingThreshold(new BigDecimal("35.25"));
        f.hearingTestResult.setMeasurementMethod("AIR");
        f.hearingTestResult.setResultStatus("MEASURED");
        f.hearingTestResult.setCreatedAt(BASE_TIME);
        f.hearingTestResult.setOutputLimitDb(new BigDecimal("90.00"));
        hearingTestResultRepository.save(f.hearingTestResult);

        f.feedback = new UserFeedback();
        f.feedback.setHearingAidId(f.hearingAid.getHearingAidId());
        f.feedback.setSettingId(f.setting.getSettingId());
        f.feedback.setUsageLogId(f.usageLog.getUsageLogId());
        f.feedback.setSatisfactionScore(4);
        f.feedback.setContent("한글 사용자 피드백 CLOB ".repeat(100));
        f.feedback.setFeedbackDate(LocalDate.of(2026, 1, 10));
        f.feedback.setCreatedAt(BASE_TIME);
        f.feedback.setUpdatedAt(BASE_TIME);
        feedbackRepository.save(f.feedback);

        f.analysis = new MlAnalysisResult();
        f.analysis.setMemberId(f.member.getMemberId());
        f.analysis.setHearingAidId(f.hearingAid.getHearingAidId());
        f.analysis.setAnalysisType("NOISE_ENVIRONMENT_CLASSIFICATION");
        f.analysis.setLearningType("SUPERVISED");
        f.analysis.setAnalysisKey(shaLikeKey("analysis", token));
        f.analysis.setModelVersion("test-model-1");
        f.analysis.setPeriodStart(BASE_TIME);
        f.analysis.setPeriodEnd(BASE_TIME.plusDays(1));
        f.analysis.setInputData("{\"test\":\"한글 입력\"}");
        f.analysis.setResultData("{\"result\":\"QUIET\"}");
        f.analysis.setDataSource("SYNTHETIC");
        f.analysis.setAnalyzedAt(BASE_TIME.plusDays(1));
        f.analysis.setCreatedAt(BASE_TIME.plusDays(1));
        analysisRepository.save(f.analysis);

        f.recommendation = new Recommendation();
        f.recommendation.setAnalysisId(f.analysis.getAnalysisId());
        f.recommendation.setHearingAidId(f.hearingAid.getHearingAidId());
        f.recommendation.setSettingId(f.setting.getSettingId());
        f.recommendation.setRecommendationKey(shaLikeKey("recommendation", token));
        f.recommendation.setVolumeLevel(new BigDecimal("48.75"));
        f.recommendation.setNoiseReductionLevel(new BigDecimal("35.50"));
        f.recommendation.setProgramName("소음환경");
        f.recommendation.setReason("한글 추천 근거 CLOB ".repeat(100));
        f.recommendation.setCreatedAt(BASE_TIME.plusDays(1));
        recommendationRepository.save(f.recommendation);

        f.notice = new Notice();
        f.notice.setMemberId(f.member.getMemberId());
        f.notice.setTitle("테스트 공지");
        f.notice.setContent("한글 공지 CLOB ".repeat(100));
        f.notice.setStatus("PUBLISHED");
        f.notice.setCreatedAt(BASE_TIME);
        f.notice.setUpdatedAt(BASE_TIME);
        noticeRepository.save(f.notice);

        f.faq = new Faq();
        f.faq.setMemberId(f.member.getMemberId());
        f.faq.setCategory("ACCOUNT");
        f.faq.setQuestion("테스트 질문");
        f.faq.setAnswer("한글 FAQ 답변 CLOB ".repeat(100));
        f.faq.setDisplayOrder(1);
        f.faq.setStatus("PUBLISHED");
        f.faq.setCreatedAt(BASE_TIME);
        f.faq.setUpdatedAt(BASE_TIME);
        faqRepository.save(f.faq);

        f.inquiry = new Inquiry();
        f.inquiry.setMemberId(f.member.getMemberId());
        f.inquiry.setCategory("ACCOUNT");
        f.inquiry.setTitle("테스트 문의");
        f.inquiry.setContent("한글 문의 CLOB ".repeat(100));
        f.inquiry.setStatus("ANSWERED");
        f.inquiry.setCreatedAt(BASE_TIME);
        f.inquiry.setUpdatedAt(BASE_TIME);
        inquiryRepository.save(f.inquiry);

        f.answer = new InquiryAnswer();
        f.answer.setInquiryId(f.inquiry.getInquiryId());
        f.answer.setMemberId(f.member.getMemberId());
        f.answer.setContent("한글 문의 답변 CLOB ".repeat(100));
        f.answer.setCreatedAt(BASE_TIME);
        f.answer.setUpdatedAt(BASE_TIME);
        answerRepository.save(f.answer);

        f.companyInfo = new CompanyInfo();
        f.companyInfo.setMemberId(f.member.getMemberId());
        f.companyInfo.setTitle("테스트 회사정보");
        f.companyInfo.setContent("한글 회사정보 CLOB ".repeat(100));
        f.companyInfo.setDisplayOrder(1);
        f.companyInfo.setStatus("PUBLISHED");
        f.companyInfo.setCreatedAt(BASE_TIME);
        f.companyInfo.setUpdatedAt(BASE_TIME);
        companyInfoRepository.save(f.companyInfo);

        entityManager.flush();
        return f;
    }

    private int executeAllGeneralQueryMethods(Fixture f) {
        int executed = 0;
        assertTrue(memberRepository.findByLoginId(f.member.getLoginId()).isPresent()); executed++;
        assertTrue(memberRepository.findByEmail(f.member.getEmail()).isPresent()); executed++;
        assertTrue(memberRepository.existsByLoginId(f.member.getLoginId())); executed++;
        assertTrue(memberRepository.existsByEmail(f.member.getEmail())); executed++;

        assertFalse(productRepository.findByStatus("ACTIVE").isEmpty()); executed++;
        assertTrue(productRepository.existsByManufacturerAndModelName(
                f.product.getManufacturer(), f.product.getModelName())); executed++;
        assertFalse(productRepository.findByManufacturerAndModelName(
                f.product.getManufacturer(), f.product.getModelName()).isEmpty()); executed++;

        assertFalse(hearingAidRepository.findByMemberId(f.member.getMemberId()).isEmpty()); executed++;
        assertTrue(hearingAidRepository.findByHearingAidIdAndMemberId(
                f.hearingAid.getHearingAidId(), f.member.getMemberId()).isPresent()); executed++;
        assertTrue(hearingAidRepository.existsByProductId(f.product.getProductId())); executed++;

        assertEquals(f.setting.getSettingId(), settingRepository
                .findByHearingAidIdOrderBySettingAtDescSettingIdDesc(
                        f.hearingAid.getHearingAidId()).getFirst().getSettingId()); executed++;
        assertTrue(settingRepository.existsByHearingAidId(f.hearingAid.getHearingAidId())); executed++;

        assertTrue(overlaps(f.hearingAid.getHearingAidId(),
                f.usageLog.getStartedAt(), f.usageLog.getEndedAt())); executed++;
        assertFalse(usageRepository
                .existsByHearingAidIdAndUsageLogIdNotAndStartedAtLessThanAndEndedAtGreaterThan(
                        f.hearingAid.getHearingAidId(),
                        f.usageLog.getUsageLogId(),
                        f.usageLog.getEndedAt(),
                        f.usageLog.getStartedAt())); executed++;
        assertTrue(usageRepository.existsByHearingAidId(f.hearingAid.getHearingAidId())); executed++;
        assertTrue(usageRepository.existsBySettingId(f.setting.getSettingId())); executed++;
        assertFalse(usageRepository.findByHearingAidId(f.hearingAid.getHearingAidId()).isEmpty()); executed++;

        assertEquals(f.statusLog.getStatusLogId(), statusRepository
                .findByHearingAidIdOrderByMeasuredAtDesc(
                        f.hearingAid.getHearingAidId()).getFirst().getStatusLogId()); executed++;
        assertTrue(statusRepository.existsByHearingAidId(f.hearingAid.getHearingAidId())); executed++;

        assertEquals(f.hearingTest.getHearingTestId(), hearingTestRepository
                .findByMemberIdOrderByTestDateDesc(
                        f.member.getMemberId()).getFirst().getHearingTestId()); executed++;
        assertFalse(hearingTestResultRepository.findByHearingTestId(
                f.hearingTest.getHearingTestId()).isEmpty()); executed++;

        assertFalse(feedbackRepository.findByHearingAidId(
                f.hearingAid.getHearingAidId()).isEmpty()); executed++;
        assertTrue(feedbackRepository.existsByHearingAidId(f.hearingAid.getHearingAidId())); executed++;
        assertTrue(feedbackRepository.existsBySettingId(f.setting.getSettingId())); executed++;
        assertTrue(feedbackRepository.existsByUsageLogId(f.usageLog.getUsageLogId())); executed++;

        assertTrue(analysisRepository.findByAnalysisKey(f.analysis.getAnalysisKey()).isPresent()); executed++;
        assertFalse(analysisRepository.findByMemberId(f.member.getMemberId()).isEmpty()); executed++;
        assertTrue(analysisRepository.existsByHearingAidId(f.hearingAid.getHearingAidId())); executed++;

        assertTrue(recommendationRepository.findByAnalysisId(f.analysis.getAnalysisId()).isPresent()); executed++;
        assertTrue(recommendationRepository.findByRecommendationKey(
                f.recommendation.getRecommendationKey()).isPresent()); executed++;
        assertTrue(recommendationRepository.existsByHearingAidId(f.hearingAid.getHearingAidId())); executed++;
        assertTrue(recommendationRepository.existsBySettingId(f.setting.getSettingId())); executed++;
        assertFalse(recommendationRepository.findByHearingAidId(
                f.hearingAid.getHearingAidId()).isEmpty()); executed++;

        assertEquals(f.notice.getNoticeId(), noticeRepository
                .findByStatusOrderByCreatedAtDesc("PUBLISHED").getFirst().getNoticeId()); executed++;
        assertEquals(f.faq.getFaqId(), faqRepository
                .findByStatusOrderByDisplayOrderAscFaqIdAsc("PUBLISHED").getFirst().getFaqId()); executed++;
        assertFalse(inquiryRepository.findByMemberId(f.member.getMemberId()).isEmpty()); executed++;
        assertTrue(answerRepository.findByInquiryId(f.inquiry.getInquiryId()).isPresent()); executed++;
        assertEquals(f.companyInfo.getCompanyInfoId(), companyInfoRepository
                .findByStatusOrderByDisplayOrderAscCompanyInfoIdAsc("PUBLISHED")
                .getFirst().getCompanyInfoId()); executed++;

        return executed;
    }

    private void assertAllEntitiesStored(Fixture f) {
        assertTrue(memberRepository.existsById(f.member.getMemberId()));
        assertTrue(productRepository.existsById(f.product.getProductId()));
        assertTrue(hearingAidRepository.existsById(f.hearingAid.getHearingAidId()));
        assertTrue(settingRepository.existsById(f.setting.getSettingId()));
        assertTrue(usageRepository.existsById(f.usageLog.getUsageLogId()));
        assertTrue(statusRepository.existsById(f.statusLog.getStatusLogId()));
        assertTrue(hearingTestRepository.existsById(f.hearingTest.getHearingTestId()));
        assertTrue(hearingTestResultRepository.existsById(f.hearingTestResult.getHearingTestResultId()));
        assertTrue(feedbackRepository.existsById(f.feedback.getFeedbackId()));
        assertTrue(analysisRepository.existsById(f.analysis.getAnalysisId()));
        assertTrue(recommendationRepository.existsById(f.recommendation.getRecommendationId()));
        assertTrue(noticeRepository.existsById(f.notice.getNoticeId()));
        assertTrue(faqRepository.existsById(f.faq.getFaqId()));
        assertTrue(inquiryRepository.existsById(f.inquiry.getInquiryId()));
        assertTrue(answerRepository.existsById(f.answer.getAnswerId()));
        assertTrue(companyInfoRepository.existsById(f.companyInfo.getCompanyInfoId()));

        BigDecimal storedVolumeLevel = settingRepository.findById(
                f.setting.getSettingId()).orElseThrow().getVolumeLevel();
        assertNotNull(storedVolumeLevel);
        assertEquals(0, new BigDecimal("45.25").compareTo(storedVolumeLevel));
        assertEquals(LocalDate.of(2026, 1, 10), hearingTestRepository.findById(
                f.hearingTest.getHearingTestId()).orElseThrow().getTestDate());
        assertEquals(BASE_TIME, memberRepository.findById(
                f.member.getMemberId()).orElseThrow().getCreatedAt());
        assertTrue(productRepository.findById(f.product.getProductId())
                .orElseThrow().getDescription().contains("한글"));
        assertTrue(noticeRepository.findById(f.notice.getNoticeId())
                .orElseThrow().getContent().contains("한글"));
    }

    private void updateAllEntities(Fixture f) {
        memberRepository.findById(f.member.getMemberId()).orElseThrow().setMemberName("수정 회원");
        productRepository.findById(f.product.getProductId()).orElseThrow().setProductName("수정 상품");
        hearingAidRepository.findById(f.hearingAid.getHearingAidId()).orElseThrow().setNickname("수정 보청기");
        settingRepository.findById(f.setting.getSettingId()).orElseThrow().setProgramName("수정 프로그램");
        usageRepository.findById(f.usageLog.getUsageLogId()).orElseThrow().setMemo("수정 사용 기록");
        statusRepository.findById(f.statusLog.getStatusLogId()).orElseThrow().setSymptom("수정 증상");
        hearingTestRepository.findById(f.hearingTest.getHearingTestId()).orElseThrow().setMemo("수정 검사");
        hearingTestResultRepository.findById(f.hearingTestResult.getHearingTestResultId())
                .orElseThrow().setOutputLimitDb(new BigDecimal("95.00"));
        feedbackRepository.findById(f.feedback.getFeedbackId()).orElseThrow().setSatisfactionScore(5);
        analysisRepository.findById(f.analysis.getAnalysisId()).orElseThrow().setModelVersion("test-model-2");
        recommendationRepository.findById(f.recommendation.getRecommendationId())
                .orElseThrow().setProgramName("수정 추천");
        noticeRepository.findById(f.notice.getNoticeId()).orElseThrow().setTitle("수정 공지");
        faqRepository.findById(f.faq.getFaqId()).orElseThrow().setQuestion("수정 질문");
        inquiryRepository.findById(f.inquiry.getInquiryId()).orElseThrow().setTitle("수정 문의");
        answerRepository.findById(f.answer.getAnswerId()).orElseThrow().setContent("수정 답변");
        companyInfoRepository.findById(f.companyInfo.getCompanyInfoId()).orElseThrow().setTitle("수정 회사정보");

        entityManager.flush();
        entityManager.clear();

        assertEquals("수정 회원", memberRepository.findById(f.member.getMemberId()).orElseThrow().getMemberName());
        assertEquals("수정 상품", productRepository.findById(f.product.getProductId()).orElseThrow().getProductName());
        assertEquals("수정 보청기", hearingAidRepository.findById(f.hearingAid.getHearingAidId()).orElseThrow().getNickname());
        assertEquals("수정 프로그램", settingRepository.findById(f.setting.getSettingId()).orElseThrow().getProgramName());
        assertEquals("수정 사용 기록", usageRepository.findById(f.usageLog.getUsageLogId()).orElseThrow().getMemo());
        assertEquals("수정 증상", statusRepository.findById(f.statusLog.getStatusLogId()).orElseThrow().getSymptom());
        assertEquals("수정 검사", hearingTestRepository.findById(f.hearingTest.getHearingTestId()).orElseThrow().getMemo());
        BigDecimal storedOutputLimitDb = hearingTestResultRepository
                .findById(f.hearingTestResult.getHearingTestResultId()).orElseThrow().getOutputLimitDb();
        assertNotNull(storedOutputLimitDb);
        assertEquals(0, new BigDecimal("95.00").compareTo(storedOutputLimitDb));
        assertEquals(5, feedbackRepository.findById(f.feedback.getFeedbackId()).orElseThrow().getSatisfactionScore());
        assertEquals("test-model-2", analysisRepository.findById(f.analysis.getAnalysisId()).orElseThrow().getModelVersion());
        assertEquals("수정 추천", recommendationRepository.findById(f.recommendation.getRecommendationId()).orElseThrow().getProgramName());
        assertEquals("수정 공지", noticeRepository.findById(f.notice.getNoticeId()).orElseThrow().getTitle());
        assertEquals("수정 질문", faqRepository.findById(f.faq.getFaqId()).orElseThrow().getQuestion());
        assertEquals("수정 문의", inquiryRepository.findById(f.inquiry.getInquiryId()).orElseThrow().getTitle());
        assertEquals("수정 답변", answerRepository.findById(f.answer.getAnswerId()).orElseThrow().getContent());
        assertEquals("수정 회사정보", companyInfoRepository.findById(f.companyInfo.getCompanyInfoId()).orElseThrow().getTitle());
    }

    private void deleteAllEntitiesInForeignKeyOrder(Fixture f) {
        answerRepository.deleteById(f.answer.getAnswerId());
        inquiryRepository.deleteById(f.inquiry.getInquiryId());
        companyInfoRepository.deleteById(f.companyInfo.getCompanyInfoId());
        faqRepository.deleteById(f.faq.getFaqId());
        noticeRepository.deleteById(f.notice.getNoticeId());
        recommendationRepository.deleteById(f.recommendation.getRecommendationId());
        analysisRepository.deleteById(f.analysis.getAnalysisId());
        feedbackRepository.deleteById(f.feedback.getFeedbackId());
        hearingTestResultRepository.deleteById(f.hearingTestResult.getHearingTestResultId());
        hearingTestRepository.deleteById(f.hearingTest.getHearingTestId());
        statusRepository.deleteById(f.statusLog.getStatusLogId());
        usageRepository.deleteById(f.usageLog.getUsageLogId());
        settingRepository.deleteById(f.setting.getSettingId());
        hearingAidRepository.deleteById(f.otherHearingAid.getHearingAidId());
        hearingAidRepository.deleteById(f.hearingAid.getHearingAidId());
        productRepository.deleteById(f.product.getProductId());
        memberRepository.deleteById(f.otherMember.getMemberId());
        memberRepository.deleteById(f.member.getMemberId());
        entityManager.flush();

        assertFalse(memberRepository.existsById(f.member.getMemberId()));
        assertFalse(productRepository.existsById(f.product.getProductId()));
        assertFalse(hearingAidRepository.existsById(f.hearingAid.getHearingAidId()));
        assertFalse(settingRepository.existsById(f.setting.getSettingId()));
        assertFalse(usageRepository.existsById(f.usageLog.getUsageLogId()));
        assertFalse(statusRepository.existsById(f.statusLog.getStatusLogId()));
        assertFalse(hearingTestRepository.existsById(f.hearingTest.getHearingTestId()));
        assertFalse(hearingTestResultRepository.existsById(f.hearingTestResult.getHearingTestResultId()));
        assertFalse(feedbackRepository.existsById(f.feedback.getFeedbackId()));
        assertFalse(analysisRepository.existsById(f.analysis.getAnalysisId()));
        assertFalse(recommendationRepository.existsById(f.recommendation.getRecommendationId()));
        assertFalse(noticeRepository.existsById(f.notice.getNoticeId()));
        assertFalse(faqRepository.existsById(f.faq.getFaqId()));
        assertFalse(inquiryRepository.existsById(f.inquiry.getInquiryId()));
        assertFalse(answerRepository.existsById(f.answer.getAnswerId()));
        assertFalse(companyInfoRepository.existsById(f.companyInfo.getCompanyInfoId()));
    }

    private void verifyLockReleaseAfterCommit(Long memberId) throws Exception {
        CountDownLatch firstLocked = new CountDownLatch(1);
        CountDownLatch releaseFirst = new CountDownLatch(1);
        CountDownLatch secondStarted = new CountDownLatch(1);
        CountDownLatch secondAcquired = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<?> first = executor.submit(() -> requiresNew().executeWithoutResult(status -> {
                memberRepository.findLockedByMemberId(memberId).orElseThrow();
                firstLocked.countDown();
                await(releaseFirst);
            }));
            assertTrue(firstLocked.await(5, TimeUnit.SECONDS));

            Future<?> second = executor.submit(() -> {
                secondStarted.countDown();
                requiresNew().executeWithoutResult(status -> {
                    memberRepository.findLockedByMemberId(memberId).orElseThrow();
                    secondAcquired.countDown();
                });
            });
            assertTrue(secondStarted.await(5, TimeUnit.SECONDS));
            assertFalse(secondAcquired.await(500, TimeUnit.MILLISECONDS));

            releaseFirst.countDown();
            first.get(5, TimeUnit.SECONDS);
            assertTrue(secondAcquired.await(5, TimeUnit.SECONDS));
            second.get(5, TimeUnit.SECONDS);
        } finally {
            releaseFirst.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    private void verifyLockReleaseAndDataRestoreAfterRollback(Long memberId) throws Exception {
        String originalName = requiresNew().execute(status ->
                memberRepository.findById(memberId).orElseThrow().getMemberName());
        CountDownLatch firstLocked = new CountDownLatch(1);
        CountDownLatch releaseFirst = new CountDownLatch(1);
        CountDownLatch secondAcquired = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<?> first = executor.submit(() -> requiresNew().executeWithoutResult(status -> {
                Member locked = memberRepository.findLockedByMemberId(memberId).orElseThrow();
                locked.setMemberName("롤백 대상 이름");
                memberRepository.flush();
                firstLocked.countDown();
                await(releaseFirst);
                status.setRollbackOnly();
            }));
            assertTrue(firstLocked.await(5, TimeUnit.SECONDS));

            Future<String> second = executor.submit(() -> requiresNew().execute(status -> {
                Member locked = memberRepository.findLockedByMemberId(memberId).orElseThrow();
                secondAcquired.countDown();
                return locked.getMemberName();
            }));
            assertFalse(secondAcquired.await(500, TimeUnit.MILLISECONDS));

            releaseFirst.countDown();
            first.get(5, TimeUnit.SECONDS);
            assertTrue(secondAcquired.await(5, TimeUnit.SECONDS));
            assertEquals(originalName, second.get(5, TimeUnit.SECONDS));
            assertEquals(originalName, requiresNew().execute(status ->
                    memberRepository.findById(memberId).orElseThrow().getMemberName()));
        } finally {
            releaseFirst.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    private Member createCommittedConcurrencyMember() {
        return requiresNew().execute(status -> {
            verifyTestSchemaConnection();
            String token = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            return memberRepository.saveAndFlush(
                    newMember("lock_" + token, "lock_" + token + "@example.test"));
        });
    }

    private void deleteCommittedConcurrencyMember(Long memberId) {
        requiresNew().executeWithoutResult(status -> {
            verifyTestSchemaConnection();
            if (memberRepository.existsById(memberId)) {
                memberRepository.deleteById(memberId);
                memberRepository.flush();
            }
        });
    }

    private void inRollbackTransaction(Runnable action) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.executeWithoutResult(status -> {
            action.run();
            status.setRollbackOnly();
        });
    }

    private TransactionTemplate requiresNew() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setTimeout(10);
        return template;
    }

    private boolean overlaps(Long hearingAidId, LocalDateTime newStartedAt, LocalDateTime newEndedAt) {
        return usageRepository.existsByHearingAidIdAndStartedAtLessThanAndEndedAtGreaterThan(
                hearingAidId, newEndedAt, newStartedAt);
    }

    private HearingAid newHearingAid(Member member, Product product, String nickname) {
        HearingAid hearingAid = new HearingAid();
        hearingAid.setMemberId(member.getMemberId());
        hearingAid.setProductId(product.getProductId());
        hearingAid.setManufacturer(null);
        hearingAid.setModelName(null);
        hearingAid.setNickname(nickname);
        hearingAid.setEarSide("LEFT");
        hearingAid.setPurchaseDate(LocalDate.of(2025, 12, 1));
        hearingAid.setStatus("ACTIVE");
        hearingAid.setCreatedAt(BASE_TIME);
        hearingAid.setUpdatedAt(BASE_TIME);
        return hearingAid;
    }

    private HearingAidUsageLog newUsageLog(
            HearingAid hearingAid,
            HearingAidSetting setting,
            LocalDateTime startedAt,
            LocalDateTime endedAt) {
        HearingAidUsageLog usageLog = new HearingAidUsageLog();
        usageLog.setHearingAidId(hearingAid.getHearingAidId());
        usageLog.setSettingId(setting.getSettingId());
        usageLog.setStartedAt(startedAt);
        usageLog.setEndedAt(endedAt);
        usageLog.setEnvironmentType("CONVERSATION");
        usageLog.setNoiseLevel(new BigDecimal("62.35"));
        usageLog.setDataSource("MANUAL");
        usageLog.setMemo(null);
        usageLog.setCreatedAt(BASE_TIME);
        usageLog.setUpdatedAt(BASE_TIME);
        return usageLog;
    }

    private Member newMember(String loginId, String email) {
        Member member = new Member();
        member.setLoginId(loginId);
        member.setPasswordHash("$2a$10$TEST_ONLY_HASH_NOT_A_REAL_PASSWORD_VALUE_12345678901234567890");
        member.setMemberName("테스트 회원");
        member.setEmail(email);
        member.setRole("USER");
        member.setCreatedAt(BASE_TIME);
        member.setUpdatedAt(BASE_TIME);
        return member;
    }

    private String shaLikeKey(String prefix, String token) {
        String value = prefix + token;
        return (value + "0".repeat(64)).substring(0, 64);
    }

    private void verifyTestSchemaConnection() {
        try (var connection = dataSource.getConnection();
                var statement = connection.prepareStatement("""
                        SELECT USER,
                               SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA'),
                               SYS_CONTEXT('USERENV', 'CON_NAME')
                        FROM DUAL
                        """);
                var result = statement.executeQuery()) {
            assertTrue(result.next());
            assertEquals(TEST_DB_USERNAME, result.getString(1));
            assertEquals(TEST_DB_USERNAME, result.getString(2));
            assertEquals("FREEPDB1", result.getString(3));
        } catch (Exception exception) {
            throw new IllegalStateException("Test-only Oracle schema verification failed", exception);
        }
    }

    private void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Lock test thread was interrupted", exception);
        }
    }

    private static final class Fixture {
        private Member member;
        private Member otherMember;
        private Product product;
        private HearingAid hearingAid;
        private HearingAid otherHearingAid;
        private HearingAidSetting setting;
        private HearingAidUsageLog usageLog;
        private HearingAidStatusLog statusLog;
        private HearingTest hearingTest;
        private HearingTestResult hearingTestResult;
        private UserFeedback feedback;
        private MlAnalysisResult analysis;
        private Recommendation recommendation;
        private Notice notice;
        private Faq faq;
        private Inquiry inquiry;
        private InquiryAnswer answer;
        private CompanyInfo companyInfo;
    }
}
