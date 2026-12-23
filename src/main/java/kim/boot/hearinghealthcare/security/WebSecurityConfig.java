package kim.boot.hearinghealthcare.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.function.Supplier;

import kim.boot.hearinghealthcare.service.MemberService;
import kim.boot.hearinghealthcare.common.WebMvcConfig;
import tools.jackson.databind.json.JsonMapper;

@Configuration(proxyBeanMethods = false)
public class WebSecurityConfig {
    @Bean
    AuthenticationManager authenticationManager(CustomUserDetailsService details, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(details);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    CsrfTokenRepository csrfTokenRepository() {
        return new HttpSessionCsrfTokenRepository();
    }

    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    SecurityFilterChain securityFilterChain(HttpSecurity http, AuthSessionService sessions,
                                            MemberService members, JsonMapper mapper,
                                            SecurityContextRepository contexts, CsrfTokenRepository csrfTokens)
            throws Exception {
        XorCsrfTokenRequestAttributeHandler delegate = new XorCsrfTokenRequestAttributeHandler();
        CsrfTokenRequestHandler csrfHandler = new CsrfTokenRequestHandler() {
            @Override
            public void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> token) {
                delegate.handle(request, response, token);
            }

            @Override
            public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken token) {
                return request.getHeader(token.getHeaderName()) == null ? null : delegate.resolveCsrfTokenValue(request, token);
            }
        };
        http.securityContext(config -> config.securityContextRepository(contexts).requireExplicitSave(true))
                .sessionManagement(config -> config.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .csrf(config -> config.csrfTokenRepository(csrfTokens).csrfTokenRequestHandler(csrfHandler))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .exceptionHandling(config -> config
                        .authenticationEntryPoint((request, response, exception) ->
                                VerifiedMemberFilter.writeError(response, mapper, 401, "UNAUTHENTICATED", "로그인이 필요합니다."))
                        .accessDeniedHandler((request, response, exception) -> {
                            if (exception instanceof CsrfException) {
                                VerifiedMemberFilter.writeError(response, mapper, 403, "INVALID_CSRF_TOKEN", "요청 인증 정보가 올바르지 않습니다.");
                            } else {
                                VerifiedMemberFilter.writeError(response, mapper, 403, "FORBIDDEN", "해당 기능을 사용할 권한이 없습니다.");
                            }
                        }))
                .authorizeHttpRequests(config -> config
                        .requestMatchers(HttpMethod.GET, WebMvcConfig.UI_ROUTES.toArray(String[]::new)).permitAll()
                        .requestMatchers(HttpMethod.HEAD, WebMvcConfig.UI_ROUTES.toArray(String[]::new)).permitAll()
                        .requestMatchers(HttpMethod.GET, "/index.html", "/assets/**").permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/index.html", "/assets/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf", "/api/auth/session",
                                "/api/products", "/api/products/*", "/api/notices", "/api/notices/*",
                                "/api/faqs", "/api/faqs/*", "/api/company-info", "/api/company-info/*").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/members").anonymous()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/ai/chat").hasRole("USER")
                        .requestMatchers(HttpMethod.DELETE, "/api/members/me").hasRole("USER")
                        .requestMatchers("/api/members/me", "/api/members/me/email", "/api/members/me/password").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/hearing-aids/*/status-logs/*/verification",
                                "/api/hearing-aids/*/status-logs/*/correction").hasRole("ADMIN")
                        .requestMatchers("/api/hearing-aids", "/api/hearing-aids/**", "/api/hearing-tests",
                                "/api/hearing-tests/**", "/api/feedbacks", "/api/feedbacks/**", "/api/ml/analyses",
                                "/api/ml/analyses/**", "/api/recommendations", "/api/recommendations/**").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/inquiries", "/api/inquiries/*", "/api/inquiries/*/answer").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/inquiries/*/answer").hasRole("ADMIN")
                        .requestMatchers("/api/inquiries", "/api/inquiries/**").hasRole("USER")
                        .requestMatchers("/api/products", "/api/products/**", "/api/notices", "/api/notices/**",
                                "/api/faqs", "/api/faqs/**", "/api/company-info", "/api/company-info/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .addFilterAfter(new VerifiedMemberFilter(sessions, members, mapper), SecurityContextHolderFilter.class);
        return http.build();
    }
}
