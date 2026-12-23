package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import kim.boot.hearinghealthcare.common.ExecutionGate;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.dto.HearingAidResponse;
import kim.boot.hearinghealthcare.dto.HearingTestResponse;
import kim.boot.hearinghealthcare.dto.MlAnalysisResponse;
import kim.boot.hearinghealthcare.service.*;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.PropertyNamingStrategies;

class AiAgentServiceTests {
    private final JsonMapper mapper = JsonMapper.builder().propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
    private final ExecutionGate gate = new ExecutionGate();
    private final FastApiClient client = mock(FastApiClient.class);
    private final MemberService members = mock(MemberService.class);
    private final HearingAidService aids = mock(HearingAidService.class);
    private final HearingAidSettingService settings = mock(HearingAidSettingService.class);
    private final HearingAidUsageLogService usage = mock(HearingAidUsageLogService.class);
    private final HearingAidStatusLogService status = mock(HearingAidStatusLogService.class);
    private final HearingTestService tests = mock(HearingTestService.class);
    private final UserFeedbackService feedbacks = mock(UserFeedbackService.class);
    private final MlAnalysisService analyses = mock(MlAnalysisService.class);
    private final RecommendationService recommendations = mock(RecommendationService.class);
    private final AiAgentService agent = new AiAgentService(gate, client, mapper, members, aids, settings,
            usage, status, tests, feedbacks, analyses, recommendations);

    @BeforeEach
    void setup() {
        when(members.getMe(1L)).thenReturn(new MemberResponse("1", "fixture", "fixture", "fixture@example.test", "USER", null, null));
    }

    private void select(String actions) {
        when(client.call(eq("action"), anyString(), anyMap())).thenAnswer(call ->
                mapper.readTree("{\"request_id\":\"" + call.getArgument(1) + "\",\"actions\":" + actions + "}"));
    }

    @Test
    void nineActionsUseVerifiedMemberAndRequiredIds() {
        select("[{\"action\":\"GET_HEARING_AIDS\",\"parameters\":{}}]");
        assertEquals("조회된 기록이 없습니다.", agent.chat(1L, "list"));
        verify(aids).listMine(1L);
        String[] names = {"GET_HEARING_AID_SETTINGS", "GET_HEARING_AID_USAGE_LOGS", "GET_HEARING_AID_STATUS_LOGS",
                "GET_HEARING_TESTS", "GET_HEARING_TEST_RESULTS", "GET_USER_FEEDBACKS", "GET_ML_ANALYSIS_RESULTS", "GET_RECOMMENDATIONS"};
        for (String name : names) {
            String params = name.startsWith("GET_HEARING_AID_") ? "{\"hearing_aid_id\":\"9\"}" :
                    name.equals("GET_HEARING_TEST_RESULTS") ? "{\"hearing_test_id\":\"8\"}" : "{}";
            select("[{\"action\":\"" + name + "\",\"parameters\":" + params + "}]");
            String question = name.startsWith("GET_HEARING_AID_") ? "보청기 ID 9 기록" :
                    name.equals("GET_HEARING_TEST_RESULTS") ? "청력검사 ID 8 결과" : "list";
            assertEquals("조회된 기록이 없습니다.", agent.chat(1L, question));
        }
        verify(settings).list(1L, 9L);
        verify(usage).list(1L, 9L);
        verify(status).list(1L, 9L);
        verify(tests).list(1L);
        verify(tests).listResults(1L, 8L);
        verify(feedbacks).list(1L);
        verify(analyses).list(1L, null);
        verify(recommendations).list(1L, null);
        verify(client, never()).call(eq("answer"), anyString(), anyMap());
    }

