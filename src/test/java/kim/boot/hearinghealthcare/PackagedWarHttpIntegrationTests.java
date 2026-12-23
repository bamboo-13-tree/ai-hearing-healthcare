package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Tests the separately running, actual ROOT.war on external Tomcat. */
@EnabledIfEnvironmentVariable(named = "HEARING_PACKAGED_WAR_CHECK", matches = "true")
class PackagedWarHttpIntegrationTests {
    private static final String BASE = "http://127.0.0.1:8088";
    private static final String FIXTURE_PASSWORD = "Fixture packaged war 15!";
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void actualExternalWarStaticSecurityOracleAndAiMlWithRestore() throws Exception {
        String password = System.getenv("HEARING_TEST_DB_PASSWORD");
        assertTrue(password != null && !password.isBlank(), "Test Oracle password is required");
        var source = new DriverManagerDataSource("jdbc:oracle:thin:@//localhost:1521/FREEPDB1", "HEARINGHEALTHCARE_TEST", password);
        source.setDriverClassName("oracle.jdbc.OracleDriver");
        FinalOracleSnapshot.verifyStructure(source);
        var baseline = FinalOracleSnapshot.capture(source);
        var anonymous = new BrowserClient();
        String login = "war_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        assertEquals(0, fixtureMemberCount(source, login));
        try {
            var page = anonymous.raw("GET", "/", null, null, "text/html");
            assertEquals(200, page.statusCode());
            assertTrue(page.body().contains("id=\"root\""));
            assertTrue(page.headers().firstValue("Content-Type").orElse("").contains("text/html"));
            for (String route : List.of("/login", "/mypage/password", "/hearing-aids/1/settings", "/ml/hearing-pattern", "/admin/products")) {
                var forwarded = anonymous.raw("GET", route, null, null, "text/html");
                assertEquals(200, forwarded.statusCode());
                assertEquals(page.body(), forwarded.body());
            }
            var paths = Pattern.compile("(?:src|href)=\"(/assets/[^\"]+)\"").matcher(page.body());
            boolean js = false, css = false;
            while (paths.find()) {
                String path = paths.group(1);
                var asset = anonymous.raw("GET", path, null, null, "*/*");
                assertEquals(200, asset.statusCode());
                assertFalse(asset.body().isBlank());
                assertFalse(asset.body().contains("id=\"root\""));
                String contentType = asset.headers().firstValue("Content-Type").orElse("");
                if (path.endsWith(".js")) { assertTrue(contentType.contains("javascript")); js = true; }
                if (path.endsWith(".css")) { assertTrue(contentType.contains("text/css")); css = true; }
            }
            assertTrue(js && css, "Both bundled JavaScript and CSS must be served");
            assertEquals(404, anonymous.raw("GET", "/assets/missing-file.js", null, null, "*/*").statusCode());
            assertEquals(401, anonymous.get("/not-a-ui-route").status());
            assertEquals(401, anonymous.get("/api-not-a-ui-route").status());
            expect(200, anonymous.get("/api/products"));
            expect(401, anonymous.get("/api/members/me"));
            expect(403, anonymous.send("POST", "/api/members", Map.of(), null));

            Reply signup = anonymous.mutate("POST", "/api/members", Map.of("login_id", login,
                    "member_name", "Packaged fixture", "email", login + "@example.test",
                    "password", FIXTURE_PASSWORD, "password_confirm", FIXTURE_PASSWORD));
            expect(201, signup);
            String memberId = signup.body().path("member_id").stringValue();
            assertNotNull(memberId);
            assertEquals(1, fixtureMemberCount(source, login));
            String preLogin = anonymous.cookie();
            Reply session = anonymous.login(login);
            expect(200, session);
            assertNotEquals(preLogin, anonymous.cookie());
            assertEquals("USER", session.body().path("role").stringValue());
            assertTrue(session.headers().firstValue("Set-Cookie").orElse("").contains("HttpOnly"));
            expect(200, anonymous.get("/api/members/me"));
            Reply device = anonymous.mutate("POST", "/api/hearing-aids", Map.of("manufacturer", "DEMO", "model_name", "A",
                    "ear_side", "LEFT", "nickname", "Packaged fixture"));
            expect(201, device);
            String aid = device.body().path("hearing_aid_id").stringValue();
            expect(200, anonymous.get("/api/hearing-aids/" + aid));
            expect(200, anonymous.mutate("PATCH", "/api/hearing-aids/" + aid, Map.of("nickname", "Packaged changed")));
            assertEquals("Packaged changed", anonymous.get("/api/hearing-aids/" + aid).body().path("nickname").stringValue());
            expect(403, anonymous.mutate("POST", "/api/products", Map.of()));

            var input = Map.of("analysis_type", "NOISE_ENVIRONMENT_CLASSIFICATION", "noise_level_db", 62.4);
            Reply analysis = anonymous.mutate("POST", "/api/ml/analyses", input);
            expect(201, analysis);
            String analysisId = analysis.body().path("analysis_id").stringValue();
            assertTrue(analysis.body().path("result_data").path("educational_model").asBoolean());
            expect(200, anonymous.get("/api/ml/analyses/" + analysisId));
            Reply duplicate = anonymous.mutate("POST", "/api/ml/analyses", input);
            expect(200, duplicate);
            assertEquals(analysisId, duplicate.body().path("analysis_id").stringValue());

            Reply answer = anonymous.mutate("POST", "/api/ai/chat", Map.of("question", "List my hearing aids including manufacturer and model"));
            expect(200, answer);
            String text = answer.body().path("answer").stringValue();
            assertNotNull(text);
            assertTrue(text.matches("(?s).*[가-힣]{2,}.*"));
            assertTrue(text.contains("DEMO") || text.contains("Packaged changed"), "Answer must include fixture evidence");
            expect(204, anonymous.mutate("POST", "/api/auth/logout", null));
            expect(401, anonymous.get("/api/hearing-aids"));
            expect(200, anonymous.login(login));
            expect(204, anonymous.mutate("DELETE", "/api/members/me", null));
            expect(401, anonymous.get("/api/members/me"));
            assertEquals(0, fixtureMemberCount(source, login));
        } finally {
            // Only the generated, initially absent fixture account can be cleaned up.
            if (fixtureMemberCount(source, login) != 0) {
                var recovery = new BrowserClient();
                expect(200, recovery.login(login));
                expect(204, recovery.mutate("DELETE", "/api/members/me", null));
            }
            assertEquals(0, fixtureMemberCount(source, login));
            FinalOracleSnapshot.assertRestored(baseline, FinalOracleSnapshot.capture(source), "packaged_war_cleanup");
        }
    }

