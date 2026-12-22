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
import kim.boot.hearinghealthcare.dto.HearingAidSettingCreateRequest;
import kim.boot.hearinghealthcare.dto.HearingAidSettingPatchRequest;
import kim.boot.hearinghealthcare.dto.HearingAidSettingResponse;
import kim.boot.hearinghealthcare.service.HearingAidSettingService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/hearing-aids/{aid_id}/settings",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class HearingAidSettingController {
    private final HearingAidSettingService service;
    public HearingAidSettingController(HearingAidSettingService service) { this.service = service; }

    @GetMapping
    public List<HearingAidSettingResponse> list(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("aid_id") String aidId) {
        return service.list(memberId, JsonInputValidator.externalId(aidId));
    }
    @GetMapping("/{setting_id}")
    public HearingAidSettingResponse get(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("aid_id") String aidId, @PathVariable("setting_id") String settingId) {
        return service.get(memberId, JsonInputValidator.externalId(aidId), JsonInputValidator.externalId(settingId));
    }
    @GetMapping("/current")
    public HearingAidSettingResponse current(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("aid_id") String aidId) {
        return service.current(memberId, JsonInputValidator.externalId(aidId));
    }
    @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HearingAidSettingResponse> create(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("aid_id") String aidId, @RequestBody JsonNode input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(memberId,
                JsonInputValidator.externalId(aidId), HearingAidSettingCreateRequest.fromJson(input)));
    }
    @PatchMapping(path="/{setting_id}", consumes=MediaType.APPLICATION_JSON_VALUE)
    public HearingAidSettingResponse patch(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("aid_id") String aidId, @PathVariable("setting_id") String settingId,
            @RequestBody JsonNode input) {
        return service.patch(memberId, JsonInputValidator.externalId(aidId),
                JsonInputValidator.externalId(settingId), HearingAidSettingPatchRequest.fromJson(input));
    }
    @DeleteMapping("/{setting_id}")
    public ResponseEntity<Void> delete(@RequestAttribute(name="verifiedMemberId", required=false) Long memberId,
            @PathVariable("aid_id") String aidId, @PathVariable("setting_id") String settingId) {
        service.delete(memberId, JsonInputValidator.externalId(aidId), JsonInputValidator.externalId(settingId));
        return ResponseEntity.noContent().build();
    }
}
