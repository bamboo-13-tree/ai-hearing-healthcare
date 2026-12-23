package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;
import java.net.*;
import java.net.http.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import kim.boot.hearinghealthcare.common.*;
import kim.boot.hearinghealthcare.controller.*;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.dto.HearingAidResponse;
import kim.boot.hearinghealthcare.dto.HearingAidSettingResponse;
import kim.boot.hearinghealthcare.dto.HearingTestResponse;
import kim.boot.hearinghealthcare.dto.HearingTestResultResponse;
import kim.boot.hearinghealthcare.dto.MlAnalysisRequest;
import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.security.*;
import kim.boot.hearinghealthcare.service.*;
import tools.jackson.databind.json.JsonMapper;

/**
 * Interactive browser test only. Real Spring Security, session and CSRF, mocked persistence,
 * no DB or production fixture. Run only when the local Vite browser check is explicitly enabled.
 */
@EnabledIfEnvironmentVariable(named = "HEARING_BROWSER_CHECK", matches = "true")
@SpringBootTest(classes = AuthBrowserFixtureTests.Fixture.class, webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {"server.address=127.0.0.1", "server.port=8088"})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@ActiveProfiles("auth-browser-fixture")
class AuthBrowserFixtureTests {
    private static final String FIXTURE_PASSWORD = "Fixture browser only 15!";
    @Autowired MemberRepository members;
    @Autowired AuthSessionService sessions;
    @Autowired JsonMapper mapper;
    @Autowired HearingAidService aiAids;
    @Autowired HearingAidSettingService aiSettings;
    @Autowired MlAnalysisSaveService mlSaves;

