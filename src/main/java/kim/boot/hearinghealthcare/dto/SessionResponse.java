package kim.boot.hearinghealthcare.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SessionResponse(boolean authenticated, String memberId, String loginId,
                              String memberName, String role) {
    public static SessionResponse anonymous() {
        return new SessionResponse(false, null, null, null, null);
    }

    public static SessionResponse from(MemberResponse member) {
        return new SessionResponse(true, member.getMemberId(), member.getLoginId(),
                member.getMemberName(), member.getRole());
    }
}
