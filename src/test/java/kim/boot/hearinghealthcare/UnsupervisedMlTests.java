package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.entity.HearingAidUsageLog;
import kim.boot.hearinghealthcare.repository.HearingAidUsageLogRepository;
import kim.boot.hearinghealthcare.service.*;
import tools.jackson.databind.json.JsonMapper;

class UnsupervisedMlTests {
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final HearingAidService aids = mock(HearingAidService.class);
    private final HearingTestService tests = mock(HearingTestService.class);
    private final HearingAidUsageLogRepository usages = mock(HearingAidUsageLogRepository.class);
    private final MlAnalysisInputService inputs = new MlAnalysisInputService(aids, tests,
            mock(HearingAidSettingService.class), mock(HearingAidStatusLogService.class), usages, mapper);
    private final LocalDate date = LocalDate.of(2026, 12, 20);

    private MlAnalysisRequest request(Map<String, ?> body) {
        return MlAnalysisRequest.fromJson(mapper.valueToTree(body));
    }
    private static void expect(int status, org.junit.jupiter.api.function.Executable run) {
        assertEquals(status, assertThrows(ResponseStatusException.class, run).getStatusCode().value());
    }

    @Test
    void unionClipsMidnightMergesTouchingAndExcludesConflictingEnvironment() {
        LocalDateTime midnight = date.atStartOfDay();
        var days = UsageAggregation.aggregate(date, date.plusDays(1), List.of(
                new UsageAggregation.Interval(midnight.minusHours(1), midnight.plusHours(2), "QUIET"),
                new UsageAggregation.Interval(midnight.plusHours(1), midnight.plusHours(3), "NOISY"),
                new UsageAggregation.Interval(midnight.plusHours(3), midnight.plusHours(7), "QUIET"),
                new UsageAggregation.Interval(midnight.plusHours(8), midnight.plusHours(9), null)));
        var day = days.get(date);
        assertEquals(8 * 3_600_000_000L, day.micros());
        assertEquals(2, day.sessions());
        assertEquals(6 * 3_600_000_000L, day.knownMicros());
        assertEquals(5 * 3_600_000_000L, day.environments().get("QUIET"));
        assertEquals(6 * 3_600_000_000L, day.times().get("night"));
        assertEquals(2 * 3_600_000_000L, day.times().get("morning"));
        assertFalse(days.containsKey(date.plusDays(1)));
    }

    @Test
    void environmentAndAnomalyDeriveMemberUnionAndExcludeTargetFromBaseline() {
        var aid = new HearingAidResponse("10", "1", null, "DEMO", "A", null, "LEFT", null, "ACTIVE", null, null);
        when(aids.listMine(1L)).thenReturn(List.of(aid));
        List<HearingAidUsageLog> rows = new ArrayList<>();
        for (int i = 1; i <= 21; i++) rows.add(log(i, date.minusDays(i).atTime(8, 0), 60, "QUIET"));
        rows.add(log(22, date.atTime(13, 0), 120, "NOISY"));
        when(usages.findByHearingAidId(10L)).thenReturn(rows);
        var envRequest = request(Map.of("analysis_type", MlAnalysisRequest.ENVIRONMENT, "reference_date", date.toString()));
        var env = inputs.prepare(1L, envRequest);
        assertEquals(60, env.features().get("avg_daily_usage_minutes").intValue());
        assertEquals(1, env.features().get("quiet_usage_ratio").intValue());
        assertEquals(21, env.inputData().get("evidence").get("observation_days").intValue());
        assertEquals(21, env.sources().get("HEARING_AID_USAGE_LOGS").size());
        var abnormal = inputs.prepare(1L, request(Map.of("analysis_type", MlAnalysisRequest.ABNORMAL, "target_date", date.toString())));
        assertEquals(60, abnormal.features().get("usage_minutes_delta").intValue());
        assertEquals(0, abnormal.features().get("session_count_delta").intValue());
        assertEquals(-1, abnormal.features().get("morning_ratio_delta").intValue());
        assertEquals(1, abnormal.features().get("afternoon_ratio_delta").intValue());
        assertEquals(22, abnormal.sources().get("HEARING_AID_USAGE_LOGS").size());
        assertNotEquals(env.key(1L, mapper), abnormal.key(1L, mapper));
        assertNull(env.aidId());
        rows.removeFirst();
        expect(422, () -> inputs.prepare(1L, envRequest));
        expect(422, () -> inputs.prepare(2L, envRequest));
        expect(400, () -> request(Map.of("analysis_type", MlAnalysisRequest.ENVIRONMENT, "reference_date", "2026-02-30")));
        expect(400, () -> request(Map.of("analysis_type", MlAnalysisRequest.ABNORMAL, "target_date", "2099-01-01")));
    }

    @Test
    void patternChoosesCompletePriorExamAndRejectsInvalidResponse() {
        var current = test("10", date); var prior = test("11", date.minusDays(45)); var incomplete = test("12", date.minusDays(31));
        when(tests.get(1L, 10L)).thenReturn(current);
        when(tests.list(1L)).thenReturn(List.of(incomplete, prior, current));
        when(tests.listResults(1L, 10L)).thenReturn(results("10", 100, 35));
        when(tests.listResults(1L, 11L)).thenReturn(results("11", 200, 30));
        when(tests.listResults(1L, 12L)).thenReturn(List.of());
        var req = request(Map.of("analysis_type", MlAnalysisRequest.PATTERN, "hearing_test_id", "10", "ear_side", "LEFT"));
        var snapshot = inputs.prepare(1L, req);
        assertEquals(45, snapshot.features().get("elapsed_days").intValue());
        assertEquals(5, snapshot.features().get("change_4000_db").intValue());
        assertEquals(8, snapshot.sources().get("HEARING_TEST_RESULTS").size());
        var response = mapper.createObjectNode().put("request_id", "test").put("analysis_type", req.type())
                .put("model_version", req.modelVersion()).put("feature_schema_version", "2.0.0")
                .put("dataset_version", "20261223.001").put("educational_model", true);
        var result = response.putObject("result").put("cluster_id", 1).put("cluster_summary", "교육용 군집 1");
        var validator = new MlResponseValidator(mapper);
        assertEquals(1, validator.validate("test", snapshot, response).get("cluster_id").intValue());
        result.put("cluster_id", 2);
        expect(502, () -> validator.validate("test", snapshot, response));
        when(tests.listResults(1L, 11L)).thenReturn(List.of());
        expect(422, () -> inputs.prepare(1L, req));
    }

    private HearingAidUsageLog log(long id, LocalDateTime start, int minutes, String environment) {
        var row = new HearingAidUsageLog();
        ReflectionTestUtils.setField(row, "usageLogId", id);
        row.setHearingAidId(10L); row.setStartedAt(start); row.setEndedAt(start.plusMinutes(minutes)); row.setEnvironmentType(environment);
        return row;
    }
    private HearingTestResponse test(String id, LocalDate when) {
        return new HearingTestResponse(id, "1", "ONLINE", when, null, null, "MANUAL", null, null, null);
    }
    private List<HearingTestResultResponse> results(String id, int first, int threshold) {
        return List.of(500, 1000, 2000, 4000).stream().map(hz -> new HearingTestResultResponse(
                String.valueOf(first + hz), id, "LEFT", hz, BigDecimal.valueOf(threshold), "AIR", "MEASURED", null, null)).toList();
    }
}
