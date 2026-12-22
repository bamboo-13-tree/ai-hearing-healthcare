package kim.boot.hearinghealthcare.security;

import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionBindingListener;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.dto.SessionResponse;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.service.MemberService;

@Service
public class AuthSessionService {
    private static final String SESSION_BINDING = AuthSessionService.class.getName() + ".binding";
    private final MemberRepository members;
    private final MemberService memberService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contextRepository;
    private final CsrfTokenRepository csrfRepository;
    private final LoginRateLimiter limits = new LoginRateLimiter(Clock.systemUTC());
    private final Map<Long, Map<String, HttpSession>> sessions = new ConcurrentHashMap<>();

    public AuthSessionService(MemberRepository members, MemberService memberService,
                              AuthenticationManager authenticationManager,
                              SecurityContextRepository contextRepository, CsrfTokenRepository csrfRepository) {
        this.members = members;
        this.memberService = memberService;
        this.authenticationManager = authenticationManager;
        this.contextRepository = contextRepository;
        this.csrfRepository = csrfRepository;
    }

    // Serializing login and credential-changing transactions prevents re-registering an old session
    // after the password change or withdrawal has committed.
    public synchronized SessionResponse login(String loginId, String password,
                                               HttpServletRequest request, HttpServletResponse response) {
        HttpSession previous = request.getSession(false);
        if (previous != null && previous.getAttribute(SESSION_BINDING) instanceof SessionBinding) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        String trimmed = loginId.trim();
        boolean validId = trimmed.matches("[A-Za-z0-9_]{4,50}");
        String normalized = validId ? trimmed.toLowerCase(Locale.ROOT) : "\u0000invalid";
        String ip = request.getRemoteAddr();
        limits.check(normalized, ip);
        if (!validId || !validPassword(password)) {
            limits.failure(normalized, ip);
            throw invalidCredentials();
        }

        Authentication authenticated;
        try {
            authenticated = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(normalized, password));
        } catch (BadCredentialsException failure) {
            limits.failure(normalized, ip);
            throw invalidCredentials();
        }
        var member = members.findByLoginId(authenticated.getName())
                .orElseThrow(AuthSessionService::invalidCredentials);
        MemberResponse view = memberService.getMe(member.getMemberId());
        Authentication identity = UsernamePasswordAuthenticationToken.authenticated(
                member.getMemberId(), null, List.of(new SimpleGrantedAuthority("ROLE_" + view.getRole())));

        request.getSession(true);
        new ChangeSessionIdAuthenticationStrategy().onAuthentication(identity, request, response);
        csrfRepository.saveToken(null, request, response);
        HttpSession session = request.getSession();
        session.setMaxInactiveInterval(1800);
        String id = session.getId();
        long memberId = member.getMemberId();
        sessions.compute(memberId, (ignored, existing) -> {
            Map<String, HttpSession> current = existing == null ? new ConcurrentHashMap<>() : existing;
            current.put(id, session);
            return current;
        });
        session.setAttribute(SESSION_BINDING, new SessionBinding(memberId, id));
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(identity);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);
        return SessionResponse.from(view);
    }

    public boolean registered(Long memberId, HttpSession session) {
        if (session == null || memberId == null) return false;
        var memberSessions = sessions.get(memberId);
        return memberSessions != null && memberSessions.containsKey(session.getId());
    }

    public SessionResponse session(Long memberId) {
        return memberId == null ? SessionResponse.anonymous() : SessionResponse.from(memberService.getMe(memberId));
    }

    public synchronized void logout(HttpServletRequest request, HttpServletResponse response) {
        csrfRepository.saveToken(null, request, response);
        SecurityContextLogoutHandler handler = new SecurityContextLogoutHandler();
        handler.setSecurityContextRepository(contextRepository);
        handler.logout(request, response, SecurityContextHolder.getContext().getAuthentication());
        new CookieClearingLogoutHandler("JSESSIONID").logout(request, response, null);
    }

    public synchronized void mutateAndInvalidate(Long memberId, HttpServletRequest request,
                                                  HttpServletResponse response, Runnable mutation) {
        if (!registered(memberId, request.getSession(false))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED");
        }
        mutation.run();
        // The proxied service returns only after commit. Failed transactions never reach this step.
        Map<String, HttpSession> existing = sessions.remove(memberId);
        if (existing != null) {
            for (HttpSession session : existing.values()) {
                try {
                    session.invalidate();
                } catch (IllegalStateException ignored) {
                    // A concurrent timeout or logout already invalidated this session.
                }
            }
        }
        SecurityContextHolder.clearContext();
        new CookieClearingLogoutHandler("JSESSIONID").logout(request, response, null);
    }

    private static boolean validPassword(String value) {
        int length = value.codePointCount(0, value.length());
        return length >= 15 && length <= 128
                && value.codePoints().noneMatch(cp -> cp >= 0xD800 && cp <= 0xDFFF)
                && value.codePoints().anyMatch(cp -> !Character.isWhitespace(cp) && !Character.isSpaceChar(cp));
    }

    private static ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
    }

    private final class SessionBinding implements HttpSessionBindingListener {
        private final long memberId;
        private final String id;

        private SessionBinding(long memberId, String id) {
            this.memberId = memberId;
            this.id = id;
        }

        @Override
        public void valueUnbound(HttpSessionBindingEvent event) {
            sessions.computeIfPresent(memberId, (ignored, existing) -> {
                existing.remove(id);
                return existing.isEmpty() ? null : existing;
            });
        }
    }
}
