package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.common.JacksonConfig;
import kim.boot.hearinghealthcare.controller.*;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.dto.MlAnalysisResponse;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.security.*;
import kim.boot.hearinghealthcare.service.*;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(controllers = {AuthController.class, MemberController.class, ProductController.class, HearingAidController.class,
        AiAgentController.class, MlAnalysisController.class})
@Import({SecurityConfig.class, WebSecurityConfig.class, CustomUserDetailsService.class, AuthSessionService.class, JacksonConfig.class})
class AuthSecurityMvcTests {
    private static final String PASSWORD = "  Fixture password 15! 🔒  ";
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;
    @Autowired JsonMapper mapper;
    @MockitoBean MemberRepository members;
    @MockitoBean MemberService memberService;
    @MockitoBean ProductService products;
    @MockitoBean HearingAidService aids;
    @MockitoBean AiAgentService agent;
    @MockitoBean MlAnalysisService ml;
    private String user;
    private String admin;

    @BeforeEach
    void fixtures() {
        String prefix = UUID.randomUUID().toString().replace("-", "");
        user = "u_" + prefix;
        admin = "a_" + prefix;
        stubMember(11L, user, "USER");
        stubMember(12L, admin, "ADMIN");
        when(products.list(nullable(Long.class))).thenReturn(List.of());
        when(aids.listMine(11L)).thenReturn(List.of());
    }

