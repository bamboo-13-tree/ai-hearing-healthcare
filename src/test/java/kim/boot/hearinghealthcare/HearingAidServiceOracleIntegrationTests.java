package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityManager;
import kim.boot.hearinghealthcare.dto.HearingAidCreateRequest;
import kim.boot.hearinghealthcare.dto.HearingAidPatchRequest;
import kim.boot.hearinghealthcare.dto.HearingAidResponse;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.HearingAidSetting;
import kim.boot.hearinghealthcare.entity.HearingAidStatusLog;
import kim.boot.hearinghealthcare.entity.HearingAidUsageLog;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.MlAnalysisResult;
import kim.boot.hearinghealthcare.entity.Product;
import kim.boot.hearinghealthcare.entity.Recommendation;
import kim.boot.hearinghealthcare.entity.UserFeedback;
import kim.boot.hearinghealthcare.repository.HearingAidRepository;
import kim.boot.hearinghealthcare.repository.HearingAidSettingRepository;
import kim.boot.hearinghealthcare.repository.HearingAidStatusLogRepository;
import kim.boot.hearinghealthcare.repository.HearingAidUsageLogRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.MlAnalysisResultRepository;
import kim.boot.hearinghealthcare.repository.ProductRepository;
import kim.boot.hearinghealthcare.repository.RecommendationRepository;
import kim.boot.hearinghealthcare.repository.UserFeedbackRepository;
import kim.boot.hearinghealthcare.service.HearingAidService;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.jpa.open-in-view=false",
                "spring.sql.init.mode=never",
                "spring.data.jpa.repositories.bootstrap-mode=default",
                "spring.datasource.hikari.connection-timeout=5000"
        })
class HearingAidServiceOracleIntegrationTests {

    private static final String TEST_DB_URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String TEST_DB_USERNAME = "HEARINGHEALTHCARE_TEST";
    private static final LocalDateTime FIXTURE_TIME =
            LocalDateTime.of(2026, 12, 22, 15, 0, 0, 123456000);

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
    @Autowired private HearingAidService hearingAidService;
    @Autowired private MemberRepository memberRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private HearingAidRepository hearingAidRepository;
    @Autowired private HearingAidSettingRepository settingRepository;
    @Autowired private HearingAidUsageLogRepository usageLogRepository;
    @Autowired private HearingAidStatusLogRepository statusLogRepository;
    @Autowired private UserFeedbackRepository feedbackRepository;
    @Autowired private MlAnalysisResultRepository analysisRepository;
    @Autowired private RecommendationRepository recommendationRepository;

