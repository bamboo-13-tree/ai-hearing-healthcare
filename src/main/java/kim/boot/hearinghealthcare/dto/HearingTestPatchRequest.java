package kim.boot.hearinghealthcare.dto;

import java.time.LocalDate;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class HearingTestPatchRequest {
    private static final Set<String> FIELDS=Set.of("test_type","test_date","test_provider","result_summary","memo");
    private final String testType,testProvider,resultSummary,memo; private final LocalDate testDate;
    private final boolean typePresent,datePresent,providerPresent,summaryPresent,memoPresent;
    public HearingTestPatchRequest(String t,LocalDate d,String p,String s,String m,boolean tp,boolean dp,boolean pp,boolean sp,boolean mp){testType=t;testDate=d;testProvider=p;resultSummary=s;memo=m;typePresent=tp;datePresent=dp;providerPresent=pp;summaryPresent=sp;memoPresent=mp;}
    public static HearingTestPatchRequest fromJson(JsonNode input){
        JsonNode o=JsonInputValidator.requireObject(input);JsonInputValidator.validateAllowedFields(o,FIELDS);if(o.size()==0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"INVALID_VALUE");
        boolean tp=o.has("test_type"),dp=o.has("test_date"),pp=o.has("test_provider"),sp=o.has("result_summary"),mp=o.has("memo");
        String t=tp?required(o.get("test_type"),20):null;LocalDate d=dp?date(o.get("test_date")):null;
        return new HearingTestPatchRequest(t,d,pp?nullable(o.get("test_provider"),100):null,sp?nullable(o.get("result_summary"),Integer.MAX_VALUE):null,mp?nullable(o.get("memo"),500):null,tp,dp,pp,sp,mp);
    }
    private static String required(JsonNode n,int max){if(n.isNull())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"INVALID_REQUEST");return JsonInputValidator.string(n,max,true,true);}
    private static String nullable(JsonNode n,int max){return n.isNull()?null:JsonInputValidator.string(n,max,true,true);} private static LocalDate date(JsonNode n){if(n.isNull())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"INVALID_REQUEST");return JsonInputValidator.localDate(n);}
    public String getTestType(){return testType;}public LocalDate getTestDate(){return testDate;}public String getTestProvider(){return testProvider;}public String getResultSummary(){return resultSummary;}public String getMemo(){return memo;}
    public boolean hasTestType(){return typePresent;}public boolean hasTestDate(){return datePresent;}public boolean hasTestProvider(){return providerPresent;}public boolean hasResultSummary(){return summaryPresent;}public boolean hasMemo(){return memoPresent;}
}
