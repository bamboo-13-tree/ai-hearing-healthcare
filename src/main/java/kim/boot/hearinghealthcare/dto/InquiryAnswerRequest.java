package kim.boot.hearinghealthcare.dto;

import java.util.Set;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

public record InquiryAnswerRequest(String content) {
    public InquiryAnswerRequest {
        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        }
    }

    public static InquiryAnswerRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, Set.of("content"));
        return new InquiryAnswerRequest(JsonInputValidator.string(
                JsonInputValidator.field(object, "content", true, false), Integer.MAX_VALUE, false, false));
    }
}
