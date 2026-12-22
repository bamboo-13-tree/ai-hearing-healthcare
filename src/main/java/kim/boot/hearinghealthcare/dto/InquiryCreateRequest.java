package kim.boot.hearinghealthcare.dto;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public record InquiryCreateRequest(String category, String title, String content) {
    private static final Set<String> FIELDS = Set.of("category", "title", "content");

    public InquiryCreateRequest {
        if (category == null) throw invalid();
        if (category != null && (!Set.of("ACCOUNT", "HEARING_AID", "HEARING_TEST", "AI_ML", "OTHER").contains(category))) throw invalid();
        if (title == null) throw invalid();
        if (title != null && (title.isBlank() || title.codePointCount(0, title.length()) > 200)) throw invalid();
        if (content == null) throw invalid();
        if (content != null && (content.isBlank() || content.codePointCount(0, content.length()) > Integer.MAX_VALUE)) throw invalid();
    }

    public static InquiryCreateRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, FIELDS);
        JsonNode categoryNode = JsonInputValidator.field(object, "category", true, false);
        String category = categoryNode == null ? null : JsonInputValidator.string(categoryNode, 30, false, false);
        JsonNode titleNode = JsonInputValidator.field(object, "title", true, false);
        String title = titleNode == null ? null : JsonInputValidator.string(titleNode, 200, false, false);
        JsonNode contentNode = JsonInputValidator.field(object, "content", true, false);
        String content = contentNode == null ? null : JsonInputValidator.string(contentNode, Integer.MAX_VALUE, false, false);
        return new InquiryCreateRequest(category, title, content);
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }
}
