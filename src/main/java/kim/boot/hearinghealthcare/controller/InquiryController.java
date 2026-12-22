package kim.boot.hearinghealthcare.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.service.InquiryService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/inquiries", produces = MediaType.APPLICATION_JSON_VALUE)
public class InquiryController {
    private final InquiryService service;
    public InquiryController(InquiryService service) { this.service = service; }

    @GetMapping
    public List<InquiryResponse> list(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId) {
        return service.list(memberId);
    }
    @GetMapping("/{inquiry_id}")
    public InquiryResponse get(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("inquiry_id") String id) { return service.get(memberId, JsonInputValidator.externalId(id)); }
    @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<InquiryResponse> create(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @RequestBody JsonNode input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(memberId, InquiryCreateRequest.fromJson(input)));
    }
    @PatchMapping(path="/{inquiry_id}", consumes=MediaType.APPLICATION_JSON_VALUE)
    public InquiryResponse patch(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("inquiry_id") String id, @RequestBody JsonNode input) {
        return service.patch(memberId, JsonInputValidator.externalId(id), InquiryPatchRequest.fromJson(input));
    }
    @DeleteMapping("/{inquiry_id}")
    public ResponseEntity<Void> delete(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("inquiry_id") String id) {
        service.delete(memberId, JsonInputValidator.externalId(id));
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{inquiry_id}/answer")
    public InquiryAnswerResponse getAnswer(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("inquiry_id") String id) { return service.getAnswer(memberId, JsonInputValidator.externalId(id)); }
    @PostMapping(path="/{inquiry_id}/answer", consumes=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<InquiryAnswerResponse> createAnswer(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("inquiry_id") String id, @RequestBody JsonNode input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createAnswer(memberId, JsonInputValidator.externalId(id), InquiryAnswerRequest.fromJson(input)));
    }
    @PatchMapping(path="/{inquiry_id}/answer", consumes=MediaType.APPLICATION_JSON_VALUE)
    public InquiryAnswerResponse patchAnswer(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("inquiry_id") String id, @RequestBody JsonNode input) {
        return service.patchAnswer(memberId, JsonInputValidator.externalId(id), InquiryAnswerRequest.fromJson(input));
    }
    @DeleteMapping("/{inquiry_id}/answer")
    public ResponseEntity<Void> deleteAnswer(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("inquiry_id") String id) {
        service.deleteAnswer(memberId, JsonInputValidator.externalId(id));
        return ResponseEntity.noContent().build();
    }
}
