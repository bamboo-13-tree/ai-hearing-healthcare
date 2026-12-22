package kim.boot.hearinghealthcare.dto;
import java.time.LocalDate;import java.time.LocalDateTime;
public record HearingTestResponse(String hearingTestId,String memberId,String testType,LocalDate testDate,String testProvider,String resultSummary,String dataSource,String memo,LocalDateTime createdAt,LocalDateTime updatedAt){}
