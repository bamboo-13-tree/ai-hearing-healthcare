package kim.boot.hearinghealthcare.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.HearingAidCreateRequest;
import kim.boot.hearinghealthcare.dto.HearingAidPatchRequest;
import kim.boot.hearinghealthcare.dto.HearingAidResponse;
import kim.boot.hearinghealthcare.service.HearingAidService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/hearing-aids", produces = MediaType.APPLICATION_JSON_VALUE)
public class HearingAidController {

    private final HearingAidService hearingAidService;

    public HearingAidController(HearingAidService hearingAidService) {
        this.hearingAidService = hearingAidService;
    }

    @GetMapping
    public List<HearingAidResponse> listMine(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId) {
        return hearingAidService.listMine(memberId);
    }

    @GetMapping("/{hearing_aid_id}")
    public HearingAidResponse getMine(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("hearing_aid_id") String hearingAidId) {
        return hearingAidService.getMine(
                memberId, JsonInputValidator.externalId(hearingAidId));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HearingAidResponse> create(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestBody JsonNode input) {
        HearingAidCreateRequest request = HearingAidCreateRequest.fromJson(input);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(hearingAidService.create(memberId, request));
    }

    @PatchMapping(path = "/{hearing_aid_id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public HearingAidResponse patch(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("hearing_aid_id") String hearingAidId,
            @RequestBody JsonNode input) {
        HearingAidPatchRequest request = HearingAidPatchRequest.fromJson(input);
        return hearingAidService.patch(
                memberId,
                JsonInputValidator.externalId(hearingAidId),
                request);
    }

    @DeleteMapping("/{hearing_aid_id}")
    public ResponseEntity<Void> delete(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("hearing_aid_id") String hearingAidId) {
        hearingAidService.delete(
                memberId, JsonInputValidator.externalId(hearingAidId));
        return ResponseEntity.noContent().build();
    }
}
