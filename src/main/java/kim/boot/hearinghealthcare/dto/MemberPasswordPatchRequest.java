package kim.boot.hearinghealthcare.dto;

import java.util.Set;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class MemberPasswordPatchRequest {

    private static final Set<String> ALLOWED_FIELDS = Set.of(
            "current_password",
            "new_password",
            "new_password_confirm");

    private final String currentPassword;
    private final String newPassword;
    private final String newPasswordConfirm;

    public MemberPasswordPatchRequest(
            String currentPassword,
            String newPassword,
            String newPasswordConfirm) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
        this.newPasswordConfirm = newPasswordConfirm;
    }

    public static MemberPasswordPatchRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, ALLOWED_FIELDS);

        String currentPassword = requiredString(object, "current_password");
        String newPassword = requiredString(object, "new_password");
        String newPasswordConfirm = requiredString(object, "new_password_confirm");

        return new MemberPasswordPatchRequest(
                currentPassword,
                newPassword,
                newPasswordConfirm);
    }

    private static String requiredString(JsonNode object, String fieldName) {
        JsonNode value = JsonInputValidator.field(object, fieldName, true, false);
        return JsonInputValidator.string(value, Integer.MAX_VALUE, true, true);
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getNewPasswordConfirm() {
        return newPasswordConfirm;
    }
}
