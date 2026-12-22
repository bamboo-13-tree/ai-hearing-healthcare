package kim.boot.hearinghealthcare.controller;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.RecommendationResponse;
import kim.boot.hearinghealthcare.service.RecommendationService;

@RestController
@RequestMapping(path="/api/recommendations", produces=MediaType.APPLICATION_JSON_VALUE)
public class RecommendationController {
    private final RecommendationService service;
    public RecommendationController(RecommendationService service) { this.service = service; }

    @GetMapping
    public List<RecommendationResponse> list(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @RequestParam(name="hearing_aid_id", required=false) String aidId) {
        return service.list(memberId, aidId == null ? null : JsonInputValidator.externalId(aidId));
    }
    @GetMapping("/{recommendation_id}")
    public RecommendationResponse get(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("recommendation_id") String id) {
        return service.get(memberId, JsonInputValidator.externalId(id));
    }
}
