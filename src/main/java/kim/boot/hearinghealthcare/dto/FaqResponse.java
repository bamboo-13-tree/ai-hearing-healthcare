package kim.boot.hearinghealthcare.dto;

import java.time.LocalDateTime;

public record FaqResponse(String faqId, String memberId,
        String category, String question, String answer, Integer displayOrder, String status,
        LocalDateTime createdAt, LocalDateTime updatedAt) {
}
