package kim.boot.hearinghealthcare.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.MlAnalysisRequest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Component
public class MlResponseValidator {
    private static final Set<String> ENVELOPE = Set.of("request_id", "analysis_type", "model_version",
            "feature_schema_version", "dataset_version", "educational_model", "result");
    private static final Map<String, Profile> PROFILES = Map.of(
            "PROFILE_01", new Profile("BASIC", 2, 0), "PROFILE_02", new Profile("CONVERSATION", 2, 1),
            "PROFILE_03", new Profile("NOISE_REDUCTION", 2, 2), "PROFILE_04", new Profile("LOW_VOLUME", 1, 1));
    private final JsonMapper mapper;

    public MlResponseValidator(JsonMapper mapper) { this.mapper = mapper; }

    public ObjectNode validate(String requestId, MlAnalysisInputService.Snapshot snapshot, JsonNode response) {
        fields(response, ENVELOPE);
        if (!requestId.equals(string(response, "request_id")) || !snapshot.type().equals(string(response, "analysis_type"))
                || !snapshot.modelVersion().equals(string(response, "model_version"))
                || !MlAnalysisInputService.SCHEMA_VERSION.equals(string(response, "feature_schema_version"))
                || !MlAnalysisInputService.DATASET_VERSION.equals(string(response, "dataset_version"))
                || !response.path("educational_model").isBoolean() || !response.path("educational_model").asBoolean())
            throw invalid();
        JsonNode result = response.get("result");
        switch (snapshot.type()) {
            case MlAnalysisRequest.NOISE -> {
                fields(result, Set.of("environment_code", "model_score"));
                if (!MlAnalysisRequest.ENVIRONMENTS.contains(string(result, "environment_code"))) throw invalid();
                score(result, "model_score");
            }
            case MlAnalysisRequest.CHANGE -> {
                fields(result, Set.of("predicted_change_db", "predicted_threshold_db", "prediction_horizon_days"));
                BigDecimal change = decimal(result, "predicted_change_db");
                BigDecimal threshold = decimal(result, "predicted_threshold_db");
                if (threshold.compareTo(BigDecimal.valueOf(-10)) < 0 || threshold.compareTo(BigDecimal.valueOf(120)) > 0)
                    throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "PREDICTION_OUT_OF_RANGE");
                if (integer(result, "prediction_horizon_days") != 90
                        || threshold.subtract(snapshot.features().get("current_threshold_db").decimalValue()).subtract(change).abs()
                        .compareTo(new BigDecimal("0.000001")) > 0) throw invalid();
            }
            case MlAnalysisRequest.SETTING -> {
                fields(result, Set.of("recommended_profile_code", "program_name", "volume_level", "noise_reduction_level", "model_score"));
                Profile profile = PROFILES.get(string(result, "recommended_profile_code"));
                if (profile == null || !profile.program().equals(string(result, "program_name"))
                        || profile.volume() != integer(result, "volume_level")
                        || profile.noise() != integer(result, "noise_reduction_level")) throw invalid();
                score(result, "model_score");
            }
            case MlAnalysisRequest.FAULT -> {
                fields(result, Set.of("predicted_fault_status", "fault_score"));
                if (!Set.of("NORMAL", "FAULT").contains(string(result, "predicted_fault_status"))) throw invalid();
                score(result, "fault_score");
            }
            case MlAnalysisRequest.PATTERN, MlAnalysisRequest.ENVIRONMENT -> {
                fields(result, Set.of("cluster_id", "cluster_summary"));
                int cluster = integer(result, "cluster_id");
                String summary = string(result, "cluster_summary");
                int clusterCount = snapshot.type().equals(MlAnalysisRequest.PATTERN) ? 2 : 4;
                if (cluster < 0 || cluster >= clusterCount || summary.isBlank() || summary.length() > 500) throw invalid();
            }
            case MlAnalysisRequest.ABNORMAL -> {
                fields(result, Set.of("is_anomaly"));
                if (!result.path("is_anomaly").isBoolean()) throw invalid();
            }
            default -> throw invalid();
        }
        ObjectNode stored = mapper.createObjectNode();
        for (String field : result.propertyNames()) stored.set(field, result.get(field));
        stored.put("educational_model", true).put("feature_schema_version", MlAnalysisInputService.SCHEMA_VERSION)
                .put("dataset_version", MlAnalysisInputService.DATASET_VERSION);
        return stored;
    }

    private void fields(JsonNode node, Set<String> names) {
        if (node == null || !node.isObject() || !node.propertyNames().equals(names)) throw invalid();
    }
    private String string(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (value == null || !value.isString()) throw invalid();
        return value.stringValue();
    }
    private BigDecimal decimal(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (value == null || !(value.isIntegralNumber() || value.isFloatingPointNumber())) throw invalid();
        try { return value.decimalValue(); } catch (RuntimeException ex) { throw invalid(); }
    }
    private int integer(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (value == null || !value.isIntegralNumber()) throw invalid();
        try { return value.bigIntegerValue().intValueExact(); } catch (ArithmeticException ex) { throw invalid(); }
    }
    private void score(JsonNode node, String key) {
        BigDecimal value = decimal(node, key);
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(BigDecimal.ONE) > 0) throw invalid();
    }
    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "INVALID_ML_RESPONSE");
    }
    private record Profile(String program, int volume, int noise) {}
}
