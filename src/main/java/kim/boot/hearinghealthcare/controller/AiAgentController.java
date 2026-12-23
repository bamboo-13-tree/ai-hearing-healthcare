package kim.boot.hearinghealthcare.controller;

import java.util.Map;
import java.util.Set;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.service.AiAgentService;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/ai")
public class AiAgentController {
    private final AiAgentService agent;

    public AiAgentController(AiAgentService agent) {
        this.agent = agent;
    }

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
                                   @RequestBody JsonNode input) {
        JsonInputValidator.validateAllowedFields(input, Set.of("question"));
        String question = JsonInputValidator.string(JsonInputValidator.field(input, "question", true, false),
                1000, false, false);
        return Map.of("answer", agent.chat(memberId, question));
    }
}
