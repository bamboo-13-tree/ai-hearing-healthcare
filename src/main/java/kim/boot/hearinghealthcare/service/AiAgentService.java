package kim.boot.hearinghealthcare.service;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import kim.boot.hearinghealthcare.common.ExecutionGate;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@Service
public class AiAgentService {
    private static final String NO_DATA = "조회된 기록이 없습니다.";
    private static final String NARROW = "조회 범위를 줄여 다시 질문해 주세요.";
    private static final String SELECT_AID = "조회 가능한 보청기가 여러 개입니다. 보청기 ID를 포함해 다시 질문해 주세요.";
    private static final String SELECT_TEST = "조회 가능한 청력검사가 여러 개입니다. 청력검사 ID를 포함해 다시 질문해 주세요.";
    private static final Set<String> REQUIRED_AID_ACTIONS = Set.of(
            "GET_HEARING_AID_SETTINGS", "GET_HEARING_AID_USAGE_LOGS", "GET_HEARING_AID_STATUS_LOGS");
    private static final Pattern LABELLED_ID = Pattern.compile(
            "(?iu)(?<![\\p{L}\\p{N}_])(hearing_aid_id|hearing_test_id|(?:보청기|청력\\s*검사|검사|hearing aid|hearing test)\\s*(?:id|아이디|번호)|id|아이디)(?:\\s*[:=]\\s*|\\s+|(?=[+-]?[0-9]))[\"']?([^\\s\"'?!;]+)");
    private static final Pattern NAMED_NUMBER = Pattern.compile(
            "(?iu)(보청기|청력\\s*검사|검사|hearing aid|hearing test)\\s*([+-]?[0-9]+(?:[.,][0-9]+)*)(?:번(?:의|을|를)?|(?=\\s|$|[?!,.]))");
    private static final Pattern NUMBER_SUFFIX = Pattern.compile(
            "(?<![\\p{L}\\p{N}_.+-])([+-]?[0-9]+(?:[.,][0-9]+)*)번(?:의|을|를)?");
    private static final Map<String, Set<String>> PARAMETERS = Map.of(
            "GET_HEARING_AIDS", Set.of(),
            "GET_HEARING_AID_SETTINGS", Set.of("hearing_aid_id", "period_start", "period_end"),
            "GET_HEARING_AID_USAGE_LOGS", Set.of("hearing_aid_id", "period_start", "period_end"),
            "GET_HEARING_AID_STATUS_LOGS", Set.of("hearing_aid_id", "period_start", "period_end"),
            "GET_HEARING_TESTS", Set.of("period_start", "period_end"),
            "GET_HEARING_TEST_RESULTS", Set.of("hearing_test_id"),
            "GET_USER_FEEDBACKS", Set.of("hearing_aid_id", "period_start", "period_end"),
            "GET_ML_ANALYSIS_RESULTS", Set.of("analysis_type", "period_start", "period_end"),
            "GET_RECOMMENDATIONS", Set.of("hearing_aid_id"));
    private static final Set<String> ANALYSIS_TYPES = Set.of("NOISE_ENVIRONMENT_CLASSIFICATION",
            "HEARING_CHANGE_PREDICTION", "HEARING_AID_SETTING_RECOMMENDATION", "HEARING_AID_ANOMALY_DETECTION",
            "HEARING_CHANGE_PATTERN", "USER_ENVIRONMENT_ANALYSIS", "ABNORMAL_USAGE_PATTERN");
    private final ExecutionGate gate;
    private final FastApiClient client;
    private final JsonMapper mapper;
    private final MemberService members;
    private final HearingAidService aids;
    private final HearingAidSettingService settings;
    private final HearingAidUsageLogService usages;
    private final HearingAidStatusLogService statuses;
    private final HearingTestService tests;
    private final UserFeedbackService feedbacks;
    private final MlAnalysisService analyses;
    private final RecommendationService recommendations;

