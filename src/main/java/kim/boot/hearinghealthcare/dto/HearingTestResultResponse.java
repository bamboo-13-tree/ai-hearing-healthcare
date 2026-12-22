package kim.boot.hearinghealthcare.dto;
import java.math.BigDecimal;import java.time.LocalDateTime;
public record HearingTestResultResponse(String hearingTestResultId,String hearingTestId,String earSide,Integer frequencyHz,BigDecimal hearingThreshold,String measurementMethod,String resultStatus,BigDecimal outputLimitDb,LocalDateTime createdAt){}