    @Test
    void proxyHttpClientPreservesCookiesRotatesSessionAndEnforcesCsrf() throws Exception {
        var cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).cookieHandler(cookies)
                .connectTimeout(java.time.Duration.ofSeconds(5)).build();
        var page = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:5174/"))
                .timeout(java.time.Duration.ofSeconds(10)).header("Accept", "text/html").GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, page.statusCode());
        assertTrue(page.headers().firstValue("Content-Type").orElse("").contains("text/html"));
        assertTrue(page.body().contains("id=\"root\""));
        String csrf = csrf(client);
        String before = sessionCookie(cookies);
        String loginBody = mapper.writeValueAsString(Map.of("login_id", "fixture_user", "password", FIXTURE_PASSWORD));
        var signedIn = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:5174/api/auth/login"))
                .timeout(java.time.Duration.ofSeconds(10)).header("Content-Type", "application/json")
                .header("X-CSRF-TOKEN", csrf).POST(HttpRequest.BodyPublishers.ofString(loginBody)).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, signedIn.statusCode());
        assertTrue(!before.equals(sessionCookie(cookies)), "cookie must rotate");
        String header = signedIn.headers().firstValue("Set-Cookie").orElse("");
        assertTrue(header.contains("HttpOnly"));
        assertTrue(header.toLowerCase(Locale.ROOT).contains("samesite=lax"));
        var view = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:5174/api/auth/session"))
                .timeout(java.time.Duration.ofSeconds(10)).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, view.statusCode());
        assertEquals("USER", mapper.readTree(view.body()).get("role").stringValue());
        var logout = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:5174/api/auth/logout"))
                .timeout(java.time.Duration.ofSeconds(10)).header("X-CSRF-TOKEN", csrf(client))
                .POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(204, logout.statusCode());
        var loggedOut = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:5174/api/auth/session"))
                .timeout(java.time.Duration.ofSeconds(10)).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertFalse(mapper.readTree(loggedOut.body()).get("authenticated").asBoolean());
    }

    private String csrf(HttpClient client) throws Exception {
        var response = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:5174/api/auth/csrf"))
                .timeout(java.time.Duration.ofSeconds(10)).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        return mapper.readTree(response.body()).get("csrf_token").stringValue();
    }

    private String sessionCookie(CookieManager cookies) {
        return cookies.getCookieStore().getCookies().stream().filter(cookie -> "JSESSIONID".equals(cookie.getName()))
                .map(HttpCookie::getValue).findFirst().orElseThrow();
    }

    @Test
    void actualBrowserAutomaticallySelectsSingleOwnedAidWithSessionAndCsrf() throws Exception {
        verify(aiAids, timeout(150000).atLeastOnce()).listMine(11L);
        verify(aiAids, timeout(150000).atLeastOnce()).getMine(11L, 101L);
        verify(aiSettings, timeout(150000).atLeastOnce()).list(11L, 101L);
        @SuppressWarnings("unchecked")
        Map<Long, ?> active = (Map<Long, ?>) ReflectionTestUtils.getField(sessions, "sessions");
        long deadline = System.nanoTime() + java.time.Duration.ofSeconds(90).toNanos();
        while (!active.isEmpty() && System.nanoTime() < deadline) Thread.sleep(200);
        assertTrue(active.isEmpty(), "browser session should be logged out after the AI answer");
    }

    @Test
    void actualBrowserSubmitsEducationalNoiseAndDisplaysRealModelResult() throws Exception {
        verify(mlSaves, timeout(150000)).save(eq(11L), any(), any(), anyString(), any());
        @SuppressWarnings("unchecked")
        Map<Long, ?> active = (Map<Long, ?>) ReflectionTestUtils.getField(sessions, "sessions");
        long deadline = System.nanoTime() + java.time.Duration.ofSeconds(90).toNanos();
        while (!active.isEmpty() && System.nanoTime() < deadline) Thread.sleep(200);
        assertTrue(active.isEmpty());
    }

    @Test
    void actualBrowserSubmitsThreeUnsupervisedAnalyses() throws Exception {
        for (String kind : List.of(MlAnalysisRequest.PATTERN, MlAnalysisRequest.ENVIRONMENT, MlAnalysisRequest.ABNORMAL)) {
            verify(mlSaves, timeout(150000)).save(eq(11L), argThat(request -> request.type().equals(kind)), any(), anyString(), any());
        }
        @SuppressWarnings("unchecked")
        Map<Long, ?> active = (Map<Long, ?>) ReflectionTestUtils.getField(sessions, "sessions");
        long deadline = System.nanoTime() + java.time.Duration.ofSeconds(90).toNanos();
        while (!active.isEmpty() && System.nanoTime() < deadline) Thread.sleep(200);
        assertTrue(active.isEmpty());
    }

    @Test
    void actualBrowserUsesSpringSecurityForUserAndAdminLoginAndLogout() throws Exception {
        var http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(java.time.Duration.ofSeconds(5)).build();
        var response = http.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:5174/api/products"))
                        .timeout(java.time.Duration.ofSeconds(10)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("fixture-active"));
        assertFalse(response.body().contains("fixture-inactive"));
        verify(members, timeout(90000).atLeast(2)).findByLoginId("fixture_user");
        verify(members, timeout(90000).atLeast(2)).findByLoginId("fixture_admin");
        @SuppressWarnings("unchecked")
        Map<Long, ?> active = (Map<Long, ?>) ReflectionTestUtils.getField(sessions, "sessions");
        long deadline = System.nanoTime() + java.time.Duration.ofSeconds(30).toNanos();
        while (!active.isEmpty() && System.nanoTime() < deadline) Thread.sleep(200);
        assertTrue(active.isEmpty(), "both browser sessions should be logged out");
    }

    @Configuration(proxyBeanMethods = false)
    @Profile("auth-browser-fixture")
    @EnableAutoConfiguration(excludeName = "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration")
    @Import({SecurityConfig.class, WebSecurityConfig.class, CustomUserDetailsService.class, AuthSessionService.class,
            AuthController.class, ProductController.class, MemberController.class, AiAgentController.class, MlAnalysisController.class, HearingTestController.class,
            GlobalExceptionHandler.class, JacksonConfig.class})
    static class Fixture {
        @Bean MemberRepository members(PasswordEncoder encoder) {
            MemberRepository repository = mock(MemberRepository.class);
            Member user = member(11L, "fixture_user", "USER", encoder);
            Member admin = member(12L, "fixture_admin", "ADMIN", encoder);
            for (Member row : List.of(user, admin)) {
                when(repository.findByLoginId(row.getLoginId())).thenReturn(Optional.of(row));
                when(repository.findById(row.getMemberId())).thenReturn(Optional.of(row));
            }
            return repository;
        }

        @Bean MemberService memberService() {
            MemberService service = mock(MemberService.class);
            when(service.getMe(11L)).thenReturn(new MemberResponse("11", "fixture_user", "테스트 회원", "fixture@example.test", "USER", null, null));
            when(service.getMe(12L)).thenReturn(new MemberResponse("12", "fixture_admin", "테스트 관리자", "fixture@example.test", "ADMIN", null, null));
            return service;
        }

        @Bean HearingAidService aiAids() {
            HearingAidService service = mock(HearingAidService.class);
            HearingAidResponse aid = new HearingAidResponse("101", "11", "21",
                    "fixture", "fixture-model", null, "LEFT", null, "ACTIVE", null, null);
            when(service.listMine(11L)).thenReturn(List.of(aid));
            when(service.getMine(11L, 101L)).thenReturn(aid);
            return service;
        }

        @Bean HearingAidSettingService aiSettings() {
            HearingAidSettingService service = mock(HearingAidSettingService.class);
            when(service.list(11L, 101L)).thenReturn(List.of(new HearingAidSettingResponse("201", "101",
                    java.math.BigDecimal.valueOf(3), java.math.BigDecimal.valueOf(2), "BASIC", null,
                    LocalDateTime.of(2026, 12, 22, 12, 0), null)));
            return service;
        }

        @Bean ExecutionGate executionGate() { return new ExecutionGate(); }

        @Bean HearingTestService hearingTests() {
            HearingTestService service = mock(HearingTestService.class);
            var current = new HearingTestResponse("401", "11", "ONLINE", LocalDate.of(2026,12,20), null, null, "MANUAL", null, null, null);
            var previous = new HearingTestResponse("402", "11", "ONLINE", current.testDate().minusDays(90), null, null, "MANUAL", null, null, null);
            when(service.list(11L)).thenReturn(List.of(current, previous));
            when(service.get(11L, 401L)).thenReturn(current);
            for (long id : List.of(401L, 402L)) {
                when(service.listResults(11L, id)).thenReturn(List.of(500, 1000, 2000, 4000).stream().map(hz ->
                        new HearingTestResultResponse(Long.toString(id * 10000 + hz), Long.toString(id), "LEFT", hz,
                                java.math.BigDecimal.valueOf(id == 401L ? 35 : 30), "AIR", "MEASURED", null, null)).toList());
            }
            return service;
        }

        @Bean HearingAidUsageLogRepository mlUsageLogs() {
            HearingAidUsageLogRepository repository = mock(HearingAidUsageLogRepository.class);
            List<HearingAidUsageLog> logs = new ArrayList<>();
            LocalDate date = LocalDate.of(2026,12,20);
            for (int i = 0; i <= 23; i++) {
                var log = new HearingAidUsageLog();
                ReflectionTestUtils.setField(log, "usageLogId", (long) i + 500);
                log.setHearingAidId(101L); log.setStartedAt(date.minusDays(i).atTime(i == 0 ? 13 : 8, 0));
                log.setEndedAt(log.getStartedAt().plusHours(i == 0 ? 2 : 1));
                log.setEnvironmentType(i == 0 ? "NOISY" : "QUIET"); logs.add(log);
            }
            when(repository.findByHearingAidId(101L)).thenReturn(logs);
            return repository;
        }

        @Bean AiAgentService aiAgentService(JsonMapper mapper, MemberService members,
                                            HearingAidService aiAids, HearingAidSettingService aiSettings, ExecutionGate gate) {
            return new AiAgentService(gate, new FastApiClient(mapper), mapper, members, aiAids,
                    aiSettings, mock(HearingAidUsageLogService.class),
                    mock(HearingAidStatusLogService.class), mock(HearingTestService.class),
                    mock(UserFeedbackService.class), mock(MlAnalysisService.class), mock(RecommendationService.class));
        }

        @Bean MlAnalysisSaveService mlSaves(JsonMapper mapper) {
            MlAnalysisSaveService service = mock(MlAnalysisSaveService.class);
            when(service.save(eq(11L), any(), any(), anyString(), any())).thenAnswer(invocation -> {
                MlAnalysisInputService.Snapshot snapshot = invocation.getArgument(2);
                var row = new MlAnalysisResult();
                ReflectionTestUtils.setField(row, "analysisId", 301L);
                row.setMemberId(11L); row.setAnalysisType(snapshot.type()); row.setLearningType(MlAnalysisRequest.learningType(snapshot.type()));
                row.setModelVersion(snapshot.modelVersion()); row.setDataSource(snapshot.dataSource());
                row.setInputData(mapper.writeValueAsString(snapshot.inputData()));
                row.setResultData(mapper.writeValueAsString(invocation.getArgument(4)));
                row.setAnalyzedAt(LocalDateTime.now()); row.setCreatedAt(LocalDateTime.now());
                return new MlAnalysisSaveService.Saved(row, true);
            });
            return service;
        }

        @Bean MlAnalysisService mlAnalysisService(JsonMapper mapper, MemberRepository members, HearingAidService aiAids,
                                                   HearingAidSettingService aiSettings, MlAnalysisSaveService mlSaves,
                                                   ExecutionGate gate, HearingTestService hearingTests, HearingAidUsageLogRepository mlUsageLogs) {
            var inputs = new MlAnalysisInputService(aiAids, hearingTests, aiSettings,
                    mock(HearingAidStatusLogService.class), mlUsageLogs, mapper);
            return new MlAnalysisService(members, mock(HearingAidRepository.class), mock(HearingAidSettingRepository.class),
                    mock(MlAnalysisResultRepository.class), mock(RecommendationRepository.class), mapper, inputs, mlSaves,
                    new MlResponseValidator(mapper), new FastApiClient(mapper), gate);
        }

        @Bean ProductService productService(MemberRepository members) {
            ProductRepository repository = mock(ProductRepository.class);
            Product active = product(21L, "fixture-active", "ACTIVE");
            Product inactive = product(22L, "fixture-inactive", "INACTIVE");
            when(repository.findByStatus("ACTIVE")).thenReturn(List.of(active));
            when(repository.findAll()).thenReturn(List.of(active, inactive));
            when(repository.findById(21L)).thenReturn(Optional.of(active));
            when(repository.findById(22L)).thenReturn(Optional.of(inactive));
            return new ProductService(repository, mock(HearingAidRepository.class), members);
        }

        private static Member member(Long id, String login, String role, PasswordEncoder encoder) {
            Member row = new Member();
            ReflectionTestUtils.setField(row, "memberId", id);
            row.setLoginId(login); row.setRole(role); row.setPasswordHash(encoder.encode(FIXTURE_PASSWORD));
            return row;
        }

        private static Product product(Long id, String name, String status) {
            Product row = new Product();
            ReflectionTestUtils.setField(row, "productId", id);
            row.setProductName(name); row.setManufacturer("fixture"); row.setModelName("fixture"); row.setHearingAidType("RIC");
            row.setStatus(status); row.setCreatedAt(LocalDateTime.now()); row.setUpdatedAt(LocalDateTime.now());
            return row;
        }
    }
}
