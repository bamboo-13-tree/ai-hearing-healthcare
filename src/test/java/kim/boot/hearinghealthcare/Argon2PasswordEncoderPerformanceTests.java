package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

class Argon2PasswordEncoderPerformanceTests {

    private static final Pattern PHC_PATTERN = Pattern.compile(
            "^\\$argon2id\\$v=(\\d+)\\$m=(\\d+),t=(\\d+),p=(\\d+)\\$([^$]+)\\$([^$]+)$");
    private static final int WARMUP_COUNT = 20;
    private static final int MEASUREMENT_COUNT = 100;
    private static final String PASSWORD = "Test-only 비밀번호 15자 이상 !Aa1 🔒";
    private static final String WRONG_PASSWORD = PASSWORD + "-wrong";

    @Test
    void verifyArgon2idFunctionAndMeasurePerformance() throws Exception {
        assertTrue(PASSWORD.codePointCount(0, PASSWORD.length()) >= 15);

        List<Candidate> candidates = List.of(
                new Candidate("A", 16, 32, 1, 19_456, 2),
                new Candidate("B", 16, 32, 1, 48_128, 1),
                new Candidate("C", 16, 32, 4, 65_536, 3));

        System.out.printf(Locale.ROOT,
                "ARGON2_ENV processors=%d maxHeapMiB=%.2f java=%s%n",
                Runtime.getRuntime().availableProcessors(),
                bytesToMiB(Runtime.getRuntime().maxMemory()),
                System.getProperty("java.version"));

        for (Candidate candidate : candidates) {
            Argon2PasswordEncoder encoder = candidate.encoder();
            verifyFunction(candidate, encoder);
            warmUp(encoder);

            ResourceSnapshot before = ResourceSnapshot.capture();
            Metrics encode = measure(MEASUREMENT_COUNT, () -> encoder.encode(PASSWORD));
            String encoded = encoder.encode(PASSWORD);
            Metrics correct = measure(MEASUREMENT_COUNT, () -> {
                assertTrue(encoder.matches(PASSWORD, encoded));
                return null;
            });
            Metrics incorrect = measure(MEASUREMENT_COUNT, () -> {
                assertFalse(encoder.matches(WRONG_PASSWORD, encoded));
                return null;
            });
            ResourceSnapshot after = ResourceSnapshot.capture();

            printMetrics(candidate.name(), "encode", encode);
            printMetrics(candidate.name(), "matches-correct", correct);
            printMetrics(candidate.name(), "matches-incorrect", incorrect);
            printResources(candidate.name(), "sequential", before, after,
                    encode.totalNanos() + correct.totalNanos() + incorrect.totalNanos());

            for (int concurrency : List.of(1, 2, 4)) {
                measureConcurrent(candidate, encoder, concurrency);
            }
        }
    }

    private void verifyFunction(Candidate candidate, Argon2PasswordEncoder encoder) {
        String first = encoder.encode(PASSWORD);
        String second = encoder.encode(PASSWORD);
        assertNotEquals(first, second);
        assertTrue(encoder.matches(PASSWORD, first));
        assertTrue(encoder.matches(PASSWORD, second));
        assertFalse(encoder.matches(WRONG_PASSWORD, first));

        verifyPasswordVariant(encoder, "한글비밀번호테스트열다섯글자이상");
        verifyPasswordVariant(encoder, "Special !@#$%^&*() Password 123");
        verifyPasswordVariant(encoder, "Emoji 🔒🎧 비밀번호 Test 123!");
        verifyPasswordVariant(encoder, "  앞뒤 공백 비밀번호 Test 123!  ");

        assertFalse(encoder.matches("앞뒤 공백 비밀번호 Test 123!", encoder.encode("  앞뒤 공백 비밀번호 Test 123!  ")));
        assertFalse(encoder.matches(PASSWORD.toLowerCase(Locale.ROOT), first));

        String maxLengthPassword = "가".repeat(127) + "🔒";
        assertEquals(128, maxLengthPassword.codePointCount(0, maxLengthPassword.length()));
        verifyPasswordVariant(encoder, maxLengthPassword);

        Matcher matcher = PHC_PATTERN.matcher(first);
        assertTrue(matcher.matches());
        assertEquals("19", matcher.group(1));
        assertEquals(candidate.memory(), Integer.parseInt(matcher.group(2)));
        assertEquals(candidate.iterations(), Integer.parseInt(matcher.group(3)));
        assertEquals(candidate.parallelism(), Integer.parseInt(matcher.group(4)));
        assertEquals(candidate.saltLength(), Base64.getDecoder().decode(matcher.group(5)).length);
        assertEquals(candidate.hashLength(), Base64.getDecoder().decode(matcher.group(6)).length);
        assertTrue(first.length() <= 255);

        System.out.printf(Locale.ROOT,
                "ARGON2_FUNCTION candidate=%s status=PASS phcLength=%d saltBytes=%d hashBytes=%d memoryKiB=%d iterations=%d parallelism=%d%n",
                candidate.name(), first.length(), candidate.saltLength(), candidate.hashLength(),
                candidate.memory(), candidate.iterations(), candidate.parallelism());
    }

