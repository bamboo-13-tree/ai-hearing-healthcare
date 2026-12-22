package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.ArgumentMatchers.nullable;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.common.GlobalExceptionHandler;
import kim.boot.hearinghealthcare.controller.MemberController;
import kim.boot.hearinghealthcare.dto.MemberCreateRequest;
import kim.boot.hearinghealthcare.dto.MemberEmailPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPasswordPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.service.MemberService;
import kim.boot.hearinghealthcare.security.AuthSessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

class MemberControllerTests {

    private final MemberService memberService = mock(MemberService.class);
    private final AuthSessionService sessions = mock(AuthSessionService.class);
    private final JsonMapper jsonMapper = JsonMapper.builder()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .build();
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new MemberController(memberService, sessions))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setMessageConverters(new JacksonJsonHttpMessageConverter(jsonMapper))
            .build();

    @BeforeEach
    void delegateMemberMutation() {
        doAnswer(invocation -> {
            invocation.<Runnable>getArgument(3).run();
            return null;
        }).when(sessions).mutateAndInvalidate(nullable(Long.class), any(HttpServletRequest.class),
                any(HttpServletResponse.class), any(Runnable.class));
    }

    @Test
    void withdrawalUsesOnlyVerifiedMemberAndReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/members/me").requestAttr("verifiedMemberId", 1L))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        verify(memberService).withdraw(1L);
    }

    @Test
    void withdrawalRejectsTargetAndPasswordInputs() throws Exception {
        for (String body : new String[]{"{\"member_id\":\"2\"}", "{\"password\":\"fixture\"}", "{}"}) {
            mockMvc.perform(delete("/api/members/me").requestAttr("verifiedMemberId", 1L)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        }
        mockMvc.perform(delete("/api/members/me").requestAttr("verifiedMemberId", 1L).param("member_id", "2"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(memberService);
    }

    @Test
    void withdrawalMapsAuthenticationRoleAndConflictFailures() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"))
                .when(memberService).withdraw(null);
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN"))
                .when(memberService).withdraw(2L);
        doThrow(new ResponseStatusException(HttpStatus.CONFLICT, "RESOURCE_IN_USE"))
                .when(memberService).withdraw(3L);
        mockMvc.perform(delete("/api/members/me").header("member_id", "1"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        mockMvc.perform(delete("/api/members/me").requestAttr("verifiedMemberId", 2L))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mockMvc.perform(delete("/api/members/me").requestAttr("verifiedMemberId", 3L))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("RESOURCE_IN_USE"));
    }

    @Test
    void createsMemberWith201AndPassesParsedDtoToService() throws Exception {
        when(memberService.create(any(MemberCreateRequest.class)))
                .thenReturn(response("1", "member_01", "홍길동", "user@example.com", "USER"));

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCreateJson()))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.member_id").value("1"));

        ArgumentCaptor<MemberCreateRequest> captor =
                ArgumentCaptor.forClass(MemberCreateRequest.class);
        verify(memberService).create(captor.capture());
        assertEquals("member_01", captor.getValue().getLoginId());
        assertEquals("Valid Password 15!", captor.getValue().getPassword());
    }

    @Test
    void rejectsInvalidCreateJsonBeforeCallingService() throws Exception {
        String[] invalidInputs = {
                "{}",
                "{\"login_id\":null,\"password\":\"Valid Password 15!\","
                        + "\"password_confirm\":\"Valid Password 15!\","
                        + "\"member_name\":\"홍길동\",\"email\":\"user@example.com\"}",
                "{\"login_id\":123,\"password\":\"Valid Password 15!\","
                        + "\"password_confirm\":\"Valid Password 15!\","
                        + "\"member_name\":\"홍길동\",\"email\":\"user@example.com\"}",
                validCreateJson().substring(0, validCreateJson().length() - 1)
                        + ",\"role\":\"ADMIN\"}"
        };

        for (String input : invalidInputs) {
            mockMvc.perform(post("/api/members")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(input))
                    .andExpect(status().isBadRequest());
        }
        verify(memberService, never()).create(any(MemberCreateRequest.class));
    }

    @Test
    void mapsCreateDuplicateErrorsToConflictResponse() throws Exception {
        when(memberService.create(any(MemberCreateRequest.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT, "DUPLICATE_LOGIN_ID"))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT, "DUPLICATE_EMAIL"));

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCreateJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_LOGIN_ID"));
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCreateJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
    }

    @Test
    void getsMemberWithVerifiedIdAndMapsAuthenticationAndRoleErrors() throws Exception {
        when(memberService.getMe(1L))
                .thenReturn(response("1", "member_01", "홍길동", "user@example.com", "USER"));
        when(memberService.getMe(null)).thenThrow(new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"));
        when(memberService.getMe(2L)).thenThrow(new ResponseStatusException(
                HttpStatus.FORBIDDEN, "FORBIDDEN"));

        mockMvc.perform(get("/api/members/me").requestAttr("verifiedMemberId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member_id").value("1"));
        mockMvc.perform(get("/api/members/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        mockMvc.perform(get("/api/members/me").requestAttr("verifiedMemberId", 2L))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        verify(memberService).getMe(1L);
    }

    @Test
    void patchesNameWithVerifiedIdAndRejectsInvalidBodiesBeforeService() throws Exception {
        when(memberService.patch(
                argThat(id -> id != null && id == 1L),
                any(MemberPatchRequest.class)))
                .thenReturn(response("1", "member_01", "김 John", "user@example.com", "USER"));

        mockMvc.perform(patch("/api/members/me")
                        .requestAttr("verifiedMemberId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"member_name\":\"김 John\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member_name").value("김 John"));

        for (String input : new String[]{"{}", "{\"member_name\":null}",
                "{\"member_name\":123}"}) {
            mockMvc.perform(patch("/api/members/me")
                            .requestAttr("verifiedMemberId", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(input))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void mapsMissingAuthenticationAfterValidPatchAndDtoErrorBeforeAuthentication() throws Exception {
        when(memberService.patch(any(), any(MemberPatchRequest.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"));

        mockMvc.perform(patch("/api/members/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"member_name\":\"홍길동\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/members/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changesEmailAndMapsDuplicateAndMissingAuthentication() throws Exception {
        when(memberService.changeEmail(
                argThat(id -> id != null && id == 1L),
                any(MemberEmailPatchRequest.class)))
                .thenReturn(response("1", "member_01", "홍길동", "new@example.com", "USER"));
        when(memberService.changeEmail(
                argThat(id -> id != null && id == 2L),
                any(MemberEmailPatchRequest.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT, "DUPLICATE_EMAIL"));
        when(memberService.changeEmail(
                argThat(id -> id == null),
                any(MemberEmailPatchRequest.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"));

        mockMvc.perform(patch("/api/members/me/email")
                        .requestAttr("verifiedMemberId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@example.com"));
        mockMvc.perform(patch("/api/members/me/email")
                        .requestAttr("verifiedMemberId", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"used@example.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
        mockMvc.perform(patch("/api/members/me/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsInvalidEmailPatchAndClientSuppliedIdentityBeforeService() throws Exception {
        for (String input : new String[]{"{}", "{\"email\":null}",
                "{\"email\":true}",
                "{\"email\":\"new@example.com\",\"member_id\":\"999\"}"}) {
            mockMvc.perform(patch("/api/members/me/email")
                            .requestAttr("verifiedMemberId", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(input))
                    .andExpect(status().isBadRequest());
        }
        verify(memberService, never()).changeEmail(
                argThat(id -> id != null && id == 999L),
                any(MemberEmailPatchRequest.class));
    }

    @Test
    void serializesOnlySevenApprovedSnakeCaseResponseFields() throws Exception {
        when(memberService.getMe(1L))
                .thenReturn(response("123", "member_01", "홍길동", "user@example.com", "ADMIN"));

        mockMvc.perform(get("/api/members/me").requestAttr("verifiedMemberId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.member_id").isString())
                .andExpect(jsonPath("$.login_id").exists())
                .andExpect(jsonPath("$.member_name").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.role").exists())
                .andExpect(jsonPath("$.created_at").exists())
                .andExpect(jsonPath("$.updated_at").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.password_hash").doesNotExist());
    }

    @Test
    void rejectsMalformedJsonAndMapsPasswordEndpoint() throws Exception {
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login_id\":"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/members/me/password")
                        .requestAttr("verifiedMemberId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"current_password\":\"Current Password 15!\","
                                + "\"new_password\":\"New Password Value 15!\","
                                + "\"new_password_confirm\":\"New Password Value 15!\"}"))
                .andExpect(status().isNoContent());
        verify(memberService).changePassword(
                org.mockito.ArgumentMatchers.eq(1L), any(MemberPasswordPatchRequest.class));
    }

    private MemberResponse response(
            String memberId,
            String loginId,
            String memberName,
            String email,
            String role) {
        return new MemberResponse(
                memberId, loginId, memberName, email, role,
                LocalDateTime.of(2026, 12, 22, 10, 0),
                LocalDateTime.of(2026, 12, 22, 10, 30));
    }

    private String validCreateJson() {
        return """
                {
                  "login_id": "member_01",
                  "password": "Valid Password 15!",
                  "password_confirm": "Valid Password 15!",
                  "member_name": "홍길동",
                  "email": "user@example.com"
                }
                """;
    }
}
