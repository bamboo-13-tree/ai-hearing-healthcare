package kim.boot.hearinghealthcare.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "RECOMMENDATIONS", uniqueConstraints = {
        @UniqueConstraint(name = "UNIQUE_RECOMMENDATIONS_36", columnNames = {"ANALYSIS_ID"}),
        @UniqueConstraint(name = "UNIQUE_RECOMMENDATIONS_39", columnNames = {"RECOMMENDATION_KEY"})
})
public class Recommendation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RECOMMENDATION_ID", nullable = false, precision = 19)
    private Long recommendationId;
    @Column(name = "ANALYSIS_ID", nullable = false, precision = 19)
    private Long analysisId;
    @Column(name = "HEARING_AID_ID", nullable = false, precision = 19)
    private Long hearingAidId;
    @Column(name = "SETTING_ID", precision = 19)
    private Long settingId;
    @Column(name = "RECOMMENDATION_KEY", nullable = false, length = 64)
    private String recommendationKey;
    @Column(name = "VOLUME_LEVEL", nullable = false, precision = 5, scale = 2)
    private BigDecimal volumeLevel;
    @Column(name = "NOISE_REDUCTION_LEVEL", nullable = false, precision = 5, scale = 2)
    private BigDecimal noiseReductionLevel;
    @Column(name = "PROGRAM_NAME", length = 50)
    private String programName;
    @Lob @Column(name = "REASON")
    private String reason;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    public Recommendation() { }
    public Long getRecommendationId() { return recommendationId; }
    public Long getAnalysisId() { return analysisId; }
    public void setAnalysisId(Long analysisId) { this.analysisId = analysisId; }
    public Long getHearingAidId() { return hearingAidId; }
    public void setHearingAidId(Long hearingAidId) { this.hearingAidId = hearingAidId; }
    public Long getSettingId() { return settingId; }
    public void setSettingId(Long settingId) { this.settingId = settingId; }
    public String getRecommendationKey() { return recommendationKey; }
    public void setRecommendationKey(String recommendationKey) { this.recommendationKey = recommendationKey; }
    public BigDecimal getVolumeLevel() { return volumeLevel; }
    public void setVolumeLevel(BigDecimal volumeLevel) { this.volumeLevel = volumeLevel; }
    public BigDecimal getNoiseReductionLevel() { return noiseReductionLevel; }
    public void setNoiseReductionLevel(BigDecimal noiseReductionLevel) { this.noiseReductionLevel = noiseReductionLevel; }
    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
