package kim.boot.hearinghealthcare.dto;

import java.time.LocalDateTime;
import tools.jackson.databind.JsonNode;

public record MlAnalysisResponse(String analysisId, String hearingAidId, String analysisType,
        String learningType, String modelVersion, LocalDateTime periodStart, LocalDateTime periodEnd,
        JsonNode inputData, JsonNode resultData, String dataSource, LocalDateTime analyzedAt,
        LocalDateTime createdAt) {
}
