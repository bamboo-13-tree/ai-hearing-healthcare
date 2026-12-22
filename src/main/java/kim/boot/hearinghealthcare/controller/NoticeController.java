package kim.boot.hearinghealthcare.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.NoticeCreateRequest;
import kim.boot.hearinghealthcare.dto.NoticePatchRequest;
import kim.boot.hearinghealthcare.dto.NoticeResponse;
import kim.boot.hearinghealthcare.service.NoticeService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/notices", produces = MediaType.APPLICATION_JSON_VALUE)
public class NoticeController {
    private final NoticeService service;

    public NoticeController(NoticeService service) { this.service = service; }

    @GetMapping
    public List<NoticeResponse> list(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId) {
        return service.list(memberId);
    }

    @GetMapping("/{notice_id}")
    public NoticeResponse get(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("notice_id") String id) {
        return service.get(memberId, JsonInputValidator.externalId(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<NoticeResponse> create(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestBody JsonNode input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(memberId, NoticeCreateRequest.fromJson(input)));
    }

    @PatchMapping(path = "/{notice_id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public NoticeResponse patch(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("notice_id") String id, @RequestBody JsonNode input) {
        return service.patch(memberId, JsonInputValidator.externalId(id), NoticePatchRequest.fromJson(input));
    }

    @DeleteMapping("/{notice_id}")
    public ResponseEntity<Void> delete(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable("notice_id") String id) {
        service.delete(memberId, JsonInputValidator.externalId(id));
        return ResponseEntity.noContent().build();
    }
}
