package kim.boot.hearinghealthcare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class HearingAidUsageLogCreateRequest {
    private static final Set<String> FIELDS = Set.of("setting_id", "started_at", "ended_at",
            "environment_type", "noise_level", "memo");
    private final Long settingId;
    private final LocalDateTime startedAt;
    private final LocalDateTime endedAt;
    private final String environmentType;
    private final BigDecimal noiseLevel;
    private final String memo;
    public HearingAidUsageLogCreateRequest(Long settingId, LocalDateTime startedAt,
            LocalDateTime endedAt, String environmentType, BigDecimal noiseLevel, String memo) {
        this.settingId=settingId; this.startedAt=startedAt; this.endedAt=endedAt;
        this.environmentType=environmentType; this.noiseLevel=noiseLevel; this.memo=memo;
    }
    public static HearingAidUsageLogCreateRequest fromJson(JsonNode input) {
        JsonNode o=JsonInputValidator.requireObject(input); JsonInputValidator.validateAllowedFields(o,FIELDS);
        Long setting=id(o,"setting_id");
        LocalDateTime start=JsonInputValidator.localDateTime(JsonInputValidator.field(o,"started_at",true,false));
        LocalDateTime end=JsonInputValidator.localDateTime(JsonInputValidator.field(o,"ended_at",true,false));
        String environment=text(o,"environment_type",30); String memo=text(o,"memo",500);
        BigDecimal noise=o.get("noise_level")==null||o.get("noise_level").isNull()?null:
                JsonInputValidator.decimal(o.get("noise_level"),6,2,BigDecimal.ZERO,new BigDecimal("140"));
        return new HearingAidUsageLogCreateRequest(setting,start,end,environment,noise,memo);
    }
    private static Long id(JsonNode o,String n){JsonNode v=o.get(n);return v==null||v.isNull()?null:JsonInputValidator.externalId(v);}
    private static String text(JsonNode o,String n,int m){JsonNode v=o.get(n);return v==null||v.isNull()?null:JsonInputValidator.string(v,m,true,true);}
    public Long getSettingId(){return settingId;} public LocalDateTime getStartedAt(){return startedAt;}
    public LocalDateTime getEndedAt(){return endedAt;} public String getEnvironmentType(){return environmentType;}
    public BigDecimal getNoiseLevel(){return noiseLevel;} public String getMemo(){return memo;}
}
