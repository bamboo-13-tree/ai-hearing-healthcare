package kim.boot.hearinghealthcare.dto;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public record NoticeCreateRequest(String title, String content, String status) {
    private static final Set<String> FIELDS = Set.of("title", "content", "status");

    public NoticeCreateRequest {
        if (title == null) throw invalid();
        if (title != null && (title.isBlank() || title.codePointCount(0, title.length()) > 200)) throw invalid();
        if (content == null) throw invalid();
        if (content != null && (content.isBlank() || content.codePointCount(0, content.length()) > Integer.MAX_VALUE)) throw invalid();
        if (status != null && (!Set.of("PUBLISHED", "HIDDEN").contains(status))) throw invalid();
    }

    public static NoticeCreateRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, FIELDS);
        JsonNode titleNode = JsonInputValidator.field(object, "title", true, false);
        String title = titleNode == null ? null : JsonInputValidator.string(titleNode, 200, false, false);
        JsonNode contentNode = JsonInputValidator.field(object, "content", true, false);
        String content = contentNode == null ? null : JsonInputValidator.string(contentNode, Integer.MAX_VALUE, false, false);
        JsonNode statusNode = JsonInputValidator.field(object, "status", false, false);
        String status = statusNode == null ? null : JsonInputValidator.string(statusNode, 20, false, false);
        return new NoticeCreateRequest(title, content, status);
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }
}
