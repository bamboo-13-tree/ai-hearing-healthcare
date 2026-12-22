package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;

import java.net.*;
import java.net.http.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import javax.sql.DataSource;
import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.util.ReflectionTestUtils;

import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.security.AuthSessionService;
import kim.boot.hearinghealthcare.service.MemberService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, properties = {
        "server.address=127.0.0.1", "server.port=8088", "spring.jpa.hibernate.ddl-auto=validate",
        "spring.sql.init.mode=never", "spring.jpa.open-in-view=false",
        "spring.datasource.hikari.connection-timeout=5000"})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AuthOracleHttpIntegrationTests {
    private static final String SCHEMA = "HEARINGHEALTHCARE_TEST";
    private static final String PASSWORD = "  Fixture Oracle password 15! 🔒  ";
    private static final String NEW_PASSWORD = "Fixture changed password 15! 🎧";
    private static final String PROXY = "http://127.0.0.1:5174";
    private static final String DIRECT = "http://127.0.0.1:8088";
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        String password = System.getenv("HEARING_TEST_DB_PASSWORD");
        if (password == null || password.isBlank()) throw new IllegalStateException("HEARING_TEST_DB_PASSWORD must be set for test-only Oracle");
        registry.add("spring.datasource.url", () -> "jdbc:oracle:thin:@//localhost:1521/FREEPDB1");
        registry.add("spring.datasource.username", () -> SCHEMA);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.datasource.driver-class-name", () -> "oracle.jdbc.OracleDriver");
    }

    @Autowired DataSource source;
    @Autowired JsonMapper mapper;
    @Autowired PasswordEncoder encoder;
    @Autowired AuthSessionService sessions;
    @Autowired MemberService memberService;
    @Autowired MemberRepository members;
    @Autowired ProductRepository products;
    @Autowired NoticeRepository notices;
    @Autowired FaqRepository faqs;
    @Autowired CompanyInfoRepository companies;
    @Autowired HearingAidRepository aids;
    @Autowired HearingAidSettingRepository settings;
    @Autowired HearingAidUsageLogRepository usages;
    @Autowired HearingAidStatusLogRepository statuses;
    @Autowired HearingTestRepository tests;
    @Autowired HearingTestResultRepository results;
    @Autowired UserFeedbackRepository feedbacks;
    @Autowired InquiryRepository inquiries;
    @Autowired InquiryAnswerRepository answers;
    @Autowired MlAnalysisResultRepository analyses;
    @Autowired RecommendationRepository recommendations;

    private List<Long> baseline;
    private String prefix;
    private final List<String> logins = new ArrayList<>();
    private final List<FixtureRow> fixtureRows = new ArrayList<>();

    @BeforeEach
    void guard() throws Exception {
        try (var connection = source.getConnection();
             var statement = connection.prepareStatement("SELECT USER, SYS_CONTEXT('USERENV','CURRENT_SCHEMA'), SYS_CONTEXT('USERENV','CON_NAME') FROM DUAL");
             var row = statement.executeQuery()) {
            assertTrue(row.next());
            assertEquals(SCHEMA, row.getString(1));
            assertEquals(SCHEMA, row.getString(2));
            assertEquals("FREEPDB1", row.getString(3));
        }
        baseline = counts();
        prefix = "auth_" + UUID.randomUUID().toString().replace("-", "").substring(0, 18);
        // This intentionally verifies the actual Vite server and its proxy before any fixture DML.
        var page = client().page();
        assertEquals(200, page.statusCode());
        assertTrue(page.headers().firstValue("Content-Type").orElse("").contains("text/html"));
        assertTrue(page.body().contains("id=\"root\""));
        assertEquals(200, client().get("/products").status());
    }

    @AfterEach
    void cleanup() {
        if (baseline == null || prefix == null) return;
        for (String login : logins) {
            members.findByLoginId(login).filter(member -> "USER".equals(member.getRole()))
                    .ifPresent(member -> memberService.withdraw(member.getMemberId()));
        }
        for (String login : logins) {
            members.findByLoginId(login).filter(member -> "ADMIN".equals(member.getRole())).ifPresent(admin -> {
                long id = admin.getMemberId();
                notices.findAll().stream().filter(row -> row.getMemberId().equals(id)).forEach(row -> notices.deleteById(row.getNoticeId()));
                faqs.findAll().stream().filter(row -> row.getMemberId().equals(id)).forEach(row -> faqs.deleteById(row.getFaqId()));
                companies.findAll().stream().filter(row -> row.getMemberId().equals(id)).forEach(row -> companies.deleteById(row.getCompanyInfoId()));
                members.deleteById(id);
            });
        }
        products.findAll().stream().filter(row -> prefix.equals(row.getManufacturer()))
                .forEach(row -> products.deleteById(row.getProductId()));
        for (String login : logins) assertTrue(members.findByLoginId(login).isEmpty());
        assertTrue(products.findAll().stream().noneMatch(row -> prefix.equals(row.getManufacturer())));
        for (FixtureRow row : fixtureRows) assertFalse(row.repository().existsById(row.id()));
        assertEquals(baseline, counts());
    }

    @Test
    void realPublicAndAdminHttpCookieRotationExpiryLogoutAndLoginRate() throws Exception {
        String user = signup("user");
        String admin = admin("admin");
        BrowserClient anonymous = client();
        BrowserClient administrator = client();
        administrator.login(admin, PASSWORD);
        String active = createProduct(administrator, "ACTIVE");
        String inactive = createProduct(administrator, "INACTIVE");
        assertTrue(hasId(anonymous.get("/products").body(), "product_id", active));
        assertFalse(hasId(anonymous.get("/products").body(), "product_id", inactive));
        expect(404, anonymous.get("/products/" + inactive));
        assertTrue(hasId(administrator.get("/products").body(), "product_id", inactive));
        expect(200, administrator.get("/products/" + inactive));
        expect(200, anonymous.directGet("/products"));
        expect(401, anonymous.get("/members/me"));
        expect(403, anonymous.send("POST", "/auth/login", loginBody(user, PASSWORD), null));
        expect(403, anonymous.send("POST", "/auth/login", loginBody(user, PASSWORD), "forged"));
        String token = anonymous.csrf();
        String oldId = anonymous.cookie();
        Reply signedIn = anonymous.send("POST", "/auth/login", loginBody(user, PASSWORD), token);
        expect(200, signedIn);
        assertTrue(!Objects.equals(oldId, anonymous.cookie()), "session id must rotate");
        String cookieHeader = signedIn.headers().firstValue("Set-Cookie").orElse("");
        assertTrue(cookieHeader.contains("HttpOnly"));
        assertTrue(cookieHeader.toLowerCase(Locale.ROOT).contains("samesite=lax"));
        assertFalse(signedIn.body().has("password"));
        assertFalse(signedIn.body().has("password_hash"));
        assertEquals("USER", signedIn.body().get("role").stringValue());
        assertFalse(hasId(anonymous.get("/products").body(), "product_id", inactive));
        expect(403, anonymous.mutate("POST", "/products", Map.of()));
        expect(403, administrator.get("/hearing-aids"));
        expect(403, administrator.mutate("DELETE", "/members/me", null));
        expect(403, anonymous.send("POST", "/auth/logout", null, token));

        // The configured production timeout is 1800 seconds. Shorten only this fixture session
        // to exercise actual servlet-container expiry without waiting 30 minutes.
        long memberId = members.findByLoginId(user).orElseThrow().getMemberId();
        @SuppressWarnings("unchecked")
        Map<Long, Map<String, HttpSession>> registered =
                (Map<Long, Map<String, HttpSession>>) ReflectionTestUtils.getField(sessions, "sessions");
        HttpSession actual = registered.get(memberId).get(anonymous.cookie());
        assertNotNull(actual);
        assertEquals(1800, actual.getMaxInactiveInterval());
        actual.setMaxInactiveInterval(1);
        Thread.sleep(1300);
        expect(401, anonymous.get("/members/me"));

        BrowserClient wrong = client();
        String unknown = prefix + "_unknown";
        Reply knownFailure = wrong.mutate("POST", "/auth/login", loginBody(user, PASSWORD.trim()));
        Reply unknownFailure = wrong.mutate("POST", "/auth/login", loginBody(unknown, PASSWORD));
        expect(401, knownFailure); expect(401, unknownFailure);
        assertEquals(knownFailure.body(), unknownFailure.body());
        for (int i = 0; i < 4; i++) expect(401, wrong.mutate("POST", "/auth/login", loginBody(user, "Invalid credential 15!")));
        expect(429, wrong.mutate("POST", "/auth/login", loginBody(user, PASSWORD)));

        String adminCookie = administrator.cookie();
        expect(204, administrator.mutate("POST", "/auth/logout", null));
        expect(401, administrator.get("/members/me"));
        expect(401, client().replay("/members/me", adminCookie));
    }

    @Test
    void actualPasswordChangeAndWithdrawalInvalidateEveryOldSession() throws Exception {
        String login = signup("change");
        BrowserClient first = client(), second = client();
        first.login(login, PASSWORD); second.login(login, PASSWORD);
        String firstCookie = first.cookie(), secondCookie = second.cookie();
        String foreignToken = second.csrf();
        Map<String, String> change = Map.of("current_password", PASSWORD, "new_password", NEW_PASSWORD, "new_password_confirm", NEW_PASSWORD);
        expect(403, first.send("PATCH", "/members/me/password", change, foreignToken));
        expect(401, first.mutate("PATCH", "/members/me/password",
                Map.of("current_password", PASSWORD.trim(), "new_password", NEW_PASSWORD, "new_password_confirm", NEW_PASSWORD)));
        expect(200, first.get("/members/me")); expect(200, second.get("/members/me"));
        BrowserClient racing = client();
        CompletableFuture<Reply> competing = CompletableFuture.supplyAsync(() -> {
            try {
                return racing.mutate("POST", "/auth/login", loginBody(login, PASSWORD));
            } catch (Exception failure) {
                throw new CompletionException(failure);
            }
        });
        Reply changed;
        Reply competingResult;
        try {
            changed = first.mutate("PATCH", "/members/me/password", change);
        } finally {
            competingResult = competing.get(15, TimeUnit.SECONDS);
        }
        expect(204, changed);
        assertTrue(competingResult.status() == 200 || competingResult.status() == 401);
        if (competingResult.status() == 200) expect(401, client().replay("/members/me", racing.cookie()));
        expect(401, client().replay("/members/me", firstCookie));
        expect(401, client().replay("/members/me", secondCookie));
        var member = members.findByLoginId(login).orElseThrow();
        assertTrue(encoder.matches(NEW_PASSWORD, member.getPasswordHash()));
        assertFalse(encoder.matches(PASSWORD, member.getPasswordHash()));
        expect(401, client().mutate("POST", "/auth/login", loginBody(login, PASSWORD)));
        first.login(login, NEW_PASSWORD); second.login(login, NEW_PASSWORD);
        firstCookie = first.cookie(); secondCookie = second.cookie();
        expect(403, first.send("DELETE", "/members/me", null, second.csrf()));
        expect(204, first.mutate("DELETE", "/members/me", null));
        expect(401, client().replay("/members/me", firstCookie));
        expect(401, client().replay("/members/me", secondCookie));
        assertTrue(members.findByLoginId(login).isEmpty());
    }

    @Test
    void actualAuthenticatedCrudAcrossAllResourcesAndOwnership() throws Exception {
        String user = signup("owner"), other = signup("other"), admin = admin("crudadmin");
        BrowserClient owner = client(), stranger = client(), manager = client(), anonymous = client();
        owner.login(user, PASSWORD); stranger.login(other, PASSWORD); manager.login(admin, PASSWORD);
        String product = createProduct(manager, "ACTIVE");
        String notice = create(manager, "/notices", Map.of("title", prefix, "content", "fixture"), "notice_id");
        String faq = create(manager, "/faqs", Map.of("category", "OTHER", "question", prefix, "answer", "fixture"), "faq_id");
        String company = create(manager, "/company-info", Map.of("title", prefix, "content", "fixture"), "company_info_id");
        expect(200, anonymous.get("/notices/" + notice)); expect(200, anonymous.get("/faqs/" + faq));
        expect(200, anonymous.get("/company-info/" + company));
        expect(200, owner.get("/members/me"));
        expect(200, owner.mutate("PATCH", "/members/me", Map.of("member_name", "updated fixture")));
        String aid = create(owner, "/hearing-aids", Map.of("product_id", product, "ear_side", "LEFT"), "hearing_aid_id");
        String root = "/hearing-aids/" + aid;
        LocalDateTime base = LocalDateTime.now(ZONE).minusDays(1).truncatedTo(ChronoUnit.SECONDS);
        String setting = create(owner, root + "/settings", Map.of("volume_level", 20, "noise_reduction_level", 30,
                "setting_at", time(base)), "setting_id");
        expect(200, owner.get(root + "/settings/current"));
        String usage = create(owner, root + "/usage-logs", Map.of("setting_id", setting, "started_at", time(base.plusHours(1)),
                "ended_at", time(base.plusHours(2)), "environment_type", "QUIET", "memo", "fixture"), "usage_log_id");
        String state = create(owner, root + "/status-logs", Map.of("device_status", "ABNORMAL", "measured_at", time(base)), "status_log_id");
        String test = create(owner, "/hearing-tests", Map.of("test_type", "ONLINE", "test_date", LocalDate.now(ZONE).toString()), "hearing_test_id");
        String result = create(owner, "/hearing-tests/" + test + "/results", Map.of("ear_side", "LEFT", "frequency_hz", 1000,
                "hearing_threshold", 30, "measurement_method", "AIR"), "hearing_test_result_id");
        String feedback = create(owner, "/feedbacks", Map.of("hearing_aid_id", aid, "setting_id", setting, "usage_log_id", usage,
                "satisfaction_score", 4, "feedback_date", LocalDate.now(ZONE).toString()), "feedback_id");
        String inquiry = create(owner, "/inquiries", Map.of("category", "OTHER", "title", prefix, "content", "fixture"), "inquiry_id");
        create(manager, "/inquiries/" + inquiry + "/answer", Map.of("content", "fixture answer"), "answer_id");
        expect(200, owner.get("/inquiries/" + inquiry + "/answer"));
        expect(403, owner.mutate("PATCH", root + "/status-logs/" + state + "/verification",
                Map.of("verified_fault_status", "FAULT", "fault_verification_note", "fixture")));
        expect(200, manager.mutate("PATCH", root + "/status-logs/" + state + "/verification",
                Map.of("verified_fault_status", "FAULT", "fault_verification_note", "fixture")));
        expect(200, manager.mutate("PATCH", root + "/status-logs/" + state + "/correction", Map.of("device_status", "NORMAL")));
        for (String path : List.of(root, root + "/settings/" + setting, root + "/usage-logs/" + usage,
                root + "/status-logs/" + state, "/hearing-tests/" + test, "/hearing-tests/" + test + "/results/" + result,
                "/feedbacks/" + feedback, "/inquiries/" + inquiry)) {
            expect(200, owner.get(path)); expect(404, stranger.get(path));
        }
        expect(409, owner.mutate("DELETE", root + "/settings/" + setting, null));
        Map<String, Object> clearMemo = new HashMap<>();
        clearMemo.put("memo", null);
        expect(200, owner.mutate("PATCH", root + "/usage-logs/" + usage, clearMemo));
        assertTrue(owner.get(root + "/usage-logs/" + usage).body().get("memo").isNull());
        long memberId = members.findByLoginId(user).orElseThrow().getMemberId();
        MlAnalysisResult analysis = new MlAnalysisResult();
        analysis.setMemberId(memberId); analysis.setHearingAidId(Long.valueOf(aid)); analysis.setAnalysisType("HEARING_AID_SETTING_RECOMMENDATION");
        analysis.setLearningType("SUPERVISED"); analysis.setAnalysisKey(UUID.randomUUID().toString().replace("-", "").repeat(2));
        analysis.setModelVersion("fixture"); analysis.setInputData("{\"fixture\":1}"); analysis.setResultData("{\"fixture\":1}");
        analysis.setDataSource("SYNTHETIC"); analysis.setAnalyzedAt(base); analysis.setCreatedAt(base);
        Long analysisId = analyses.saveAndFlush(analysis).getAnalysisId();
        fixtureRows.add(new FixtureRow(analyses, analysisId));
        Recommendation recommendation = new Recommendation();
        recommendation.setAnalysisId(analysisId); recommendation.setHearingAidId(Long.valueOf(aid)); recommendation.setSettingId(Long.valueOf(setting));
        recommendation.setRecommendationKey(UUID.randomUUID().toString().replace("-", "").repeat(2));
        recommendation.setVolumeLevel(java.math.BigDecimal.TEN); recommendation.setNoiseReductionLevel(java.math.BigDecimal.TEN); recommendation.setCreatedAt(base);
        Long recommendationId = recommendations.saveAndFlush(recommendation).getRecommendationId();
        fixtureRows.add(new FixtureRow(recommendations, recommendationId));
        expect(200, owner.get("/ml/analyses/" + analysisId)); expect(404, stranger.get("/ml/analyses/" + analysisId));
        expect(200, owner.get("/recommendations/" + recommendationId)); expect(404, stranger.get("/recommendations/" + recommendationId));
        expect(204, owner.mutate("DELETE", "/ml/analyses/" + analysisId, null));
        assertFalse(recommendations.existsById(recommendationId));
        expect(204, owner.mutate("DELETE", "/members/me", null));
        assertTrue(members.findByLoginId(user).isEmpty());
        assertFalse(aids.existsById(Long.valueOf(aid)));
        assertFalse(answers.findByInquiryId(Long.valueOf(inquiry)).isPresent());
        expect(200, stranger.get("/members/me"));
        expect(200, anonymous.get("/products/" + product));
    }

    private String signup(String suffix) throws Exception {
        String login = prefix + "_" + suffix;
        logins.add(login);
        create(client(), "/members", Map.of("login_id", login, "password", PASSWORD,
                "password_confirm", PASSWORD, "member_name", "fixture", "email", login + "@example.test"), "member_id");
        return login;
    }

    private String admin(String suffix) {
        String login = prefix + "_" + suffix;
        logins.add(login);
        Member member = new Member();
        member.setLoginId(login); member.setPasswordHash(encoder.encode(PASSWORD)); member.setMemberName("fixture");
        member.setEmail(login + "@example.test"); member.setRole("ADMIN");
        member.setCreatedAt(LocalDateTime.now(ZONE)); member.setUpdatedAt(LocalDateTime.now(ZONE));
        fixtureRows.add(new FixtureRow(members, members.saveAndFlush(member).getMemberId()));
        return login;
    }

    private String createProduct(BrowserClient client, String state) throws Exception {
        return create(client, "/products", Map.of("manufacturer", prefix, "product_name", prefix + state,
                "model_name", prefix + state, "hearing_aid_type", "RIC", "status", state), "product_id");
    }

    private String create(BrowserClient client, String path, Map<String, ?> body, String id) throws Exception {
        Reply reply = client.mutate("POST", path, body);
        expect(201, reply);
        assertTrue(reply.body().get(id).isString());
        String value = reply.body().get(id).stringValue();
        JpaRepository<?, Long> repository = switch (id) {
            case "member_id" -> members;
            case "product_id" -> products;
            case "notice_id" -> notices;
            case "faq_id" -> faqs;
            case "company_info_id" -> companies;
            case "hearing_aid_id" -> aids;
            case "setting_id" -> settings;
            case "usage_log_id" -> usages;
            case "status_log_id" -> statuses;
            case "hearing_test_id" -> tests;
            case "hearing_test_result_id" -> results;
            case "feedback_id" -> feedbacks;
            case "inquiry_id" -> inquiries;
            case "answer_id" -> answers;
            default -> throw new IllegalArgumentException("Unexpected fixture ID field");
        };
        fixtureRows.add(new FixtureRow(repository, Long.valueOf(value)));
        return value;
    }

    private static boolean hasId(JsonNode body, String key, String id) {
        assertTrue(body.isArray());
        for (JsonNode row : body) if (id.equals(row.get(key).stringValue())) return true;
        return false;
    }

    private static String time(LocalDateTime value) {
        return value.format(DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss"));
    }

    private List<Long> counts() {
        return List.of(members.count(), products.count(), aids.count(), settings.count(), usages.count(),
                statuses.count(), tests.count(), results.count(), feedbacks.count(), notices.count(), faqs.count(),
                companies.count(), inquiries.count(), answers.count(), analyses.count(), recommendations.count());
    }

    private static Map<String, String> loginBody(String login, String password) {
        return Map.of("login_id", login, "password", password);
    }

    private static void expect(int status, Reply reply) {
        assertEquals(status, reply.status(), () -> "unexpected HTTP status; response code: "
                + (reply.body() != null && reply.body().has("code") ? reply.body().get("code").stringValue() : "none"));
    }

    private BrowserClient client() { return new BrowserClient(); }

    private record Reply(int status, JsonNode body, HttpHeaders headers) {}
    private record FixtureRow(JpaRepository<?, Long> repository, Long id) {}

    private final class BrowserClient {
        private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                .cookieHandler(cookies).connectTimeout(Duration.ofSeconds(5)).build();

        private HttpResponse<String> raw(String method, String url, Object body, String csrf) throws Exception {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15)).header("Accept", "application/json");
            if (csrf != null) builder.header("X-CSRF-TOKEN", csrf);
            if (body != null) builder.header("Content-Type", "application/json");
            builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
            return http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        }

        private Reply decode(HttpResponse<String> response) {
            JsonNode body = response.body().isBlank() ? null : mapper.readTree(response.body());
            return new Reply(response.statusCode(), body, response.headers());
        }

        private HttpResponse<String> page() throws Exception {
            HttpRequest request = HttpRequest.newBuilder(URI.create(PROXY + "/"))
                    .timeout(Duration.ofSeconds(15)).header("Accept", "text/html").GET().build();
            return http.send(request, HttpResponse.BodyHandlers.ofString());
        }

        private Reply send(String method, String path, Object body, String csrf) throws Exception {
            return decode(raw(method, PROXY + "/api" + path, body, csrf));
        }

        private Reply get(String path) throws Exception { return send("GET", path, null, null); }
        private Reply directGet(String path) throws Exception { return decode(raw("GET", DIRECT + "/api" + path, null, null)); }
        private Reply mutate(String method, String path, Object body) throws Exception { return send(method, path, body, csrf()); }
        private String csrf() throws Exception {
            Reply reply = get("/auth/csrf"); expect(200, reply);
            return reply.body().get("csrf_token").stringValue();
        }
        private void login(String login, String password) throws Exception { expect(200, mutate("POST", "/auth/login", loginBody(login, password))); }
        private String cookie() {
            return cookies.getCookieStore().getCookies().stream().filter(cookie -> "JSESSIONID".equals(cookie.getName()))
                    .map(HttpCookie::getValue).findFirst().orElseThrow();
        }
        private Reply replay(String path, String sessionId) throws Exception {
            HttpRequest request = HttpRequest.newBuilder(URI.create(PROXY + "/api" + path))
                    .timeout(Duration.ofSeconds(15)).header("Accept", "application/json")
                    .header("Cookie", "JSESSIONID=" + sessionId).GET().build();
            return decode(HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                    .connectTimeout(Duration.ofSeconds(5)).build().send(request, HttpResponse.BodyHandlers.ofString()));
        }
    }
}
