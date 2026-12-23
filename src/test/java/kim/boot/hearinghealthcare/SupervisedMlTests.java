package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.service.*;
import kim.boot.hearinghealthcare.common.ExecutionGate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class SupervisedMlTests {
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final HearingAidService aids = mock(HearingAidService.class);
    private final HearingTestService tests = mock(HearingTestService.class);
    private final HearingAidSettingService settings = mock(HearingAidSettingService.class);
    private final HearingAidStatusLogService statuses = mock(HearingAidStatusLogService.class);
    private final HearingAidUsageLogRepository usages = mock(HearingAidUsageLogRepository.class);
    private final MlAnalysisInputService inputs = new MlAnalysisInputService(aids, tests, settings, statuses, usages, mapper);

    private MlAnalysisRequest parse(String json) { return MlAnalysisRequest.fromJson(mapper.readTree(json)); }
    private static void expect(int status, org.junit.jupiter.api.function.Executable run) {
        assertEquals(status, assertThrows(ResponseStatusException.class, run).getStatusCode().value());
    }
    private HearingTestResponse test(String id, LocalDate date) {
        return new HearingTestResponse(id, "1", "ONLINE", date, null, null, "MANUAL", null, null, null);
    }
    private HearingTestResultResponse result(String id, String testId, int hz, int threshold) {
        return new HearingTestResultResponse(id, testId, "LEFT", hz, BigDecimal.valueOf(threshold), "AIR", "MEASURED", null, null);
    }
    private HearingAidResponse aid() {
        return new HearingAidResponse("10", "1", null, "DEMO", "A", null, "LEFT", null, "ACTIVE", null, null);
    }
    private HearingAidStatusLogResponse status(String id, LocalDateTime at, String error) {
        return new HearingAidStatusLogResponse(id, "10", BigDecimal.valueOf(45), "ABNORMAL", error, null,
                "MANUAL", at, at, at, "UNVERIFIED", null, null, null, null);
    }

    @Test
    void requestStrictAndSyntheticNoiseKeyCanonical() {
        var one = inputs.prepare(1L, parse("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62.40}"));
        var two = inputs.prepare(1L, parse("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62.4}"));
        assertEquals(one.key(1L, mapper), two.key(1L, mapper));
        assertNotEquals(one.key(1L, mapper), two.key(2L, mapper));
        assertEquals("SYNTHETIC", one.dataSource());
        assertEquals(60, one.inputData().get("duration_seconds").intValue());
        for (String bad : List.of("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":141}",
                "{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":\"62\"}",
                "{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62,\"usage_log_id\":\"1\"}",
                "{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62,\"member_id\":\"2\"}"))
            expect(400, () -> parse(bad));
        HearingAidUsageLog log = new HearingAidUsageLog(); log.setHearingAidId(10L);
        when(usages.findById(20L)).thenReturn(Optional.of(log));
        when(aids.getMine(1L, 10L)).thenReturn(aid());
        expect(422, () -> inputs.prepare(1L, parse("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"usage_log_id\":\"20\"}")));
        verify(aids).getMine(1L, 10L);
    }

    @Test
    void hearingChangeUsesNearestPriorComparableRecordAndExcludesFuture() {
        LocalDate date = LocalDate.of(2026, 12, 21);
        var current = test("8", date);
        var previous = test("7", date.minusDays(90));
        var tooRecent = test("9", date.minusDays(10));
        var future = test("10", date.plusDays(100));
        when(tests.get(1L, 8L)).thenReturn(current);
        when(tests.list(1L)).thenReturn(List.of(future, tooRecent, current, previous));
        when(tests.listResults(1L, 8L)).thenReturn(List.of(result("81", "8", 1000, 35)));
        when(tests.listResults(1L, 7L)).thenReturn(List.of(result("71", "7", 1000, 30)));
        var request = parse("{\"analysis_type\":\"HEARING_CHANGE_PREDICTION\",\"hearing_test_id\":\"8\",\"ear_side\":\"LEFT\",\"frequency_hz\":1000}");
        var snapshot = inputs.prepare(1L, request);
        assertEquals(90, snapshot.features().get("elapsed_days").intValue());
        assertEquals(30, snapshot.features().get("previous_threshold_db").intValue());
        verify(tests, never()).listResults(1L, 10L);
        when(tests.listResults(1L, 7L)).thenReturn(List.of());
        expect(422, () -> inputs.prepare(1L, request));
    }

    @Test
    void settingRequiresExactEducationalStagesAndFourThresholds() {
        when(aids.getMine(1L, 10L)).thenReturn(aid());
        when(tests.get(1L, 8L)).thenReturn(test("8", LocalDate.of(2026, 12, 21)));
        when(tests.listResults(1L, 8L)).thenReturn(List.of(result("1", "8", 500, 30),
                result("2", "8", 1000, 35), result("3", "8", 2000, 40), result("4", "8", 4000, 45)));
        when(settings.list(1L, 10L)).thenReturn(List.of(new HearingAidSettingResponse("20", "10", BigDecimal.valueOf(2),
                BigDecimal.ONE, "BASIC", null, LocalDateTime.of(2026, 12, 21, 1, 0), null)));
        var request = parse("{\"analysis_type\":\"HEARING_AID_SETTING_RECOMMENDATION\",\"hearing_aid_id\":\"10\",\"hearing_test_id\":\"8\",\"environment_code\":\"QUIET\"}");
        var snapshot = inputs.prepare(1L, request);
        assertEquals(9, snapshot.features().size());
        assertEquals(List.of("product_code", "ear_side", "threshold_500_db", "threshold_1000_db",
                "threshold_2000_db", "threshold_4000_db", "environment_code", "current_volume_level",
                "current_noise_reduction_level"), new ArrayList<>(snapshot.features().propertyNames()));
        assertEquals("DEMO_A", snapshot.features().get("product_code").stringValue());
        assertEquals(20L, snapshot.settingId());
        when(settings.list(1L, 10L)).thenReturn(List.of(new HearingAidSettingResponse("20", "10", BigDecimal.valueOf(20),
                BigDecimal.ONE, "BASIC", null, LocalDateTime.of(2026, 12, 21, 1, 0), null)));
        expect(422, () -> inputs.prepare(1L, request));
    }

    @Test
    void faultDeduplicatesSameTimeCodeAndExcludesFutureAndRejectsInsufficientObservation() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 21, 12, 0);
        when(aids.getMine(1L, 10L)).thenReturn(aid());
        var chosen = status("20", time, null);
        when(statuses.get(1L, 10L, 20L)).thenReturn(chosen);
        when(statuses.list(1L, 10L)).thenReturn(List.of(chosen, status("21", time.minusHours(24), null),
                status("22", time.minusHours(2), "E"), status("23", time.minusHours(2), "E"),
                status("24", time.plusHours(1), "FUTURE")));
        var request = parse("{\"analysis_type\":\"HEARING_AID_ANOMALY_DETECTION\",\"hearing_aid_id\":\"10\",\"status_log_id\":\"20\"}");
        assertEquals(1, inputs.prepare(1L, request).features().get("error_count").intValue());
        when(statuses.list(1L, 10L)).thenReturn(List.of(chosen));
        expect(422, () -> inputs.prepare(1L, request));
    }

    @Test
    void validatesRealModelEnvelopeAndRejectsInvalidResultBeforeSave() {
        var snapshot = inputs.prepare(1L, parse("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62.4}"));
        String valid = "{\"request_id\":\"fixture\",\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\","
                + "\"model_version\":\"noise-environment-v1.0.0\",\"feature_schema_version\":\"2.0.0\","
                + "\"dataset_version\":\"20261223.001\",\"educational_model\":true,"
                + "\"result\":{\"environment_code\":\"CONVERSATION\",\"model_score\":0.8}}";
        var validator = new MlResponseValidator(mapper);
        assertTrue(validator.validate("fixture", snapshot, mapper.readTree(valid)).get("educational_model").asBoolean());
        expect(502, () -> validator.validate("fixture", snapshot, mapper.readTree(valid.replace("0.8", "1.8"))));
        expect(502, () -> validator.validate("fixture", snapshot, mapper.readTree(valid.replace("true", "false"))));
        var members = mock(MemberRepository.class);
        Member user = new Member(); user.setRole("USER");
        when(members.findById(1L)).thenReturn(Optional.of(user));
        var repository = mock(MlAnalysisResultRepository.class);
        var save = mock(MlAnalysisSaveService.class);
        var client = mock(FastApiClient.class);
        when(client.callMl(anyString(), anyString(), anyMap())).thenReturn(mapper.readTree("{}"));
        var service = new MlAnalysisService(members, mock(HearingAidRepository.class),
                mock(HearingAidSettingRepository.class), repository, mock(RecommendationRepository.class), mapper,
                inputs, save, validator, client, new ExecutionGate());
        expect(502, () -> service.analyze(1L, parse("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62.4}")));
        verifyNoInteractions(save);
    }

    @Test
    void duplicateReturnsExistingWithoutCallingModelAndChangedSnapshotPreventsSave() {
        var request = parse("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62.4}");
        var snapshot = inputs.prepare(1L, request);
        var members = mock(MemberRepository.class);
        Member user = new Member(); user.setRole("USER");
        when(members.findById(1L)).thenReturn(Optional.of(user));
        when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user));
        var repository = mock(MlAnalysisResultRepository.class);
        var recs = mock(RecommendationRepository.class);
        var client = mock(FastApiClient.class);
        var save = mock(MlAnalysisSaveService.class);
        MlAnalysisResult existing = new MlAnalysisResult();
        org.springframework.test.util.ReflectionTestUtils.setField(existing, "analysisId", 123L);
        existing.setMemberId(1L); existing.setInputData("{}"); existing.setResultData("{}");
        when(repository.findByAnalysisKey(snapshot.key(1L, mapper))).thenReturn(Optional.of(existing));
        var service = new MlAnalysisService(members, mock(HearingAidRepository.class),
                mock(HearingAidSettingRepository.class), repository, recs, mapper,
                inputs, save, new MlResponseValidator(mapper), client, new ExecutionGate());
        assertFalse(service.analyze(1L, request).created());
        verifyNoInteractions(client, save);

        var changedInputs = mock(MlAnalysisInputService.class);
        when(changedInputs.prepare(1L, request)).thenReturn(inputs.prepare(1L,
                parse("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":63}")));
        var actualSave = new MlAnalysisSaveService(members, mock(HearingAidRepository.class),
                mock(ProductRepository.class), repository, recs, changedInputs, mapper);
        expect(422, () -> actualSave.save(1L, request, snapshot, snapshot.key(1L, mapper), mapper.createObjectNode()));
        verify(repository, never()).saveAndFlush(any());
        verifyNoInteractions(recs);
    }
}