    @Test
    void performsActualCrudModesOrderingNoOpAndRollback() {
        String token = token();
        Long[] fixtureIds = new Long[4];

        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Member owner = memberRepository.save(newMember(token, "USER", "owner"));
            Product active = productRepository.save(newProduct(token, "ACTIVE", "active"));
            Product inactive = productRepository.save(newProduct(token, "INACTIVE", "inactive"));
            memberRepository.flush();
            productRepository.flush();
            fixtureIds[0] = owner.getMemberId();
            fixtureIds[1] = active.getProductId();
            fixtureIds[2] = inactive.getProductId();

            HearingAidResponse selected = hearingAidService.create(owner.getMemberId(),
                    new HearingAidCreateRequest(active.getProductId(), null, null,
                            "  선택형  ", "LEFT", LocalDate.now(), null));
            HearingAidResponse direct = hearingAidService.create(owner.getMemberId(),
                    new HearingAidCreateRequest(null, "  직접 제조사  ", "  직접 모델  ",
                            null, "RIGHT", null, "INACTIVE"));
            hearingAidRepository.flush();
            entityManager.clear();

            HearingAid stored = hearingAidRepository.findById(
                    Long.valueOf(selected.getHearingAidId())).orElseThrow();
            assertEquals(active.getProductId(), stored.getProductId());
            assertNull(stored.getManufacturer());
            assertEquals("선택형", stored.getNickname());
            assertEquals("ACTIVE", stored.getStatus());
            assertNotNull(stored.getCreatedAt());
            assertEquals(stored.getCreatedAt(), stored.getUpdatedAt());
            assertEquals("직접 제조사", direct.getManufacturer());
            assertEquals("직접 모델", direct.getModelName());

            List<HearingAidResponse> ordered = hearingAidService.listMine(owner.getMemberId());
            assertEquals(direct.getHearingAidId(), ordered.get(0).getHearingAidId());
            assertEquals(selected.getHearingAidId(), ordered.get(1).getHearingAidId());

            LocalDateTime unchanged = selected.getUpdatedAt();
            HearingAidResponse noOp = hearingAidService.patch(owner.getMemberId(),
                    Long.valueOf(selected.getHearingAidId()), patchNickname("선택형"));
            assertEquals(unchanged, noOp.getUpdatedAt());

            active.setStatus("INACTIVE");
            productRepository.flush();
            HearingAidResponse allowed = hearingAidService.patch(owner.getMemberId(),
                    Long.valueOf(selected.getHearingAidId()), patchNickname("비활성 상품 유지"));
            assertEquals("비활성 상품 유지", allowed.getNickname());
            assertError(HttpStatus.BAD_REQUEST, "INVALID_VALUE",
                    () -> hearingAidService.create(owner.getMemberId(),
                            new HearingAidCreateRequest(inactive.getProductId(), null, null,
                                    null, "LEFT", null, null)));

            HearingAidResponse switched = hearingAidService.patch(owner.getMemberId(),
                    Long.valueOf(selected.getHearingAidId()), directModePatch());
            assertNull(switched.getProductId());
            assertEquals("전환 제조사", switched.getManufacturer());

            hearingAidService.delete(owner.getMemberId(), Long.valueOf(direct.getHearingAidId()));
            hearingAidRepository.flush();
            assertFalse(hearingAidRepository.existsById(Long.valueOf(direct.getHearingAidId())));
            fixtureIds[3] = Long.valueOf(selected.getHearingAidId());
        });

        requiresNew().executeWithoutResult(status -> {
            assertFalse(memberRepository.existsById(fixtureIds[0]));
            assertFalse(productRepository.existsById(fixtureIds[1]));
            assertFalse(productRepository.existsById(fixtureIds[2]));
            assertFalse(hearingAidRepository.existsById(fixtureIds[3]));
        });
    }

    @Test
    void enforcesActualUserRoleOwnershipAndMissingResources() {
        String token = token();
        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Member owner = memberRepository.save(newMember(token, "USER", "owner"));
            Member other = memberRepository.save(newMember(token, "USER", "other"));
            Member admin = memberRepository.save(newMember(token, "ADMIN", "admin"));
            memberRepository.flush();
            HearingAid device = hearingAidRepository.save(newDirectHearingAid(owner.getMemberId(), token));
            hearingAidRepository.flush();
            entityManager.clear();

            assertError(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                    () -> hearingAidService.listMine(null));
            assertError(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                    () -> hearingAidService.listMine(Long.MAX_VALUE));
            assertError(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    () -> hearingAidService.listMine(admin.getMemberId()));
            assertError(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                    () -> hearingAidService.getMine(other.getMemberId(), device.getHearingAidId()));
            assertError(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                    () -> hearingAidService.getMine(owner.getMemberId(), Long.MAX_VALUE));
        });
    }

    @Test
    void rejectsDeletionForEveryActualChildReference() {
        String token = token();
        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Member owner = memberRepository.save(newMember(token, "USER", "owner"));
            memberRepository.flush();
            HearingAid[] devices = new HearingAid[6];
            for (int index = 0; index < devices.length; index++) {
                devices[index] = hearingAidRepository.save(
                        newDirectHearingAid(owner.getMemberId(), token + index));
            }
            hearingAidRepository.flush();

            settingRepository.save(newSetting(devices[0].getHearingAidId()));
            usageLogRepository.save(newUsageLog(devices[1].getHearingAidId()));
            statusLogRepository.save(newStatusLog(devices[2].getHearingAidId()));
            feedbackRepository.save(newFeedback(devices[3].getHearingAidId()));
            analysisRepository.save(newAnalysis(
                    owner.getMemberId(), devices[4].getHearingAidId(), token + "a"));
            MlAnalysisResult recommendationAnalysis = analysisRepository.save(newAnalysis(
                    owner.getMemberId(), null, token + "r"));
            analysisRepository.flush();
            recommendationRepository.save(newRecommendation(
                    recommendationAnalysis.getAnalysisId(), devices[5].getHearingAidId(), token));
            recommendationRepository.flush();
            entityManager.clear();

            for (HearingAid device : devices) {
                assertError(HttpStatus.CONFLICT, "RESOURCE_IN_USE",
                        () -> hearingAidService.delete(owner.getMemberId(), device.getHearingAidId()));
                assertTrue(hearingAidRepository.existsById(device.getHearingAidId()));
            }
        });
    }

    @Test
    void waitsForProductLockAndRejectsCreateAfterConcurrentInactivation() throws Exception {
        RaceFixture fixture = committedRaceFixture(token(), "inactive");
        try {
            ResponseStatusException exception = runProductRace(fixture, false);
            assertEquals(HttpStatus.BAD_REQUEST.value(), exception.getStatusCode().value());
            assertEquals("INVALID_VALUE", exception.getReason());
            Boolean created = requiresNew().execute(status -> hearingAidRepository
                    .findByMemberId(fixture.memberId()).stream()
                    .anyMatch(item -> fixture.productId().equals(item.getProductId())));
            assertFalse(created);
        } finally {
            cleanupRaceFixture(fixture);
        }
    }

    @Test
    void waitsForProductLockAndRejectsCreateAfterConcurrentDeletion() throws Exception {
        RaceFixture fixture = committedRaceFixture(token(), "delete");
        try {
            ResponseStatusException exception = runProductRace(fixture, true);
            assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode().value());
            assertEquals("RESOURCE_NOT_FOUND", exception.getReason());
            Boolean productExists = requiresNew().execute(
                    status -> productRepository.existsById(fixture.productId()));
            assertFalse(productExists);
        } finally {
            cleanupRaceFixture(fixture);
        }
    }

    private ResponseStatusException runProductRace(RaceFixture fixture, boolean delete)
            throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        try {
            Future<?> blocker = executor.submit(() -> requiresNew().executeWithoutResult(status -> {
                Product product = productRepository.findLockedByProductId(fixture.productId())
                        .orElseThrow();
                locked.countDown();
                await(release);
                if (delete) {
                    productRepository.delete(product);
                } else {
                    product.setStatus("INACTIVE");
                }
                productRepository.flush();
            }));
            assertTrue(locked.await(5, TimeUnit.SECONDS));
            Future<ResponseStatusException> contender = executor.submit(() -> {
                try {
                    hearingAidService.create(fixture.memberId(), new HearingAidCreateRequest(
                            fixture.productId(), null, null, "경쟁 검증", "LEFT", null, null));
                    return null;
                } catch (ResponseStatusException exception) {
                    return exception;
                }
            });
            TimeUnit.MILLISECONDS.sleep(250);
            assertFalse(contender.isDone());
            release.countDown();
            blocker.get(10, TimeUnit.SECONDS);
            ResponseStatusException exception = contender.get(10, TimeUnit.SECONDS);
            assertNotNull(exception);
            return exception;
        } finally {
            release.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    private RaceFixture committedRaceFixture(String token, String suffix) {
        return requiresNew().execute(status -> {
            verifyTestSchemaConnection();
            Member member = memberRepository.save(newMember(token, "USER", suffix));
            Product product = productRepository.save(newProduct(token, "ACTIVE", suffix));
            memberRepository.flush();
            productRepository.flush();
            return new RaceFixture(member.getMemberId(), product.getProductId());
        });
    }

    private void cleanupRaceFixture(RaceFixture fixture) {
        requiresNew().executeWithoutResult(status -> {
            hearingAidRepository.findByMemberId(fixture.memberId())
                    .forEach(hearingAidRepository::delete);
            hearingAidRepository.flush();
            productRepository.findById(fixture.productId()).ifPresent(productRepository::delete);
            memberRepository.findById(fixture.memberId()).ifPresent(memberRepository::delete);
            productRepository.flush();
            memberRepository.flush();
        });
        requiresNew().executeWithoutResult(status -> {
            assertFalse(hearingAidRepository.findByMemberId(fixture.memberId()).stream()
                    .anyMatch(item -> fixture.productId().equals(item.getProductId())));
            assertFalse(productRepository.existsById(fixture.productId()));
            assertFalse(memberRepository.existsById(fixture.memberId()));
        });
    }

    private HearingAidPatchRequest patchNickname(String nickname) {
        return new HearingAidPatchRequest(null, null, null, nickname, null, null, null,
                false, false, false, true, false, false, false);
    }

    private HearingAidPatchRequest directModePatch() {
        return new HearingAidPatchRequest(null, "  전환 제조사  ", "  전환 모델  ",
                null, null, null, null, true, true, true, false, false, false, false);
    }

    private Member newMember(String token, String role, String suffix) {
        Member member = new Member();
        member.setLoginId("ha_" + suffix + "_" + token);
        member.setPasswordHash("TEST_ONLY_SECRET_VALUE_NOT_USED_FOR_AUTHENTICATION");
        member.setMemberName("HearingAid 통합 회원");
        member.setEmail("ha_" + suffix + "_" + token + "@example.test");
        member.setRole(role);
        member.setCreatedAt(FIXTURE_TIME);
        member.setUpdatedAt(FIXTURE_TIME);
        return member;
    }

    private Product newProduct(String token, String status, String suffix) {
        Product product = new Product();
        product.setManufacturer("HA 제조사 " + suffix);
        product.setProductName("HA 상품 " + token + " " + suffix);
        product.setModelName("HA-" + token + "-" + suffix);
        product.setHearingAidType("BTE");
        product.setDescription("HearingAid 통합 검증");
        product.setStatus(status);
        product.setCreatedAt(FIXTURE_TIME);
        product.setUpdatedAt(FIXTURE_TIME);
        return product;
    }

    private HearingAid newDirectHearingAid(Long memberId, String token) {
        HearingAid value = new HearingAid();
        value.setMemberId(memberId);
        value.setProductId(null);
        value.setManufacturer("직접 제조사 " + token);
        value.setModelName("직접 모델 " + token);
        value.setNickname(null);
        value.setEarSide("LEFT");
        value.setPurchaseDate(null);
        value.setStatus("ACTIVE");
        value.setCreatedAt(FIXTURE_TIME);
        value.setUpdatedAt(FIXTURE_TIME);
        return value;
    }

    private HearingAidSetting newSetting(Long hearingAidId) {
        HearingAidSetting value = new HearingAidSetting();
        value.setHearingAidId(hearingAidId);
        value.setVolumeLevel(new BigDecimal("50.00"));
        value.setNoiseReductionLevel(new BigDecimal("40.00"));
        value.setSettingAt(FIXTURE_TIME);
        value.setCreatedAt(FIXTURE_TIME);
        return value;
    }

    private HearingAidUsageLog newUsageLog(Long hearingAidId) {
        HearingAidUsageLog value = new HearingAidUsageLog();
        value.setHearingAidId(hearingAidId);
        value.setStartedAt(FIXTURE_TIME);
        value.setEndedAt(FIXTURE_TIME.plusHours(1));
        value.setEnvironmentType("QUIET");
        value.setDataSource("MANUAL");
        value.setCreatedAt(FIXTURE_TIME);
        value.setUpdatedAt(FIXTURE_TIME);
        return value;
    }

    private HearingAidStatusLog newStatusLog(Long hearingAidId) {
        HearingAidStatusLog value = new HearingAidStatusLog();
        value.setHearingAidId(hearingAidId);
        value.setBatteryLevel(new BigDecimal("80.00"));
        value.setDeviceStatus("NORMAL");
        value.setDataSource("MANUAL");
        value.setMeasuredAt(FIXTURE_TIME);
        value.setCreatedAt(FIXTURE_TIME);
        value.setUpdatedAt(FIXTURE_TIME);
        value.setVerifiedFaultStatus("UNVERIFIED");
        return value;
    }

    private UserFeedback newFeedback(Long hearingAidId) {
        UserFeedback value = new UserFeedback();
        value.setHearingAidId(hearingAidId);
        value.setSatisfactionScore(5);
        value.setFeedbackDate(FIXTURE_TIME.toLocalDate());
        value.setCreatedAt(FIXTURE_TIME);
        value.setUpdatedAt(FIXTURE_TIME);
        return value;
    }

    private MlAnalysisResult newAnalysis(Long memberId, Long hearingAidId, String key) {
        MlAnalysisResult value = new MlAnalysisResult();
        value.setMemberId(memberId);
        value.setHearingAidId(hearingAidId);
        value.setAnalysisType("HEARING_AID_SETTING_RECOMMENDATION");
        value.setLearningType("SUPERVISED");
        value.setAnalysisKey(key);
        value.setModelVersion("test-v1");
        value.setInputData("{}");
        value.setResultData("{}");
        value.setDataSource("SYNTHETIC");
        value.setAnalyzedAt(FIXTURE_TIME);
        value.setCreatedAt(FIXTURE_TIME);
        return value;
    }

    private Recommendation newRecommendation(Long analysisId, Long hearingAidId, String token) {
        Recommendation value = new Recommendation();
        value.setAnalysisId(analysisId);
        value.setHearingAidId(hearingAidId);
        value.setRecommendationKey(token + "rec");
        value.setVolumeLevel(new BigDecimal("55.00"));
        value.setNoiseReductionLevel(new BigDecimal("45.00"));
        value.setCreatedAt(FIXTURE_TIME);
        return value;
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
        template.setTimeout(15);
        return template;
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
            throw new IllegalStateException("Failed to verify the test-only Oracle schema", exception);
        }
    }

    private void assertError(HttpStatus status, String reason, Runnable action) {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(status.value(), exception.getStatusCode().value());
        assertEquals(reason, exception.getReason());
    }

    private void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out while coordinating Oracle lock test");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Oracle lock test was interrupted", exception);
        }
    }

    private String token() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    private record RaceFixture(Long memberId, Long productId) {
    }
}
