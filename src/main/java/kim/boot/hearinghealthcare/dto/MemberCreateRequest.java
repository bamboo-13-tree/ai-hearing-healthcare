package kim.boot.hearinghealthcare.dto;

import java.util.Set;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class MemberCreateRequest {

    private static final Set<String> ALLOWED_FIELDS = Set.of(
            "login_id",
            "password",
            "password_confirm",
            "member_name",
            "email");

    private final String loginId;
    private final String password;
    private final String passwordConfirm;
    private final String memberName;
    private final String email;

    public MemberCreateRequest(
            String loginId,
            String password,
            String passwordConfirm,
            String memberName,
            String email) {
        this.loginId = loginId;
        this.password = password;
        this.passwordConfirm = passwordConfirm;
        this.memberName = memberName;
        this.email = email;
    }

    public static MemberCreateRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, ALLOWED_FIELDS);

        String loginId = requiredString(object, "login_id");
        String password = requiredString(object, "password");
        String passwordConfirm = requiredString(object, "password_confirm");
        String memberName = requiredString(object, "member_name");
        String email = requiredString(object, "email");

        return new MemberCreateRequest(
                loginId,
                password,
                passwordConfirm,
                memberName,
                email);
    }

    private static String requiredString(JsonNode object, String fieldName) {
        JsonNode value = JsonInputValidator.field(object, fieldName, true, false);
        return JsonInputValidator.string(value, Integer.MAX_VALUE, true, true);
    }

    public String getLoginId() {
        return loginId;
    }

    public String getPassword() {
        return password;
    }

    public String getPasswordConfirm() {
        return passwordConfirm;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getEmail() {
        return email;
    }
}