    public AiAgentService(ExecutionGate gate, FastApiClient client, JsonMapper mapper, MemberService members,
                          HearingAidService aids, HearingAidSettingService settings, HearingAidUsageLogService usages,
                          HearingAidStatusLogService statuses, HearingTestService tests, UserFeedbackService feedbacks,
                          MlAnalysisService analyses, RecommendationService recommendations) {
        this.gate = gate;
        this.client = client;
        this.mapper = mapper;
        this.members = members;
        this.aids = aids;
        this.settings = settings;
        this.usages = usages;
        this.statuses = statuses;
        this.tests = tests;
        this.feedbacks = feedbacks;
        this.analyses = analyses;
        this.recommendations = recommendations;
    }

    public String chat(Long memberId, String question) {
        if (!"USER".equals(members.getMe(memberId).getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        gate.acquire();
        long deadline = System.nanoTime() + Duration.ofSeconds(270).toNanos();
        boolean release = true;
        try {
            ExplicitTarget explicit = explicitTarget(question);
            String id = UUID.randomUUID().toString();
            Map<String, String> actionRequest = new HashMap<>(Map.of("request_id", id, "question", question));
            if (explicit != null) {
                actionRequest.put("target_id", Long.toString(explicit.id()));
                if (explicit.kind() != null) actionRequest.put("target_kind", explicit.kind());
            }
            JsonNode selection = client.call("action", id, actionRequest);
            requireTimeRemaining(deadline);
            validateEnvelope(selection, id, "actions");
            JsonNode actions = selection.get("actions");
            if (!actions.isArray() || actions.size() > 1) throw invalid();
            if (actions.isEmpty()) return "지원하는 개인 기록 조회 질문과 대상 ID를 입력해 주세요.";
            Action action = applyExplicitTarget(parse(actions.get(0)), explicit);
            if (REQUIRED_AID_ACTIONS.contains(action.name()) && action.aid() == null) {
                var candidates = aids.listMine(memberId);
                if (candidates.isEmpty()) return NO_DATA;
                if (candidates.size() > 1) return SELECT_AID;
                action = action.withAid(JsonInputValidator.externalId(candidates.get(0).getHearingAidId()));
            } else if ("GET_HEARING_TEST_RESULTS".equals(action.name()) && action.test() == null) {
                var candidates = tests.list(memberId);
                if (candidates.isEmpty()) return NO_DATA;
                if (candidates.size() > 1) return SELECT_TEST;
                action = action.withTest(JsonInputValidator.externalId(candidates.get(0).hearingTestId()));
            }
            if (action.aid() != null) aids.getMine(memberId, action.aid());
            if (action.test() != null) tests.get(memberId, action.test());
            ArrayNode data = query(memberId, action);
            requireTimeRemaining(deadline);
            if (data.isEmpty()) return NO_DATA;
            if (data.size() > 20 || mapper.writeValueAsBytes(data).length > 8192) return NARROW;
            // Each downstream stage can take up to 130 seconds; do not start one that
            // would exceed the whole-request deadline.
            if (deadline - System.nanoTime() < Duration.ofSeconds(130).toNanos())
                throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "AI_TIMEOUT");
            JsonNode answer = client.call("answer", id, Map.of("request_id", id, "action", action.name(), "data", data));
            requireTimeRemaining(deadline);
            validateEnvelope(answer, id, "answer");
            JsonNode value = answer.get("answer");
            if (!value.isString() || value.stringValue().isBlank()
                    || value.stringValue().codePointCount(0, value.stringValue().length()) > 2000
                    || !value.stringValue().matches("(?s).*[가-힣]{2,}.*")) throw invalid();
            String output = value.stringValue();
            if ("GET_ML_ANALYSIS_RESULTS".equals(action.name()) || "GET_RECOMMENDATIONS".equals(action.name())) {
                output += "\n교육용 모델 결과는 의료적 판단이나 기기 자동 적용을 의미하지 않습니다.";
                if (output.codePointCount(0, output.length()) > 2000) throw invalid();
            }
            return output;
        } catch (FastApiClient.Failure failure) {
            release = failure.safeToRelease();
            if (failure.getStatusCode().value() == 400) return NARROW;
            throw failure;
        } finally {
            if (release) gate.release();
        }
    }

    private void validateEnvelope(JsonNode node, String id, String field) {
        if (node == null || !node.isObject() || !node.propertyNames().equals(Set.of("request_id", field))
                || !id.equals(node.path("request_id").stringValue())) throw invalid();
    }

    private Action parse(JsonNode node) {
        try {
            JsonInputValidator.validateAllowedFields(node, Set.of("action", "parameters"));
            String name = JsonInputValidator.string(node.get("action"), 64, false, false);
            Set<String> allowed = PARAMETERS.get(name);
            if (allowed == null) throw invalid();
            JsonNode params = node.get("parameters");
            JsonInputValidator.validateAllowedFields(params, allowed);
            Long aid = parseId(params, "hearing_aid_id");
            Long test = parseId(params, "hearing_test_id");
            LocalDateTime start = params.has("period_start") ? JsonInputValidator.localDateTime(params.get("period_start")) : null;
            LocalDateTime end = params.has("period_end") ? JsonInputValidator.localDateTime(params.get("period_end")) : null;
            if ((start == null) != (end == null) || start != null && !start.isBefore(end)) throw invalid();
            String type = params.has("analysis_type")
                    ? JsonInputValidator.string(params.get("analysis_type"), 64, false, false) : null;
            if (type != null && !ANALYSIS_TYPES.contains(type)) throw invalid();
            return new Action(name, aid, test, start, end, type);
        } catch (ResponseStatusException exception) {
            throw invalid();
        }
    }

    private Long parseId(JsonNode params, String name) {
        if (!params.has(name)) return null;
        JsonNode value = params.get(name);
        if (!value.isString() || !value.stringValue().matches("[1-9][0-9]{0,18}")) throw invalid();
        return JsonInputValidator.externalId(value);
    }

    private ExplicitTarget explicitTarget(String question) {
        ExplicitTarget target = null;
        var labelled = LABELLED_ID.matcher(question);
        while (labelled.find()) {
            target = mergeTarget(target, targetKind(labelled.group(1)), labelled.group(2));
        }
        var named = NAMED_NUMBER.matcher(question);
        while (named.find()) {
            target = mergeTarget(target, targetKind(named.group(1)), named.group(2));
        }
        var numbered = NUMBER_SUFFIX.matcher(question);
        while (numbered.find()) {
            target = mergeTarget(target, null, numbered.group(1));
        }
        return target;
    }

    private String targetKind(String label) {
        String lower = label.toLowerCase(Locale.ROOT);
        if (lower.contains("보청기") || lower.contains("hearing aid") || lower.contains("hearing_aid"))
            return "hearing_aid_id";
        if (lower.contains("검사") || lower.contains("hearing test") || lower.contains("hearing_test"))
            return "hearing_test_id";
        return null;
    }

    private ExplicitTarget mergeTarget(ExplicitTarget previous, String kind, String token) {
        String number = token.replaceFirst("[,.]$", "").replaceFirst("(?:번(?:의|을|를)?|의|을|를)$", "");
        if (!number.matches("[1-9][0-9]{0,18}")) throw invalidQuestion();
        long value = JsonInputValidator.externalId(number);
        if (previous != null && (previous.id() != value ||
                previous.kind() != null && kind != null && !previous.kind().equals(kind))) throw invalidQuestion();
        return new ExplicitTarget(kind != null ? kind : previous == null ? null : previous.kind(), value);
    }

    private Action applyExplicitTarget(Action action, ExplicitTarget explicit) {
        if (explicit == null) {
            if (action.aid() != null || action.test() != null) throw invalid();
            return action;
        }
        Set<String> allowed = PARAMETERS.get(action.name());
        if (allowed.contains("hearing_aid_id") && !"hearing_test_id".equals(explicit.kind())) {
            if (action.aid() != null && action.aid() != explicit.id()) throw invalid();
            return action.withAid(explicit.id());
        }
        if (allowed.contains("hearing_test_id") && !"hearing_aid_id".equals(explicit.kind())) {
            if (action.test() != null && action.test() != explicit.id()) throw invalid();
            return action.withTest(explicit.id());
        }
        throw invalidQuestion();
    }

    private ResponseStatusException invalidQuestion() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }

