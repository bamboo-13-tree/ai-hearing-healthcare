package kim.boot.hearinghealthcare.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "HEARING_AID_SETTINGS")
public class HearingAidSetting {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SETTING_ID", nullable = false, precision = 19)
    private Long settingId;
    @Column(name = "HEARING_AID_ID", nullable = false, precision = 19)
    private Long hearingAidId;
    @Column(name = "VOLUME_LEVEL", nullable = false, precision = 5, scale = 2)
    private BigDecimal volumeLevel;
    @Column(name = "NOISE_REDUCTION_LEVEL", nullable = false, precision = 5, scale = 2)
    private BigDecimal noiseReductionLevel;
    @Column(name = "PROGRAM_NAME", length = 50)
    private String programName;
    @Column(name = "MEMO", length = 500)
    private String memo;
    @Column(name = "SETTING_AT", nullable = false)
    private LocalDateTime settingAt;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    public HearingAidSetting() { }
    public Long getSettingId() { return settingId; }
    public Long getHearingAidId() { return hearingAidId; }
    public void setHearingAidId(Long hearingAidId) { this.hearingAidId = hearingAidId; }
    public BigDecimal getVolumeLevel() { return volumeLevel; }
    public void setVolumeLevel(BigDecimal volumeLevel) { this.volumeLevel = volumeLevel; }
    public BigDecimal getNoiseReductionLevel() { return noiseReductionLevel; }
    public void setNoiseReductionLevel(BigDecimal noiseReductionLevel) { this.noiseReductionLevel = noiseReductionLevel; }
    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }
    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }
    public LocalDateTime getSettingAt() { return settingAt; }
    public void setSettingAt(LocalDateTime settingAt) { this.settingAt = settingAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
