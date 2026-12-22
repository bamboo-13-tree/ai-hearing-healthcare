package kim.boot.hearinghealthcare;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.ArgumentMatchers.*;import static org.mockito.Mockito.*;import java.math.BigDecimal;import java.time.*;import java.util.Optional;import org.junit.jupiter.api.Test;import org.springframework.test.util.ReflectionTestUtils;import org.springframework.web.server.ResponseStatusException;import kim.boot.hearinghealthcare.dto.*;import kim.boot.hearinghealthcare.entity.*;import kim.boot.hearinghealthcare.repository.*;import kim.boot.hearinghealthcare.service.*;
class RelatedCrudServiceTests{
 @Test void usageRejectsActualOverlapBeforeSave(){MemberRepository m=mock(MemberRepository.class);HearingAidRepository a=mock(HearingAidRepository.class);HearingAidSettingRepository s=mock(HearingAidSettingRepository.class);HearingAidUsageLogRepository l=mock(HearingAidUsageLogRepository.class);UserFeedbackRepository f=mock(UserFeedbackRepository.class);Member u=user(1L,"USER");HearingAid aid=aid(2L,1L);when(m.findLockedByMemberId(1L)).thenReturn(Optional.of(u));when(a.findLockedByHearingAidId(2L)).thenReturn(Optional.of(aid));when(l.existsByHearingAidIdAndStartedAtLessThanAndEndedAtGreaterThan(anyLong(),any(),any())).thenReturn(true);HearingAidUsageLogService service=new HearingAidUsageLogService(m,a,s,l,f);LocalDateTime start=LocalDateTime.now().minusHours(2),end=start.plusHours(1);assertCode("OVERLAPPING_USAGE",()->service.create(1L,2L,new HearingAidUsageLogCreateRequest(null,start,end,"QUIET",null,null)));verify(l,never()).save(any());}
 @Test void settingDeleteBlocksReferencedRecord(){MemberRepository m=mock(MemberRepository.class);HearingAidRepository a=mock(HearingAidRepository.class);HearingAidSettingRepository s=mock(HearingAidSettingRepository.class);HearingAidUsageLogRepository u=mock(HearingAidUsageLogRepository.class);UserFeedbackRepository f=mock(UserFeedbackRepository.class);RecommendationRepository r=mock(RecommendationRepository.class);when(m.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));when(a.findLockedByHearingAidId(2L)).thenReturn(Optional.of(aid(2L,1L)));HearingAidSetting setting=new HearingAidSetting();ReflectionTestUtils.setField(setting,"settingId",3L);setting.setHearingAidId(2L);when(s.findLockedBySettingId(3L)).thenReturn(Optional.of(setting));when(u.existsBySettingId(3L)).thenReturn(true);HearingAidSettingService service=new HearingAidSettingService(m,a,s,u,f,r);assertCode("RESOURCE_IN_USE",()->service.delete(1L,2L,3L));verify(s,never()).delete(any());}
 @Test void confirmedStatusCannotBeChangedByUser(){MemberRepository m=mock(MemberRepository.class);HearingAidRepository a=mock(HearingAidRepository.class);HearingAidStatusLogRepository l=mock(HearingAidStatusLogRepository.class);when(m.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));when(a.findLockedByHearingAidId(2L)).thenReturn(Optional.of(aid(2L,1L)));HearingAidStatusLog log=new HearingAidStatusLog();ReflectionTestUtils.setField(log,"statusLogId",3L);log.setHearingAidId(2L);log.setVerifiedFaultStatus("FAULT");when(l.findLockedByStatusLogId(3L)).thenReturn(Optional.of(log));HearingAidStatusLogService service=new HearingAidStatusLogService(m,a,l);HearingAidStatusLogPatchRequest q=new HearingAidStatusLogPatchRequest(null,"NORMAL",null,null,null,false,true,false,false,false);assertCode("RESOURCE_IN_USE",()->service.patch(1L,2L,3L,q));verify(l,never()).save(any());}
 @Test void hearingResultEnforcesMethodFrequencyAndStatusThreshold(){MemberRepository m=mock(MemberRepository.class);HearingTestRepository t=mock(HearingTestRepository.class);HearingTestResultRepository r=mock(HearingTestResultRepository.class);when(m.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));HearingTest test=new HearingTest();ReflectionTestUtils.setField(test,"hearingTestId",2L);test.setMemberId(1L);when(t.findLockedByHearingTestId(2L)).thenReturn(Optional.of(test));HearingTestService service=new HearingTestService(m,t,r);assertCode("INVALID_VALUE",()->service.createResult(1L,2L,new HearingTestResultCreateRequest("LEFT",300,new BigDecimal("20"),"AIR","MEASURED",null)));assertCode("INVALID_VALUE",()->service.createResult(1L,2L,new HearingTestResultCreateRequest("LEFT",1000,null,"AIR","MEASURED",null)));verify(r,never()).saveAndFlush(any());}
 @Test void feedbackRejectsCrossDeviceSettingReference(){MemberRepository m=mock(MemberRepository.class);HearingAidRepository a=mock(HearingAidRepository.class);HearingAidSettingRepository s=mock(HearingAidSettingRepository.class);HearingAidUsageLogRepository u=mock(HearingAidUsageLogRepository.class);UserFeedbackRepository f=mock(UserFeedbackRepository.class);when(m.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));when(a.findLockedByHearingAidId(2L)).thenReturn(Optional.of(aid(2L,1L)));HearingAidSetting setting=new HearingAidSetting();setting.setHearingAidId(99L);when(s.findLockedBySettingId(3L)).thenReturn(Optional.of(setting));UserFeedbackService service=new UserFeedbackService(m,a,s,u,f);assertCode("INVALID_VALUE",()->service.create(1L,new UserFeedbackCreateRequest(2L,3L,null,5,"좋음",LocalDate.now())));verify(f,never()).saveAndFlush(any());}
 @Test void equivalentDecimalScaleDoesNotModifyReferencedSetting() {
     MemberRepository members = mock(MemberRepository.class);
     HearingAidRepository aids = mock(HearingAidRepository.class);
     HearingAidSettingRepository settings = mock(HearingAidSettingRepository.class);
     HearingAidUsageLogRepository usages = mock(HearingAidUsageLogRepository.class);
     UserFeedbackRepository feedbacks = mock(UserFeedbackRepository.class);
     RecommendationRepository recommendations = mock(RecommendationRepository.class);
     when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L, "USER")));
     when(aids.findLockedByHearingAidId(2L)).thenReturn(Optional.of(aid(2L, 1L)));
     HearingAidSetting stored = new HearingAidSetting();
     ReflectionTestUtils.setField(stored, "settingId", 3L);
     stored.setHearingAidId(2L);
     stored.setVolumeLevel(new BigDecimal("25.50"));
     stored.setNoiseReductionLevel(new BigDecimal("30.00"));
     stored.setSettingAt(LocalDateTime.now(ZoneId.of("Asia/Seoul")).minusDays(1));
     when(settings.findLockedBySettingId(3L)).thenReturn(Optional.of(stored));
     HearingAidSettingService service = new HearingAidSettingService(members, aids, settings, usages, feedbacks, recommendations);
     var request = new HearingAidSettingPatchRequest(new BigDecimal("25.5"), new BigDecimal("30"),
             null, null, null, true, true, false, false, false);
     assertEquals("3", service.patch(1L, 2L, 3L, request).getSettingId());
     verify(settings, never()).save(any());
     verifyNoInteractions(usages, feedbacks, recommendations);
 }
 @Test void allUserServicesRejectMissingIdentityAndAdminRoleBeforeDomainAccess() {
     MemberRepository members = mock(MemberRepository.class);
     HearingAidRepository aids = mock(HearingAidRepository.class);
     HearingAidSettingRepository settings = mock(HearingAidSettingRepository.class);
     HearingAidUsageLogRepository usages = mock(HearingAidUsageLogRepository.class);
     HearingAidStatusLogRepository statuses = mock(HearingAidStatusLogRepository.class);
     HearingTestRepository tests = mock(HearingTestRepository.class);
     HearingTestResultRepository results = mock(HearingTestResultRepository.class);
     UserFeedbackRepository feedbacks = mock(UserFeedbackRepository.class);
     RecommendationRepository recommendations = mock(RecommendationRepository.class);
     var settingService = new HearingAidSettingService(members,aids,settings,usages,feedbacks,recommendations);
     var usageService = new HearingAidUsageLogService(members,aids,settings,usages,feedbacks);
     var statusService = new HearingAidStatusLogService(members,aids,statuses);
     var testService = new HearingTestService(members,tests,results);
     var feedbackService = new UserFeedbackService(members,aids,settings,usages,feedbacks);
     when(members.findById(9L)).thenReturn(Optional.of(user(9L,"ADMIN")));
     when(members.findLockedByMemberId(9L)).thenReturn(Optional.of(user(9L,"ADMIN")));
     java.util.List<java.util.function.Consumer<Long>> operations = java.util.List.of(
             id -> settingService.list(id,2L), id -> settingService.delete(id,2L,3L),
             id -> usageService.list(id,2L), id -> usageService.delete(id,2L,3L),
             id -> statusService.list(id,2L), id -> statusService.delete(id,2L,3L),
             id -> testService.list(id), id -> testService.delete(id,2L),
             id -> testService.listResults(id,2L), id -> testService.deleteResult(id,2L,3L),
             id -> feedbackService.list(id), id -> feedbackService.delete(id,3L));
     for (var operation : operations) {
         assertCode("UNAUTHENTICATED", () -> operation.accept(null));
         assertCode("UNAUTHENTICATED", () -> operation.accept(99L));
         assertCode("FORBIDDEN", () -> operation.accept(9L));
     }
     verifyNoInteractions(aids,settings,usages,statuses,tests,results,feedbacks,recommendations);
 }

 @Test void statusAdminOperationsRejectNonAdminBeforeAnyDomainAccess() {
     MemberRepository members = mock(MemberRepository.class);
     HearingAidRepository aids = mock(HearingAidRepository.class);
     HearingAidStatusLogRepository statuses = mock(HearingAidStatusLogRepository.class);
     when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));
     var service = new HearingAidStatusLogService(members,aids,statuses);
     var verification = new HearingAidStatusVerificationRequest("FAULT","fixture");
     var correction = new HearingAidStatusLogPatchRequest(null,"NORMAL",null,null,null,false,true,false,false,false);
     for (Long identity : java.util.Arrays.asList(null,99L,1L)) {
         String expected = Long.valueOf(1L).equals(identity)?"FORBIDDEN":"UNAUTHENTICATED";
         assertCode(expected, () -> service.verify(identity,2L,3L,verification));
         assertCode(expected, () -> service.correct(identity,2L,3L,correction));
     }
     verifyNoInteractions(aids,statuses);
 }

 @Test void usageRejectsInvalidDatesAndForeignOrMissingSettingsWithoutSaving() {
     MemberRepository members = mock(MemberRepository.class);
     HearingAidRepository aids = mock(HearingAidRepository.class);
     HearingAidSettingRepository settings = mock(HearingAidSettingRepository.class);
     HearingAidUsageLogRepository usages = mock(HearingAidUsageLogRepository.class);
     UserFeedbackRepository feedbacks = mock(UserFeedbackRepository.class);
     when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));
     when(aids.findLockedByHearingAidId(2L)).thenReturn(Optional.of(aid(2L,1L)));
     HearingAidSetting foreign = new HearingAidSetting(); foreign.setHearingAidId(9L);
     when(settings.findLockedBySettingId(3L)).thenReturn(Optional.of(foreign));
     var service = new HearingAidUsageLogService(members,aids,settings,usages,feedbacks);
     LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
     LocalDateTime start = now.minusHours(2), end = now.minusHours(1);
     assertCode("RESOURCE_NOT_FOUND", () -> service.create(1L,2L,new HearingAidUsageLogCreateRequest(3L,start,end,"QUIET",null,null)));
     assertCode("RESOURCE_NOT_FOUND", () -> service.create(1L,2L,new HearingAidUsageLogCreateRequest(99L,start,end,"QUIET",null,null)));
     assertCode("INVALID_DATE_RANGE", () -> service.create(1L,2L,new HearingAidUsageLogCreateRequest(null,end,start,"QUIET",null,null)));
     assertCode("INVALID_DATE_RANGE", () -> service.create(1L,2L,new HearingAidUsageLogCreateRequest(null,start,start,"QUIET",null,null)));
     assertCode("INVALID_DATE_RANGE", () -> service.create(1L,2L,new HearingAidUsageLogCreateRequest(null,start,now.plusDays(1),"QUIET",null,null)));
     assertCode("INVALID_DATE_RANGE", () -> service.create(1L,2L,new HearingAidUsageLogCreateRequest(null,now.plusDays(1),now.plusDays(2),"QUIET",null,null)));
     verifyNoInteractions(usages,feedbacks);
 }

 @Test void foreignAidOwnershipRejectsNestedReadAndWriteBeforeChildAccess() {
     MemberRepository members = mock(MemberRepository.class);
     HearingAidRepository aids = mock(HearingAidRepository.class);
     HearingAidSettingRepository settings = mock(HearingAidSettingRepository.class);
     HearingAidUsageLogRepository usages = mock(HearingAidUsageLogRepository.class);
     HearingAidStatusLogRepository statuses = mock(HearingAidStatusLogRepository.class);
     UserFeedbackRepository feedbacks = mock(UserFeedbackRepository.class);
     RecommendationRepository recommendations = mock(RecommendationRepository.class);
     when(members.findById(1L)).thenReturn(Optional.of(user(1L,"USER")));
     when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));
     when(aids.findById(2L)).thenReturn(Optional.of(aid(2L,9L)));
     when(aids.findLockedByHearingAidId(2L)).thenReturn(Optional.of(aid(2L,9L)));
     var settingService = new HearingAidSettingService(members,aids,settings,usages,feedbacks,recommendations);
     var usageService = new HearingAidUsageLogService(members,aids,settings,usages,feedbacks);
     var statusService = new HearingAidStatusLogService(members,aids,statuses);
     assertCode("RESOURCE_NOT_FOUND", () -> settingService.delete(1L,2L,3L));
     assertCode("RESOURCE_NOT_FOUND", () -> usageService.get(1L,2L,3L));
     assertCode("RESOURCE_NOT_FOUND", () -> usageService.delete(1L,2L,3L));
     assertCode("RESOURCE_NOT_FOUND", () -> statusService.get(1L,2L,3L));
     assertCode("RESOURCE_NOT_FOUND", () -> statusService.delete(1L,2L,3L));
     verifyNoInteractions(settings,usages,statuses,feedbacks,recommendations);
 }

 @Test void hearingTestsRejectForeignOwnerAndResultFromAnotherParent() {
     MemberRepository members = mock(MemberRepository.class);
     HearingTestRepository tests = mock(HearingTestRepository.class);
     HearingTestResultRepository results = mock(HearingTestResultRepository.class);
     when(members.findById(1L)).thenReturn(Optional.of(user(1L,"USER")));
     when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));
     HearingTest foreign = new HearingTest(); foreign.setMemberId(9L);
     HearingTest owned = new HearingTest(); owned.setMemberId(1L);
     when(tests.findById(2L)).thenReturn(Optional.of(foreign));
     when(tests.findLockedByHearingTestId(2L)).thenReturn(Optional.of(foreign));
     when(tests.findById(4L)).thenReturn(Optional.of(owned));
     when(tests.findLockedByHearingTestId(4L)).thenReturn(Optional.of(owned));
     HearingTestResult foreignResult = new HearingTestResult(); foreignResult.setHearingTestId(2L);
     when(results.findById(3L)).thenReturn(Optional.of(foreignResult));
     when(results.findLockedByHearingTestResultId(3L)).thenReturn(Optional.of(foreignResult));
     var service = new HearingTestService(members,tests,results);
     assertCode("RESOURCE_NOT_FOUND", () -> service.get(1L,2L));
     assertCode("RESOURCE_NOT_FOUND", () -> service.delete(1L,2L));
     assertCode("RESOURCE_NOT_FOUND", () -> service.getResult(1L,2L,3L));
     assertCode("RESOURCE_NOT_FOUND", () -> service.deleteResult(1L,2L,3L));
     assertCode("RESOURCE_NOT_FOUND", () -> service.getResult(1L,4L,3L));
     assertCode("RESOURCE_NOT_FOUND", () -> service.deleteResult(1L,4L,3L));
     verify(tests,never()).delete(any()); verify(results,never()).delete(any());
     verify(results,never()).deleteAll(any()); verify(results,never()).flush();
 }

 @Test void feedbackRejectsForeignOwnerAndForeignOrMissingUsageReference() {
     MemberRepository members = mock(MemberRepository.class);
     HearingAidRepository aids = mock(HearingAidRepository.class);
     HearingAidSettingRepository settings = mock(HearingAidSettingRepository.class);
     HearingAidUsageLogRepository usages = mock(HearingAidUsageLogRepository.class);
     UserFeedbackRepository feedbacks = mock(UserFeedbackRepository.class);
     when(members.findById(1L)).thenReturn(Optional.of(user(1L,"USER")));
     when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));
     when(aids.findLockedByHearingAidId(2L)).thenReturn(Optional.of(aid(2L,1L)));
     when(aids.findById(9L)).thenReturn(Optional.of(aid(9L,8L)));
     when(aids.findLockedByHearingAidId(9L)).thenReturn(Optional.of(aid(9L,8L)));
     UserFeedback foreign = new UserFeedback(); foreign.setHearingAidId(9L); foreign.setSatisfactionScore(3);
     when(feedbacks.findById(4L)).thenReturn(Optional.of(foreign));
     HearingAidUsageLog foreignUsage = new HearingAidUsageLog(); foreignUsage.setHearingAidId(9L);
     when(usages.findLockedByUsageLogId(3L)).thenReturn(Optional.of(foreignUsage));
     var service = new UserFeedbackService(members,aids,settings,usages,feedbacks);
     LocalDate date = LocalDate.now(ZoneId.of("Asia/Seoul"));
     assertCode("INVALID_VALUE", () -> service.create(1L,new UserFeedbackCreateRequest(2L,null,3L,5,null,date)));
     assertCode("RESOURCE_NOT_FOUND", () -> service.create(1L,new UserFeedbackCreateRequest(2L,null,99L,5,null,date)));
     assertCode("RESOURCE_NOT_FOUND", () -> service.get(1L,4L));
     assertCode("RESOURCE_NOT_FOUND", () -> service.patch(1L,4L,new UserFeedbackPatchRequest(null,null,5,null,null,false,false,true,false,false)));
     assertCode("RESOURCE_NOT_FOUND", () -> service.delete(1L,4L));
     assertEquals(3,foreign.getSatisfactionScore());
     verify(feedbacks,never()).saveAndFlush(any()); verify(feedbacks,never()).delete(any()); verify(feedbacks,never()).flush();
 }

 @Test void parentDeletePropagatesFailureAfterChildFlush() {
     MemberRepository members = mock(MemberRepository.class);
     HearingTestRepository tests = mock(HearingTestRepository.class);
     HearingTestResultRepository results = mock(HearingTestResultRepository.class);
     when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user(1L,"USER")));
     HearingTest parent = new HearingTest(); parent.setMemberId(1L);
     ReflectionTestUtils.setField(parent,"hearingTestId",2L);
     when(tests.findLockedByHearingTestId(2L)).thenReturn(Optional.of(parent));
     var children = java.util.List.of(new HearingTestResult());
     when(results.findByHearingTestId(2L)).thenReturn(children);
     var failure = new IllegalStateException("simulated parent deletion failure");
     doThrow(failure).when(tests).delete(parent);
     var service = new HearingTestService(members,tests,results);
     assertSame(failure,assertThrows(IllegalStateException.class,()->service.delete(1L,2L)));
     var ordered = inOrder(results,tests);
     ordered.verify(tests).findLockedByHearingTestId(2L);
     ordered.verify(results).findByHearingTestId(2L);
     ordered.verify(results).deleteAll(children);
     ordered.verify(results).flush();
     ordered.verify(tests).delete(parent);
     verify(tests,never()).flush();
 }
 private static Member user(Long id,String role){Member m=new Member();ReflectionTestUtils.setField(m,"memberId",id);m.setRole(role);return m;}private static HearingAid aid(Long id,Long memberId){HearingAid a=new HearingAid();ReflectionTestUtils.setField(a,"hearingAidId",id);a.setMemberId(memberId);return a;}private static void assertCode(String code,org.junit.jupiter.api.function.Executable e){ResponseStatusException x=assertThrows(ResponseStatusException.class,e);assertEquals(code,x.getReason());}
}
