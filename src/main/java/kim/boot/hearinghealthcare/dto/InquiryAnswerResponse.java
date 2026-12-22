package kim.boot.hearinghealthcare.dto;

import java.time.LocalDateTime;

public record InquiryAnswerResponse(String answerId, String inquiryId, String memberId,
        String content, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
