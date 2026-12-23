package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;

import java.net.*;
import java.net.http.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import javax.sql.DataSource;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;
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
class UnsupervisedMlOracleHttpIntegrationTests {
    private static final String SCHEMA = "HEARINGHEALTHCARE_TEST";
    private static final String PASSWORD = "  Fixture Oracle password 15! 🔒  ";
    private static final String PROXY = "http://127.0.0.1:5174";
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
    @Autowired MlAnalysisInputService inputs;
    @Autowired MlAnalysisSaveService saves;
    @Autowired PlatformTransactionManager transactions;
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
            members.findByLoginId(login).filter(member -> "ADMIN".equals(member.getRole()))
                    .ifPresent(admin -> members.deleteById(admin.getMemberId()));
        }
        for (String login : logins) assertTrue(members.findByLoginId(login).isEmpty());
        for (FixtureRow row : fixtureRows) assertFalse(row.repository().existsById(row.id()));
        assertEquals(baseline, counts());
    }

    @Test
    void actualThreeModelsOracleViteSecurityAndRollback() throws Exception {
        String user = signup("owner"), other = signup("other"), admin = admin("admin");
        BrowserClient owner = client(), stranger = client(), manager = client(), anonymous = client();
        owner.login(user, PASSWORD); stranger.login(other, PASSWORD); manager.login(admin, PASSWORD);
        long memberId = members.findByLoginId(user).orElseThrow().getMemberId();
        String aid = create(owner, "/hearing-aids", Map.of("manufacturer", "DEMO", "model_name", "A", "ear_side", "LEFT"), "hearing_aid_id");
        String secondAid = create(owner, "/hearing-aids", Map.of("manufacturer", "DEMO", "model_name", "B", "ear_side", "RIGHT"), "hearing_aid_id");
        LocalDate day = LocalDate.now(ZONE).minusDays(1);
        for (int i = 1; i <= 23; i++) {
            var start = day.minusDays(i).atTime(8, 0);
            create(owner, "/hearing-aids/" + aid + "/usage-logs", Map.of("started_at", time(start), "ended_at", time(start.plusHours(1)), "environment_type", "QUIET"), "usage_log_id");
            if (i == 1) create(owner, "/hearing-aids/" + secondAid + "/usage-logs", Map.of("started_at", time(start), "ended_at", time(start.plusHours(1)), "environment_type", "QUIET"), "usage_log_id");
        }
        var target = day.atTime(13, 0);
        create(owner, "/hearing-aids/" + aid + "/usage-logs", Map.of("started_at", time(target), "ended_at", time(target.plusHours(2)), "environment_type", "NOISY"), "usage_log_id");
        String current = create(owner, "/hearing-tests", Map.of("test_type", "ONLINE", "test_date", day.toString()), "hearing_test_id");
        String previous = create(owner, "/hearing-tests", Map.of("test_type", "ONLINE", "test_date", day.minusDays(90).toString()), "hearing_test_id");
        for (int hz : List.of(500, 1000, 2000, 4000)) {
            create(owner, "/hearing-tests/" + current + "/results", Map.of("ear_side", "LEFT", "frequency_hz", hz, "hearing_threshold", 35, "measurement_method", "AIR"), "hearing_test_result_id");
            create(owner, "/hearing-tests/" + previous + "/results", Map.of("ear_side", "LEFT", "frequency_hz", hz, "hearing_threshold", 30, "measurement_method", "AIR"), "hearing_test_result_id");
        }
        String endpoint = "/ml/analyses";
        Map<String, ?> pattern = Map.of("analysis_type", "HEARING_CHANGE_PATTERN", "hearing_test_id", current, "ear_side", "LEFT");
        Map<String, ?> env = Map.of("analysis_type", "USER_ENVIRONMENT_ANALYSIS", "reference_date", day.toString());
        Map<String, ?> abnormal = Map.of("analysis_type", "ABNORMAL_USAGE_PATTERN", "target_date", day.toString());
        Map<String, ?> supervised = Map.of("analysis_type", "NOISE_ENVIRONMENT_CLASSIFICATION", "noise_level_db", 62.4);
        expect(401, anonymous.mutate("POST", endpoint, pattern));
        expect(403, manager.mutate("POST", endpoint, env));
        expect(403, owner.send("POST", endpoint, abnormal, null));
        expect(404, stranger.mutate("POST", endpoint, pattern));
        expect(422, stranger.mutate("POST", endpoint, env));
        expect(422, stranger.mutate("POST", endpoint, abnormal));
        expect(400, owner.mutate("POST", endpoint, Map.of("analysis_type", "ABNORMAL_USAGE_PATTERN", "target_date", day.plusDays(1).toString())));
        expect(422, owner.mutate("POST", endpoint, Map.of("analysis_type", "HEARING_CHANGE_PATTERN", "hearing_test_id", previous, "ear_side", "LEFT")));
        assertTrue(analyses.findByMemberId(memberId).isEmpty());
        long recCount = recommendations.count();
        List<String> ids = new ArrayList<>();
        for (Map<String, ?> body : List.of(pattern, supervised, env, abnormal)) {
            Reply reply = owner.mutate("POST", endpoint, body); expect(201, reply);
            String id = reply.body().get("analysis_id").stringValue(); ids.add(id);
            fixtureRows.add(new FixtureRow(analyses, Long.valueOf(id)));
            var row = analyses.findById(Long.valueOf(id)).orElseThrow();
            assertEquals(memberId, row.getMemberId());
            assertEquals(body.get("analysis_type"), row.getAnalysisType());
            assertEquals(body == supervised ? "SUPERVISED" : "UNSUPERVISED", row.getLearningType());
            assertEquals(body == supervised ? "SYNTHETIC" : "MEMBER_RECORD", row.getDataSource());
            assertNull(row.getHearingAidId());
            assertTrue(row.getAnalysisKey().matches("[0-9a-f]{64}"));
            assertTrue(reply.body().get("result_data").get("educational_model").asBoolean());
            assertTrue(recommendations.findByAnalysisId(Long.valueOf(id)).isEmpty());
            expect(200, owner.get(endpoint + "/" + id)); expect(404, stranger.get(endpoint + "/" + id));
        }
        var patternFeatures = mapper.readTree(analyses.findById(Long.valueOf(ids.get(0))).orElseThrow().getInputData()).get("features");
        assertEquals(90, patternFeatures.get("elapsed_days").intValue());
        assertEquals(5, patternFeatures.get("change_4000_db").intValue());
        var envFeatures = mapper.readTree(analyses.findById(Long.valueOf(ids.get(2))).orElseThrow().getInputData()).get("features");
        assertEquals(60, envFeatures.get("avg_daily_usage_minutes").intValue());
        assertEquals(1, envFeatures.get("quiet_usage_ratio").intValue());
        var abnormalRow = analyses.findById(Long.valueOf(ids.get(3))).orElseThrow();
        var abnormalFeatures = mapper.readTree(abnormalRow.getInputData()).get("features");
        assertEquals(60, abnormalFeatures.get("usage_minutes_delta").intValue());
        assertEquals(0, abnormalFeatures.get("session_count_delta").intValue());
        assertEquals(-1, abnormalFeatures.get("morning_ratio_delta").intValue());
        assertEquals(1, abnormalFeatures.get("afternoon_ratio_delta").intValue());
        assertTrue(mapper.readTree(abnormalRow.getResultData()).get("is_anomaly").isBoolean());
        clearInvocations(fastApi);
        int index = 0;
        for (Map<String, ?> body : List.of(pattern, supervised, env, abnormal)) {
            Reply reply = owner.mutate("POST", endpoint, body); expect(200, reply);
            assertEquals(ids.get(index++), reply.body().get("analysis_id").stringValue());
        }
        verify(fastApi, never()).callMl(anyString(), anyString(), anyMap());
        assertEquals(4, analyses.findByMemberId(memberId).size()); assertEquals(recCount, recommendations.count());
        var request = kim.boot.hearinghealthcare.dto.MlAnalysisRequest.fromJson(mapper.valueToTree(Map.of("analysis_type", "USER_ENVIRONMENT_ANALYSIS", "reference_date", day.minusDays(1).toString())));
        var snapshot = inputs.prepare(memberId, request); String key = snapshot.key(memberId, mapper);
        List<Long> before = counts();
        new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
            var saved = saves.save(memberId, request, snapshot, key, mapper.createObjectNode().put("cluster_id", 0).put("cluster_summary", "교육용 rollback fixture"));
            assertTrue(saved.created()); assertTrue(analyses.findByAnalysisKey(key).isPresent());
            transaction.setRollbackOnly();
        });
        assertTrue(analyses.findByAnalysisKey(key).isEmpty()); assertEquals(before, counts());
        clearInvocations(fastApi, analysisService);
        CompletableFuture<Reply> ai = CompletableFuture.supplyAsync(() -> {
            try { return owner.mutate("POST", "/ai/chat", Map.of("question", "List my ML analysis results")); }
            catch (Exception failure) { throw new CompletionException(failure); }
        });
        try {
            verify(fastApi, timeout(15000)).call(eq("action"), anyString(), anyMap());
            expect(429, stranger.mutate("POST", endpoint, supervised));
        } finally {
            expect(200, ai.get(270, TimeUnit.SECONDS));
        }
        verify(analysisService).list(memberId, null);
        expect(200, owner.get("/recommendations"));
        clearInvocations(recommendationService);
        Reply recommendation = owner.mutate("POST", "/ai/chat", Map.of("question", "List my recommendations"));
        expect(200, recommendation);
        verify(recommendationService, atLeastOnce()).list(memberId, null);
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

    private String create(BrowserClient client, String path, Map<String, ?> body, String id) throws Exception {
        Reply reply = client.mutate("POST", path, body);
        expect(201, reply);
        assertTrue(reply.body().get(id).isString());
        String value = reply.body().get(id).stringValue();
        JpaRepository<?, Long> repository = switch (id) {
            case "member_id" -> members;
            case "hearing_aid_id" -> aids;
            case "usage_log_id" -> usages;
            case "hearing_test_id" -> tests;
            case "hearing_test_result_id" -> results;
            default -> throw new IllegalArgumentException("Unexpected fixture ID field");
        };
        fixtureRows.add(new FixtureRow(repository, Long.valueOf(value)));
        return value;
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
        private Reply mutate(String method, String path, Object body) throws Exception { return send(method, path, body, csrf()); }
        private String csrf() throws Exception {
            Reply reply = get("/auth/csrf"); expect(200, reply);
            return reply.body().get("csrf_token").stringValue();
        }
        private void login(String login, String password) throws Exception { expect(200, mutate("POST", "/auth/login", loginBody(login, password))); }
    }
}

