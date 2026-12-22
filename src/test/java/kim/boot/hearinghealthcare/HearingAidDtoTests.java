package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.HearingAidCreateRequest;
import kim.boot.hearinghealthcare.dto.HearingAidPatchRequest;
import kim.boot.hearinghealthcare.dto.HearingAidResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class HearingAidDtoTests {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Test
    void parsesProductAndDirectCreateRequestsWithoutCoercion() {
        HearingAidCreateRequest product = HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().put("product_id", "12").put("ear_side", "LEFT"));
        HearingAidCreateRequest direct = HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().putNull("product_id")
                        .put("manufacturer", " 제조사 ")
                        .put("model_name", " 모델 ")
                        .put("nickname", " 별명 ")
                        .put("ear_side", "RIGHT")
                        .put("purchase_date", "2026-12-22")
                        .put("status", "INACTIVE"));

        assertEquals(12L, product.getProductId());
        assertNull(product.getStatus());
        assertEquals(" 제조사 ", direct.getManufacturer());
        assertEquals(LocalDate.of(2026, 12, 22), direct.getPurchaseDate());
        assertEquals("INACTIVE", direct.getStatus());
    }

    @Test
    void rejectsInvalidCreateShapeFieldsTypesAndDates() {
        assertCode("INVALID_REQUEST", () -> HearingAidCreateRequest.fromJson(null));
        assertCode("INVALID_DATA_TYPE", () -> HearingAidCreateRequest.fromJson(JSON.createArrayNode()));
        assertCode("INVALID_REQUEST", () -> HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().put("ear_side", "LEFT").put("member_id", "1")));
        assertCode("INVALID_REQUEST", () -> HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().putNull("ear_side")));
        assertCode("INVALID_DATA_TYPE", () -> HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().put("ear_side", "LEFT").put("product_id", 1)));
        assertCode("INVALID_VALUE", () -> HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().put("ear_side", "LEFT").put("purchase_date", "2026-02-30")));
        assertCode("INVALID_REQUEST", () -> HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().put("ear_side", "LEFT").putNull("status")));
    }

    @Test
    void enforcesDtoStringCodePointLimits() {
        String oneHundred = "가".repeat(100);
        HearingAidCreateRequest request = HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().put("ear_side", "LEFT").put("manufacturer", oneHundred));
        assertEquals(100, request.getManufacturer().codePointCount(0, request.getManufacturer().length()));

        assertCode("INVALID_VALUE", () -> HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().put("ear_side", "LEFT")
                        .put("manufacturer", "가".repeat(101))));
        assertCode("INVALID_VALUE", () -> HearingAidCreateRequest.fromJson(
                JSON.createObjectNode().put("ear_side", "LEFT")
                        .put("nickname", "😀".repeat(51))));
    }

    @Test
    void patchDistinguishesOmittedNullAndValues() {
        HearingAidPatchRequest request = HearingAidPatchRequest.fromJson(
                JSON.createObjectNode().putNull("product_id").putNull("nickname")
                        .put("ear_side", "RIGHT"));

        assertTrue(request.hasProductId());
        assertNull(request.getProductId());
        assertTrue(request.hasNickname());
        assertNull(request.getNickname());
        assertTrue(request.hasEarSide());
        assertFalse(request.hasManufacturer());
    }

    @Test
    void rejectsEmptyPatchNullRequiredAndUnknownFields() {
        assertCode("INVALID_VALUE", () -> HearingAidPatchRequest.fromJson(JSON.createObjectNode()));
        for (String field : List.of("ear_side", "status")) {
            ObjectNode input = JSON.createObjectNode().putNull(field);
            assertCode("INVALID_REQUEST", () -> HearingAidPatchRequest.fromJson(input));
        }
        assertCode("INVALID_REQUEST", () -> HearingAidPatchRequest.fromJson(
                JSON.createObjectNode().put("created_at", "2026-12-22T10:00:00")));
    }

    @Test
    void serializesOnlyElevenApprovedSnakeCaseFieldsAndStringIds() {
        JsonMapper mapper = JsonMapper.builder()
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
        HearingAidResponse response = new HearingAidResponse(
                "3", "2", null, "제조사", "모델", null, "LEFT",
                LocalDate.of(2026, 1, 1), "ACTIVE",
                LocalDateTime.of(2026, 12, 22, 10, 0),
                LocalDateTime.of(2026, 12, 22, 10, 1));

        JsonNode json = mapper.valueToTree(response);
        assertEquals(11, json.size());
        assertTrue(json.get("hearing_aid_id").isString());
        assertTrue(json.get("member_id").isString());
        assertTrue(json.get("product_id").isNull());
        assertTrue(json.has("created_at"));
        assertTrue(json.has("updated_at"));
        assertFalse(json.has("password_hash"));
    }

    private void assertCode(String code, Runnable action) {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(code, exception.getReason());
    }
}