    private void verifyPasswordVariant(Argon2PasswordEncoder encoder, String rawPassword) {
        String encoded = encoder.encode(rawPassword);
        assertTrue(encoder.matches(rawPassword, encoded));
    }

    private void warmUp(Argon2PasswordEncoder encoder) {
        for (int index = 0; index < WARMUP_COUNT; index++) {
            encoder.encode(PASSWORD);
        }
        String encoded = encoder.encode(PASSWORD);
        for (int index = 0; index < WARMUP_COUNT; index++) {
            assertTrue(encoder.matches(PASSWORD, encoded));
        }
        for (int index = 0; index < WARMUP_COUNT; index++) {
            assertFalse(encoder.matches(WRONG_PASSWORD, encoded));
        }
    }

    private Metrics measure(int count, Callable<?> action) throws Exception {
        long[] times = new long[count];
        int success = 0;
        for (int index = 0; index < count; index++) {
            long started = System.nanoTime();
            action.call();
            times[index] = System.nanoTime() - started;
            success++;
        }
        return Metrics.from(times, success, count - success);
    }

    private void measureConcurrent(Candidate candidate, Argon2PasswordEncoder encoder, int concurrency)
            throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(concurrency);
        List<Callable<Long>> requests = new ArrayList<>();
        for (int index = 0; index < MEASUREMENT_COUNT; index++) {
            requests.add(() -> {
                long started = System.nanoTime();
                String encoded = encoder.encode(PASSWORD);
                if (!encoder.matches(PASSWORD, encoded) || encoder.matches(WRONG_PASSWORD, encoded)) {
                    throw new AssertionError("Concurrent Argon2id verification failed");
                }
                return System.nanoTime() - started;
            });
        }

