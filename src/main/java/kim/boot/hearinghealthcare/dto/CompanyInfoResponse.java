package kim.boot.hearinghealthcare.dto;

import java.time.LocalDateTime;

public record CompanyInfoResponse(String companyInfoId, String memberId,
        String title, String content, Integer displayOrder, String status,
        LocalDateTime createdAt, LocalDateTime updatedAt) {
}
