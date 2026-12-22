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
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import kim.boot.hearinghealthcare.dto.MemberCreateRequest;
import kim.boot.hearinghealthcare.dto.MemberEmailPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPasswordPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.service.MemberService;
import kim.boot.hearinghealthcare.security.AuthSessionService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/members", produces = MediaType.APPLICATION_JSON_VALUE)
public class MemberController {

    private final MemberService memberService;
    private final AuthSessionService sessions;

    public MemberController(MemberService memberService, AuthSessionService sessions) {
        this.memberService = memberService;
        this.sessions = sessions;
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

    @PatchMapping(path = "/me/password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> changePassword(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestBody JsonNode input, HttpServletRequest request, HttpServletResponse response) {
        MemberPasswordPatchRequest password = MemberPasswordPatchRequest.fromJson(input);
        sessions.mutateAndInvalidate(memberId, request, response,
                () -> memberService.changePassword(memberId, password));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> withdraw(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestParam Map<String, String> parameters,
            @RequestBody(required = false) JsonNode input,
            HttpServletRequest request, HttpServletResponse response) {
        if (input != null || !parameters.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
        }
        sessions.mutateAndInvalidate(memberId, request, response, () -> memberService.withdraw(memberId));
        return ResponseEntity.noContent().build();
    }
}
