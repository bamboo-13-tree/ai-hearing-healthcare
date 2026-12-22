package kim.boot.hearinghealthcare.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.FaqCreateRequest;
import kim.boot.hearinghealthcare.dto.FaqPatchRequest;
import kim.boot.hearinghealthcare.dto.FaqResponse;
import kim.boot.hearinghealthcare.service.FaqService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/faqs", produces = MediaType.APPLICATION_JSON_VALUE)
public class FaqController {
    private final FaqService service;

    public FaqController(FaqService service) { this.service = service; }

    @GetMapping
    public List<FaqResponse> list(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId) {
        return service.list(memberId);
    }

    @GetMapping("/{faq_id}")
    public FaqResponse get(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("faq_id") String id) {
        return service.get(memberId, JsonInputValidator.externalId(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FaqResponse> create(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestBody JsonNode input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(memberId, FaqCreateRequest.fromJson(input)));
    }

    @PatchMapping(path = "/{faq_id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public FaqResponse patch(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("faq_id") String id, @RequestBody JsonNode input) {
        return service.patch(memberId, JsonInputValidator.externalId(id), FaqPatchRequest.fromJson(input));
    }

    @DeleteMapping("/{faq_id}")
    public ResponseEntity<Void> delete(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("faq_id") String id) {
        service.delete(memberId, JsonInputValidator.externalId(id));
        return ResponseEntity.noContent().build();
    }
}
