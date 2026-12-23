package kim.boot.hearinghealthcare.common;

import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ExecutionGate {
    private final AtomicBoolean occupied = new AtomicBoolean();

    public void acquire() {
        if (!occupied.compareAndSet(false, true)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "TOO_MANY_REQUESTS");
        }
    }

    public void release() {
        occupied.set(false);
    }
}
