package kim.boot.hearinghealthcare.dto;
import java.time.LocalDate;import java.time.LocalDateTime;
public record UserFeedbackResponse(String feedbackId,String hearingAidId,String settingId,String usageLogId,Integer satisfactionScore,String content,LocalDate feedbackDate,LocalDateTime createdAt,LocalDateTime updatedAt){}
