package kim.boot.hearinghealthcare.dto;

import java.time.LocalDateTime;

public record InquiryResponse(String inquiryId, String memberId,
        String category, String title, String content, String status,
        LocalDateTime createdAt, LocalDateTime updatedAt) {
}
