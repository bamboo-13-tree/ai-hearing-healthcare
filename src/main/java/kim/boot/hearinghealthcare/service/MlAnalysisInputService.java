package kim.boot.hearinghealthcare.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.repository.HearingAidUsageLogRepository;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class MlAnalysisInputService {
    public static final String SCHEMA_VERSION = "2.0.0";
    public static final String DATASET_VERSION = "20261223.001";
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSSS");
    private final HearingAidService aids;
    private final HearingTestService tests;
    private final HearingAidSettingService settings;
    private final HearingAidStatusLogService statuses;
    private final HearingAidUsageLogRepository usages;
    private final JsonMapper mapper;

    public MlAnalysisInputService(HearingAidService aids, HearingTestService tests, HearingAidSettingService settings,
                                  HearingAidStatusLogService statuses, HearingAidUsageLogRepository usages, JsonMapper mapper) {
        this.aids = aids; this.tests = tests; this.settings = settings;
        this.statuses = statuses; this.usages = usages; this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Snapshot prepare(Long memberId, MlAnalysisRequest request) {
        ObjectNode features = mapper.createObjectNode();
        Map<String, Map<Long, ObjectNode>> source = new TreeMap<>();
        Long aidId = request.hearingAidId();
        Long settingId = null;
        LocalDateTime start = null, end = null;
        String dataSource = "MEMBER_RECORD";
        ObjectNode evidence = mapper.createObjectNode();
        switch (request.type()) {
            case MlAnalysisRequest.NOISE -> {
                if (request.usageLogId() != null) {
                    var log = usages.findById(request.usageLogId()).orElseThrow(MlAnalysisInputService::notFound);
                    aids.getMine(memberId, log.getHearingAidId());
                    // Existing manual usage records have no LAeq,60s dB(A) measurement evidence.
                    throw insufficient();
                }
                dataSource = "SYNTHETIC";
                number(features, "noise_level_db", request.noiseLevelDb());
            }
            case MlAnalysisRequest.CHANGE -> {
                HearingTestResponse current = tests.get(memberId, request.hearingTestId());
                HearingTestResultResponse currentResult = threshold(memberId, current, request.earSide(), request.frequencyHz());
                if (currentResult == null) throw insufficient();
                HearingTestResponse previous = null;
                HearingTestResultResponse previousResult = null;
                for (HearingTestResponse candidate : tests.list(memberId)) {
                    long days = ChronoUnit.DAYS.between(candidate.testDate(), current.testDate());
                    if (days < 30 || days > 180) continue;
                    HearingTestResultResponse result = threshold(memberId, candidate, request.earSide(), request.frequencyHz());
                    if (result != null && (previous == null || candidate.testDate().isAfter(previous.testDate())
                            || candidate.testDate().equals(previous.testDate()) && Long.parseLong(candidate.hearingTestId()) > Long.parseLong(previous.hearingTestId()))) {
                        previous = candidate; previousResult = result;
                    }
                }
                if (previous == null) throw insufficient();
                features.put("ear_side", request.earSide()).put("frequency_hz", request.frequencyHz());
                number(features, "previous_threshold_db", previousResult.hearingThreshold());
                number(features, "current_threshold_db", currentResult.hearingThreshold());
                features.put("elapsed_days", ChronoUnit.DAYS.between(previous.testDate(), current.testDate()));
                start = previous.testDate().atStartOfDay(); end = current.testDate().atStartOfDay();
                testSource(source, previous, previousResult); testSource(source, current, currentResult);
            }
            case MlAnalysisRequest.SETTING -> {
                HearingAidResponse aid = aids.getMine(memberId, aidId);
                HearingTestResponse test = tests.get(memberId, request.hearingTestId());
                String product = productCode(aid);
                if (!Set.of("LEFT", "RIGHT").contains(aid.getEarSide())) throw insufficient();
                var history = settings.list(memberId, aidId);
                if (history.isEmpty()) throw insufficient();
                HearingAidSettingResponse setting = history.get(0);
                settingId = Long.valueOf(setting.getSettingId());
                features.put("product_code", product).put("ear_side", aid.getEarSide());
                for (int frequency : List.of(500, 1000, 2000, 4000)) {
                    HearingTestResultResponse result = threshold(memberId, test, aid.getEarSide(), frequency);
                    if (result == null) throw insufficient();
                    number(features, "threshold_" + frequency + "_db", result.hearingThreshold());
                    testSource(source, test, result);
                }
                features.put("environment_code", request.environmentCode());
                features.put("current_volume_level", exactStage(setting.getVolumeLevel(), 4));
                features.put("current_noise_reduction_level", exactStage(setting.getNoiseReductionLevel(), 2));
                aidSource(source, aid, product);
                ObjectNode row = mapper.createObjectNode().put("setting_at", timestamp(setting.getSettingAt()));
                number(row, "volume_level", setting.getVolumeLevel());
                number(row, "noise_reduction_level", setting.getNoiseReductionLevel());
                add(source, "HEARING_AID_SETTINGS", settingId, row);
            }
            case MlAnalysisRequest.FAULT -> {
                HearingAidResponse aid = aids.getMine(memberId, aidId);
                HearingAidStatusLogResponse selected = statuses.get(memberId, aidId, request.statusLogId());
                if (selected.getBatteryLevel() == null) throw insufficient();
                String product = productCode(aid);
                start = selected.getMeasuredAt().minusHours(24); end = selected.getMeasuredAt();
                List<HearingAidStatusLogResponse> records = statuses.list(memberId, aidId);
                LocalDateTime boundary = start;
                HearingAidStatusLogResponse priorStatus = records.stream()
                        .filter(row -> !row.getMeasuredAt().isAfter(boundary))
                        .max(Comparator.comparing(HearingAidStatusLogResponse::getMeasuredAt)
                                .thenComparingLong(row -> Long.parseLong(row.getStatusLogId())))
                        .orElseThrow(MlAnalysisInputService::insufficient);
                statusSource(source, priorStatus);
                Set<List<String>> errors = new HashSet<>();
                boolean observed = false;
                for (HearingAidStatusLogResponse row : records) {
                    if (row.getMeasuredAt().isBefore(start) || !row.getMeasuredAt().isBefore(end)) continue;
                    observed = true;
                    if (row.getErrorCode() != null && !row.getErrorCode().isBlank())
                        errors.add(List.of(row.getMeasuredAt().toString(), row.getErrorCode()));
                    statusSource(source, row);
                }
                if (!observed) throw insufficient();
                features.put("product_code", product);
                number(features, "battery_level", selected.getBatteryLevel());
                features.put("device_status", selected.getDeviceStatus()).put("error_count", errors.size());
                aidSource(source, aid, product); statusSource(source, selected);
            }
            case MlAnalysisRequest.PATTERN -> {
                HearingTestResponse current = tests.get(memberId, request.hearingTestId());
                List<HearingTestResultResponse> currentRows = patternThresholds(memberId, current, request.earSide());
                if (currentRows.size() != 4) throw insufficient();
                HearingTestResponse previous = null;
                List<HearingTestResultResponse> previousRows = List.of();
                for (HearingTestResponse candidate : tests.list(memberId)) {
                    long days = ChronoUnit.DAYS.between(candidate.testDate(), current.testDate());
                    if (days < 30 || days > 180) continue;
                    var results = patternThresholds(memberId, candidate, request.earSide());
                    if (results.size() == 4 && (previous == null || candidate.testDate().isAfter(previous.testDate())
                            || candidate.testDate().equals(previous.testDate()) && Long.parseLong(candidate.hearingTestId()) > Long.parseLong(previous.hearingTestId()))) {
                        previous = candidate; previousRows = results;
                    }
                }
                if (previous == null) throw insufficient();
                for (int i = 0; i < 4; i++) {
                    var row = currentRows.get(i); var prior = previousRows.get(i);
                    number(features, "change_" + row.frequencyHz() + "_db", row.hearingThreshold().subtract(prior.hearingThreshold()));
                    testSource(source, current, row); testSource(source, previous, prior);
                }
                features.put("elapsed_days", ChronoUnit.DAYS.between(previous.testDate(), current.testDate()));
                evidence.put("ear_side", request.earSide());
                start = previous.testDate().atStartOfDay(); end = current.testDate().atStartOfDay();
            }
            case MlAnalysisRequest.ENVIRONMENT, MlAnalysisRequest.ABNORMAL -> {
                LocalDate date = request.date();
                boolean abnormal = request.type().equals(MlAnalysisRequest.ABNORMAL);
                start = date.minusDays(30).atStartOfDay();
                end = (abnormal ? date.plusDays(1) : date).atStartOfDay();
                List<UsageAggregation.Interval> intervals = new ArrayList<>();
                for (HearingAidResponse aid : aids.listMine(memberId)) {
                    Long id = Long.valueOf(aid.getHearingAidId());
                    for (var log : usages.findByHearingAidId(id)) {
                        if (!log.getStartedAt().isBefore(end) || !log.getEndedAt().isAfter(start)) continue;
                        intervals.add(new UsageAggregation.Interval(log.getStartedAt(), log.getEndedAt(), log.getEnvironmentType()));
                        add(source, "HEARING_AIDS", id, mapper.createObjectNode().put("member_id", memberId.toString()));
                        add(source, "HEARING_AID_USAGE_LOGS", log.getUsageLogId(), mapper.createObjectNode()
                                .put("hearing_aid_id", id.toString()).put("started_at", timestamp(log.getStartedAt()))
                                .put("ended_at", timestamp(log.getEndedAt())).put("environment_type", log.getEnvironmentType()));
                    }
                }
                var baseline = UsageAggregation.aggregate(start.toLocalDate(), date, intervals).values();
                if (baseline.size() < 21) throw insufficient();
                if (abnormal) {
                    var target = UsageAggregation.aggregate(date, date.plusDays(1), intervals).get(date);
                    if (target == null) throw insufficient();
                    abnormalFeatures(features, evidence, baseline, target, date);
                } else {
                    environmentFeatures(features, evidence, baseline, date);
                }
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
        }
        ObjectNode sources = mapper.createObjectNode();
        for (var table : source.entrySet()) {
            var rows = sources.putArray(table.getKey());
            for (ObjectNode row : table.getValue().values()) rows.add(row);
        }
        ObjectNode inputData = mapper.createObjectNode().put("feature_schema_version", SCHEMA_VERSION)
                .put("dataset_version", DATASET_VERSION).put("data_source", dataSource);
        if (MlAnalysisRequest.NOISE.equals(request.type())) inputData.put("duration_seconds", 60);
        if (!evidence.isEmpty()) inputData.set("evidence", evidence);
        var order = inputData.putArray("feature_order");
        for (String key : features.propertyNames()) order.add(key);
        inputData.set("features", features);
        inputData.set("source_records", sources);
        return new Snapshot(aidId, settingId, request.type(), request.modelVersion(), dataSource,
                start, end, features, sources, inputData);
    }

    private List<HearingTestResultResponse> patternThresholds(Long memberId, HearingTestResponse test, String ear) {
        List<HearingTestResultResponse> results = new ArrayList<>();
        for (int frequency : List.of(500, 1000, 2000, 4000)) {
            var row = threshold(memberId, test, ear, frequency);
            if (row == null) return List.of();
            results.add(row);
        }
        return results;
    }

    private void environmentFeatures(ObjectNode features, ObjectNode evidence, Collection<UsageAggregation.Day> days, LocalDate date) {
        long total = days.stream().mapToLong(UsageAggregation.Day::micros).sum();
        long known = days.stream().mapToLong(UsageAggregation.Day::knownMicros).sum();
        if (known < 3_600_000_000L || known * 5 < total * 4) throw insufficient();
        number(features, "avg_daily_usage_minutes", ratio(total, 60_000_000L * days.size()));
        for (String code : UsageAggregation.ENVIRONMENTS) {
            long duration = days.stream().mapToLong(day -> day.environments().getOrDefault(code, 0L)).sum();
            number(features, code.toLowerCase(Locale.ROOT) + "_usage_ratio", ratio(duration, known));
        }
        evidence.put("reference_date", date.toString()).put("observation_days", days.size());
        number(evidence, "known_environment_minutes", ratio(known, 60_000_000));
        number(evidence, "known_environment_ratio", ratio(known, total));
    }

    private void abnormalFeatures(ObjectNode features, ObjectNode evidence, Collection<UsageAggregation.Day> days,
                                  UsageAggregation.Day target, LocalDate date) {
        long total = days.stream().mapToLong(UsageAggregation.Day::micros).sum();
        long sessions = days.stream().mapToLong(UsageAggregation.Day::sessions).sum();
        BigDecimal baselineMinutes = ratio(total, 60_000_000L * days.size());
        BigDecimal baselineSessions = ratio(sessions, days.size());
        number(features, "usage_minutes_delta", ratio(target.micros(), 60_000_000).subtract(baselineMinutes));
        number(features, "session_count_delta", BigDecimal.valueOf(target.sessions()).subtract(baselineSessions));
        evidence.put("target_date", date.toString()).put("baseline_days", days.size());
        number(evidence, "baseline_usage_minutes", baselineMinutes);
        number(evidence, "baseline_session_count", baselineSessions);
        for (String time : List.of("morning", "afternoon", "evening", "night")) {
            BigDecimal sum = days.stream().map(day -> ratio(day.times().getOrDefault(time, 0L), day.micros()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal mean = sum.divide(BigDecimal.valueOf(days.size()), 12, RoundingMode.HALF_UP);
            number(features, time + "_ratio_delta", ratio(target.times().getOrDefault(time, 0L), target.micros()).subtract(mean));
            number(evidence, "baseline_" + time + "_ratio", mean);
        }
    }

    private static BigDecimal ratio(long numerator, long denominator) {
        return BigDecimal.valueOf(numerator).divide(BigDecimal.valueOf(denominator), 12, RoundingMode.HALF_UP);
    }

    private HearingTestResultResponse threshold(Long memberId, HearingTestResponse test, String ear, int frequency) {
        return tests.listResults(memberId, Long.valueOf(test.hearingTestId())).stream()
                .filter(r -> ear.equals(r.earSide()) && r.frequencyHz() == frequency
                        && "AIR".equals(r.measurementMethod()) && "MEASURED".equals(r.resultStatus()) && r.hearingThreshold() != null)
                .findFirst().orElse(null);
    }

    private void testSource(Map<String, Map<Long, ObjectNode>> source, HearingTestResponse test, HearingTestResultResponse result) {
        add(source, "HEARING_TESTS", Long.valueOf(test.hearingTestId()), mapper.createObjectNode().put("test_date", test.testDate().toString()));
        ObjectNode row = mapper.createObjectNode().put("ear_side", result.earSide()).put("frequency_hz", result.frequencyHz())
                .put("measurement_method", result.measurementMethod()).put("result_status", result.resultStatus());
        number(row, "hearing_threshold", result.hearingThreshold());
        add(source, "HEARING_TEST_RESULTS", Long.valueOf(result.hearingTestResultId()), row);
    }

    private void aidSource(Map<String, Map<Long, ObjectNode>> source, HearingAidResponse aid, String code) {
        add(source, "HEARING_AIDS", Long.valueOf(aid.getHearingAidId()), mapper.createObjectNode()
                .put("product_id", aid.getProductId()).put("product_code", code).put("ear_side", aid.getEarSide()));
        if (aid.getProductId() != null) add(source, "PRODUCTS", Long.valueOf(aid.getProductId()),
                mapper.createObjectNode().put("product_code", code));
    }

    private void statusSource(Map<String, Map<Long, ObjectNode>> source, HearingAidStatusLogResponse log) {
        ObjectNode row = mapper.createObjectNode().put("measured_at", timestamp(log.getMeasuredAt()))
                .put("device_status", log.getDeviceStatus()).put("error_code", log.getErrorCode());
        number(row, "battery_level", log.getBatteryLevel());
        add(source, "HEARING_AID_STATUS_LOGS", Long.valueOf(log.getStatusLogId()), row);
    }

    private void add(Map<String, Map<Long, ObjectNode>> source, String table, Long id, ObjectNode values) {
        ObjectNode row = mapper.createObjectNode().put("id", id.toString());
        row.set("values", values);
        source.computeIfAbsent(table, ignored -> new TreeMap<>()).put(id, row);
    }

    private String productCode(HearingAidResponse aid) {
        String code = aid.getManufacturer() + "_" + aid.getModelName();
        if (!Set.of("DEMO_A", "DEMO_B").contains(code))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "UNSUPPORTED_CATEGORY");
        return code;
    }

    private int exactStage(BigDecimal number, int maximum) {
        try {
            int value = number.intValueExact();
            if (value < 0 || value > maximum) throw insufficient();
            return value;
        } catch (ArithmeticException | NullPointerException error) {
            throw insufficient();
        }
    }

    private void number(ObjectNode target, String field, BigDecimal number) {
        if (number == null) { target.putNull(field); return; }
        BigDecimal normalized = number.stripTrailingZeros();
        target.put(field, normalized.scale() < 0 ? normalized.setScale(0) : normalized);
    }

    public static ResponseStatusException insufficient() {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "INSUFFICIENT_DATA");
    }
    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }

    private static String timestamp(LocalDateTime value) {
        return value == null ? null : value.format(TIMESTAMP);
    }

    public record Snapshot(Long aidId, Long settingId, String type, String modelVersion, String dataSource,
                           LocalDateTime start, LocalDateTime end, ObjectNode features, ObjectNode sources,
                           ObjectNode inputData) {
        public String key(Long memberId, JsonMapper mapper) {
            ObjectNode key = mapper.createObjectNode().put("member_id", memberId.toString())
                    .put("hearing_aid_id", aidId == null ? null : aidId.toString())
                    .put("analysis_type", type).put("learning_type", MlAnalysisRequest.learningType(type)).put("model_version", modelVersion)
                    .put("period_start", timestamp(start)).put("period_end", timestamp(end));
            key.set("source_records", sources);
            key.set("input_data", inputData);
            return hash(mapper.writeValueAsString(key));
        }
    }

    public static String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
