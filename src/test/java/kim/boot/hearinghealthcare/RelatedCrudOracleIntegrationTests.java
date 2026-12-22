package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import javax.sql.DataSource;

import jakarta.persistence.EntityManager;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.service.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.open-in-view=false",
        "spring.sql.init.mode=never",
        "spring.data.jpa.repositories.bootstrap-mode=default",
        "spring.datasource.hikari.connection-timeout=5000"
})
class RelatedCrudOracleIntegrationTests {
    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String USER = "HEARINGHEALTHCARE_TEST";
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @DynamicPropertySource
    static void db(DynamicPropertyRegistry registry) {
        String password = System.getenv("HEARING_TEST_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("HEARING_TEST_DB_PASSWORD must be set for the test-only Oracle schema");
        }
        registry.add("spring.datasource.url", () -> URL);
        registry.add("spring.datasource.username", () -> USER);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.datasource.driver-class-name", () -> "oracle.jdbc.OracleDriver");
    }

    @Autowired DataSource dataSource;
    @Autowired EntityManager em;
    @Autowired PlatformTransactionManager tx;
    @Autowired MemberRepository members;
    @Autowired HearingAidRepository aids;
    @Autowired HearingAidSettingRepository settings;
    @Autowired HearingAidUsageLogRepository usages;
    @Autowired HearingAidStatusLogRepository statuses;
    @Autowired HearingTestRepository tests;
    @Autowired HearingTestResultRepository results;
    @Autowired UserFeedbackRepository feedbacks;
    @Autowired HearingAidSettingService settingService;
    @Autowired HearingAidUsageLogService usageService;
    @Autowired HearingAidStatusLogService statusService;
    @Autowired HearingTestService testService;
    @Autowired UserFeedbackService feedbackService;
    @Autowired HearingAidService hearingAidService;
    private List<Long> baseline;

