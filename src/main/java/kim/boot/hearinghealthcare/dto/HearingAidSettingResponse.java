package kim.boot.hearinghealthcare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class HearingAidSettingResponse {
    private final String settingId;
    private final String hearingAidId;
    private final BigDecimal volumeLevel;
    private final BigDecimal noiseReductionLevel;
    private final String programName;
    private final String memo;
    private final LocalDateTime settingAt;
    private final LocalDateTime createdAt;

    public HearingAidSettingResponse(String settingId, String hearingAidId,
            BigDecimal volumeLevel, BigDecimal noiseReductionLevel, String programName,
            String memo, LocalDateTime settingAt, LocalDateTime createdAt) {
        this.settingId = settingId;
        this.hearingAidId = hearingAidId;
        this.volumeLevel = volumeLevel;
        this.noiseReductionLevel = noiseReductionLevel;
        this.programName = programName;
        this.memo = memo;
        this.settingAt = settingAt;
        this.createdAt = createdAt;
    }
    public String getSettingId() { return settingId; }
    public String getHearingAidId() { return hearingAidId; }
    public BigDecimal getVolumeLevel() { return volumeLevel; }
    public BigDecimal getNoiseReductionLevel() { return noiseReductionLevel; }
    public String getProgramName() { return programName; }
    public String getMemo() { return memo; }
    public LocalDateTime getSettingAt() { return settingAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
