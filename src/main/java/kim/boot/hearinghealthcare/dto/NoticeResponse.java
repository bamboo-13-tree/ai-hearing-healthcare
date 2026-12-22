package kim.boot.hearinghealthcare.dto;

import java.time.LocalDateTime;

public record NoticeResponse(String noticeId, String memberId,
        String title, String content, String status,
        LocalDateTime createdAt, LocalDateTime updatedAt) {
}