    private ArrayNode query(Long memberId, Action action) {
        return switch (action.name()) {
            case "GET_HEARING_AIDS" -> project(aids.listMine(memberId),
                    "hearing_aid_id", "manufacturer", "model_name", "ear_side", "purchase_date", "status");
            case "GET_HEARING_AID_SETTINGS" -> project(settings.list(memberId, action.aid()).stream()
                    .filter(row -> action.contains(row.getSettingAt())).toList(),
                    "setting_id", "hearing_aid_id", "volume_level", "noise_reduction_level", "program_name", "setting_at");
            case "GET_HEARING_AID_USAGE_LOGS" -> project(usages.list(memberId, action.aid()).stream()
                    .filter(row -> action.contains(row.getStartedAt())).toList(),
                    "usage_log_id", "hearing_aid_id", "started_at", "ended_at", "environment_type", "noise_level");
            case "GET_HEARING_AID_STATUS_LOGS" -> project(statuses.list(memberId, action.aid()).stream()
                    .filter(row -> action.contains(row.getMeasuredAt())).toList(),
                    "status_log_id", "hearing_aid_id", "battery_level", "device_status", "error_code", "measured_at", "verified_fault_status");
            case "GET_HEARING_TESTS" -> project(tests.list(memberId).stream()
                    .filter(row -> action.contains(row.testDate().atStartOfDay())).toList(),
                    "hearing_test_id", "test_type", "test_date", "data_source");
            case "GET_HEARING_TEST_RESULTS" -> project(tests.listResults(memberId, action.test()),
                    "hearing_test_result_id", "hearing_test_id", "ear_side", "frequency_hz", "hearing_threshold",
                    "measurement_method", "result_status", "output_limit_db");
            case "GET_USER_FEEDBACKS" -> {
                yield project(feedbacks.list(memberId).stream()
                        .filter(row -> action.aid() == null || action.aid().toString().equals(row.hearingAidId()))
                        .filter(row -> action.contains(row.feedbackDate().atStartOfDay())).toList(),
                        "feedback_id", "hearing_aid_id", "satisfaction_score", "feedback_date");
            }
            case "GET_ML_ANALYSIS_RESULTS" -> {
                var rows = analyses.list(memberId, action.analysisType()).stream()
                        .filter(row -> action.contains(row.analyzedAt())).toList();
                ArrayNode data = project(rows, "analysis_id", "hearing_aid_id", "analysis_type", "learning_type",
                        "model_version", "data_source", "analyzed_at");
                for (int i = 0; i < data.size(); i++) {
                    ObjectNode result = mapper.createObjectNode();
                    JsonNode source = rows.get(i).resultData();
                    for (String key : Set.of("environment_code", "model_score", "predicted_change_db",
                            "predicted_threshold_db", "prediction_horizon_days", "recommended_profile_code", "program_name",
                            "volume_level", "noise_reduction_level", "predicted_fault_status", "fault_score", "cluster_id", "cluster_summary", "is_anomaly",
                            "educational_model")) {
                        if (source != null && source.has(key) && source.get(key).isValueNode())
                            result.set(key, source.get(key));
                    }
                    ((ObjectNode) data.get(i)).set("result_data", result);
                }
                yield data;
            }
            case "GET_RECOMMENDATIONS" -> project(recommendations.list(memberId, action.aid()),
                    "recommendation_id", "hearing_aid_id", "volume_level", "noise_reduction_level", "program_name", "created_at");
            default -> throw invalid();
        };
    }

    private ArrayNode project(List<?> rows, String... fields) {
        ArrayNode data = mapper.createArrayNode();
        for (Object row : rows) {
            JsonNode source = mapper.valueToTree(row);
            ObjectNode target = data.addObject();
            for (String field : fields) {
                if (source.has(field)) target.set(field, source.get(field));
            }
        }
        return data;
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "INVALID_AI_RESPONSE");
    }

    private void requireTimeRemaining(long deadline) {
        if (System.nanoTime() >= deadline)
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "AI_TIMEOUT");
    }

    private record Action(String name, Long aid, Long test, LocalDateTime start, LocalDateTime end, String analysisType) {
        Action withAid(long id) {
            return new Action(name, id, test, start, end, analysisType);
        }
        Action withTest(long id) {
            return new Action(name, aid, id, start, end, analysisType);
        }
        boolean contains(LocalDateTime timestamp) {
            return start == null || !timestamp.isBefore(start) && timestamp.isBefore(end);
        }
    }

    private record ExplicitTarget(String kind, long id) {}
}
