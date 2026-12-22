package kim.boot.hearinghealthcare.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.common.ApiErrorResponse;
import kim.boot.hearinghealthcare.service.MemberService;
import tools.jackson.databind.json.JsonMapper;

final class VerifiedMemberFilter extends OncePerRequestFilter {
    private final AuthSessionService sessions;
    private final MemberService members;
    private final JsonMapper mapper;

    VerifiedMemberFilter(AuthSessionService sessions, MemberService members, JsonMapper mapper) {
        this.sessions = sessions;
        this.members = members;
        this.mapper = mapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        request.removeAttribute("verifiedMemberId");
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof Long memberId) {
            if (!sessions.registered(memberId, request.getSession(false))) {
                sessions.logout(request, response);
            } else {
                try {
                    var member = members.getMe(memberId);
                    boolean roleMatches = authentication.getAuthorities().stream()
                            .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + member.getRole()));
                    if (roleMatches && sessions.registered(memberId, request.getSession(false))) {
                        request.setAttribute("verifiedMemberId", memberId);
                    } else {
                        sessions.logout(request, response);
                    }
                } catch (ResponseStatusException failure) {
                    if (failure.getStatusCode() == HttpStatus.UNAUTHORIZED || failure.getStatusCode() == HttpStatus.FORBIDDEN) {
                        sessions.logout(request, response);
                    } else {
                        writeError(response, mapper, 500, "INTERNAL_SERVER_ERROR", "서버 처리 중 오류가 발생했습니다.");
                        return;
                    }
                } catch (RuntimeException failure) {
                    writeError(response, mapper, 500, "INTERNAL_SERVER_ERROR", "서버 처리 중 오류가 발생했습니다.");
                    return;
                }
            }
        } else if (authentication != null && authentication.isAuthenticated()) {
            sessions.logout(request, response);
        }
        chain.doFilter(request, response);
    }

    static void writeError(HttpServletResponse response, JsonMapper mapper, int status,
                           String code, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        mapper.writeValue(response.getOutputStream(), new ApiErrorResponse(code, message));
    }
}
