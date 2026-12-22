package kim.boot.hearinghealthcare.dto;

import java.time.LocalDate;
import java.util.Set;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class HearingTestCreateRequest {
    private static final Set<String> FIELDS = Set.of("test_type", "test_date", "test_provider", "result_summary", "memo");
    private final String testType, testProvider, resultSummary, memo;
    private final LocalDate testDate;
    public HearingTestCreateRequest(String testType, LocalDate testDate, String testProvider, String resultSummary, String memo) {
        this.testType=testType; this.testDate=testDate; this.testProvider=testProvider; this.resultSummary=resultSummary; this.memo=memo;
    }
    public static HearingTestCreateRequest fromJson(JsonNode input) {
        JsonNode o=JsonInputValidator.requireObject(input); JsonInputValidator.validateAllowedFields(o,FIELDS);
        String type=JsonInputValidator.string(JsonInputValidator.field(o,"test_type",true,false),20,true,true);
        LocalDate date=JsonInputValidator.localDate(JsonInputValidator.field(o,"test_date",true,false));
        return new HearingTestCreateRequest(type,date,text(o,"test_provider",100),text(o,"result_summary",Integer.MAX_VALUE),text(o,"memo",500));
    }
    private static String text(JsonNode o,String name,int max){return !o.has(name)||o.get(name).isNull()?null:JsonInputValidator.string(o.get(name),max,true,true);}
    public String getTestType(){return testType;} public LocalDate getTestDate(){return testDate;} public String getTestProvider(){return testProvider;}
    public String getResultSummary(){return resultSummary;} public String getMemo(){return memo;}
}
