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
import kim.boot.hearinghealthcare.service.*;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import static org.mockito.Mockito.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, properties = {
        "server.address=127.0.0.1", "server.port=8088", "spring.jpa.hibernate.ddl-auto=validate",
        "spring.sql.init.mode=never", "spring.jpa.open-in-view=false",
        "spring.datasource.hikari.connection-timeout=5000"})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SupervisedMlOracleHttpIntegrationTests {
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

    @MockitoSpyBean FastApiClient fastApi;
    @MockitoSpyBean MlAnalysisService analysisService;
    @MockitoSpyBean RecommendationService recommendationService;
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
    @MockitoSpyBean RecommendationRepository recommendations;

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
        prefix = "ml_" + UUID.randomUUID().toString().replace("-", "").substring(0, 18);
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
    void actualFourModelsViteOracleAndAiWithAtomicSaveAndDuplicateReuse() throws Exception {
        String user = signup("owner"), other = signup("other"), admin = admin("admin");
        BrowserClient owner = client(), stranger = client(), manager = client(), anonymous = client();
        owner.login(user, PASSWORD); stranger.login(other, PASSWORD); manager.login(admin, PASSWORD);
        long memberId = members.findByLoginId(user).orElseThrow().getMemberId();
        String aid = create(owner, "/hearing-aids", Map.of("manufacturer", "DEMO", "model_name", "A", "ear_side", "LEFT"), "hearing_aid_id");
        String root = "/hearing-aids/" + aid;
        LocalDateTime base = LocalDateTime.now(ZONE).minusDays(3).truncatedTo(ChronoUnit.SECONDS);
        String setting = create(owner, root + "/settings", Map.of("volume_level", 2, "noise_reduction_level", 1,
                "setting_at", time(base)), "setting_id");
        String usage = create(owner, root + "/usage-logs", Map.of("setting_id", setting, "started_at", time(base.plusHours(1)),
                "ended_at", time(base.plusHours(2)), "environment_type", "QUIET", "noise_level", 62.4), "usage_log_id");
        create(owner, root + "/status-logs", Map.of("battery_level", 65, "device_status", "NORMAL",
                "measured_at", time(base.minusHours(24))), "status_log_id");
        for (int i = 0; i < 2; i++)
            create(owner, root + "/status-logs", Map.of("device_status", "ABNORMAL", "error_code", "E1",
                    "measured_at", time(base.minusHours(2))), "status_log_id");
        String status = create(owner, root + "/status-logs", Map.of("device_status", "ABNORMAL", "battery_level", 45,
                "measured_at", time(base)), "status_log_id");
        create(owner, root + "/status-logs", Map.of("device_status", "ABNORMAL", "error_code", "FUTURE",
                "measured_at", time(base.plusHours(1))), "status_log_id");
        String current = create(owner, "/hearing-tests", Map.of("test_type", "ONLINE",
                "test_date", LocalDate.now(ZONE).minusDays(1).toString()), "hearing_test_id");
        String previous = create(owner, "/hearing-tests", Map.of("test_type", "ONLINE",
                "test_date", LocalDate.now(ZONE).minusDays(91).toString()), "hearing_test_id");
        for (int hz : List.of(500, 1000, 2000, 4000))
            create(owner, "/hearing-tests/" + current + "/results", Map.of("ear_side", "LEFT",
                    "frequency_hz", hz, "hearing_threshold", 35, "measurement_method", "AIR"), "hearing_test_result_id");
        create(owner, "/hearing-tests/" + previous + "/results", Map.of("ear_side", "LEFT",
                "frequency_hz", 1000, "hearing_threshold", 30, "measurement_method", "AIR"), "hearing_test_result_id");
        String endpoint = "/ml/analyses";
        Map<String, ?> noise = Map.of("analysis_type", "NOISE_ENVIRONMENT_CLASSIFICATION", "noise_level_db", 62.4);
        Map<String, ?> change = Map.of("analysis_type", "HEARING_CHANGE_PREDICTION", "hearing_test_id", current,
                "ear_side", "LEFT", "frequency_hz", 1000);
        Map<String, ?> recommendation = Map.of("analysis_type", "HEARING_AID_SETTING_RECOMMENDATION", "hearing_aid_id", aid,
                "hearing_test_id", current, "environment_code", "QUIET");
        Map<String, ?> fault = Map.of("analysis_type", "HEARING_AID_ANOMALY_DETECTION", "hearing_aid_id", aid, "status_log_id", status);
        expect(401, anonymous.mutate("POST", endpoint, noise));
        expect(403, manager.mutate("POST", endpoint, noise));
        expect(403, owner.send("POST", endpoint, noise, null));
        expect(400, owner.mutate("POST", endpoint, Map.of("analysis_type", "NOISE_ENVIRONMENT_CLASSIFICATION", "noise_level_db", 141)));
        expect(422, owner.mutate("POST", endpoint, Map.of("analysis_type", "NOISE_ENVIRONMENT_CLASSIFICATION", "usage_log_id", usage)));
        expect(404, stranger.mutate("POST", endpoint, change));
        expect(404, stranger.mutate("POST", endpoint, recommendation));
        expect(404, stranger.mutate("POST", endpoint, fault));
        expect(422, owner.mutate("POST", endpoint, Map.of("analysis_type", "HEARING_CHANGE_PREDICTION",
                "hearing_test_id", previous, "ear_side", "LEFT", "frequency_hz", 1000)));
        assertTrue(analyses.findByMemberId(memberId).isEmpty());
        long recommendationBaseline = recommendations.count();
        List<String> ids = new ArrayList<>();
        for (Map<String, ?> body : List.of(noise, change, recommendation, fault)) {
            Reply reply = owner.mutate("POST", endpoint, body);
            expect(201, reply);
            String id = reply.body().get("analysis_id").stringValue();
            ids.add(id);
            fixtureRows.add(new FixtureRow(analyses, Long.valueOf(id)));
            assertTrue(reply.body().get("result_data").get("educational_model").asBoolean());
            assertEquals(body.get("analysis_type"), reply.body().get("analysis_type").stringValue());
            var persisted = analyses.findById(Long.valueOf(id)).orElseThrow();
            assertTrue(persisted.getAnalysisKey().matches("[0-9a-f]{64}"));
            assertEquals(memberId, persisted.getMemberId());
            expect(200, owner.get(endpoint + "/" + id));
            expect(404, stranger.get(endpoint + "/" + id));
        }
        assertEquals(4, analyses.findByMemberId(memberId).size());
        assertEquals("SYNTHETIC", analyses.findById(Long.valueOf(ids.get(0))).orElseThrow().getDataSource());
        assertEquals("MEMBER_RECORD", analyses.findById(Long.valueOf(ids.get(1))).orElseThrow().getDataSource());
        var changed = mapper.readTree(analyses.findById(Long.valueOf(ids.get(1))).orElseThrow().getInputData()).get("features");
        assertEquals(90, changed.get("elapsed_days").intValue());
        assertEquals(30, changed.get("previous_threshold_db").intValue());
        assertEquals(35, changed.get("current_threshold_db").intValue());
        var anomaly = mapper.readTree(analyses.findById(Long.valueOf(ids.get(3))).orElseThrow().getInputData()).get("features");
        assertEquals(1, anomaly.get("error_count").intValue());
        var rec = recommendations.findByAnalysisId(Long.valueOf(ids.get(2))).orElseThrow();
        fixtureRows.add(new FixtureRow(recommendations, rec.getRecommendationId()));
        assertEquals(Long.valueOf(setting), rec.getSettingId());
        assertEquals(Long.valueOf(aid), rec.getHearingAidId());
        assertTrue(rec.getRecommendationKey().matches("[0-9a-f]{64}"));
        assertEquals(recommendationBaseline + 1, recommendations.count());
        expect(200, owner.get("/recommendations/" + rec.getRecommendationId()));
        expect(404, stranger.get("/recommendations/" + rec.getRecommendationId()));
        assertEquals(2, settings.findById(Long.valueOf(setting)).orElseThrow().getVolumeLevel().intValue());
        clearInvocations(fastApi);
        int index = 0;
        for (Map<String, ?> body : List.of(noise, change, recommendation, fault)) {
            Reply duplicate = owner.mutate("POST", endpoint, body);
            expect(200, duplicate);
            assertEquals(ids.get(index++), duplicate.body().get("analysis_id").stringValue());
        }
        verify(fastApi, never()).callMl(anyString(), anyString(), anyMap());
        assertEquals(4, analyses.findByMemberId(memberId).size());
        assertEquals(recommendationBaseline + 1, recommendations.count());

        clearInvocations(fastApi, analysisService, recommendationService);
        CompletableFuture<Reply> ai = CompletableFuture.supplyAsync(() -> {
            try { return owner.mutate("POST", "/ai/chat", Map.of("question", "List my ML analysis results")); }
            catch (Exception failure) { throw new CompletionException(failure); }
        });
        try {
            verify(fastApi, timeout(15000)).call(eq("action"), anyString(), anyMap());
            expect(429, stranger.mutate("POST", endpoint, noise));
        } finally {
            Reply answer = ai.get(270, TimeUnit.SECONDS);
            expect(200, answer);
            assertTrue(answer.body().get("answer").stringValue().matches("(?s).*[가-힣]{2,}.*"));
        }
        verify(analysisService).list(memberId, null);
        Reply recommended = owner.mutate("POST", "/ai/chat", Map.of("question", "List my recommendations"));
        expect(200, recommended);
        assertTrue(recommended.body().get("answer").stringValue().matches("(?s).*[가-힣]{2,}.*"));
        verify(recommendationService).list(memberId, null);

        List<Long> beforeFailure = counts();
        doThrow(new org.springframework.dao.DataIntegrityViolationException("fixture recommendation failure"))
                .when(recommendations).saveAndFlush(any(Recommendation.class));
        expect(500, owner.mutate("POST", endpoint, Map.of("analysis_type", "HEARING_AID_SETTING_RECOMMENDATION",
                "hearing_aid_id", aid, "hearing_test_id", current, "environment_code", "NOISY")));
        assertEquals(beforeFailure, counts());
        assertEquals(4, analyses.findByMemberId(memberId).size());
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
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(280)).header("Accept", "application/json");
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
                    .timeout(Duration.ofSeconds(280)).header("Accept", "application/json")
                    .header("Cookie", "JSESSIONID=" + sessionId).GET().build();
            return decode(HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                    .connectTimeout(Duration.ofSeconds(5)).build().send(request, HttpResponse.BodyHandlers.ofString()));
        }
    }
}
