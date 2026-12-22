package kim.boot.hearinghealthcare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class HearingAidUsageLogResponse {
    private final String usageLogId,hearingAidId,settingId; private final LocalDateTime startedAt,endedAt;
    private final String environmentType; private final BigDecimal noiseLevel; private final String dataSource,memo;
    private final LocalDateTime createdAt,updatedAt;
    public HearingAidUsageLogResponse(String usageLogId,String hearingAidId,String settingId,LocalDateTime startedAt,
            LocalDateTime endedAt,String environmentType,BigDecimal noiseLevel,String dataSource,String memo,
            LocalDateTime createdAt,LocalDateTime updatedAt){this.usageLogId=usageLogId;this.hearingAidId=hearingAidId;this.settingId=settingId;
        this.startedAt=startedAt;this.endedAt=endedAt;this.environmentType=environmentType;this.noiseLevel=noiseLevel;
        this.dataSource=dataSource;this.memo=memo;this.createdAt=createdAt;this.updatedAt=updatedAt;}
    public String getUsageLogId(){return usageLogId;} public String getHearingAidId(){return hearingAidId;} public String getSettingId(){return settingId;}
    public LocalDateTime getStartedAt(){return startedAt;} public LocalDateTime getEndedAt(){return endedAt;} public String getEnvironmentType(){return environmentType;}
    public BigDecimal getNoiseLevel(){return noiseLevel;} public String getDataSource(){return dataSource;} public String getMemo(){return memo;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