    @Test
    void rejectsInvalidActionStructuresBeforeAnyDomainRead() {
        String[] bad = {
                "[{\"action\":\"DELETE_MEMBER\",\"parameters\":{}}]",
                "[{\"action\":\"GET_HEARING_AIDS\",\"parameters\":{\"member_id\":\"2\"}}]",
                "[{\"action\":\"GET_HEARING_AIDS\",\"parameters\":{}},{\"action\":\"GET_HEARING_TESTS\",\"parameters\":{}}]",
                "[{\"action\":\"GET_HEARING_AID_SETTINGS\",\"parameters\":{\"hearing_aid_id\":null}}]",
                "[{\"action\":\"GET_HEARING_AID_SETTINGS\",\"parameters\":{\"hearing_aid_id\":9}}]",
                "[{\"action\":\"GET_HEARING_AID_SETTINGS\",\"parameters\":{\"hearing_aid_id\":\"9223372036854775808\"}}]",
                "[{\"action\":\"GET_HEARING_TESTS\",\"parameters\":{\"period_start\":\"2026-01-01T00:00:00\"}}]",
                "[{\"action\":\"GET_ML_ANALYSIS_RESULTS\",\"parameters\":{\"analysis_type\":\"OTHER\"}}]",
                "[{\"action\":\"GET_HEARING_TESTS\",\"parameters\":null}]"
        };
        for (String input : bad) {
            select(input);
            assertEquals(502, assertThrows(ResponseStatusException.class, () -> agent.chat(1L, "list")).getStatusCode().value());
        }
        select("[]");
        assertTrue(agent.chat(1L, "unsupported").contains("지원하는"));
        verifyNoInteractions(aids, settings, usage, status, tests, feedbacks, analyses, recommendations);
    }

    @Test
    void projectsOnlyApprovedFieldsAndCorrelatesAnswer() {
        select("[{\"action\":\"GET_HEARING_AIDS\",\"parameters\":{}}]");
        when(aids.listMine(1L)).thenReturn(List.of(new HearingAidResponse("9", "1", "2", "fixture", "model",
                "private nickname", "LEFT", null, "ACTIVE", null, null)));
        when(client.call(eq("answer"), anyString(), anyMap())).thenAnswer(call -> {
            Map<?, ?> body = call.getArgument(2);
            var data = mapper.valueToTree(body.get("data")).get(0);
            assertEquals("9", data.get("hearing_aid_id").stringValue());
            assertFalse(data.has("member_id"));
            assertFalse(data.has("nickname"));
            return mapper.readTree("{\"request_id\":\"" + call.getArgument(1) + "\",\"answer\":\"보청기 기록입니다.\"}");
        });
        assertEquals("보청기 기록입니다.", agent.chat(1L, "list"));
        when(client.call(eq("answer"), anyString(), anyMap())).thenReturn(mapper.readTree("{\"request_id\":\"wrong\",\"answer\":\"bad\"}"));
        assertEquals(502, assertThrows(ResponseStatusException.class, () -> agent.chat(1L, "list")).getStatusCode().value());
    }

    @Test
    void rejectsConcurrentRequestAndKeepsExistingSlot() {
        gate.acquire();
        try {
            assertEquals(429, assertThrows(ResponseStatusException.class, () -> agent.chat(1L, "list")).getStatusCode().value());
            verifyNoInteractions(client);
        } finally {
            gate.release();
        }
        select("[]");
        assertTrue(agent.chat(1L, "list").contains("지원하는"));
    }

    @Test
    void ownershipFailureDoesNotInvokeAnswer() {
        select("[{\"action\":\"GET_HEARING_AID_SETTINGS\",\"parameters\":{\"hearing_aid_id\":\"9\"}}]");
        when(aids.getMine(1L, 9L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND"));
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> agent.chat(1L, "보청기 ID 9 설정")).getStatusCode().value());
        verify(aids, never()).listMine(anyLong());
        verifyNoInteractions(settings);
        verify(client, never()).call(eq("answer"), anyString(), anyMap());
    }

    @Test
    void omittedAidSelectsSingleOwnedCandidateForAllThreeActions() {
        when(aids.listMine(1L)).thenReturn(List.of(aid("9")));
        for (String name : List.of("GET_HEARING_AID_SETTINGS", "GET_HEARING_AID_USAGE_LOGS", "GET_HEARING_AID_STATUS_LOGS")) {
            select("[{\"action\":\"" + name + "\",\"parameters\":{}}]");
            assertEquals("조회된 기록이 없습니다.", agent.chat(1L, "내 보청기 기록"));
        }
        verify(aids, times(3)).listMine(1L);
        verify(aids, times(3)).getMine(1L, 9L);
        verify(settings).list(1L, 9L);
        verify(usage).list(1L, 9L);
        verify(status).list(1L, 9L);
    }