    @BeforeEach
    void confirmTestOnlySchemaBeforeDml() {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("""
                     SELECT USER, SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA'),
                            SYS_CONTEXT('USERENV', 'CON_NAME')
                     FROM DUAL
                     """);
             var rows = statement.executeQuery()) {
            assertTrue(rows.next());
            assertEquals(USER, rows.getString(1));
            assertEquals(USER, rows.getString(2));
            assertEquals("FREEPDB1", rows.getString(3));
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to verify test-only Oracle schema", exception);
        }
        baseline = counts();
    }

    @AfterEach
    void verifyRowCountsRestored() {
        if (baseline != null) {
            assertEquals(baseline, counts(), "Affected tables must have their original row counts");
        }
    }

    @Test
    void performsActualCrudOwnershipReferencesAndRollback() {
        String token = token();
        Long[] ids = new Long[10];
        rollback(() -> {
            Member owner = members.saveAndFlush(member(token, "USER", "owner"));
            Member admin = members.saveAndFlush(member(token, "ADMIN", "admin"));
            Member other = members.saveAndFlush(member(token, "USER", "other"));
            HearingAid aid = aids.saveAndFlush(aid(owner.getMemberId(), token));
            Long memberId = owner.getMemberId();
            Long aidId = aid.getHearingAidId();
            ids[0] = memberId;
            ids[1] = admin.getMemberId();
            ids[2] = other.getMemberId();
            ids[3] = aidId;
            LocalDateTime base = now().minusDays(1);

            HearingAidSettingResponse setting = settingService.create(memberId, aidId,
                    new HearingAidSettingCreateRequest(new BigDecimal("25.50"), new BigDecimal("30"),
                            " 대화 ", null, base));
            Long settingId = Long.valueOf(setting.getSettingId());
            ids[4] = settingId;
            em.flush();
            em.clear();
            assertEquals("대화", settingService.get(memberId, aidId, settingId).getProgramName());
            assertEquals(setting.getSettingId(), settingService.current(memberId, aidId).getSettingId());
            assertEquals(1, settingService.list(memberId, aidId).size());
            settingService.patch(memberId, aidId, settingId,
                    HearingAidSettingPatchRequest.fromJson(JSON.createObjectNode().put("memo", "설정 수정")));
            assertEquals("설정 수정", settingService.get(memberId, aidId, settingId).getMemo());
            assertReason("RESOURCE_NOT_FOUND", () -> settingService.get(other.getMemberId(), aidId, settingId));

            HearingAidUsageLogResponse usage = usageService.create(memberId, aidId,
                    new HearingAidUsageLogCreateRequest(settingId, base.plusHours(1), base.plusHours(2),
                            "QUIET", new BigDecimal("60.50"), "사용"));
            Long usageId = Long.valueOf(usage.getUsageLogId());
            ids[5] = usageId;
            em.flush();
            em.clear();
            assertEquals("MANUAL", usageService.get(memberId, aidId, usageId).getDataSource());
            assertEquals(1, usageService.list(memberId, aidId).size());
            LocalDateTime usageUpdated = usageService.get(memberId, aidId, usageId).getUpdatedAt();
            assertEquals(usageUpdated, usageService.patch(memberId, aidId, usageId,
                    HearingAidUsageLogPatchRequest.fromJson(JSON.createObjectNode().put("noise_level", 60.5))).getUpdatedAt());
            usageService.patch(memberId, aidId, usageId,
                    HearingAidUsageLogPatchRequest.fromJson(JSON.createObjectNode().putNull("memo")));
            assertNull(usageService.get(memberId, aidId, usageId).getMemo());
            assertReason("OVERLAPPING_USAGE", () -> usageService.create(memberId, aidId,
                    new HearingAidUsageLogCreateRequest(null, base.plusMinutes(90), base.plusHours(3),
                            "NOISY", null, null)));
            assertReason("RESOURCE_IN_USE", () -> settingService.delete(memberId, aidId, settingId));

            HearingAidStatusLogResponse status = statusService.create(memberId, aidId,
                    new HearingAidStatusLogCreateRequest(null, "ABNORMAL", "E1", "잡음", base));
            Long statusId = Long.valueOf(status.getStatusLogId());
            ids[6] = statusId;
            em.flush();
            em.clear();
            assertEquals("UNVERIFIED", statusService.get(memberId, aidId, statusId).getVerifiedFaultStatus());
            assertEquals(1, statusService.list(memberId, aidId).size());
            var verified = statusService.verify(admin.getMemberId(), aidId, statusId,
                    new HearingAidStatusVerificationRequest("FAULT", "실제 확인"));
            assertEquals("EXPERT_CONFIRMED", verified.getFaultLabelSource());
            var correction = HearingAidStatusLogPatchRequest.fromJson(JSON.createObjectNode().put("device_status", "NORMAL"));
            assertReason("RESOURCE_IN_USE", () -> statusService.patch(memberId, aidId, statusId, correction));
            statusService.correct(admin.getMemberId(), aidId, statusId, correction);
            em.flush();
            em.clear();
            var corrected = statusService.get(memberId, aidId, statusId);
            assertEquals("NORMAL", corrected.getDeviceStatus());
            assertEquals("UNVERIFIED", corrected.getVerifiedFaultStatus());
            assertNull(corrected.getFaultVerifiedBy());
            assertNull(corrected.getFaultVerifiedAt());
            assertNull(corrected.getFaultVerificationNote());
            assertNull(corrected.getFaultLabelSource());

            HearingTestResponse test = testService.create(memberId,
                    new HearingTestCreateRequest("ONLINE", LocalDate.now(ZONE), "기관", "요약", "메모"));
            Long testId = Long.valueOf(test.hearingTestId());
            ids[7] = testId;
            assertEquals(1, testService.list(memberId).size());
            testService.patch(memberId, testId,
                    HearingTestPatchRequest.fromJson(JSON.createObjectNode().putNull("memo")));
            em.flush();
            em.clear();
            assertNull(testService.get(memberId, testId).memo());
            HearingTestResultResponse result = testService.createResult(memberId, testId,
                    new HearingTestResultCreateRequest("LEFT", 1000, new BigDecimal("30"), "AIR", null, new BigDecimal("100")));
            Long resultId = Long.valueOf(result.hearingTestResultId());
            ids[8] = resultId;
            assertEquals("MEASURED", testService.getResult(memberId, testId, resultId).resultStatus());
            assertEquals(1, testService.listResults(memberId, testId).size());
            assertReason("INVALID_VALUE", () -> testService.createResult(memberId, testId,
                    new HearingTestResultCreateRequest("LEFT", 1000, new BigDecimal("40"), "AIR", null, null)));
            testService.patchResult(memberId, testId, resultId, HearingTestResultPatchRequest.fromJson(
                    JSON.createObjectNode().put("result_status", "NO_RESPONSE").putNull("hearing_threshold")));
            em.flush();
            em.clear();
            assertEquals("NO_RESPONSE", testService.getResult(memberId, testId, resultId).resultStatus());
            assertNull(testService.getResult(memberId, testId, resultId).hearingThreshold());

            UserFeedbackResponse feedback = feedbackService.create(memberId,
                    new UserFeedbackCreateRequest(aidId, settingId, usageId, 5, " 만족 ", LocalDate.now(ZONE)));
            Long feedbackId = Long.valueOf(feedback.feedbackId());
            ids[9] = feedbackId;
            assertEquals("만족", feedbackService.get(memberId, feedbackId).content());
            assertEquals(1, feedbackService.list(memberId).size());
            feedbackService.patch(memberId, feedbackId,
                    UserFeedbackPatchRequest.fromJson(JSON.createObjectNode().put("satisfaction_score", 4)));
            assertEquals(4, feedbackService.get(memberId, feedbackId).satisfactionScore());
            assertReason("RESOURCE_IN_USE", () -> usageService.delete(memberId, aidId, usageId));
            feedbackService.delete(memberId, feedbackId);
            usageService.delete(memberId, aidId, usageId);
            settingService.delete(memberId, aidId, settingId);
            testService.delete(memberId, testId);
            statusService.delete(memberId, aidId, statusId);
            em.flush();
            em.clear();
            assertFalse(feedbacks.existsById(feedbackId));
            assertFalse(usages.existsById(usageId));
            assertFalse(settings.existsById(settingId));
            assertFalse(results.existsById(resultId));
            assertFalse(tests.existsById(testId));
            assertFalse(statuses.existsById(statusId));
        });
        required().executeWithoutResult(s -> {
            assertFalse(members.existsById(ids[0]));
            assertFalse(members.existsById(ids[1]));
            assertFalse(members.existsById(ids[2]));
            assertFalse(aids.existsById(ids[3]));
            assertFalse(settings.existsById(ids[4]));
            assertFalse(usages.existsById(ids[5]));
            assertFalse(statuses.existsById(ids[6]));
            assertFalse(tests.existsById(ids[7]));
            assertFalse(results.existsById(ids[8]));
            assertFalse(feedbacks.existsById(ids[9]));
        });
    }

    @Test
    void distinguishesServiceDuplicateCheckFromActualOracleUniqueConstraint() {
        Long[] ids = new Long[3];
        rollback(() -> {
            Member owner = members.saveAndFlush(member(token(), "USER", "unique"));
            HearingTest test = tests.saveAndFlush(test(owner.getMemberId()));
            HearingTestResult one = results.saveAndFlush(result(test.getHearingTestId()));
            ids[0] = owner.getMemberId();
            ids[1] = test.getHearingTestId();
            ids[2] = one.getHearingTestResultId();
            em.clear();
            var failure = assertThrows(DataIntegrityViolationException.class,
                    () -> results.saveAndFlush(result(ids[1])));
            Throwable cause = failure;
            boolean uniqueViolation = false;
            while (cause != null) {
                if (cause instanceof SQLException sql && sql.getErrorCode() == 1
                        && sql.getMessage().toUpperCase(java.util.Locale.ROOT).contains("UNIQUE_HEARING_TEST_RESULTS_84")) {
                    uniqueViolation = true;
                    break;
                }
                cause = cause.getCause();
            }
            assertTrue(uniqueViolation, "Expected Oracle ORA-00001 on the approved composite UNIQUE");
        });
        required().executeWithoutResult(s -> {
            assertFalse(members.existsById(ids[0]));
            assertFalse(tests.existsById(ids[1]));
            assertFalse(results.existsById(ids[2]));
        });
    }

    @Test
    void actualPessimisticLockSerializesIndependentTransactions() throws Exception {
        Long[] ids = new Long[2];
        required().executeWithoutResult(s -> {
            Member owner = members.saveAndFlush(member(token(), "USER", "lock"));
            HearingAid aid = aids.saveAndFlush(aid(owner.getMemberId(), token()));
            ids[0] = owner.getMemberId();
            ids[1] = aid.getHearingAidId();
        });
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch acquired = new CountDownLatch(1);
        CountDownLatch attempting = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        LocalDateTime start = now().minusHours(3);
        var request = new HearingAidUsageLogCreateRequest(null, start, start.plusHours(1), "QUIET", null, null);
        try {
            Future<?> first = pool.submit(() -> required().executeWithoutResult(s -> {
                usageService.create(ids[0], ids[1], request);
                acquired.countDown();
                await(release);
            }));
            assertTrue(acquired.await(10, TimeUnit.SECONDS));
            Future<?> second = pool.submit(() -> {
                attempting.countDown();
                assertReason("OVERLAPPING_USAGE", () -> required().executeWithoutResult(s ->
                        usageService.create(ids[0], ids[1], request)));
            });
            assertTrue(attempting.await(5, TimeUnit.SECONDS));
            assertThrows(TimeoutException.class, () -> second.get(300, TimeUnit.MILLISECONDS));
            release.countDown();
            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);
            required().executeWithoutResult(s -> assertEquals(1, usages.findByHearingAidId(ids[1]).size()));
        } finally {
            release.countDown();
            pool.shutdown();
            try {
                if (!pool.awaitTermination(20, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                    assertTrue(pool.awaitTermination(20, TimeUnit.SECONDS), "Oracle worker termination required before cleanup");
                }
            } finally {
                required().executeWithoutResult(s -> {
                    usages.deleteAll(usages.findByHearingAidId(ids[1]));
                    usages.flush();
                    aids.deleteById(ids[1]);
                    aids.flush();
                    members.deleteById(ids[0]);
                    members.flush();
                });
            }
        }
        required().executeWithoutResult(s -> {
            assertTrue(usages.findByHearingAidId(ids[1]).isEmpty());
            assertFalse(aids.existsById(ids[1]));
            assertFalse(members.existsById(ids[0]));
        });
    }

    @Test
    void supplementSettingOrderingAdjacentUsageAndReferencedUpdate() {
        Long[] ids = new Long[9];
        rollback(() -> {
            Long owner = members.saveAndFlush(member(token(), "USER", "settings")).getMemberId();
            Long device = aids.saveAndFlush(aid(owner, token())).getHearingAidId();
            Long foreignDevice = aids.saveAndFlush(aid(owner, token())).getHearingAidId();
            ids[0] = owner; ids[1] = device; ids[2] = foreignDevice;
            LocalDateTime base = now().minusDays(1);
            var old = settingService.create(owner, device, new HearingAidSettingCreateRequest(
                    BigDecimal.TEN, BigDecimal.TEN, null, "old", base.minusHours(1)));
            var first = settingService.create(owner, device, new HearingAidSettingCreateRequest(
                    BigDecimal.TEN, BigDecimal.TEN, null, "first", base));
            var latest = settingService.create(owner, device, new HearingAidSettingCreateRequest(
                    BigDecimal.TEN, BigDecimal.TEN, null, "latest", base));
            var foreign = settingService.create(owner, foreignDevice, new HearingAidSettingCreateRequest(
                    BigDecimal.TEN, BigDecimal.TEN, null, null, base));
            ids[3] = Long.valueOf(old.getSettingId()); ids[4] = Long.valueOf(first.getSettingId());
            ids[5] = Long.valueOf(latest.getSettingId()); ids[6] = Long.valueOf(foreign.getSettingId());
            em.flush(); em.clear();
            assertEquals(List.of(latest.getSettingId(), first.getSettingId(), old.getSettingId()),
                    settingService.list(owner, device).stream().map(HearingAidSettingResponse::getSettingId).toList());
            assertEquals(latest.getSettingId(), settingService.current(owner, device).getSettingId());
            var earlier = usageService.create(owner, device, new HearingAidUsageLogCreateRequest(
                    ids[5], base, base.plusHours(1), "QUIET", null, null));
            var adjacent = usageService.create(owner, device, new HearingAidUsageLogCreateRequest(
                    ids[5], base.plusHours(1), base.plusHours(2), "QUIET", null, null));
            ids[7] = Long.valueOf(earlier.getUsageLogId()); ids[8] = Long.valueOf(adjacent.getUsageLogId());
            em.flush(); em.clear();
            assertEquals(2, usages.findByHearingAidId(device).size());
            assertEquals(usageService.get(owner, device, ids[7]).getEndedAt(),
                    usageService.get(owner, device, ids[8]).getStartedAt());
            assertReason("RESOURCE_IN_USE", () -> settingService.patch(owner, device, ids[5],
                    HearingAidSettingPatchRequest.fromJson(JSON.createObjectNode().put("memo", "blocked"))));
            assertReason("RESOURCE_NOT_FOUND", () -> usageService.patch(owner, device, ids[8],
                    HearingAidUsageLogPatchRequest.fromJson(JSON.createObjectNode().put("setting_id", foreign.getSettingId()))));
            em.flush(); em.clear();
            assertEquals("latest", settingService.get(owner, device, ids[5]).getMemo());
            assertEquals(latest.getSettingId(), usageService.get(owner, device, ids[8]).getSettingId());
        });
        required().executeWithoutResult(s -> {
            assertFalse(members.existsById(ids[0]));
            assertFalse(aids.existsById(ids[1])); assertFalse(aids.existsById(ids[2]));
            for (int i = 3; i <= 6; i++) assertFalse(settings.existsById(ids[i]));
            assertFalse(usages.existsById(ids[7])); assertFalse(usages.existsById(ids[8]));
        });
    }

    @Test
    void supplementUnverifiedUserPatchAndFeedbackReferenceProtection() {
        Long[] ids = new Long[6];
        rollback(() -> {
            Long owner = members.saveAndFlush(member(token(), "USER", "status")).getMemberId();
            Long device = aids.saveAndFlush(aid(owner, token())).getHearingAidId();
            Long otherDevice = aids.saveAndFlush(aid(owner, token())).getHearingAidId();
            ids[0] = owner; ids[1] = device; ids[2] = otherDevice;
            LocalDateTime base = now().minusDays(1);
            var status = statusService.create(owner, device,
                    new HearingAidStatusLogCreateRequest(null, "UNKNOWN", null, "before", base));
            ids[3] = Long.valueOf(status.getStatusLogId());
            var patch = HearingAidStatusLogPatchRequest.fromJson(JSON.createObjectNode()
                    .put("device_status", "NORMAL").putNull("symptom"));
            statusService.patch(owner, device, ids[3], patch);
            em.flush(); em.clear();
            var stored = statusService.get(owner, device, ids[3]);
            assertEquals("NORMAL", stored.getDeviceStatus());
            assertNull(stored.getSymptom());
            assertEquals("UNVERIFIED", stored.getVerifiedFaultStatus());
            assertNull(stored.getFaultVerifiedBy()); assertNull(stored.getFaultVerifiedAt());
            assertNull(stored.getFaultVerificationNote()); assertNull(stored.getFaultLabelSource());
            var foreignUsage = usageService.create(owner, otherDevice,
                    new HearingAidUsageLogCreateRequest(null, base, base.plusHours(1), "QUIET", null, null));
            ids[4] = Long.valueOf(foreignUsage.getUsageLogId());
            var feedback = feedbackService.create(owner,
                    new UserFeedbackCreateRequest(device, null, null, 3, "fixture", LocalDate.now(ZONE)));
            ids[5] = Long.valueOf(feedback.feedbackId());
            assertReason("INVALID_VALUE", () -> feedbackService.patch(owner, ids[5],
                    UserFeedbackPatchRequest.fromJson(JSON.createObjectNode().put("usage_log_id", foreignUsage.getUsageLogId()))));
            em.flush(); em.clear();
            assertNull(feedbackService.get(owner, ids[5]).usageLogId());
            assertEquals(3, feedbackService.get(owner, ids[5]).satisfactionScore());
        });
        required().executeWithoutResult(s -> {
            assertFalse(members.existsById(ids[0]));
            assertFalse(aids.existsById(ids[1])); assertFalse(aids.existsById(ids[2]));
            assertFalse(statuses.existsById(ids[3])); assertFalse(usages.existsById(ids[4]));
            assertFalse(feedbacks.existsById(ids[5]));
        });
    }

    @Test
    void supplementStandaloneResultDeleteAndAtomicRollbackAfterDeletion() {
        Long[] ids = new Long[4];
        required().executeWithoutResult(s -> {
            ids[0] = members.saveAndFlush(member(token(), "USER", "delete")).getMemberId();
            ids[1] = tests.saveAndFlush(test(ids[0])).getHearingTestId();
            ids[2] = results.saveAndFlush(result(ids[1])).getHearingTestResultId();
            HearingTestResult another = result(ids[1]);
            another.setEarSide("LEFT");
            ids[3] = results.saveAndFlush(another).getHearingTestResultId();
        });
        try {
            testService.deleteResult(ids[0], ids[1], ids[2]);
            required().executeWithoutResult(s -> {
                assertFalse(results.existsById(ids[2]));
                assertTrue(tests.existsById(ids[1]));
                assertTrue(results.existsById(ids[3]));
            });
            IllegalStateException forced = new IllegalStateException("test-only failure during parent deletion");
            HearingTestRepository failingParent = org.mockito.Mockito.mock(HearingTestRepository.class,
                    org.mockito.AdditionalAnswers.delegatesTo(tests));
            org.mockito.Mockito.doAnswer(invocation -> {
                em.flush(); em.clear();
                assertFalse(results.existsById(ids[3]));
                assertTrue(tests.existsById(ids[1]));
                throw forced;
            }).when(failingParent).delete(org.mockito.ArgumentMatchers.any(HearingTest.class));
            // Inject only the parent-delete failure. Child repository, flush and transaction are real Oracle operations.
            HearingTestService failingService = new HearingTestService(members, failingParent, results);
            assertSame(forced, assertThrows(IllegalStateException.class, () -> required().executeWithoutResult(s ->
                    failingService.delete(ids[0], ids[1]))));
            required().executeWithoutResult(s -> {
                assertTrue(tests.existsById(ids[1]));
                assertTrue(results.existsById(ids[3]));
                assertFalse(results.existsById(ids[2]));
                assertEquals(ids[1], results.findById(ids[3]).orElseThrow().getHearingTestId());
            });
        } finally {
            required().executeWithoutResult(s -> {
                if (results.existsById(ids[2])) results.deleteById(ids[2]);
                if (results.existsById(ids[3])) results.deleteById(ids[3]);
                results.flush();
                if (tests.existsById(ids[1])) tests.deleteById(ids[1]);
                tests.flush();
                members.deleteById(ids[0]); members.flush();
            });
        }
        required().executeWithoutResult(s -> {
            assertFalse(members.existsById(ids[0])); assertFalse(tests.existsById(ids[1]));
            assertFalse(results.existsById(ids[2])); assertFalse(results.existsById(ids[3]));
        });
    }

    @Test
    void supplementHearingAidDeletionBlocksConcurrentChildRegistration() throws Exception {
        Long[] ids = new Long[2];
        required().executeWithoutResult(s -> {
            ids[0] = members.saveAndFlush(member(token(), "USER", "aiddelete")).getMemberId();
            ids[1] = aids.saveAndFlush(aid(ids[0], token())).getHearingAidId();
        });
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch deleted = new CountDownLatch(1);
        CountDownLatch attempting = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        LocalDateTime base = now().minusDays(1);
        try {
            Future<?> deletion = pool.submit(() -> required().executeWithoutResult(s -> {
                hearingAidService.delete(ids[0], ids[1]);
                em.flush();
                deleted.countDown();
                await(release);
            }));
            assertTrue(deleted.await(10, TimeUnit.SECONDS));
            Future<?> registration = pool.submit(() -> {
                attempting.countDown();
                assertReason("RESOURCE_NOT_FOUND", () -> required().executeWithoutResult(s ->
                        usageService.create(ids[0], ids[1], new HearingAidUsageLogCreateRequest(
                                null, base, base.plusHours(1), "QUIET", null, null))));
            });
            assertTrue(attempting.await(5, TimeUnit.SECONDS));
            assertThrows(TimeoutException.class, () -> registration.get(300, TimeUnit.MILLISECONDS));
            release.countDown();
            deletion.get(10, TimeUnit.SECONDS);
            registration.get(10, TimeUnit.SECONDS);
            required().executeWithoutResult(s -> {
                assertFalse(aids.existsById(ids[1]));
                assertTrue(usages.findByHearingAidId(ids[1]).isEmpty());
            });
        } finally {
            release.countDown();
            pool.shutdown();
            try {
                if (!pool.awaitTermination(20, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                    assertTrue(pool.awaitTermination(20, TimeUnit.SECONDS), "Oracle worker termination required before cleanup");
                }
            } finally {
                required().executeWithoutResult(s -> {
                    usages.deleteAll(usages.findByHearingAidId(ids[1]));
                    usages.flush();
                    if (aids.existsById(ids[1])) aids.deleteById(ids[1]);
                    aids.flush();
                    members.deleteById(ids[0]); members.flush();
                });
            }
        }
        required().executeWithoutResult(s -> {
            assertTrue(usages.findByHearingAidId(ids[1]).isEmpty());
            assertFalse(aids.existsById(ids[1]));
            assertFalse(members.existsById(ids[0]));
        });
    }

    private List<Long> counts() {
        return required().execute(s -> List.of(members.count(), aids.count(), settings.count(),
                usages.count(), statuses.count(), tests.count(), results.count(), feedbacks.count()));
    }

    private void rollback(Runnable work) {
        TransactionTemplate template = required();
        template.executeWithoutResult(s -> {
            work.run();
            s.setRollbackOnly();
        });
    }

    private TransactionTemplate required() {
        TransactionTemplate template = new TransactionTemplate(tx);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setTimeout(30);
        return template;
    }

    private Member member(String token, String role, String suffix) {
        Member member = new Member();
        member.setLoginId("related_" + token + "_" + suffix);
        member.setPasswordHash("TEST_ONLY_SECRET_VALUE_NOT_USED_FOR_AUTHENTICATION");
        member.setMemberName("통합" + suffix);
        member.setEmail(token + suffix + "@example.test");
        member.setRole(role);
        member.setCreatedAt(now());
        member.setUpdatedAt(now());
        return member;
    }

    private HearingAid aid(Long memberId, String token) {
        HearingAid aid = new HearingAid();
        aid.setMemberId(memberId);
        aid.setManufacturer("제조" + token);
        aid.setModelName("모델" + token);
        aid.setEarSide("LEFT");
        aid.setStatus("ACTIVE");
        aid.setCreatedAt(now());
        aid.setUpdatedAt(now());
        return aid;
    }

    private HearingTest test(Long memberId) {
        HearingTest test = new HearingTest();
        test.setMemberId(memberId);
        test.setTestType("ONLINE");
        test.setTestDate(LocalDate.now(ZONE));
        test.setDataSource("MANUAL");
        test.setCreatedAt(now());
        test.setUpdatedAt(now());
        return test;
    }

    private HearingTestResult result(Long testId) {
        HearingTestResult result = new HearingTestResult();
        result.setHearingTestId(testId);
        result.setEarSide("RIGHT");
        result.setFrequencyHz(2000);
        result.setHearingThreshold(new BigDecimal("25"));
        result.setMeasurementMethod("AIR");
        result.setResultStatus("MEASURED");
        result.setCreatedAt(now());
        return result;
    }

    private static LocalDateTime now() {
        return LocalDateTime.now(ZONE).truncatedTo(ChronoUnit.MICROS);
    }

    private static String token() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    private static void assertReason(String reason, org.junit.jupiter.api.function.Executable action) {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, action);
        assertEquals(reason, exception.getReason());
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(15, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Oracle lock coordination timeout");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }
}
