package kim.boot.hearinghealthcare.dto;

import java.time.LocalDateTime;

public final class MemberResponse {

    private final String memberId;
    private final String loginId;
    private final String memberName;
    private final String email;
    private final String role;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public MemberResponse(
            String memberId,
            String loginId,
            String memberName,
            String email,
            String role,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.memberId = memberId;
        this.loginId = loginId;
        this.memberName = memberName;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getLoginId() {
        return loginId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}