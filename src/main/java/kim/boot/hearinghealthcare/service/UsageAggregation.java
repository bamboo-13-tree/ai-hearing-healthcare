package kim.boot.hearinghealthcare.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Aggregates member-owned usage intervals by local calendar day. */
public final class UsageAggregation {
    private UsageAggregation() {}
    public static final List<String> ENVIRONMENTS = List.of("QUIET", "CONVERSATION", "NOISY", "OTHER");
    public static final List<String> TIMES = List.of("night", "morning", "afternoon", "evening");

    public record Interval(LocalDateTime start, LocalDateTime end, String environment) {}
    public record Day(long micros, int sessions, Map<String, Long> environments, Map<String, Long> times) {
        public long knownMicros() { return environments.values().stream().mapToLong(Long::longValue).sum(); }
    }

    public static Map<LocalDate, Day> aggregate(LocalDate start, LocalDate end, List<Interval> intervals) {
        Map<LocalDate, Day> days = new TreeMap<>();
        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
            LocalDateTime dayStart = date.atStartOfDay(), dayEnd = dayStart.plusDays(1);
            List<Interval> clipped = new ArrayList<>();
            TreeSet<LocalDateTime> boundaries = new TreeSet<>();
            for (int hour = 0; hour <= 24; hour += 6) boundaries.add(dayStart.plusHours(hour));
            for (Interval interval : intervals) {
                if (!interval.start().isBefore(dayEnd) || !interval.end().isAfter(dayStart)) continue;
                LocalDateTime left = interval.start().isBefore(dayStart) ? dayStart : interval.start();
                LocalDateTime right = interval.end().isAfter(dayEnd) ? dayEnd : interval.end();
                if (!left.isBefore(right)) continue;
                clipped.add(new Interval(left, right, interval.environment()));
                boundaries.add(left); boundaries.add(right);
            }
            List<LocalDateTime> points = new ArrayList<>(boundaries);
            Map<String, Long> env = new HashMap<>(), times = new HashMap<>();
            long micros = 0;
            int sessions = 0;
            boolean active = false;
            for (int i = 0; i < points.size() - 1; i++) {
                LocalDateTime left = points.get(i), right = points.get(i + 1);
                List<Interval> overlapping = clipped.stream().filter(row -> row.start().isBefore(right) && row.end().isAfter(left)).toList();
                if (overlapping.isEmpty()) { active = false; continue; }
                if (!active) sessions++;
                active = true;
                long duration = ChronoUnit.MICROS.between(left, right);
                micros += duration;
                times.merge(TIMES.get(left.getHour() / 6), duration, Long::sum);
                String code = overlapping.getFirst().environment();
                if (code != null && ENVIRONMENTS.contains(code) && overlapping.stream().allMatch(row -> code.equals(row.environment())))
                    env.merge(code, duration, Long::sum);
            }
            if (micros > 0) days.put(date, new Day(micros, sessions, env, times));
        }
        return days;
    }
}
