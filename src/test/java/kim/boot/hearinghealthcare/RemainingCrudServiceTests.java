package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.service.*;
import tools.jackson.databind.json.JsonMapper;

class RemainingCrudServiceTests {
    private static final LocalDateTime AT = LocalDateTime.of(2026,1,1,0,0);
    private final MemberRepository members = mock(MemberRepository.class);

    @BeforeEach
    void roles() {
        for (long id : new long[]{1L,2L,3L}) {
            Member row = new Member();
            ReflectionTestUtils.setField(row,"memberId",id);
            row.setRole(id == 2L ? "ADMIN" : "USER");
            when(members.findById(id)).thenReturn(Optional.of(row));
            when(members.findLockedByMemberId(id)).thenReturn(Optional.of(row));
        }
    }

    @Test void noticePublicAdminCrudAndAuthorization() {
        var repo = mock(NoticeRepository.class);
        var service = new NoticeService(repo, members);
        var row = new Notice();
        ReflectionTestUtils.setField(row,"noticeId",10L);
        row.setMemberId(2L); row.setTitle("title"); row.setContent("body");
        row.setStatus("PUBLISHED"); row.setCreatedAt(AT); row.setUpdatedAt(AT);
        var hidden = new Notice();
        ReflectionTestUtils.setField(hidden,"noticeId",11L);
        hidden.setMemberId(2L); hidden.setStatus("HIDDEN"); hidden.setCreatedAt(AT); hidden.setUpdatedAt(AT);
        when(repo.findByStatusOrderByCreatedAtDescNoticeIdDesc("PUBLISHED")).thenReturn(List.of(row));
        when(repo.findAllByOrderByCreatedAtDescNoticeIdDesc()).thenReturn(List.of(row,hidden));
        when(repo.findById(10L)).thenReturn(Optional.of(row));
        when(repo.findById(11L)).thenReturn(Optional.of(hidden));
        when(repo.findLockedByNoticeId(10L)).thenReturn(Optional.of(row));
        assertEquals(List.of("10"),service.list(null).stream().map(NoticeResponse::noticeId).toList());
        assertEquals(1,service.list(1L).size());
        assertEquals(2,service.list(2L).size());
        assertEquals("10",service.get(null,10L).noticeId());
        assertEquals("HIDDEN",service.get(2L,11L).status());
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(null,11L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(1L,11L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(2L,99L));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.create(null,new NoticeCreateRequest("title","body",null)));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.create(99L,new NoticeCreateRequest("title","body",null)));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.create(1L,new NoticeCreateRequest("title","body",null)));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.patch(1L,10L,new NoticePatchRequest("edited",null,"HIDDEN")));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.delete(1L,10L));
        verify(repo,never()).saveAndFlush(any()); verify(repo,never()).delete(any()); verify(repo,never()).flush();
        when(repo.saveAndFlush(any())).thenAnswer(invocation -> {
            Notice entity = invocation.getArgument(0); ReflectionTestUtils.setField(entity,"noticeId",12L); return entity;
        });
        var saved = service.create(2L,new NoticeCreateRequest("title","body",null));
        assertEquals("2",saved.memberId()); assertEquals("PUBLISHED",saved.status()); assertEquals("title", saved.title());
        assertEquals(saved.createdAt(),saved.updatedAt()); assertEquals(0,saved.createdAt().getNano()%1000);
        assertEquals(AT,service.patch(2L,10L,new NoticePatchRequest("title",null,null)).updatedAt()); verify(repo,never()).flush();
        var edited = service.patch(2L,10L,new NoticePatchRequest("edited",null,"HIDDEN"));
        assertEquals("edited", edited.title()); assertEquals("HIDDEN",edited.status()); assertEquals("2",edited.memberId());
        assertTrue(edited.updatedAt().isAfter(AT)); verify(repo).flush();
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.patch(2L,99L,new NoticePatchRequest("edited",null,"HIDDEN")));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.delete(2L,99L));
        service.delete(2L,10L); verify(repo).delete(row);
    }

    @Test void faqPublicAdminCrudAndAuthorization() {
        var repo = mock(FaqRepository.class);
        var service = new FaqService(repo, members);
        var row = new Faq();
        ReflectionTestUtils.setField(row,"faqId",10L);
        row.setMemberId(2L); row.setCategory("OTHER"); row.setQuestion("question"); row.setAnswer("answer"); row.setDisplayOrder(0);
        row.setStatus("PUBLISHED"); row.setCreatedAt(AT); row.setUpdatedAt(AT);
        var hidden = new Faq();
        ReflectionTestUtils.setField(hidden,"faqId",11L);
        hidden.setMemberId(2L); hidden.setStatus("HIDDEN"); hidden.setCreatedAt(AT); hidden.setUpdatedAt(AT);
        when(repo.findByStatusOrderByDisplayOrderAscFaqIdAsc("PUBLISHED")).thenReturn(List.of(row));
        when(repo.findAllByOrderByDisplayOrderAscFaqIdAsc()).thenReturn(List.of(row,hidden));
        when(repo.findById(10L)).thenReturn(Optional.of(row));
        when(repo.findById(11L)).thenReturn(Optional.of(hidden));
        when(repo.findLockedByFaqId(10L)).thenReturn(Optional.of(row));
        assertEquals(List.of("10"),service.list(null).stream().map(FaqResponse::faqId).toList());
        assertEquals(1,service.list(1L).size());
        assertEquals(2,service.list(2L).size());
        assertEquals("10",service.get(null,10L).faqId());
        assertEquals("HIDDEN",service.get(2L,11L).status());
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(null,11L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(1L,11L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(2L,99L));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.create(null,new FaqCreateRequest("OTHER","question","answer",null,null)));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.create(99L,new FaqCreateRequest("OTHER","question","answer",null,null)));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.create(1L,new FaqCreateRequest("OTHER","question","answer",null,null)));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.patch(1L,10L,new FaqPatchRequest(null,"edited",null,5,"HIDDEN")));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.delete(1L,10L));
        verify(repo,never()).saveAndFlush(any()); verify(repo,never()).delete(any()); verify(repo,never()).flush();
        when(repo.saveAndFlush(any())).thenAnswer(invocation -> {
            Faq entity = invocation.getArgument(0); ReflectionTestUtils.setField(entity,"faqId",12L); return entity;
        });
        var saved = service.create(2L,new FaqCreateRequest("OTHER","question","answer",null,null));
        assertEquals("2",saved.memberId()); assertEquals("PUBLISHED",saved.status()); assertEquals(0, saved.displayOrder());
        assertEquals(saved.createdAt(),saved.updatedAt()); assertEquals(0,saved.createdAt().getNano()%1000);
        assertEquals(AT,service.patch(2L,10L,new FaqPatchRequest(null,"question",null,null,null)).updatedAt()); verify(repo,never()).flush();
        var edited = service.patch(2L,10L,new FaqPatchRequest(null,"edited",null,5,"HIDDEN"));
        assertEquals("edited", edited.question()); assertEquals(5, edited.displayOrder()); assertEquals("HIDDEN",edited.status()); assertEquals("2",edited.memberId());
        assertTrue(edited.updatedAt().isAfter(AT)); verify(repo).flush();
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.patch(2L,99L,new FaqPatchRequest(null,"edited",null,5,"HIDDEN")));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.delete(2L,99L));
        service.delete(2L,10L); verify(repo).delete(row);
    }

    @Test void companyInfoPublicAdminCrudAndAuthorization() {
        var repo = mock(CompanyInfoRepository.class);
        var service = new CompanyInfoService(repo, members);
        var row = new CompanyInfo();
        ReflectionTestUtils.setField(row,"companyInfoId",10L);
        row.setMemberId(2L); row.setTitle("title"); row.setContent("body"); row.setDisplayOrder(0);
        row.setStatus("PUBLISHED"); row.setCreatedAt(AT); row.setUpdatedAt(AT);
        var hidden = new CompanyInfo();
        ReflectionTestUtils.setField(hidden,"companyInfoId",11L);
        hidden.setMemberId(2L); hidden.setStatus("HIDDEN"); hidden.setCreatedAt(AT); hidden.setUpdatedAt(AT);
        when(repo.findByStatusOrderByDisplayOrderAscCompanyInfoIdAsc("PUBLISHED")).thenReturn(List.of(row));
        when(repo.findAllByOrderByDisplayOrderAscCompanyInfoIdAsc()).thenReturn(List.of(row,hidden));
        when(repo.findById(10L)).thenReturn(Optional.of(row));
        when(repo.findById(11L)).thenReturn(Optional.of(hidden));
        when(repo.findLockedByCompanyInfoId(10L)).thenReturn(Optional.of(row));
        assertEquals(List.of("10"),service.list(null).stream().map(CompanyInfoResponse::companyInfoId).toList());
        assertEquals(1,service.list(1L).size());
        assertEquals(2,service.list(2L).size());
        assertEquals("10",service.get(null,10L).companyInfoId());
        assertEquals("HIDDEN",service.get(2L,11L).status());
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(null,11L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(1L,11L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(2L,99L));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.create(null,new CompanyInfoCreateRequest("title","body",null,null)));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.create(99L,new CompanyInfoCreateRequest("title","body",null,null)));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.create(1L,new CompanyInfoCreateRequest("title","body",null,null)));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.patch(1L,10L,new CompanyInfoPatchRequest("edited",null,5,"HIDDEN")));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.delete(1L,10L));
        verify(repo,never()).saveAndFlush(any()); verify(repo,never()).delete(any()); verify(repo,never()).flush();
        when(repo.saveAndFlush(any())).thenAnswer(invocation -> {
            CompanyInfo entity = invocation.getArgument(0); ReflectionTestUtils.setField(entity,"companyInfoId",12L); return entity;
        });
        var saved = service.create(2L,new CompanyInfoCreateRequest("title","body",null,null));
        assertEquals("2",saved.memberId()); assertEquals("PUBLISHED",saved.status()); assertEquals(0, saved.displayOrder());
        assertEquals(saved.createdAt(),saved.updatedAt()); assertEquals(0,saved.createdAt().getNano()%1000);
        assertEquals(AT,service.patch(2L,10L,new CompanyInfoPatchRequest("title",null,null,null)).updatedAt()); verify(repo,never()).flush();
        var edited = service.patch(2L,10L,new CompanyInfoPatchRequest("edited",null,5,"HIDDEN"));
        assertEquals("edited", edited.title()); assertEquals(5, edited.displayOrder()); assertEquals("HIDDEN",edited.status()); assertEquals("2",edited.memberId());
        assertTrue(edited.updatedAt().isAfter(AT)); verify(repo).flush();
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.patch(2L,99L,new CompanyInfoPatchRequest("edited",null,5,"HIDDEN")));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.delete(2L,99L));
        service.delete(2L,10L); verify(repo).delete(row);
    }

    @Test void inquiryOwnerAdminReadAndWaitingCrudState() {
        var inquiries = mock(InquiryRepository.class);
        var answers = mock(InquiryAnswerRepository.class);
        var service = new InquiryService(inquiries,answers,members);
        Inquiry row = inquiry(10L,1L,"WAITING");
        Inquiry foreign = inquiry(11L,3L,"WAITING");
        when(inquiries.findByMemberId(1L)).thenReturn(List.of(row));
        when(inquiries.findAll()).thenReturn(List.of(row,foreign));
        when(inquiries.findById(10L)).thenReturn(Optional.of(row));
        when(inquiries.findLockedByInquiryId(10L)).thenReturn(Optional.of(row));
        assertEquals(1,service.list(1L).size()); assertEquals(2,service.list(2L).size());
        assertEquals("10",service.get(2L,10L).inquiryId());
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(3L,10L));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.list(null));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.list(99L));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.create(2L,new InquiryCreateRequest("ACCOUNT","title","body")));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.patch(2L,10L,new InquiryPatchRequest(null,"new",null)));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.delete(2L,10L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.patch(3L,10L,new InquiryPatchRequest(null,"new",null)));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.delete(3L,10L));
        verify(inquiries,never()).saveAndFlush(any()); verify(inquiries,never()).delete(any()); verify(inquiries,never()).flush();
        when(inquiries.saveAndFlush(any())).thenAnswer(invocation -> {
            Inquiry value=invocation.getArgument(0); ReflectionTestUtils.setField(value,"inquiryId",12L); return value;
        });
        var created=service.create(1L,new InquiryCreateRequest("ACCOUNT","title","body"));
        assertEquals("WAITING", created.status()); assertEquals("1",created.memberId());
        assertEquals(AT,service.patch(1L,10L,new InquiryPatchRequest(null,"title",null)).updatedAt());
        verify(inquiries,never()).flush();
        assertEquals("edited",service.patch(1L,10L,new InquiryPatchRequest(null,"edited",null)).title());
        assertEquals("body",row.getContent());
        service.delete(1L,10L); verify(inquiries).delete(row);
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(1L,99L));
    }

    @Test void inquiryAnswerAdminTransitionsPrivacyAndRejection() {
        var inquiries=mock(InquiryRepository.class); var answers=mock(InquiryAnswerRepository.class);
        var service=new InquiryService(inquiries,answers,members);
        Inquiry row=inquiry(10L,1L,"WAITING");
        when(inquiries.findById(10L)).thenReturn(Optional.of(row));
        when(inquiries.findLockedByInquiryId(10L)).thenReturn(Optional.of(row));
        var req=new InquiryAnswerRequest("answer");
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.createAnswer(null,10L,req));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.createAnswer(1L,10L,req));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.patchAnswer(1L,10L,req));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.deleteAnswer(1L,10L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.getAnswer(3L,10L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.getAnswer(1L,10L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.createAnswer(2L,99L,req));
        verify(answers,never()).saveAndFlush(any()); verify(answers,never()).delete(any());
        when(answers.saveAndFlush(any())).thenAnswer(invocation -> {
            InquiryAnswer value=invocation.getArgument(0); ReflectionTestUtils.setField(value,"answerId",20L); return value;
        });
        var saved=service.createAnswer(2L,10L,req);
        assertEquals("ANSWERED",row.getStatus()); assertEquals("2",saved.memberId());
        var answer=new InquiryAnswer(); ReflectionTestUtils.setField(answer,"answerId",20L);
        answer.setInquiryId(10L); answer.setMemberId(2L); answer.setContent("answer"); answer.setCreatedAt(AT); answer.setUpdatedAt(AT);
        when(answers.findByInquiryId(10L)).thenReturn(Optional.of(answer));
        when(answers.findLockedByInquiryId(10L)).thenReturn(Optional.of(answer));
        assertNull(service.getAnswer(1L,10L).memberId());
        assertEquals("2",service.getAnswer(2L,10L).memberId());
        error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",()->service.createAnswer(2L,10L,req));
        error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",()->service.patch(1L,10L,new InquiryPatchRequest(null,"new",null)));
        error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",()->service.delete(1L,10L));
        verify(inquiries,never()).delete(any());
        assertEquals(AT,service.patchAnswer(2L,10L,req).updatedAt());
        verify(answers,never()).flush();
        assertEquals("updated",service.patchAnswer(2L,10L,new InquiryAnswerRequest("updated")).content());
        assertEquals("ANSWERED",row.getStatus());
        service.deleteAnswer(2L,10L);
        verify(answers).delete(answer); assertEquals("WAITING",row.getStatus());
    }

    @Test void inquiryAnswerMapsOnlyApprovedUniqueFailureAndPreservesParent() {
        var inquiries=mock(InquiryRepository.class); var answers=mock(InquiryAnswerRepository.class);
        var service=new InquiryService(inquiries,answers,members);
        Inquiry row=inquiry(10L,1L,"WAITING");
        when(inquiries.findLockedByInquiryId(10L)).thenReturn(Optional.of(row));
        when(answers.saveAndFlush(any())).thenThrow(new org.springframework.dao.DataIntegrityViolationException("fixture",
                new java.sql.SQLException("UNIQUE_INQUIRY_ANSWERS_57", "23000", 1)));
        error(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED",()->service.createAnswer(2L,10L,new InquiryAnswerRequest("answer")));
        assertEquals("WAITING",row.getStatus()); assertEquals(AT,row.getUpdatedAt()); verify(inquiries,never()).flush();
    }

    @Test void analysisReadFilterJsonOwnershipAndDeleteOrder() {
        var aids=mock(HearingAidRepository.class); var settings=mock(HearingAidSettingRepository.class);
        var analyses=mock(MlAnalysisResultRepository.class); var recs=mock(RecommendationRepository.class);
        var service=new MlAnalysisService(members,aids,settings,analyses,recs,JsonMapper.builder().build(), mock(MlAnalysisInputService.class), mock(MlAnalysisSaveService.class), mock(MlResponseValidator.class), mock(FastApiClient.class), new kim.boot.hearinghealthcare.common.ExecutionGate());
        var first=analysis(10L,1L,4L,"HEARING_AID_SETTING_RECOMMENDATION");
        var noAid=analysis(11L,1L,null,"HEARING_CHANGE_PREDICTION");
        var wrong=analysis(12L,3L,4L,"HEARING_AID_SETTING_RECOMMENDATION");
        when(aids.findById(4L)).thenReturn(Optional.of(aid(4L,1L)));
        when(aids.findLockedByHearingAidId(4L)).thenReturn(Optional.of(aid(4L,1L)));
        when(analyses.findByMemberId(1L)).thenReturn(List.of(first,noAid));
        when(analyses.findById(10L)).thenReturn(Optional.of(first));
        when(analyses.findById(11L)).thenReturn(Optional.of(noAid));
        when(analyses.findById(12L)).thenReturn(Optional.of(wrong));
        when(analyses.findLockedByAnalysisId(10L)).thenReturn(Optional.of(first));
        when(analyses.findLockedByAnalysisId(11L)).thenReturn(Optional.of(noAid));
        var linked=rec(20L,10L,4L,null);
        when(recs.findByAnalysisId(10L)).thenReturn(Optional.of(linked));
        assertEquals(2,service.list(1L,null).size());
        assertEquals(List.of("10"),service.list(1L,"HEARING_AID_SETTING_RECOMMENDATION").stream().map(MlAnalysisResponse::analysisId).toList());
        assertTrue(service.get(1L,10L).inputData().isObject());
        assertTrue(service.get(1L,10L).resultData().get("score").isNumber());
        assertNull(service.get(1L,11L).hearingAidId());
        error(HttpStatus.BAD_REQUEST,"INVALID_VALUE",()->service.list(1L,"OTHER"));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(1L,12L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.delete(1L,12L));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.list(2L,null));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.delete(null,10L));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.get(99L,10L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(1L,99L));
        verify(recs,never()).delete(any()); verify(analyses,never()).delete(any());
        clearInvocations(members,aids,analyses,recs);
        var order=inOrder(members,aids,analyses,recs);
        service.delete(1L,10L);
        order.verify(members).findLockedByMemberId(1L);
        order.verify(aids).findLockedByHearingAidId(4L);
        order.verify(analyses).findLockedByAnalysisId(10L);
        order.verify(recs).delete(linked); order.verify(recs).flush(); order.verify(analyses).delete(first); order.verify(analyses).flush();
        service.delete(1L,11L); verify(analyses).delete(noAid);
    }

    @Test void analysisRejectsMalformedJsonAndInconsistentRecommendationBeforeDelete() {
        var aids=mock(HearingAidRepository.class); var settings=mock(HearingAidSettingRepository.class);
        var analyses=mock(MlAnalysisResultRepository.class); var recs=mock(RecommendationRepository.class);
        var service=new MlAnalysisService(members,aids,settings,analyses,recs,JsonMapper.builder().build(), mock(MlAnalysisInputService.class), mock(MlAnalysisSaveService.class), mock(MlResponseValidator.class), mock(FastApiClient.class), new kim.boot.hearinghealthcare.common.ExecutionGate());
        var row=analysis(10L,1L,4L,"HEARING_AID_SETTING_RECOMMENDATION");
        when(analyses.findById(10L)).thenReturn(Optional.of(row));
        when(analyses.findLockedByAnalysisId(10L)).thenReturn(Optional.of(row));
        when(aids.findById(4L)).thenReturn(Optional.of(aid(4L,1L)));
        when(aids.findLockedByHearingAidId(4L)).thenReturn(Optional.of(aid(4L,1L)));
        row.setResultData("[]");
        error(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_SERVER_ERROR",()->service.get(1L,10L));
        row.setResultData("{broken");
        error(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_SERVER_ERROR",()->service.get(1L,10L));
        when(recs.findByAnalysisId(10L)).thenReturn(Optional.of(rec(20L,10L,9L,null)));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.delete(1L,10L));
        row.setHearingAidId(9L);
        when(aids.findById(9L)).thenReturn(Optional.of(aid(9L,3L)));
        when(aids.findLockedByHearingAidId(9L)).thenReturn(Optional.of(aid(9L,3L)));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(1L,10L));
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.delete(1L,10L));
        verify(recs,never()).delete(any()); verify(analyses,never()).delete(any());
    }

    @Test void recommendationsEnforceAnalysisAidAndSettingOwnershipAndFilter() {
        var aids=mock(HearingAidRepository.class); var settings=mock(HearingAidSettingRepository.class);
        var analyses=mock(MlAnalysisResultRepository.class); var recs=mock(RecommendationRepository.class);
        var service=new RecommendationService(members,aids,settings,analyses,recs);
        var owned=aid(4L,1L); var other=aid(5L,3L);
        var valid=rec(20L,10L,4L,null); var wrongOwner=rec(21L,11L,4L,null); var wrongSetting=rec(22L,10L,4L,77L);
        var alien=rec(23L,12L,5L,null); var mismatchedAid=rec(24L,13L,4L,null);
        when(aids.findByMemberId(1L)).thenReturn(List.of(owned));
        when(aids.findById(4L)).thenReturn(Optional.of(owned)); when(aids.findById(5L)).thenReturn(Optional.of(other));
        when(analyses.findById(10L)).thenReturn(Optional.of(analysis(10L,1L,4L,"HEARING_AID_SETTING_RECOMMENDATION")));
        when(analyses.findById(11L)).thenReturn(Optional.of(analysis(11L,3L,4L,"HEARING_AID_SETTING_RECOMMENDATION")));
        when(analyses.findById(12L)).thenReturn(Optional.of(analysis(12L,3L,5L,"HEARING_AID_SETTING_RECOMMENDATION")));
        when(analyses.findById(13L)).thenReturn(Optional.of(analysis(13L,1L,5L,"HEARING_AID_SETTING_RECOMMENDATION")));
        var foreignSetting=new HearingAidSetting(); foreignSetting.setHearingAidId(5L);
        when(settings.findById(77L)).thenReturn(Optional.of(foreignSetting));
        when(recs.findByHearingAidId(4L)).thenReturn(List.of(valid,wrongOwner,wrongSetting,mismatchedAid));
        for (var rec : List.of(valid,wrongOwner,wrongSetting,alien,mismatchedAid)) when(recs.findById(rec.getRecommendationId())).thenReturn(Optional.of(rec));
        assertEquals(List.of("20"),service.list(1L,null).stream().map(RecommendationResponse::recommendationId).toList());
        assertEquals(1,service.list(1L,4L).size()); assertNull(service.get(1L,20L).settingId());
        error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.list(1L,5L));
        for (long id : new long[]{21L,22L,23L,24L,99L}) error(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",()->service.get(1L,id));
        error(HttpStatus.FORBIDDEN,"FORBIDDEN",()->service.list(2L,null));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.get(null,20L));
        error(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED",()->service.list(99L,null));
        verify(recs,never()).delete(any()); verify(recs,never()).save(any());
    }

    private static Inquiry inquiry(Long id,Long member,String status) {
        Inquiry row=new Inquiry(); ReflectionTestUtils.setField(row,"inquiryId",id);
        row.setMemberId(member); row.setCategory("ACCOUNT"); row.setTitle("title"); row.setContent("body");
        row.setStatus(status); row.setCreatedAt(AT); row.setUpdatedAt(AT); return row;
    }
    private static HearingAid aid(Long id,Long member) {
        HearingAid row=new HearingAid(); ReflectionTestUtils.setField(row,"hearingAidId",id); row.setMemberId(member); return row;
    }
    private static MlAnalysisResult analysis(Long id,Long member,Long aid,String type) {
        MlAnalysisResult row=new MlAnalysisResult(); ReflectionTestUtils.setField(row,"analysisId",id);
        row.setMemberId(member); row.setHearingAidId(aid); row.setAnalysisType(type); row.setLearningType("SUPERVISED");
        row.setAnalysisKey("a".repeat(64)); row.setModelVersion("v1"); row.setInputData("{\"feature\":1}");
        row.setResultData("{\"score\":0.5}"); row.setDataSource("SYNTHETIC"); row.setCreatedAt(AT); row.setAnalyzedAt(AT); return row;
    }
    private static Recommendation rec(Long id,Long analysis,Long aid,Long setting) {
        Recommendation row=new Recommendation(); ReflectionTestUtils.setField(row,"recommendationId",id);
        row.setAnalysisId(analysis); row.setHearingAidId(aid); row.setSettingId(setting); row.setRecommendationKey("b".repeat(64));
        row.setVolumeLevel(BigDecimal.TEN); row.setNoiseReductionLevel(BigDecimal.TEN); row.setCreatedAt(AT); return row;
    }
    private static void error(HttpStatus status,String reason,org.junit.jupiter.api.function.Executable action) {
        var error=assertThrows(ResponseStatusException.class,action);
        assertEquals(status,error.getStatusCode()); assertEquals(reason,error.getReason());
    }
}
