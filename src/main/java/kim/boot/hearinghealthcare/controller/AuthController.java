package kim.boot.hearinghealthcare.controller;

import java.util.Map;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.SessionResponse;
import kim.boot.hearinghealthcare.security.AuthSessionService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {
    private final AuthSessionService sessions;

    public AuthController(AuthSessionService sessions) {
        this.sessions = sessions;
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf(CsrfToken token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(Map.of("csrf_token", token.getToken()));
    }

    @GetMapping("/session")
    public ResponseEntity<SessionResponse> session(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(sessions.session(memberId));
    }

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SessionResponse> login(@RequestBody JsonNode input, HttpServletRequest request,
                                                 HttpServletResponse response) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, Set.of("login_id", "password"));
        String loginId = JsonInputValidator.string(JsonInputValidator.field(object, "login_id", true, false),
                Integer.MAX_VALUE, true, true);
        String password = JsonInputValidator.string(JsonInputValidator.field(object, "password", true, false),
                Integer.MAX_VALUE, true, true);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(sessions.login(loginId, password, request, response));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestParam Map<String, String> parameters,
            @RequestBody(required = false) JsonNode input, HttpServletRequest request, HttpServletResponse response) {
        if (input != null || !parameters.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
        }
        sessions.logout(request, response);
        return ResponseEntity.noContent().build();
    }
}
