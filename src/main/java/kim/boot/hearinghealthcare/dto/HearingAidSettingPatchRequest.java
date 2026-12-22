package kim.boot.hearinghealthcare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class HearingAidSettingPatchRequest {
    private static final Set<String> FIELDS = Set.of(
            "volume_level", "noise_reduction_level", "program_name", "memo", "setting_at");
    private final BigDecimal volumeLevel;
    private final BigDecimal noiseReductionLevel;
    private final String programName;
    private final String memo;
    private final LocalDateTime settingAt;
    private final boolean volumePresent;
    private final boolean noisePresent;
    private final boolean programPresent;
    private final boolean memoPresent;
    private final boolean settingAtPresent;

    public HearingAidSettingPatchRequest(BigDecimal volumeLevel, BigDecimal noiseReductionLevel,
            String programName, String memo, LocalDateTime settingAt, boolean volumePresent,
            boolean noisePresent, boolean programPresent, boolean memoPresent,
            boolean settingAtPresent) {
        this.volumeLevel = volumeLevel;
        this.noiseReductionLevel = noiseReductionLevel;
        this.programName = programName;
        this.memo = memo;
        this.settingAt = settingAt;
        this.volumePresent = volumePresent;
        this.noisePresent = noisePresent;
        this.programPresent = programPresent;
        this.memoPresent = memoPresent;
        this.settingAtPresent = settingAtPresent;
    }

    public static HearingAidSettingPatchRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, FIELDS);
        if (object.size() == 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        boolean vp = object.has("volume_level");
        boolean np = object.has("noise_reduction_level");
        boolean pp = object.has("program_name");
        boolean mp = object.has("memo");
        boolean sp = object.has("setting_at");
        BigDecimal volume = vp ? JsonInputValidator.decimal(
                JsonInputValidator.field(object, "volume_level", true, false), 5, 2,
                BigDecimal.ZERO, new BigDecimal("100")) : null;
        BigDecimal noise = np ? JsonInputValidator.decimal(
                JsonInputValidator.field(object, "noise_reduction_level", true, false), 5, 2,
                BigDecimal.ZERO, new BigDecimal("100")) : null;
        String program = pp ? nullableString(object.get("program_name"), 50) : null;
        String memo = mp ? nullableString(object.get("memo"), 500) : null;
        LocalDateTime at = sp ? JsonInputValidator.localDateTime(
                JsonInputValidator.field(object, "setting_at", true, false)) : null;
        return new HearingAidSettingPatchRequest(
                volume, noise, program, memo, at, vp, np, pp, mp, sp);
    }

    private static String nullableString(JsonNode value, int max) {
        return value.isNull() ? null : JsonInputValidator.string(value, max, true, true);
    }
    public BigDecimal getVolumeLevel() { return volumeLevel; }
    public BigDecimal getNoiseReductionLevel() { return noiseReductionLevel; }
    public String getProgramName() { return programName; }
    public String getMemo() { return memo; }
    public LocalDateTime getSettingAt() { return settingAt; }
    public boolean hasVolumeLevel() { return volumePresent; }
    public boolean hasNoiseReductionLevel() { return noisePresent; }
    public boolean hasProgramName() { return programPresent; }
    public boolean hasMemo() { return memoPresent; }
    public boolean hasSettingAt() { return settingAtPresent; }
}
