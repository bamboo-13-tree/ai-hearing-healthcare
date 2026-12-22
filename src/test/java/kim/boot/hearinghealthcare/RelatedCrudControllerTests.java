package kim.boot.hearinghealthcare;
import static org.mockito.ArgumentMatchers.*;import static org.mockito.Mockito.*;import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;import org.springframework.http.MediaType;import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;import org.springframework.test.web.servlet.MockMvc;import org.springframework.test.web.servlet.setup.MockMvcBuilders;import kim.boot.hearinghealthcare.common.GlobalExceptionHandler;import kim.boot.hearinghealthcare.controller.*;import kim.boot.hearinghealthcare.dto.*;import kim.boot.hearinghealthcare.service.*;import tools.jackson.databind.PropertyNamingStrategies;import tools.jackson.databind.json.JsonMapper;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class RelatedCrudControllerTests{
 private final JacksonJsonHttpMessageConverter converter=new JacksonJsonHttpMessageConverter(JsonMapper.builder().propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build());
 private MockMvc mvc(Object c){return MockMvcBuilders.standaloneSetup(c).setControllerAdvice(new GlobalExceptionHandler()).setMessageConverters(converter).build();}
 @Test void settingRoutesCurrentCreatePatchDelete()throws Exception{HearingAidSettingService s=mock(HearingAidSettingService.class);MockMvc m=mvc(new HearingAidSettingController(s));m.perform(get("/api/hearing-aids/2/settings/current").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk());m.perform(post("/api/hearing-aids/2/settings").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"volume_level\":20,\"noise_reduction_level\":30,\"setting_at\":\"2026-12-22T10:00:00\"}")).andExpect(status().isCreated());m.perform(patch("/api/hearing-aids/2/settings/3").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"memo\":null}")).andExpect(status().isOk());m.perform(delete("/api/hearing-aids/2/settings/3").requestAttr("verifiedMemberId",1L)).andExpect(status().isNoContent());verify(s).current(1L,2L);verify(s).delete(1L,2L,3L);}
 @Test void usageRoutesCrudAndRejectsNumericPathId()throws Exception{HearingAidUsageLogService s=mock(HearingAidUsageLogService.class);MockMvc m=mvc(new HearingAidUsageLogController(s));m.perform(post("/api/hearing-aids/2/usage-logs").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"started_at\":\"2026-12-22T10:00:00\",\"ended_at\":\"2026-12-22T11:00:00\"}")).andExpect(status().isCreated());m.perform(delete("/api/hearing-aids/2/usage-logs/3").requestAttr("verifiedMemberId",1L)).andExpect(status().isNoContent());m.perform(get("/api/hearing-aids/not-id/usage-logs").requestAttr("verifiedMemberId",1L)).andExpect(status().isBadRequest());verify(s).delete(1L,2L,3L);}
 @Test void statusRoutesUserAndAdminOperations()throws Exception{HearingAidStatusLogService s=mock(HearingAidStatusLogService.class);MockMvc m=mvc(new HearingAidStatusLogController(s));m.perform(post("/api/hearing-aids/2/status-logs").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"device_status\":\"NORMAL\",\"measured_at\":\"2026-12-22T10:00:00\"}")).andExpect(status().isCreated());m.perform(patch("/api/hearing-aids/2/status-logs/3/verification").requestAttr("verifiedMemberId",9L).contentType(MediaType.APPLICATION_JSON).content("{\"verified_fault_status\":\"FAULT\",\"fault_verification_note\":\"확인\"}")).andExpect(status().isOk());m.perform(patch("/api/hearing-aids/2/status-logs/3/correction").requestAttr("verifiedMemberId",9L).contentType(MediaType.APPLICATION_JSON).content("{\"device_status\":\"ABNORMAL\"}")).andExpect(status().isOk());verify(s).verify(eq(9L),eq(2L),eq(3L),any(HearingAidStatusVerificationRequest.class));verify(s).correct(eq(9L),eq(2L),eq(3L),any(HearingAidStatusLogPatchRequest.class));}
 @Test void hearingTestAndResultRoutesCrud()throws Exception{HearingTestService s=mock(HearingTestService.class);MockMvc m=mvc(new HearingTestController(s));m.perform(post("/api/hearing-tests").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"test_type\":\"ONLINE\",\"test_date\":\"2026-12-22\"}")).andExpect(status().isCreated());m.perform(post("/api/hearing-tests/2/results").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"ear_side\":\"LEFT\",\"frequency_hz\":1000,\"hearing_threshold\":30,\"measurement_method\":\"AIR\"}")).andExpect(status().isCreated());m.perform(delete("/api/hearing-tests/2/results/3").requestAttr("verifiedMemberId",1L)).andExpect(status().isNoContent());verify(s).createResult(eq(1L),eq(2L),any(HearingTestResultCreateRequest.class));verify(s).deleteResult(1L,2L,3L);}
 @Test void feedbackRoutesCrudAndDoesNotAcceptMemberIdentity()throws Exception{UserFeedbackService s=mock(UserFeedbackService.class);MockMvc m=mvc(new UserFeedbackController(s));m.perform(post("/api/feedbacks").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"hearing_aid_id\":\"2\",\"satisfaction_score\":5,\"feedback_date\":\"2026-12-22\"}")).andExpect(status().isCreated());m.perform(patch("/api/feedbacks/3").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"content\":null}")).andExpect(status().isOk());m.perform(post("/api/feedbacks").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"member_id\":\"9\",\"hearing_aid_id\":\"2\",\"satisfaction_score\":5,\"feedback_date\":\"2026-12-22\"}")).andExpect(status().isBadRequest());verify(s).patch(eq(1L),eq(3L),any(UserFeedbackPatchRequest.class));}
 private static final LocalDateTime AT = LocalDateTime.of(2026,12,22,10,0);

 @Test void settingListDetailAndReferenceConflictResponse() throws Exception {
     var service = mock(HearingAidSettingService.class);
     var response = new HearingAidSettingResponse("3","2",BigDecimal.TEN,BigDecimal.TEN,null,null,AT,AT);
     when(service.list(1L,2L)).thenReturn(List.of(response));
     when(service.get(1L,2L,3L)).thenReturn(response);
     when(service.patch(eq(1L),eq(2L),eq(3L),any())).thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,"RESOURCE_IN_USE"));
     var mvc = mvc(new HearingAidSettingController(service));
     mvc.perform(get("/api/hearing-aids/2/settings").requestAttr("verifiedMemberId",1L))
             .andExpect(status().isOk()).andExpect(jsonPath("$[0].setting_id").value("3"));
     mvc.perform(get("/api/hearing-aids/2/settings/3").requestAttr("verifiedMemberId",1L))
             .andExpect(status().isOk()).andExpect(jsonPath("$.hearing_aid_id").value("2"));
     mvc.perform(patch("/api/hearing-aids/2/settings/3").requestAttr("verifiedMemberId",1L)
             .contentType(MediaType.APPLICATION_JSON).content("{\"memo\":\"blocked\"}"))
             .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("RESOURCE_IN_USE"));
     verify(service).list(1L,2L); verify(service).get(1L,2L,3L);
 }

 @Test void usageListDetailPatchAndDateRangeResponse() throws Exception {
     var service = mock(HearingAidUsageLogService.class);
     var response = new HearingAidUsageLogResponse("3","2",null,AT,AT.plusHours(1),"QUIET",null,"MANUAL",null,AT,AT);
     when(service.list(1L,2L)).thenReturn(List.of(response)); when(service.get(1L,2L,3L)).thenReturn(response);
     when(service.patch(eq(1L),eq(2L),eq(3L),any())).thenReturn(response);
     when(service.create(eq(1L),eq(2L),any())).thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST,"INVALID_DATE_RANGE"));
     var mvc = mvc(new HearingAidUsageLogController(service));
     mvc.perform(get("/api/hearing-aids/2/usage-logs").requestAttr("verifiedMemberId",1L))
             .andExpect(status().isOk()).andExpect(jsonPath("$[0].usage_log_id").value("3"));
     mvc.perform(get("/api/hearing-aids/2/usage-logs/3").requestAttr("verifiedMemberId",1L))
             .andExpect(status().isOk()).andExpect(jsonPath("$.data_source").value("MANUAL"));
     mvc.perform(patch("/api/hearing-aids/2/usage-logs/3").requestAttr("verifiedMemberId",1L)
             .contentType(MediaType.APPLICATION_JSON).content("{\"memo\":null}"))
             .andExpect(status().isOk()).andExpect(jsonPath("$.usage_log_id").value("3"));
     mvc.perform(post("/api/hearing-aids/2/usage-logs").requestAttr("verifiedMemberId",1L)
             .contentType(MediaType.APPLICATION_JSON).content("{\"started_at\":\"2026-12-22T11:00:00\",\"ended_at\":\"2026-12-22T10:00:00\"}"))
             .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_DATE_RANGE"));
     verify(service).patch(eq(1L),eq(2L),eq(3L),argThat(HearingAidUsageLogPatchRequest::hasMemo));
 }

 @Test void statusListDetailUserPatchDeleteAndForbiddenAdminResponse() throws Exception {
     var service = mock(HearingAidStatusLogService.class);
     var response = new HearingAidStatusLogResponse("3","2",null,"NORMAL",null,null,"MANUAL",AT,AT,AT,"UNVERIFIED",null,null,null,null);
     when(service.list(1L,2L)).thenReturn(List.of(response)); when(service.get(1L,2L,3L)).thenReturn(response);
     when(service.patch(eq(1L),eq(2L),eq(3L),any())).thenReturn(response);
     when(service.verify(eq(1L),eq(2L),eq(3L),any())).thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN,"FORBIDDEN"));
     var mvc = mvc(new HearingAidStatusLogController(service));
     mvc.perform(get("/api/hearing-aids/2/status-logs").requestAttr("verifiedMemberId",1L))
             .andExpect(status().isOk()).andExpect(jsonPath("$[0].status_log_id").value("3"));
     mvc.perform(get("/api/hearing-aids/2/status-logs/3").requestAttr("verifiedMemberId",1L))
             .andExpect(status().isOk()).andExpect(jsonPath("$.verified_fault_status").value("UNVERIFIED"));
     mvc.perform(patch("/api/hearing-aids/2/status-logs/3").requestAttr("verifiedMemberId",1L)
             .contentType(MediaType.APPLICATION_JSON).content("{\"device_status\":\"NORMAL\"}"))
             .andExpect(status().isOk()).andExpect(jsonPath("$.device_status").value("NORMAL"));
     mvc.perform(delete("/api/hearing-aids/2/status-logs/3").requestAttr("verifiedMemberId",1L)).andExpect(status().isNoContent());
     mvc.perform(patch("/api/hearing-aids/2/status-logs/3/verification").requestAttr("verifiedMemberId",1L)
             .contentType(MediaType.APPLICATION_JSON).content("{\"verified_fault_status\":\"FAULT\",\"fault_verification_note\":\"fixture\"}"))
             .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
     verify(service).delete(1L,2L,3L);
 }

 @Test void hearingTestAndResultListDetailPatchParentDeleteAndNotFoundResponse() throws Exception {
     var service = mock(HearingTestService.class);
     var parent = new HearingTestResponse("2","1","ONLINE",AT.toLocalDate(),null,null,"MANUAL",null,AT,AT);
     var child = new HearingTestResultResponse("3","2","LEFT",1000,null,"AIR","NO_RESPONSE",null,AT);
     when(service.list(1L)).thenReturn(List.of(parent)); when(service.get(1L,2L)).thenReturn(parent);
     when(service.listResults(1L,2L)).thenReturn(List.of(child)); when(service.getResult(1L,2L,3L)).thenReturn(child);
     when(service.patch(eq(1L),eq(2L),any())).thenReturn(parent);
     when(service.patchResult(eq(1L),eq(2L),eq(3L),any())).thenReturn(child);
     when(service.getResult(1L,2L,99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND"));
     var mvc = mvc(new HearingTestController(service));
     mvc.perform(get("/api/hearing-tests").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk()).andExpect(jsonPath("$[0].hearing_test_id").value("2"));
     mvc.perform(get("/api/hearing-tests/2").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk()).andExpect(jsonPath("$.member_id").value("1"));
     mvc.perform(get("/api/hearing-tests/2/results").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk()).andExpect(jsonPath("$[0].hearing_test_result_id").value("3"));
     mvc.perform(get("/api/hearing-tests/2/results/3").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk()).andExpect(jsonPath("$.result_status").value("NO_RESPONSE"));
     mvc.perform(patch("/api/hearing-tests/2").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{\"memo\":null}"))
             .andExpect(status().isOk()).andExpect(jsonPath("$.hearing_test_id").value("2"));
     mvc.perform(patch("/api/hearing-tests/2/results/3").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON)
             .content("{\"result_status\":\"NO_RESPONSE\",\"hearing_threshold\":null}"))
             .andExpect(status().isOk()).andExpect(jsonPath("$.hearing_test_result_id").value("3"));
     mvc.perform(delete("/api/hearing-tests/2").requestAttr("verifiedMemberId",1L)).andExpect(status().isNoContent());
     mvc.perform(get("/api/hearing-tests/2/results/99").requestAttr("verifiedMemberId",1L))
             .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
     verify(service).delete(1L,2L);
     verify(service).patchResult(eq(1L),eq(2L),eq(3L),argThat(p->p.hasHearingThreshold()&&p.getHearingThreshold()==null));
 }

 @Test void feedbackListDetailDeleteAndUnverifiedMemberResponse() throws Exception {
     var service = mock(UserFeedbackService.class);
     var response = new UserFeedbackResponse("3","2",null,null,5,null,AT.toLocalDate(),AT,AT);
     when(service.list(1L)).thenReturn(List.of(response)); when(service.get(1L,3L)).thenReturn(response);
     when(service.list(null)).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED"));
     var mvc = mvc(new UserFeedbackController(service));
     mvc.perform(get("/api/feedbacks").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk()).andExpect(jsonPath("$[0].feedback_id").value("3"));
     mvc.perform(get("/api/feedbacks/3").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk()).andExpect(jsonPath("$.satisfaction_score").value(5));
     mvc.perform(delete("/api/feedbacks/3").requestAttr("verifiedMemberId",1L)).andExpect(status().isNoContent());
     mvc.perform(get("/api/feedbacks").header("member_id","1")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
     verify(service).list(null); verify(service).delete(1L,3L);
 }
}
