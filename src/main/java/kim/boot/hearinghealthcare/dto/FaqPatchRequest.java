package kim.boot.hearinghealthcare.dto;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public record FaqPatchRequest(String category, String question, String answer, Integer displayOrder, String status) {
    private static final Set<String> FIELDS = Set.of("category", "question", "answer", "display_order", "status");

    public FaqPatchRequest {
        if (category != null && (!Set.of("ACCOUNT", "HEARING_AID", "HEARING_TEST", "AI_ML", "OTHER").contains(category))) throw invalid();
        if (question != null && (question.isBlank() || question.codePointCount(0, question.length()) > 500)) throw invalid();
        if (answer != null && (answer.isBlank() || answer.codePointCount(0, answer.length()) > Integer.MAX_VALUE)) throw invalid();
        if (displayOrder != null && (displayOrder < 0)) throw invalid();
        if (status != null && (!Set.of("PUBLISHED", "HIDDEN").contains(status))) throw invalid();
        if (category == null && question == null && answer == null && displayOrder == null && status == null) throw invalid();
    }

    public static FaqPatchRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, FIELDS);
        JsonNode categoryNode = JsonInputValidator.field(object, "category", false, false);
        String category = categoryNode == null ? null : JsonInputValidator.string(categoryNode, 30, false, false);
        JsonNode questionNode = JsonInputValidator.field(object, "question", false, false);
        String question = questionNode == null ? null : JsonInputValidator.string(questionNode, 500, false, false);
        JsonNode answerNode = JsonInputValidator.field(object, "answer", false, false);
        String answer = answerNode == null ? null : JsonInputValidator.string(answerNode, Integer.MAX_VALUE, false, false);
        JsonNode displayOrderNode = JsonInputValidator.field(object, "display_order", false, false);
        Integer displayOrder = displayOrderNode == null ? null : JsonInputValidator.integer(displayOrderNode, 0, Integer.MAX_VALUE);
        JsonNode statusNode = JsonInputValidator.field(object, "status", false, false);
        String status = statusNode == null ? null : JsonInputValidator.string(statusNode, 20, false, false);
        return new FaqPatchRequest(category, question, answer, displayOrder, status);
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }
}
