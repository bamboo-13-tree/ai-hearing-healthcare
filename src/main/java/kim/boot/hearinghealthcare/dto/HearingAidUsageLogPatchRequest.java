package kim.boot.hearinghealthcare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class HearingAidUsageLogPatchRequest {
    private static final Set<String> FIELDS=Set.of("setting_id","started_at","ended_at","environment_type","noise_level","memo");
    private final Long settingId; private final LocalDateTime startedAt; private final LocalDateTime endedAt;
    private final String environmentType; private final BigDecimal noiseLevel; private final String memo;
    private final boolean settingPresent,startPresent,endPresent,environmentPresent,noisePresent,memoPresent;
    public HearingAidUsageLogPatchRequest(Long settingId,LocalDateTime startedAt,LocalDateTime endedAt,
            String environmentType,BigDecimal noiseLevel,String memo,boolean settingPresent,
            boolean startPresent,boolean endPresent,boolean environmentPresent,boolean noisePresent,boolean memoPresent){
        this.settingId=settingId;this.startedAt=startedAt;this.endedAt=endedAt;this.environmentType=environmentType;
        this.noiseLevel=noiseLevel;this.memo=memo;this.settingPresent=settingPresent;this.startPresent=startPresent;
        this.endPresent=endPresent;this.environmentPresent=environmentPresent;this.noisePresent=noisePresent;this.memoPresent=memoPresent;
    }
    public static HearingAidUsageLogPatchRequest fromJson(JsonNode input){
        JsonNode o=JsonInputValidator.requireObject(input);JsonInputValidator.validateAllowedFields(o,FIELDS);
        if(o.size()==0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"INVALID_VALUE");
        boolean sp=o.has("setting_id"),st=o.has("started_at"),ep=o.has("ended_at"),env=o.has("environment_type"),np=o.has("noise_level"),mp=o.has("memo");
        Long setting=sp?(o.get("setting_id").isNull()?null:JsonInputValidator.externalId(o.get("setting_id"))):null;
        LocalDateTime start=st?JsonInputValidator.localDateTime(JsonInputValidator.field(o,"started_at",true,false)):null;
        LocalDateTime end=ep?JsonInputValidator.localDateTime(JsonInputValidator.field(o,"ended_at",true,false)):null;
        String environment=env?text(o.get("environment_type"),30):null; String memo=mp?text(o.get("memo"),500):null;
        BigDecimal noise=np?(o.get("noise_level").isNull()?null:JsonInputValidator.decimal(o.get("noise_level"),6,2,BigDecimal.ZERO,new BigDecimal("140"))):null;
        return new HearingAidUsageLogPatchRequest(setting,start,end,environment,noise,memo,sp,st,ep,env,np,mp);
    }
    private static String text(JsonNode v,int m){return v.isNull()?null:JsonInputValidator.string(v,m,true,true);}
    public Long getSettingId(){return settingId;} public LocalDateTime getStartedAt(){return startedAt;} public LocalDateTime getEndedAt(){return endedAt;}
    public String getEnvironmentType(){return environmentType;} public BigDecimal getNoiseLevel(){return noiseLevel;} public String getMemo(){return memo;}
    public boolean hasSettingId(){return settingPresent;} public boolean hasStartedAt(){return startPresent;} public boolean hasEndedAt(){return endPresent;}
    public boolean hasEnvironmentType(){return environmentPresent;} public boolean hasNoiseLevel(){return noisePresent;} public boolean hasMemo(){return memoPresent;}
}
