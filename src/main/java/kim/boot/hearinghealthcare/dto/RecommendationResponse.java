package kim.boot.hearinghealthcare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RecommendationResponse(String recommendationId, String analysisId, String hearingAidId,
        String settingId, BigDecimal volumeLevel, BigDecimal noiseReductionLevel, String programName,
        String reason, LocalDateTime createdAt) {
}
