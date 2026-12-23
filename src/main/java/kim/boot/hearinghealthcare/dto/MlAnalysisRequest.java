package kim.boot.hearinghealthcare.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Set;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

public record MlAnalysisRequest(String type, Long usageLogId, BigDecimal noiseLevelDb, Long hearingAidId,
                                Long hearingTestId, String earSide, Integer frequencyHz,
                                String environmentCode, Long statusLogId, LocalDate date) {
    public static final String NOISE = "NOISE_ENVIRONMENT_CLASSIFICATION";
    public static final String CHANGE = "HEARING_CHANGE_PREDICTION";
    public static final String SETTING = "HEARING_AID_SETTING_RECOMMENDATION";
    public static final String FAULT = "HEARING_AID_ANOMALY_DETECTION";
    public static final String PATTERN = "HEARING_CHANGE_PATTERN";
    public static final String ENVIRONMENT = "USER_ENVIRONMENT_ANALYSIS";
    public static final String ABNORMAL = "ABNORMAL_USAGE_PATTERN";
    public static final Set<String> ENVIRONMENTS = Set.of("QUIET", "CONVERSATION", "NOISY", "OTHER");
    public static final Set<Integer> FREQUENCIES = Set.of(500, 1000, 2000, 4000);

    public static MlAnalysisRequest fromJson(JsonNode input) {
        JsonInputValidator.requireObject(input);
        String type = text(input, "analysis_type");
        return switch (type) {
            case NOISE -> {
                JsonInputValidator.validateAllowedFields(input, Set.of("analysis_type", "usage_log_id", "noise_level_db"));
                if (input.has("usage_log_id") == input.has("noise_level_db")) throw invalid();
                Long log = input.has("usage_log_id") ? id(input, "usage_log_id") : null;
                BigDecimal noise = input.has("noise_level_db") ? JsonInputValidator.decimal(
                        required(input, "noise_level_db"), 6, 2, BigDecimal.ZERO, BigDecimal.valueOf(140)) : null;
                yield new MlAnalysisRequest(type, log, noise, null, null, null, null, null, null, null);
            }
            case CHANGE -> {
                JsonInputValidator.validateAllowedFields(input, Set.of("analysis_type", "hearing_test_id", "ear_side", "frequency_hz"));
                String side = text(input, "ear_side");
                int frequency = JsonInputValidator.integer(required(input, "frequency_hz"), 500, 4000);
                if (!Set.of("LEFT", "RIGHT").contains(side) || !FREQUENCIES.contains(frequency)) throw invalid();
                yield new MlAnalysisRequest(type, null, null, null, id(input, "hearing_test_id"), side, frequency, null, null, null);
            }
            case SETTING -> {
                JsonInputValidator.validateAllowedFields(input, Set.of("analysis_type", "hearing_aid_id", "hearing_test_id", "environment_code"));
                String environment = text(input, "environment_code");
                if (!ENVIRONMENTS.contains(environment)) throw invalid();
                yield new MlAnalysisRequest(type, null, null, id(input, "hearing_aid_id"), id(input, "hearing_test_id"), null, null, environment, null, null);
            }
            case FAULT -> {
                JsonInputValidator.validateAllowedFields(input, Set.of("analysis_type", "hearing_aid_id", "status_log_id"));
                yield new MlAnalysisRequest(type, null, null, id(input, "hearing_aid_id"), null, null, null, null, id(input, "status_log_id"), null);
            }
            case PATTERN -> {
                JsonInputValidator.validateAllowedFields(input, Set.of("analysis_type", "hearing_test_id", "ear_side"));
                String side = text(input, "ear_side");
                if (!Set.of("LEFT", "RIGHT").contains(side)) throw invalid();
                yield new MlAnalysisRequest(type, null, null, null, id(input, "hearing_test_id"), side, null, null, null, null);
            }
            case ENVIRONMENT, ABNORMAL -> {
                String field = type.equals(ENVIRONMENT) ? "reference_date" : "target_date";
                JsonInputValidator.validateAllowedFields(input, Set.of("analysis_type", field));
                LocalDate date = date(input, field);
                LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
                if (date.isAfter(today) || type.equals(ABNORMAL) && date.equals(today)) throw invalid();
                yield new MlAnalysisRequest(type, null, null, null, null, null, null, null, null, date);
            }
            default -> throw invalid();
        };
    }

    public String modelVersion() {
        return switch (type) {
            case NOISE -> "noise-environment-v1.0.0";
            case CHANGE -> "hearing-change-v1.0.0";
            case SETTING -> "setting-recommendation-v1.0.0";
            case FAULT -> "fault-detection-v1.0.0";
            case PATTERN -> "hearing-change-patterns-v1.0.0";
            case ENVIRONMENT -> "user-environment-v1.0.0";
            case ABNORMAL -> "abnormal-usage-v1.0.0";
            default -> throw invalid();
        };
    }
    public static String learningType(String type) {
        return Set.of(PATTERN, ENVIRONMENT, ABNORMAL).contains(type) ? "UNSUPERVISED" : "SUPERVISED";
    }
    private static LocalDate date(JsonNode input, String field) {
        String value = text(input, field);
        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw invalid();
        try { return LocalDate.parse(value); } catch (DateTimeParseException exception) { throw invalid(); }
    }
    private static JsonNode required(JsonNode input, String field) {
        return JsonInputValidator.field(input, field, true, false);
    }
    private static Long id(JsonNode input, String field) { return JsonInputValidator.externalId(required(input, field)); }
    private static String text(JsonNode input, String field) { return JsonInputValidator.string(required(input, field), 50, false, false); }
    private static ResponseStatusException invalid() { return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST"); }
}