    @Test
    void omittedTargetsWithZeroOrMultipleOwnedCandidatesDoNotQueryChildren() {
        select("[{\"action\":\"GET_HEARING_AID_SETTINGS\",\"parameters\":{}}]");
        when(aids.listMine(1L)).thenReturn(List.of()).thenReturn(List.of(aid("9"), aid("10")));
        assertEquals("조회된 기록이 없습니다.", agent.chat(1L, "내 보청기 설정"));
        assertTrue(agent.chat(1L, "내 보청기 설정").contains("보청기 ID"));
        select("[{\"action\":\"GET_HEARING_TEST_RESULTS\",\"parameters\":{}}]");
        when(tests.list(1L)).thenReturn(List.of()).thenReturn(List.of(test("8"), test("7")));
        assertEquals("조회된 기록이 없습니다.", agent.chat(1L, "내 청력검사 결과"));
        assertTrue(agent.chat(1L, "내 청력검사 결과").contains("청력검사 ID"));
        verify(aids, never()).getMine(anyLong(), anyLong());
        verify(tests, never()).get(anyLong(), anyLong());
        verify(tests, never()).listResults(anyLong(), anyLong());
        verifyNoInteractions(settings);
        verify(client, never()).call(eq("answer"), anyString(), anyMap());
    }

    @Test
    void singleTestCandidateIsValidatedBeforeQuery() {
        select("[{\"action\":\"GET_HEARING_TEST_RESULTS\",\"parameters\":{}}]");
        when(tests.list(1L)).thenReturn(List.of(test("8")));
        assertEquals("조회된 기록이 없습니다.", agent.chat(1L, "내 청력검사 결과"));
        var order = inOrder(tests);
        order.verify(tests).list(1L);
        order.verify(tests).get(1L, 8L);
        order.verify(tests).listResults(1L, 8L);
    }

    @Test
    void explicitIdOmittedByModelStillBlocksForeignOrMissingTargetWithoutFallback() {
        select("[{\"action\":\"GET_HEARING_TEST_RESULTS\",\"parameters\":{}}]");
        when(tests.get(1L, 8L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND"));
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> agent.chat(1L, "청력검사 ID 8 결과")).getStatusCode().value());
        verify(tests, never()).list(1L);
        verify(tests, never()).listResults(anyLong(), anyLong());
        select("[{\"action\":\"GET_HEARING_AID_USAGE_LOGS\",\"parameters\":{}}]");
        when(aids.getMine(1L, 9L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND"));
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> agent.chat(1L, "보청기 9번의 사용 기록")).getStatusCode().value());
        verify(aids, never()).listMine(1L);
        verifyNoInteractions(usage);
    }

    @Test
    void fabricatedOrMismatchedIdIsRejectedAndInvalidQuestionDoesNotReachModel() {
        select("[{\"action\":\"GET_HEARING_AID_SETTINGS\",\"parameters\":{\"hearing_aid_id\":\"9\"}}]");
        for (String question : List.of("내 보청기 설정", "보청기 ID 10 설정")) {
            assertEquals(502, assertThrows(ResponseStatusException.class,
                    () -> agent.chat(1L, question)).getStatusCode().value());
        }
        clearInvocations(client);
        for (String question : List.of("보청기 ID 0 설정", "보청기 ID -2 설정",
                "보청기 ID abc 설정", "보청기 ID 9223372036854775808 설정",
                "보청기 ID 1.2 설정", "보청기 1.2번 설정", "보청기 1,2 설정",
                "보청기 ID 9 및 ID 10 설정")) {
            assertEquals(400, assertThrows(ResponseStatusException.class,
                    () -> agent.chat(1L, question)).getStatusCode().value());
        }
        verifyNoInteractions(client, aids, settings, tests);
    }

