package kim.boot.hearinghealthcare.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

import kim.boot.hearinghealthcare.dto.MemberCreateRequest;
import kim.boot.hearinghealthcare.dto.MemberEmailPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.service.MemberService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/members", produces = MediaType.APPLICATION_JSON_VALUE)
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MemberResponse> create(@RequestBody JsonNode input) {
        MemberCreateRequest request = MemberCreateRequest.fromJson(input);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.create(request));
    }

    @GetMapping("/me")
    public MemberResponse getMe(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId) {
        return memberService.getMe(memberId);
    }

    @PatchMapping(path = "/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MemberResponse patch(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestBody JsonNode input) {
        MemberPatchRequest request = MemberPatchRequest.fromJson(input);
        return memberService.patch(memberId, request);
    }

    @PatchMapping(path = "/me/email", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MemberResponse changeEmail(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestBody JsonNode input) {
        MemberEmailPatchRequest request = MemberEmailPatchRequest.fromJson(input);
        return memberService.changeEmail(memberId, request);
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> withdraw(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestParam Map<String, String> parameters,
            @RequestBody(required = false) JsonNode input) {
        if (input != null || !parameters.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
        }
        memberService.withdraw(memberId);
        return ResponseEntity.noContent().build();
    }
}
