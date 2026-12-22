package kim.boot.hearinghealthcare.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.CompanyInfoCreateRequest;
import kim.boot.hearinghealthcare.dto.CompanyInfoPatchRequest;
import kim.boot.hearinghealthcare.dto.CompanyInfoResponse;
import kim.boot.hearinghealthcare.service.CompanyInfoService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/company-info", produces = MediaType.APPLICATION_JSON_VALUE)
public class CompanyInfoController {
    private final CompanyInfoService service;

    public CompanyInfoController(CompanyInfoService service) { this.service = service; }

    @GetMapping
    public List<CompanyInfoResponse> list(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId) {
        return service.list(memberId);
    }

    @GetMapping("/{company_info_id}")
    public CompanyInfoResponse get(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("company_info_id") String id) {
        return service.get(memberId, JsonInputValidator.externalId(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CompanyInfoResponse> create(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestBody JsonNode input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(memberId, CompanyInfoCreateRequest.fromJson(input)));
    }

    @PatchMapping(path = "/{company_info_id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public CompanyInfoResponse patch(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("company_info_id") String id, @RequestBody JsonNode input) {
        return service.patch(memberId, JsonInputValidator.externalId(id), CompanyInfoPatchRequest.fromJson(input));
    }

    @DeleteMapping("/{company_info_id}")
    public ResponseEntity<Void> delete(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("company_info_id") String id) {
        service.delete(memberId, JsonInputValidator.externalId(id));
        return ResponseEntity.noContent().build();
    }
}
