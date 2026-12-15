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
@Table(name = "HEARING_AID_USAGE_LOGS")
public class HearingAidUsageLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "USAGE_LOG_ID", nullable = false, precision = 19)
    private Long usageLogId;
    @Column(name = "HEARING_AID_ID", nullable = false, precision = 19)
    private Long hearingAidId;
    @Column(name = "SETTING_ID", precision = 19)
    private Long settingId;
    @Column(name = "STARTED_AT", nullable = false)
    private LocalDateTime startedAt;
    @Column(name = "ENDED_AT", nullable = false)
    private LocalDateTime endedAt;
    @Column(name = "ENVIRONMENT_TYPE", length = 30)
    private String environmentType;
    @Column(name = "NOISE_LEVEL", precision = 6, scale = 2)
    private BigDecimal noiseLevel;
    @Column(name = "DATA_SOURCE", nullable = false, length = 20)
    private String dataSource;
    @Column(name = "MEMO", length = 500)
    private String memo;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    public HearingAidUsageLog() { }
    public Long getUsageLogId() { return usageLogId; }
    public Long getHearingAidId() { return hearingAidId; }
    public void setHearingAidId(Long hearingAidId) { this.hearingAidId = hearingAidId; }
    public Long getSettingId() { return settingId; }
    public void setSettingId(Long settingId) { this.settingId = settingId; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }
    public String getEnvironmentType() { return environmentType; }
    public void setEnvironmentType(String environmentType) { this.environmentType = environmentType; }
    public BigDecimal getNoiseLevel() { return noiseLevel; }
    public void setNoiseLevel(BigDecimal noiseLevel) { this.noiseLevel = noiseLevel; }
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
