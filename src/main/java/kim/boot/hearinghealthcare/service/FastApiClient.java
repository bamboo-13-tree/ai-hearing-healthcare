package kim.boot.hearinghealthcare.service;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class FastApiClient {
    private static final String BASE = "http://127.0.0.1:8000/internal/ai/";
    private static final String ML_BASE = "http://127.0.0.1:8000/internal/ml/";
    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(3)).build();
    private final JsonMapper mapper;

    public FastApiClient(JsonMapper mapper) {
        this.mapper = mapper;
    }

    public JsonNode call(String stage, String requestId, Map<String, ?> body) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + stage))
                .timeout(Duration.ofSeconds(130)).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body))).build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int code = response.statusCode();
            if (code == 200) {
                try {
                    return mapper.readTree(response.body());
                } catch (RuntimeException exception) {
                    throw failure(HttpStatus.BAD_GATEWAY, "INVALID_AI_RESPONSE", finished(stage, requestId));
                }
            }
            if (code == 400 && response.body().contains("CONTEXT_LIMIT")) {
                throw failure(HttpStatus.BAD_REQUEST, "INVALID_VALUE", true);
            }
            boolean safe = finished(stage, requestId);
            if (code == 504) throw failure(HttpStatus.GATEWAY_TIMEOUT, "AI_TIMEOUT", safe);
            if (code == 503 || code == 429) throw failure(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE", safe);
            throw failure(HttpStatus.BAD_GATEWAY, "INVALID_AI_RESPONSE", safe);
        } catch (ConnectException exception) {
            throw failure(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE", true);
        } catch (HttpTimeoutException exception) {
            throw failure(HttpStatus.GATEWAY_TIMEOUT, "AI_TIMEOUT", finished(stage, requestId));
        } catch (IOException exception) {
            throw failure(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE", finished(stage, requestId));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw failure(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE", false);
        }
    }

    private boolean finished(String stage, String requestId) {
        return finished(BASE, stage, requestId);
    }

    public JsonNode callMl(String type, String requestId, Map<String, ?> body) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(ML_BASE + type))
                .timeout(Duration.ofSeconds(130)).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body))).build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode result;
            try {
                result = mapper.readTree(response.body());
            } catch (RuntimeException exception) {
                throw failure(HttpStatus.BAD_GATEWAY, "INVALID_ML_RESPONSE", finished(ML_BASE, type, requestId));
            }
            if (response.statusCode() == 200) return result;
            String code = result != null && result.path("detail").isString() ? result.path("detail").stringValue() : "";
            int status = response.statusCode();
            boolean safe = "ML_BUSY".equals(code) && status == 503 || finished(ML_BASE, type, requestId);
            if (status == 422 && Set.of("INSUFFICIENT_DATA", "INVALID_FEATURE", "UNSUPPORTED_CATEGORY", "PREDICTION_OUT_OF_RANGE").contains(code))
                throw failure(HttpStatus.UNPROCESSABLE_ENTITY, code, safe);
            if (status == 503 && Set.of("MODEL_NOT_READY", "MODEL_VERSION_MISMATCH", "ML_BUSY").contains(code))
                throw failure(HttpStatus.SERVICE_UNAVAILABLE, code, safe);
            if (status == 504) throw failure(HttpStatus.GATEWAY_TIMEOUT, "ML_TIMEOUT", safe);
            throw failure(HttpStatus.BAD_GATEWAY, "INVALID_ML_RESPONSE", safe);
        } catch (ConnectException exception) {
            throw failure(HttpStatus.SERVICE_UNAVAILABLE, "ML_SERVICE_UNAVAILABLE", true);
        } catch (HttpTimeoutException exception) {
            throw failure(HttpStatus.GATEWAY_TIMEOUT, "ML_TIMEOUT", finished(ML_BASE, type, requestId));
        } catch (IOException exception) {
            throw failure(HttpStatus.SERVICE_UNAVAILABLE, "ML_SERVICE_UNAVAILABLE", finished(ML_BASE, type, requestId));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw failure(HttpStatus.SERVICE_UNAVAILABLE, "ML_SERVICE_UNAVAILABLE", false);
        }
    }

    private boolean finished(String base, String stage, String requestId) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(base + "status/" + requestId + "/" + stage))
                    .timeout(Duration.ofSeconds(3)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode result = mapper.readTree(response.body());
            return response.statusCode() == 200 && requestId.equals(result.path("request_id").stringValue())
                    && "FINISHED".equals(result.path("state").stringValue());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return false;
        } catch (IOException | RuntimeException exception) {
            return false;
        }
    }

    private Failure failure(HttpStatus status, String code, boolean safe) {
        return new Failure(status, code, safe);
    }

    public static class Failure extends ResponseStatusException {
        private final boolean safeToRelease;

        Failure(HttpStatus status, String code, boolean safeToRelease) {
            super(status, code);
            this.safeToRelease = safeToRelease;
        }

        public boolean safeToRelease() {
            return safeToRelease;
        }
    }
}