        ResourceSnapshot before = ResourceSnapshot.capture();
        long wallStarted = System.nanoTime();
        List<Future<Long>> futures;
        try {
            futures = executor.invokeAll(requests);
        }
        finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(2, TimeUnit.MINUTES));
        }
        long wallNanos = System.nanoTime() - wallStarted;
        ResourceSnapshot after = ResourceSnapshot.capture();

        long[] times = new long[futures.size()];
        int success = 0;
        int failure = 0;
        for (int index = 0; index < futures.size(); index++) {
            try {
                times[index] = futures.get(index).get();
                success++;
            }
            catch (Exception exception) {
                failure++;
            }
        }
        Metrics metrics = Metrics.from(times, success, failure);
        double throughput = success / (wallNanos / 1_000_000_000.0);
        System.out.printf(Locale.ROOT,
                "ARGON2_CONCURRENT candidate=%s concurrency=%d requests=%d success=%d failure=%d wallMs=%.3f throughputPerSec=%.3f meanMs=%.3f medianMs=%.3f p95Ms=%.3f p99Ms=%.3f maxMs=%.3f%n",
                candidate.name(), concurrency, MEASUREMENT_COUNT, success, failure,
                nanosToMillis(wallNanos), throughput, metrics.meanMillis(), metrics.medianMillis(),
                metrics.p95Millis(), metrics.p99Millis(), metrics.maxMillis());
        printResources(candidate.name(), "concurrent-" + concurrency, before, after, wallNanos);
        assertEquals(0, failure);
    }

    private void printMetrics(String candidate, String operation, Metrics metrics) {
        System.out.printf(Locale.ROOT,
                "ARGON2_METRIC candidate=%s operation=%s count=%d success=%d failure=%d totalMs=%.3f meanMs=%.3f medianMs=%.3f minMs=%.3f maxMs=%.3f p95Ms=%.3f p99Ms=%.3f%n",
                candidate, operation, metrics.count(), metrics.success(), metrics.failure(),
                nanosToMillis(metrics.totalNanos()), metrics.meanMillis(), metrics.medianMillis(),
                metrics.minMillis(), metrics.maxMillis(), metrics.p95Millis(), metrics.p99Millis());
    }

    private void printResources(String candidate, String phase, ResourceSnapshot before,
            ResourceSnapshot after, long wallNanos) {
        long processCpuNanos = Math.max(0, after.processCpuNanos() - before.processCpuNanos());
        double normalizedCpu = wallNanos == 0 ? 0
                : processCpuNanos * 100.0 / wallNanos / Runtime.getRuntime().availableProcessors();
        System.out.printf(Locale.ROOT,
                "ARGON2_RESOURCE candidate=%s phase=%s processCpuMs=%.3f normalizedProcessCpuPercent=%.3f heapUsedBeforeMiB=%.3f heapUsedAfterMiB=%.3f heapCommittedAfterMiB=%.3f systemCpuLoadBefore=%.3f systemCpuLoadAfter=%.3f freePhysicalBeforeMiB=%.3f freePhysicalAfterMiB=%.3f committedVirtualAfterMiB=%.3f gcCountDelta=%d gcTimeMsDelta=%d%n",
                candidate, phase, nanosToMillis(processCpuNanos), normalizedCpu,
                bytesToMiB(before.heapUsed()), bytesToMiB(after.heapUsed()),
                bytesToMiB(after.heapCommitted()), before.systemCpuLoad(), after.systemCpuLoad(),
                bytesToMiB(before.freePhysical()), bytesToMiB(after.freePhysical()),
                bytesToMiB(after.committedVirtual()), after.gcCount() - before.gcCount(),
                after.gcTimeMillis() - before.gcTimeMillis());
    }

    private static double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0;
    }

    private static double bytesToMiB(long bytes) {
        return bytes / 1024.0 / 1024.0;
    }

    private record Candidate(String name, int saltLength, int hashLength, int parallelism,
            int memory, int iterations) {
        Argon2PasswordEncoder encoder() {
            return new Argon2PasswordEncoder(saltLength, hashLength, parallelism, memory, iterations);
        }
    }

    private record Metrics(long[] sortedNanos, int success, int failure) {
        static Metrics from(long[] nanos, int success, int failure) {
            long[] sorted = Arrays.stream(nanos).filter(value -> value > 0).sorted().toArray();
            return new Metrics(sorted, success, failure);
        }

        int count() { return success + failure; }
        long totalNanos() { return Arrays.stream(sortedNanos).sum(); }
        double meanMillis() { return nanosToMillis(totalNanos()) / sortedNanos.length; }
        double medianMillis() { return percentileMillis(50); }
        double minMillis() { return nanosToMillis(sortedNanos[0]); }
        double maxMillis() { return nanosToMillis(sortedNanos[sortedNanos.length - 1]); }
        double p95Millis() { return percentileMillis(95); }
        double p99Millis() { return percentileMillis(99); }

        private double percentileMillis(int percentile) {
            int index = (int) Math.ceil(percentile / 100.0 * sortedNanos.length) - 1;
            return nanosToMillis(sortedNanos[Math.max(0, index)]);
        }
    }

    private record ResourceSnapshot(long processCpuNanos, long heapUsed, long heapCommitted,
            double systemCpuLoad, long freePhysical, long committedVirtual,
            long gcCount, long gcTimeMillis) {
        static ResourceSnapshot capture() {
            com.sun.management.OperatingSystemMXBean os =
                    (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
            long gcCount = ManagementFactory.getGarbageCollectorMXBeans().stream()
                    .mapToLong(GarbageCollectorMXBean::getCollectionCount).filter(value -> value >= 0).sum();
            long gcTime = ManagementFactory.getGarbageCollectorMXBeans().stream()
                    .mapToLong(GarbageCollectorMXBean::getCollectionTime).filter(value -> value >= 0).sum();
            return new ResourceSnapshot(os.getProcessCpuTime(), heap.getUsed(), heap.getCommitted(),
                    os.getCpuLoad(), os.getFreeMemorySize(), os.getCommittedVirtualMemorySize(),
                    gcCount, gcTime);
        }
    }
}
