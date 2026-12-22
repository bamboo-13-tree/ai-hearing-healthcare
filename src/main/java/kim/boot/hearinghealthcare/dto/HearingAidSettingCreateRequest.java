package kim.boot.hearinghealthcare.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class HearingAidSettingCreateRequest {
    private static final Set<String> FIELDS = Set.of(
            "volume_level", "noise_reduction_level", "program_name", "memo", "setting_at");
    private final BigDecimal volumeLevel;
    private final BigDecimal noiseReductionLevel;
    private final String programName;
    private final String memo;
    private final LocalDateTime settingAt;

    public HearingAidSettingCreateRequest(BigDecimal volumeLevel, BigDecimal noiseReductionLevel,
            String programName, String memo, LocalDateTime settingAt) {
        this.volumeLevel = volumeLevel;
        this.noiseReductionLevel = noiseReductionLevel;
        this.programName = programName;
        this.memo = memo;
        this.settingAt = settingAt;
    }

    public static HearingAidSettingCreateRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, FIELDS);
        BigDecimal volume = JsonInputValidator.decimal(
                JsonInputValidator.field(object, "volume_level", true, false), 5, 2,
                BigDecimal.ZERO, new BigDecimal("100"));
        BigDecimal noise = JsonInputValidator.decimal(
                JsonInputValidator.field(object, "noise_reduction_level", true, false), 5, 2,
                BigDecimal.ZERO, new BigDecimal("100"));
        String program = nullableString(object, "program_name", 50);
        String memo = nullableString(object, "memo", 500);
        LocalDateTime at = JsonInputValidator.localDateTime(
                JsonInputValidator.field(object, "setting_at", true, false));
        return new HearingAidSettingCreateRequest(volume, noise, program, memo, at);
    }

    private static String nullableString(JsonNode object, String name, int max) {
        JsonNode value = object.get(name);
        return value == null || value.isNull() ? null
                : JsonInputValidator.string(value, max, true, true);
    }
    public BigDecimal getVolumeLevel() { return volumeLevel; }
    public BigDecimal getNoiseReductionLevel() { return noiseReductionLevel; }
    public String getProgramName() { return programName; }
    public String getMemo() { return memo; }
    public LocalDateTime getSettingAt() { return settingAt; }
}
