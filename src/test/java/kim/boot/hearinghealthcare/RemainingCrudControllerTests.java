package kim.boot.hearinghealthcare;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.common.GlobalExceptionHandler;
import kim.boot.hearinghealthcare.controller.*;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.service.*;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

class RemainingCrudControllerTests {
    private static final LocalDateTime AT=LocalDateTime.of(2026,12,22,10,0);
    private final JsonMapper json=JsonMapper.builder().propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
    private MockMvc mvc(Object controller) {
        return MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new JacksonJsonHttpMessageConverter(json)).build();
    }

    @Test void noticeHttpContract() throws Exception {
        var service=mock(NoticeService.class);
        var response=new NoticeResponse("10","2","title","body","PUBLISHED",AT,AT);
        when(service.list(null)).thenReturn(List.of(response));
        when(service.get(null,10L)).thenReturn(response);
        when(service.create(eq(2L),any())).thenReturn(response);
        when(service.patch(eq(2L),eq(10L),any())).thenReturn(response);
        when(service.create(eq(1L),any())).thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN,"FORBIDDEN"));
        when(service.get(null,99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND"));
        var mvc=mvc(new NoticeController(service));
        mvc.perform(get("/api/notices")).andExpect(status().isOk()).andExpect(jsonPath("$[0].notice_id").value("10"));
        mvc.perform(get("/api/notices/10")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PUBLISHED"));
        mvc.perform(post("/api/notices").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"title\",\"content\":\"body\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.notice_id").isString());
        mvc.perform(patch("/api/notices/10").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"edited\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.notice_id").value("10"));
        mvc.perform(delete("/api/notices/10").requestAttr("verifiedMemberId",2L)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(post("/api/notices").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"title\",\"content\":\"body\"}")).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(get("/api/notices/99")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(patch("/api/notices/10").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":null}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        verify(service).list(null); verify(service).get(null,10L); verify(service).delete(2L,10L);
        verify(service).patch(eq(2L),eq(10L),any());
    }

    @Test void faqHttpContract() throws Exception {
        var service=mock(FaqService.class);
        var response=new FaqResponse("10","2","OTHER","question","answer",0,"PUBLISHED",AT,AT);
        when(service.list(null)).thenReturn(List.of(response));
        when(service.get(null,10L)).thenReturn(response);
        when(service.create(eq(2L),any())).thenReturn(response);
        when(service.patch(eq(2L),eq(10L),any())).thenReturn(response);
        when(service.create(eq(1L),any())).thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN,"FORBIDDEN"));
        when(service.get(null,99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND"));
        var mvc=mvc(new FaqController(service));
        mvc.perform(get("/api/faqs")).andExpect(status().isOk()).andExpect(jsonPath("$[0].faq_id").value("10"));
        mvc.perform(get("/api/faqs/10")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PUBLISHED"));
        mvc.perform(post("/api/faqs").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"category\":\"OTHER\",\"question\":\"question\",\"answer\":\"answer\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.faq_id").isString());
        mvc.perform(patch("/api/faqs/10").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"display_order\":1}")).andExpect(status().isOk()).andExpect(jsonPath("$.faq_id").value("10"));
        mvc.perform(delete("/api/faqs/10").requestAttr("verifiedMemberId",2L)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(post("/api/faqs").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"category\":\"OTHER\",\"question\":\"question\",\"answer\":\"answer\"}")).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(get("/api/faqs/99")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(patch("/api/faqs/10").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":null}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        verify(service).list(null); verify(service).get(null,10L); verify(service).delete(2L,10L);
        verify(service).patch(eq(2L),eq(10L),any());
    }

    @Test void companyInfoHttpContract() throws Exception {
        var service=mock(CompanyInfoService.class);
        var response=new CompanyInfoResponse("10","2","title","body",0,"PUBLISHED",AT,AT);
        when(service.list(null)).thenReturn(List.of(response));
        when(service.get(null,10L)).thenReturn(response);
        when(service.create(eq(2L),any())).thenReturn(response);
        when(service.patch(eq(2L),eq(10L),any())).thenReturn(response);
        when(service.create(eq(1L),any())).thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN,"FORBIDDEN"));
        when(service.get(null,99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND"));
        var mvc=mvc(new CompanyInfoController(service));
        mvc.perform(get("/api/company-info")).andExpect(status().isOk()).andExpect(jsonPath("$[0].company_info_id").value("10"));
        mvc.perform(get("/api/company-info/10")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PUBLISHED"));
        mvc.perform(post("/api/company-info").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"title\",\"content\":\"body\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.company_info_id").isString());
        mvc.perform(patch("/api/company-info/10").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"edited\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.company_info_id").value("10"));
        mvc.perform(delete("/api/company-info/10").requestAttr("verifiedMemberId",2L)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(post("/api/company-info").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"title\",\"content\":\"body\"}")).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(get("/api/company-info/99")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(patch("/api/company-info/10").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":null}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        verify(service).list(null); verify(service).get(null,10L); verify(service).delete(2L,10L);
        verify(service).patch(eq(2L),eq(10L),any());
    }

    @Test void inquiryAndAnswerHttpContractStateAndPrivacy() throws Exception {
        var service=mock(InquiryService.class);
        var inquiry=new InquiryResponse("10","1","OTHER","title","body","WAITING",AT,AT);
        var answer=new InquiryAnswerResponse("20","10","2","answer",AT,AT);
        var publicAnswer=new InquiryAnswerResponse("20","10",null,"answer",AT,AT);
        when(service.list(1L)).thenReturn(List.of(inquiry)); when(service.get(1L,10L)).thenReturn(inquiry);
        when(service.create(eq(1L),any())).thenReturn(inquiry); when(service.patch(eq(1L),eq(10L),any())).thenReturn(inquiry);
        when(service.getAnswer(1L,10L)).thenReturn(publicAnswer);
        when(service.getAnswer(2L,10L)).thenReturn(answer);
        when(service.createAnswer(eq(2L),eq(10L),any())).thenReturn(answer);
        when(service.patchAnswer(eq(2L),eq(10L),any())).thenReturn(answer);
        when(service.createAnswer(eq(2L),eq(11L),any())).thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,"INQUIRY_ALREADY_ANSWERED"));
        when(service.list(null)).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED,"UNAUTHENTICATED"));
        var mvc=mvc(new InquiryController(service));
        mvc.perform(get("/api/inquiries").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk()).andExpect(jsonPath("$[0].inquiry_id").value("10"));
        mvc.perform(get("/api/inquiries/10").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("WAITING"));
        mvc.perform(post("/api/inquiries").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"category\":\"OTHER\",\"title\":\"title\",\"content\":\"body\"}")).andExpect(status().isCreated());
        mvc.perform(patch("/api/inquiries/10").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"edited\"}")).andExpect(status().isOk());
        mvc.perform(delete("/api/inquiries/10").requestAttr("verifiedMemberId",1L)).andExpect(status().isNoContent());
        mvc.perform(get("/api/inquiries/10/answer").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk())
                .andExpect(jsonPath("$.member_id").doesNotExist()).andExpect(jsonPath("$.answer_id").value("20"));
        mvc.perform(get("/api/inquiries/10/answer").requestAttr("verifiedMemberId",2L)).andExpect(status().isOk()).andExpect(jsonPath("$.member_id").value("2"));
        mvc.perform(post("/api/inquiries/10/answer").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"answer\"}")).andExpect(status().isCreated());
        mvc.perform(patch("/api/inquiries/10/answer").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"new\"}")).andExpect(status().isOk());
        mvc.perform(delete("/api/inquiries/10/answer").requestAttr("verifiedMemberId",2L)).andExpect(status().isNoContent());
        mvc.perform(post("/api/inquiries/11/answer").requestAttr("verifiedMemberId",2L).contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"duplicate\"}")).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INQUIRY_ALREADY_ANSWERED"));
        mvc.perform(get("/api/inquiries").header("member_id","1")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verify(service).delete(1L,10L); verify(service).deleteAnswer(2L,10L); verify(service).list(null);
    }

    @Test void analysisHttpJsonObjectsFilterExecutionAndNoPatchRoute() throws Exception {
        var service=mock(MlAnalysisService.class);
        var response=new MlAnalysisResponse("10",null,"HEARING_CHANGE_PREDICTION","SUPERVISED","v1",null,null,
                json.createObjectNode().put("feature",1),json.createObjectNode().put("score",0.5),"SYNTHETIC",AT,AT);
        when(service.list(1L,"HEARING_CHANGE_PREDICTION")).thenReturn(List.of(response));
        when(service.get(1L,10L)).thenReturn(response);
        var mvc=mvc(new MlAnalysisController(service));
        mvc.perform(get("/api/ml/analyses").param("analysis_type","HEARING_CHANGE_PREDICTION").requestAttr("verifiedMemberId",1L))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].analysis_id").value("10")).andExpect(jsonPath("$[0].input_data.feature").value(1));
        mvc.perform(get("/api/ml/analyses/10").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk())
                .andExpect(jsonPath("$.result_data.score").value(0.5)).andExpect(jsonPath("$.analysis_key").doesNotExist());
        mvc.perform(delete("/api/ml/analyses/10").requestAttr("verifiedMemberId",1L)).andExpect(status().isNoContent());
        mvc.perform(post("/api/ml/analyses").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
        when(service.analyze(eq(1L), any())).thenReturn(new MlAnalysisService.AnalysisOutcome(response, true),
                new MlAnalysisService.AnalysisOutcome(response, false));
        String input = "{\"analysis_type\":\"HEARING_CHANGE_PREDICTION\",\"hearing_test_id\":\"8\",\"ear_side\":\"LEFT\",\"frequency_hz\":1000}";
        mvc.perform(post("/api/ml/analyses").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content(input))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.analysis_id").value("10"));
        mvc.perform(post("/api/ml/analyses").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content(input))
                .andExpect(status().isOk()).andExpect(jsonPath("$.analysis_id").value("10"));
        mvc.perform(patch("/api/ml/analyses/10").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isMethodNotAllowed());
        verify(service).list(1L,"HEARING_CHANGE_PREDICTION"); verify(service).delete(1L,10L);
    }

    @Test void recommendationReadOnlyHttpStringFilterAndNoInternalKey() throws Exception {
        var service=mock(RecommendationService.class);
        var response=new RecommendationResponse("20","10","4",null,BigDecimal.TEN,BigDecimal.TEN,null,null,AT);
        when(service.list(1L,4L)).thenReturn(List.of(response)); when(service.get(1L,20L)).thenReturn(response);
        var mvc=mvc(new RecommendationController(service));
        mvc.perform(get("/api/recommendations").param("hearing_aid_id","4").requestAttr("verifiedMemberId",1L))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].recommendation_id").value("20"));
        mvc.perform(get("/api/recommendations/20").requestAttr("verifiedMemberId",1L)).andExpect(status().isOk())
                .andExpect(jsonPath("$.volume_level").value(10)).andExpect(jsonPath("$.recommendation_key").doesNotExist());
        mvc.perform(get("/api/recommendations").param("hearing_aid_id","-1").requestAttr("verifiedMemberId",1L))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_VALUE"));
        mvc.perform(delete("/api/recommendations/20").requestAttr("verifiedMemberId",1L)).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/recommendations").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isMethodNotAllowed());
        mvc.perform(patch("/api/recommendations/20").requestAttr("verifiedMemberId",1L).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isMethodNotAllowed());
        verify(service).list(1L,4L); verify(service).get(1L,20L);
    }
}
