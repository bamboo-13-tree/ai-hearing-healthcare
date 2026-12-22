package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kim.boot.hearinghealthcare.common.GlobalExceptionHandler;
import kim.boot.hearinghealthcare.controller.HearingAidController;
import kim.boot.hearinghealthcare.dto.HearingAidCreateRequest;
import kim.boot.hearinghealthcare.dto.HearingAidPatchRequest;
import kim.boot.hearinghealthcare.dto.HearingAidResponse;
import kim.boot.hearinghealthcare.service.HearingAidService;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

class HearingAidControllerTests {

    private final HearingAidService service = mock(HearingAidService.class);
    private final JsonMapper mapper = JsonMapper.builder()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new HearingAidController(service))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setMessageConverters(new JacksonJsonHttpMessageConverter(mapper)).build();

    @Test
    void exposesListAndDetailWithVerifiedMemberId() throws Exception {
        when(service.listMine(1L)).thenReturn(List.of(response("5")));
        when(service.getMine(1L, 5L)).thenReturn(response("5"));

        mockMvc.perform(get("/api/hearing-aids").requestAttr("verifiedMemberId", 1L))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].hearing_aid_id").value("5"));
        mockMvc.perform(get("/api/hearing-aids/5").requestAttr("verifiedMemberId", 1L))
                .andExpect(status().isOk()).andExpect(jsonPath("$.member_id").value("1"));
        verify(service).listMine(1L);
        verify(service).getMine(1L, 5L);
    }

    @Test
    void createsWith201AndParsesOnlyApprovedIdentitySource() throws Exception {
        when(service.create(eq(1L), any(HearingAidCreateRequest.class))).thenReturn(response("5"));

        mockMvc.perform(post("/api/hearing-aids")
                        .requestAttr("verifiedMemberId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"product_id\":\"7\",\"ear_side\":\"LEFT\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.hearing_aid_id").isString());

        ArgumentCaptor<HearingAidCreateRequest> captor =
                ArgumentCaptor.forClass(HearingAidCreateRequest.class);
        verify(service).create(eq(1L), captor.capture());
        assertEquals(7L, captor.getValue().getProductId());
    }

    @Test
    void patchesAndDeletesWithStringPathValidation() throws Exception {
        when(service.patch(eq(1L), eq(5L), any(HearingAidPatchRequest.class)))
                .thenReturn(response("5"));

        mockMvc.perform(patch("/api/hearing-aids/5")
                        .requestAttr("verifiedMemberId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":null}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/hearing-aids/5")
                        .requestAttr("verifiedMemberId", 1L))
                .andExpect(status().isNoContent());
        verify(service).delete(1L, 5L);
    }

    @Test
    void rejectsInvalidBodiesPathsAndClientIdentityBeforeService() throws Exception {
        for (String body : List.of("{}", "{\"ear_side\":null}",
                "{\"nickname\":1}", "{\"member_id\":\"2\",\"nickname\":\"x\"}")) {
            mockMvc.perform(patch("/api/hearing-aids/5")
                            .requestAttr("verifiedMemberId", 1L)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(get("/api/hearing-aids/not-number")
                        .requestAttr("verifiedMemberId", 1L))
                .andExpect(status().isBadRequest());
        verify(service, never()).getMine(1L, 2L);
    }

    @Test
    void serializesElevenFieldsAndNullableProduct() throws Exception {
        when(service.getMine(1L, 5L)).thenReturn(response("5"));
        mockMvc.perform(get("/api/hearing-aids/5").requestAttr("verifiedMemberId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hearing_aid_id").isString())
                .andExpect(jsonPath("$.member_id").isString())
                .andExpect(jsonPath("$.product_id").isEmpty())
                .andExpect(jsonPath("$.manufacturer").exists())
                .andExpect(jsonPath("$.model_name").exists())
                .andExpect(jsonPath("$.ear_side").value("LEFT"))
                .andExpect(jsonPath("$.created_at").exists())
                .andExpect(jsonPath("$.updated_at").exists());
    }

    private HearingAidResponse response(String id) {
        return new HearingAidResponse(id, "1", null, "제조사", "모델", null,
                "LEFT", LocalDate.of(2026, 1, 1), "ACTIVE",
                LocalDateTime.of(2026, 12, 22, 10, 0),
                LocalDateTime.of(2026, 12, 22, 10, 1));
    }
}
