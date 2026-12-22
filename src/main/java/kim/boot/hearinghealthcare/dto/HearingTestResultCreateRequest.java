package kim.boot.hearinghealthcare.dto;
import java.math.BigDecimal;import java.util.Set;import kim.boot.hearinghealthcare.common.JsonInputValidator;import tools.jackson.databind.JsonNode;
public final class HearingTestResultCreateRequest{
 private static final Set<String> FIELDS=Set.of("ear_side","frequency_hz","hearing_threshold","measurement_method","result_status","output_limit_db");
 private final String earSide,measurementMethod,resultStatus;private final Integer frequencyHz;private final BigDecimal hearingThreshold,outputLimitDb;
 public HearingTestResultCreateRequest(String e,Integer f,BigDecimal h,String m,String s,BigDecimal o){earSide=e;frequencyHz=f;hearingThreshold=h;measurementMethod=m;resultStatus=s;outputLimitDb=o;}
 public static HearingTestResultCreateRequest fromJson(JsonNode input){JsonNode o=JsonInputValidator.requireObject(input);JsonInputValidator.validateAllowedFields(o,FIELDS);
  String e=JsonInputValidator.string(JsonInputValidator.field(o,"ear_side",true,false),10,true,true);int f=JsonInputValidator.integer(JsonInputValidator.field(o,"frequency_hz",true,false),1,Integer.MAX_VALUE);
  String m=JsonInputValidator.string(JsonInputValidator.field(o,"measurement_method",true,false),20,true,true);String s=o.has("result_status")?JsonInputValidator.string(JsonInputValidator.field(o,"result_status",false,false),20,true,true):null;
  return new HearingTestResultCreateRequest(e,f,decimal(o,"hearing_threshold"),m,s,decimal(o,"output_limit_db"));}
 private static BigDecimal decimal(JsonNode o,String n){return !o.has(n)||o.get(n).isNull()?null:JsonInputValidator.decimal(o.get(n),6,2,new BigDecimal("-10"),new BigDecimal("120"));}
 public String getEarSide(){return earSide;}public Integer getFrequencyHz(){return frequencyHz;}public BigDecimal getHearingThreshold(){return hearingThreshold;}public String getMeasurementMethod(){return measurementMethod;}public String getResultStatus(){return resultStatus;}public BigDecimal getOutputLimitDb(){return outputLimitDb;}
}