    private static long fixtureMemberCount(DriverManagerDataSource source, String login) throws Exception {
        try (var connection = source.getConnection()) {
            FinalOracleSnapshot.guard(connection);
            try (var statement = connection.prepareStatement("SELECT COUNT(*) FROM MEMBERS WHERE LOGIN_ID=?")) {
                statement.setString(1, login);
                try (var rows = statement.executeQuery()) {
                    assertTrue(rows.next());
                    return rows.getLong(1);
                }
            }
        }
    }

    private static void expect(int status, Reply reply) {
        assertEquals(status, reply.status());
    }

    private record Reply(int status, JsonNode body, java.net.http.HttpHeaders headers) {}

    private final class BrowserClient {
        private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                .cookieHandler(cookies).connectTimeout(Duration.ofSeconds(5)).build();

        HttpResponse<String> raw(String method, String path, Object body, String csrf, String accept) throws Exception {
            var request = HttpRequest.newBuilder(URI.create(BASE + path)).timeout(Duration.ofSeconds(280)).header("Accept", accept);
            if (csrf != null) request.header("X-CSRF-TOKEN", csrf);
            if (body != null) request.header("Content-Type", "application/json");
            request.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
            long start = System.nanoTime();
            var response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (path.startsWith("/api/") && !path.contains("/auth/csrf")) {
                System.out.printf(java.util.Locale.ROOT, "WAR_HTTP %s %s status=%d ms=%.3f%n", method,
                        path.replaceAll("/\\d+(?=/|$)", "/{id}"), response.statusCode(), (System.nanoTime() - start) / 1e6);
            }
            return response;
        }

        Reply send(String method, String path, Object body, String csrf) throws Exception {
            var response = raw(method, path, body, csrf, "application/json");
            JsonNode json = response.body().isBlank() ? null : mapper.readTree(response.body());
            return new Reply(response.statusCode(), json, response.headers());
        }

        Reply get(String path) throws Exception { return send("GET", path, null, null); }
        Reply mutate(String method, String path, Object body) throws Exception {
            Reply csrf = get("/api/auth/csrf"); expect(200, csrf);
            return send(method, path, body, csrf.body().path("csrf_token").stringValue());
        }
        Reply login(String name) throws Exception {
            return mutate("POST", "/api/auth/login", Map.of("login_id", name, "password", FIXTURE_PASSWORD));
        }
        String cookie() {
            return cookies.getCookieStore().getCookies().stream().filter(c -> "JSESSIONID".equals(c.getName())).findFirst().orElseThrow().getValue();
        }
    }
}
