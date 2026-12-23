package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import kim.boot.hearinghealthcare.common.ExecutionGate;
import kim.boot.hearinghealthcare.service.FastApiClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

/** Real loopback transport faults, independent of Oracle and the real Ollama service. */
class FinalTransportTests {
    private static final String KIND = "NOISE_ENVIRONMENT_CLASSIFICATION";
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final FastApiClient client = new FastApiClient(mapper);
    private final ExecutionGate gate = new ExecutionGate();

    @Test
    @EnabledIfEnvironmentVariable(named = "HEARING_TRANSPORT_CHECK", matches = "refused")
    void actualConnectionRefusedIsSafeToRelease() {
        String id = UUID.randomUUID().toString();
        gate.acquire();
        var failure = assertThrows(FastApiClient.Failure.class, () -> client.callMl(KIND, id, body(id, "normal")));
        assertEquals(503, failure.getStatusCode().value());
        assertTrue(failure.safeToRelease());
        gate.release(); gate.acquire(); gate.release();
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "HEARING_TRANSPORT_CHECK", matches = "fixture")
    void actualResponseTimeoutWithConfirmedRemoteCompletionReleasesGate() {
        String id = UUID.randomUUID().toString();
        gate.acquire();
        long start = System.nanoTime();
        var failure = assertThrows(FastApiClient.Failure.class, () -> client.callMl(KIND, id, body(id, "timeout")));
        assertEquals(504, failure.getStatusCode().value());
        assertTrue(failure.safeToRelease());
        assertTrue(Duration.ofNanos(System.nanoTime() - start).toSeconds() >= 125);
        gate.release(); gate.acquire();
        String retry = UUID.randomUUID().toString();
        assertEquals("finished", client.callMl(KIND, retry, body(retry, "normal")).path("fixture").stringValue());
        gate.release();
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "HEARING_TRANSPORT_CHECK", matches = "fixture")
    void actualInterruptedRequestKeepsGateLockedUntilRecovery() throws Exception {
        String id = UUID.randomUUID().toString();
        gate.acquire();
        AtomicReference<Throwable> outcome = new AtomicReference<>();
        Thread running = new Thread(() -> {
            try { client.callMl(KIND, id, body(id, "cancel")); }
            catch (Throwable failure) { outcome.set(failure); }
        });
        running.start();
        try {
            waitForState(id, "RUNNING");
        } finally {
            running.interrupt();
            running.join(5000);
        }
        assertFalse(running.isAlive());
        var failure = assertInstanceOf(FastApiClient.Failure.class, outcome.get());
        assertFalse(failure.safeToRelease());
        assertEquals(429, assertThrows(ResponseStatusException.class, gate::acquire).getStatusCode().value());
        waitForState(id, "FINISHED");
        // The production policy intentionally keeps the Java slot occupied when completion
        // was unknown at interruption. Remote completion alone does not reopen it.
        assertEquals(429, assertThrows(ResponseStatusException.class, gate::acquire).getStatusCode().value());
        var restartedGate = new ExecutionGate();
        restartedGate.acquire();
        String retry = UUID.randomUUID().toString();
        assertEquals("finished", client.callMl(KIND, retry, body(retry, "normal")).path("fixture").stringValue());
        restartedGate.release();
    }

    private static Map<String, ?> body(String id, String mode) {
        return Map.of("request_id", id, "input_data", Map.of("mode", mode));
    }

    private void waitForState(String id, String expected) throws Exception {
        var http = HttpClient.newHttpClient();
        long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        while (System.nanoTime() < deadline) {
            var response = http.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:8000/internal/ml/status/" + id + "/" + KIND))
                    .timeout(Duration.ofSeconds(2)).GET().build(), HttpResponse.BodyHandlers.ofString());
            if (expected.equals(mapper.readTree(response.body()).path("state").stringValue())) return;
            Thread.sleep(100);
        }
        fail("Fixture did not reach " + expected);
    }
}
