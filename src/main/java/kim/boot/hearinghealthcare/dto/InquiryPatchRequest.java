package kim.boot.hearinghealthcare.dto;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public record InquiryPatchRequest(String category, String title, String content) {
    private static final Set<String> FIELDS = Set.of("category", "title", "content");

    public InquiryPatchRequest {
        if (category != null && (!Set.of("ACCOUNT", "HEARING_AID", "HEARING_TEST", "AI_ML", "OTHER").contains(category))) throw invalid();
        if (title != null && (title.isBlank() || title.codePointCount(0, title.length()) > 200)) throw invalid();
        if (content != null && (content.isBlank() || content.codePointCount(0, content.length()) > Integer.MAX_VALUE)) throw invalid();
        if (category == null && title == null && content == null) throw invalid();
    }

    public static InquiryPatchRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, FIELDS);
        JsonNode categoryNode = JsonInputValidator.field(object, "category", false, false);
        String category = categoryNode == null ? null : JsonInputValidator.string(categoryNode, 30, false, false);
        JsonNode titleNode = JsonInputValidator.field(object, "title", false, false);
        String title = titleNode == null ? null : JsonInputValidator.string(titleNode, 200, false, false);
        JsonNode contentNode = JsonInputValidator.field(object, "content", false, false);
        String content = contentNode == null ? null : JsonInputValidator.string(contentNode, Integer.MAX_VALUE, false, false);
        return new InquiryPatchRequest(category, title, content);
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }
}