    @Test
    void publicRoutesAndMissingSessionReturnCorrectStatusesAndNoSecrets() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/api/auth/session")).andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false)).andExpect(jsonPath("$.member_id").doesNotExist());
        mvc.perform(get("/api/members/me").header("member_id", "11").header("role", "ADMIN"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verify(memberService, never()).getMe(11L);
    }

    @Test
    void packagedUiRoutesForwardOnlyToStaticIndexWithoutOpeningApi() throws Exception {
        for (String path : List.of("/", "/login", "/hearing-aids/1/settings", "/ml/hearing-pattern", "/admin/products")) {
            mvc.perform(get(path)).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
        }
        mvc.perform(get("/api/unknown")).andExpect(status().isUnauthorized());
        mvc.perform(get("/unknown-page")).andExpect(status().isUnauthorized());
        mvc.perform(get("/assets/missing-file.js")).andExpect(status().isNotFound());
    }

    @Test
    void loginRotatesSessionAndCsrfAndEnforcesRoleAndValidatedId() throws Exception {
        MockHttpSession session = preSession();
        String before = session.getId();
        String csrf = token(session);
        MvcResult login = login(session, user, PASSWORD, csrf, 200);
        assertTrue(!before.equals(session.getId()), "session ID should rotate");
        assertEquals(1800, session.getMaxInactiveInterval());
        assertFalse(login.getResponse().getContentAsString().contains("password"));
        mvc.perform(get("/api/auth/session").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.member_id").value("11")).andExpect(jsonPath("$.role").value("USER"));
        mvc.perform(get("/api/hearing-aids").session(session).header("member_id", "12"))
                .andExpect(status().isOk());
        verify(aids).listMine(11L);
        mvc.perform(post("/api/products").session(session).header("X-CSRF-TOKEN", token(session))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(post("/api/auth/logout").session(session).header("X-CSRF-TOKEN", csrf))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("INVALID_CSRF_TOKEN"));
        mvc.perform(post("/api/auth/logout").session(session).header("X-CSRF-TOKEN", token(session)))
                .andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
    }

    @Test
    void wrongAndUnknownCredentialsAreEqualAndMissingOrForgedCsrfCannotLogin() throws Exception {
        MockHttpSession session = preSession();
        mvc.perform(post("/api/auth/login").session(session).contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(user, PASSWORD)))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("INVALID_CSRF_TOKEN"));
        mvc.perform(post("/api/auth/login").session(session).header("X-CSRF-TOKEN", "forged")
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson(user, PASSWORD)))
                .andExpect(status().isForbidden());
        String csrf = token(session);
        String known = login(session, user, PASSWORD.trim(), csrf, 401).getResponse().getContentAsString();
        String unknown = login(session, user + "x", PASSWORD, csrf, 401).getResponse().getContentAsString();
        assertEquals(known, unknown);
        assertEquals("INVALID_CREDENTIALS", mapper.readTree(known).get("code").stringValue());
        mvc.perform(get("/api/auth/session").session(session)).andExpect(jsonPath("$.authenticated").value(false));
    }

    @Test
    void adminCanReadPublicCatalogButCannotAccessUserHealthOrWithdraw() throws Exception {
        MockHttpSession session = authenticated(admin);
        mvc.perform(get("/api/products").session(session)).andExpect(status().isOk());
        verify(products).list(12L);
        mvc.perform(get("/api/hearing-aids").session(session)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/members/me").session(session).header("X-CSRF-TOKEN", token(session)))
                .andExpect(status().isForbidden());
    }

    @Test
    void passwordCommitInvalidatesAllSessionsButFailurePreservesThem() throws Exception {
        MockHttpSession first = authenticated(user);
        MockHttpSession second = authenticated(user);
        String body = mapper.writeValueAsString(java.util.Map.of("current_password", PASSWORD,
                "new_password", "Fixture replacement 15!", "new_password_confirm", "Fixture replacement 15!"));
        doThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS"))
                .doNothing().when(memberService).changePassword(eq(11L), any());
        mvc.perform(patch("/api/members/me/password").session(first).header("X-CSRF-TOKEN", token(first))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isUnauthorized());
        assertFalse(first.isInvalid()); assertFalse(second.isInvalid());
        mvc.perform(patch("/api/members/me/password").session(first).header("X-CSRF-TOKEN", token(first))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isNoContent());
        assertTrue(first.isInvalid()); assertTrue(second.isInvalid());
    }

    @Test
    void withdrawalCommitInvalidatesAllSessionsAndRejectsCsrfMismatch() throws Exception {
        MockHttpSession first = authenticated(user);
        MockHttpSession second = authenticated(user);
        mvc.perform(delete("/api/members/me").session(first).header("X-CSRF-TOKEN", token(second)))
                .andExpect(status().isForbidden());
        verify(memberService, never()).withdraw(anyLong());
        mvc.perform(delete("/api/members/me").session(first).header("X-CSRF-TOKEN", token(first)))
                .andExpect(status().isNoContent());
        verify(memberService).withdraw(11L);
        assertTrue(first.isInvalid()); assertTrue(second.isInvalid());
    }

    @Test
    void aiEndpointRequiresUserSessionCsrfAndStrictQuestionBody() throws Exception {
        MockHttpSession guest = preSession();
        MockHttpSession member = authenticated(user);
        MockHttpSession administrator = authenticated(admin);
        String question = "{\"question\":\"fixture\"}";
        mvc.perform(post("/api/ai/chat").session(guest).header("X-CSRF-TOKEN", token(guest))
                .contentType(MediaType.APPLICATION_JSON).content(question)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/ai/chat").session(administrator).header("X-CSRF-TOKEN", token(administrator))
                .contentType(MediaType.APPLICATION_JSON).content(question)).andExpect(status().isForbidden());
        mvc.perform(post("/api/ai/chat").session(member)
                .contentType(MediaType.APPLICATION_JSON).content(question)).andExpect(status().isForbidden());
        for (String invalid : List.of("{}", "{\"question\":null}", "{\"question\":42}",
                "{\"question\":\" \"}", "{\"question\":\"fixture\",\"member_id\":\"12\"}")) {
            mvc.perform(post("/api/ai/chat").session(member).header("X-CSRF-TOKEN", token(member))
                    .contentType(MediaType.APPLICATION_JSON).content(invalid)).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(agent);
        when(agent.chat(11L, "fixture")).thenReturn("fixture answer");
        mvc.perform(post("/api/ai/chat").session(member).header("X-CSRF-TOKEN", token(member))
                .header("member_id", "12").contentType(MediaType.APPLICATION_JSON).content(question))
                .andExpect(status().isOk()).andExpect(jsonPath("$.answer").value("fixture answer"));
        verify(agent).chat(11L, "fixture");
    }

    @Test
    void mlEndpointRequiresUserSessionCsrfAndValidatedInput() throws Exception {
        MockHttpSession guest = preSession();
        MockHttpSession member = authenticated(user);
        MockHttpSession administrator = authenticated(admin);
        String input = "{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62.4}";
        mvc.perform(post("/api/ml/analyses").session(guest).header("X-CSRF-TOKEN", token(guest))
                .contentType(MediaType.APPLICATION_JSON).content(input)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/ml/analyses").session(administrator).header("X-CSRF-TOKEN", token(administrator))
                .contentType(MediaType.APPLICATION_JSON).content(input)).andExpect(status().isForbidden());
        mvc.perform(post("/api/ml/analyses").session(member).contentType(MediaType.APPLICATION_JSON).content(input))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/ml/analyses").session(member).header("X-CSRF-TOKEN", token(member))
                .contentType(MediaType.APPLICATION_JSON).content("{\"analysis_type\":\"NOISE_ENVIRONMENT_CLASSIFICATION\",\"noise_level_db\":62.4,\"member_id\":\"12\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(ml);
        var response = new MlAnalysisResponse("123", null, "NOISE_ENVIRONMENT_CLASSIFICATION", "SUPERVISED",
                "noise-environment-v1.0.0", null, null, mapper.createObjectNode(),
                mapper.createObjectNode().put("educational_model", true), "SYNTHETIC", null, null);
        when(ml.analyze(eq(11L), any())).thenReturn(new MlAnalysisService.AnalysisOutcome(response, true));
        mvc.perform(post("/api/ml/analyses").session(member).header("X-CSRF-TOKEN", token(member))
                .header("member_id", "12").contentType(MediaType.APPLICATION_JSON).content(input))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.analysis_id").value("123"));
        verify(ml).analyze(eq(11L), any());
    }

    private void stubMember(long id, String login, String role) {
        Member row = new Member();
        ReflectionTestUtils.setField(row, "memberId", id);
        row.setLoginId(login); row.setRole(role); row.setPasswordHash(encoder.encode(PASSWORD));
        when(members.findByLoginId(login)).thenReturn(Optional.of(row));
        when(memberService.getMe(id)).thenReturn(new MemberResponse(String.valueOf(id), login, "fixture", "fixture@example.test", role, null, null));
    }

    private MockHttpSession preSession() throws Exception {
        var result = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private String token(MockHttpSession session) throws Exception {
        var result = mvc.perform(get("/api/auth/csrf").session(session)).andExpect(status().isOk()).andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).get("csrf_token").stringValue();
    }

    private MockHttpSession authenticated(String id) throws Exception {
        MockHttpSession session = preSession();
        login(session, id, PASSWORD, token(session), 200);
        return session;
    }

    private MvcResult login(MockHttpSession session, String id, String password, String csrf, int expected) throws Exception {
        return mvc.perform(post("/api/auth/login").session(session).header("X-CSRF-TOKEN", csrf)
                        .with(request -> {
                            request.setRequestedSessionId(session.getId());
                            request.setRequestedSessionIdValid(true);
                            return request;
                        })
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson(id, password)))
                .andExpect(status().is(expected)).andReturn();
    }

    private String loginJson(String id, String password) {
        return mapper.writeValueAsString(java.util.Map.of("login_id", id, "password", password));
    }
}
