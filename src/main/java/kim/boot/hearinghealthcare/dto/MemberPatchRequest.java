package kim.boot.hearinghealthcare.dto;

import java.util.Set;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class MemberPatchRequest {

    private static final Set<String> ALLOWED_FIELDS = Set.of("member_name");

    private final boolean memberNamePresent;
    private final String memberName;

    private MemberPatchRequest(
            boolean memberNamePresent,
            String memberName) {
        this.memberNamePresent = memberNamePresent;
        this.memberName = memberName;
    }

    public static MemberPatchRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, ALLOWED_FIELDS);

        boolean memberNamePresent = object.has("member_name");
        JsonNode value = JsonInputValidator.field(object, "member_name", true, false);
        String memberName = JsonInputValidator.string(
                value, Integer.MAX_VALUE, true, true);

        return new MemberPatchRequest(memberNamePresent, memberName);
    }

    public boolean hasMemberName() {
        return memberNamePresent;
    }

    public String getMemberName() {
        return memberName;
    }
}
