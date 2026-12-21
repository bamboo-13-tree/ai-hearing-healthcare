package kim.boot.hearinghealthcare.dto;

import java.util.Set;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class MemberEmailPatchRequest {

    private static final Set<String> ALLOWED_FIELDS = Set.of("email");

    private final String email;

    public MemberEmailPatchRequest(String email) {
        this.email = email;
    }

    public static MemberEmailPatchRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, ALLOWED_FIELDS);

        JsonNode value = JsonInputValidator.field(object, "email", true, false);
        String email = JsonInputValidator.string(value, Integer.MAX_VALUE, true, true);
        return new MemberEmailPatchRequest(email);
    }

    public String getEmail() {
        return email;
    }
}