    @Test
    void optionalFiltersKeepTheirExistingMeaningAndValidateExplicitId() {
        select("[{\"action\":\"GET_USER_FEEDBACKS\",\"parameters\":{}}]");
        assertEquals("조회된 기록이 없습니다.", agent.chat(1L, "내 피드백"));
        select("[{\"action\":\"GET_RECOMMENDATIONS\",\"parameters\":{}}]");
        assertEquals("조회된 기록이 없습니다.", agent.chat(1L, "내 추천"));
        assertEquals("조회된 기록이 없습니다.", agent.chat(1L, "보청기 ID 9 추천"));
        verify(aids, never()).listMine(1L);
        verify(aids).getMine(1L, 9L);
        verify(recommendations).list(1L, null);
        verify(recommendations).list(1L, 9L);
        verify(client).call(eq("action"), anyString(), argThat(body -> "9".equals(body.get("target_id"))
                && "hearing_aid_id".equals(body.get("target_kind"))));
        verify(client, times(2)).call(eq("action"), anyString(), argThat(body -> !body.containsKey("target_id")));
    }

    private HearingAidResponse aid(String id) {
        return new HearingAidResponse(id, "1", "2", "fixture", "model", null, "LEFT", null, "ACTIVE", null, null);
    }

    @Test
    void analysisProjectionIncludesEducationalModelAndAddsWarning() {
        select("[{\"action\":\"GET_ML_ANALYSIS_RESULTS\",\"parameters\":{}}]");
        var result = mapper.createObjectNode().put("environment_code", "QUIET").put("educational_model", true);
        when(analyses.list(1L, null)).thenReturn(List.of(new MlAnalysisResponse("10", null,
                "NOISE_ENVIRONMENT_CLASSIFICATION", "SUPERVISED", "noise-environment-v1.0.0", null, null,
                mapper.createObjectNode(), result, "SYNTHETIC", null, null)));
        when(client.call(eq("answer"), anyString(), anyMap())).thenAnswer(call -> {
            Map<?, ?> body = call.getArgument(2);
            var row = mapper.valueToTree(body.get("data")).get(0);
            assertEquals("SYNTHETIC", row.get("data_source").stringValue());
            assertTrue(row.get("result_data").get("educational_model").asBoolean());
            return mapper.readTree("{\"request_id\":\"" + call.getArgument(1) + "\",\"answer\":\"분석 결과입니다.\"}");
        });
        assertTrue(agent.chat(1L, "내 분석 결과").contains("교육용 모델"));
    }

    private HearingTestResponse test(String id) {
        return new HearingTestResponse(id, "1", "ONLINE", null, null, null, null, null, null, null);
    }

    @Test
    void uncertainTimeoutRetainsGateAndConfirmedConnectionFailureReleasesIt() {
        FastApiClient.Failure unavailable = mock(FastApiClient.Failure.class);
        when(unavailable.getStatusCode()).thenReturn(HttpStatus.SERVICE_UNAVAILABLE);
        when(unavailable.safeToRelease()).thenReturn(true);
        FastApiClient.Failure timeout = mock(FastApiClient.Failure.class);
        when(timeout.getStatusCode()).thenReturn(HttpStatus.GATEWAY_TIMEOUT);
        when(timeout.safeToRelease()).thenReturn(false);
        when(client.call(eq("action"), anyString(), anyMap())).thenThrow(unavailable, timeout);
        assertSame(unavailable, assertThrows(FastApiClient.Failure.class, () -> agent.chat(1L, "list")));
        assertSame(timeout, assertThrows(FastApiClient.Failure.class, () -> agent.chat(1L, "list")));
        assertEquals(429, assertThrows(ResponseStatusException.class, () -> agent.chat(1L, "list")).getStatusCode().value());
    }

    @Test
    void dataCountLimitPreventsSecondModelCall() {
        select("[{\"action\":\"GET_HEARING_AIDS\",\"parameters\":{}}]");
        HearingAidResponse row = new HearingAidResponse("9", "1", "2", "fixture", "model",
                null, "LEFT", null, "ACTIVE", null, null);
        when(aids.listMine(1L)).thenReturn(java.util.Collections.nCopies(21, row));
        assertTrue(agent.chat(1L, "list").contains("조회 범위를 줄여"));
        verify(client, never()).call(eq("answer"), anyString(), anyMap());
    }
}
