package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import tools.jackson.databind.json.JsonMapper;

class RelatedCrudDtoTests {
    private static final JsonMapper JSON=JsonMapper.builder().build();

    @Test void settingValidatesDecimalPrecisionAndPatchPresence(){
        HearingAidSettingCreateRequest c=HearingAidSettingCreateRequest.fromJson(JSON.createObjectNode().put("volume_level",20.25).put("noise_reduction_level",30).put("setting_at","2026-12-22T10:00:00"));
        assertEquals(new BigDecimal("20.25"),c.getVolumeLevel());
        HearingAidSettingPatchRequest p=HearingAidSettingPatchRequest.fromJson(JSON.createObjectNode().putNull("memo"));assertTrue(p.hasMemo());assertNull(p.getMemo());
        assertCode("INVALID_VALUE",()->HearingAidSettingCreateRequest.fromJson(JSON.createObjectNode().put("volume_level",20.123).put("noise_reduction_level",30).put("setting_at","2026-12-22T10:00:00")));
    }
    @Test void usageRejectsCoercionAndPreservesExplicitNull(){
        HearingAidUsageLogCreateRequest c=HearingAidUsageLogCreateRequest.fromJson(JSON.createObjectNode().put("started_at","2026-12-22T10:00:00").put("ended_at","2026-12-22T11:00:00").put("noise_level",80.5));assertEquals(new BigDecimal("80.5"),c.getNoiseLevel());
        HearingAidUsageLogPatchRequest p=HearingAidUsageLogPatchRequest.fromJson(JSON.createObjectNode().putNull("setting_id"));assertTrue(p.hasSettingId());assertNull(p.getSettingId());
        assertCode("INVALID_DATA_TYPE",()->HearingAidUsageLogCreateRequest.fromJson(JSON.createObjectNode().put("started_at","2026-12-22T10:00:00").put("ended_at","2026-12-22T11:00:00").put("setting_id",1)));
    }
    @Test void statusParsesUserAndAdminRequests(){
        HearingAidStatusLogCreateRequest c=HearingAidStatusLogCreateRequest.fromJson(JSON.createObjectNode().put("device_status","ABNORMAL").put("measured_at","2026-12-22T10:00:00").put("battery_level",50));assertEquals("ABNORMAL",c.getDeviceStatus());
        HearingAidStatusVerificationRequest v=HearingAidStatusVerificationRequest.fromJson(JSON.createObjectNode().put("verified_fault_status","FAULT").put("fault_verification_note","확인"));assertEquals("FAULT",v.getVerifiedFaultStatus());
        assertCode("INVALID_VALUE",()->HearingAidStatusLogCreateRequest.fromJson(JSON.createObjectNode().put("device_status","NORMAL").put("measured_at","2026-12-22T10:00:00").put("battery_level",100.001)));
    }
    @Test void hearingTestPatchDistinguishesOmittedAndNull(){
        HearingTestCreateRequest c=HearingTestCreateRequest.fromJson(JSON.createObjectNode().put("test_type","ONLINE").put("test_date","2026-12-22"));assertEquals("ONLINE",c.getTestType());
        HearingTestPatchRequest p=HearingTestPatchRequest.fromJson(JSON.createObjectNode().putNull("memo"));assertTrue(p.hasMemo());assertNull(p.getMemo());assertFalse(p.hasTestType());
        assertCode("INVALID_REQUEST",()->HearingTestCreateRequest.fromJson(JSON.createObjectNode().put("test_type","ONLINE")));
    }
    @Test void hearingResultValidatesRawRangesAndNullableThreshold(){
        HearingTestResultCreateRequest c=HearingTestResultCreateRequest.fromJson(JSON.createObjectNode().put("ear_side","LEFT").put("frequency_hz",1000).putNull("hearing_threshold").put("measurement_method","AIR").put("result_status","NO_RESPONSE"));assertNull(c.getHearingThreshold());
        HearingTestResultPatchRequest p=HearingTestResultPatchRequest.fromJson(JSON.createObjectNode().putNull("output_limit_db"));assertTrue(p.hasOutputLimitDb());assertNull(p.getOutputLimitDb());
        assertCode("INVALID_VALUE",()->HearingTestResultCreateRequest.fromJson(JSON.createObjectNode().put("ear_side","LEFT").put("frequency_hz",1000).put("hearing_threshold",120.001).put("measurement_method","AIR")));
    }
    @Test void feedbackRequiresStringIdsAndScoreRange(){
        UserFeedbackCreateRequest c=UserFeedbackCreateRequest.fromJson(JSON.createObjectNode().put("hearing_aid_id","7").put("satisfaction_score",5).put("feedback_date","2026-12-22"));assertEquals(7L,c.getHearingAidId());
        UserFeedbackPatchRequest p=UserFeedbackPatchRequest.fromJson(JSON.createObjectNode().putNull("content"));assertTrue(p.hasContent());assertNull(p.getContent());
        assertCode("INVALID_VALUE",()->UserFeedbackCreateRequest.fromJson(JSON.createObjectNode().put("hearing_aid_id","7").put("satisfaction_score",6).put("feedback_date","2026-12-22")));
    }
    private static void assertCode(String code,org.junit.jupiter.api.function.Executable e){ResponseStatusException x=assertThrows(ResponseStatusException.class,e);assertEquals(code,x.getReason());}
}
