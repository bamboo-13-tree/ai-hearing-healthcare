package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.MemberCreateRequest;
import kim.boot.hearinghealthcare.dto.MemberEmailPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPasswordPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class MemberDtoValidationTests {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Test
    void parsesValidCreateRequestAndPreservesRawStrings() {
        ObjectNode input = validCreateInput();
        input.put("password", "  Abc한글!😀  ");
        input.put("password_confirm", "  Abc한글!😀  ");

        MemberCreateRequest request = MemberCreateRequest.fromJson(input);

        assertEquals("Member_01", request.getLoginId());
        assertEquals("  Abc한글!😀  ", request.getPassword());
        assertEquals("  Abc한글!😀  ", request.getPasswordConfirm());
        assertEquals("회원 이름", request.getMemberName());
        assertEquals("Member01@Example.com", request.getEmail());
    }

    @Test
    void rejectsNonObjectCreateInputs() {
        List<JsonNode> invalidInputs = List.of(
                JSON.createArrayNode(),
                JSON.valueToTree("text"),
                JSON.getNodeFactory().numberNode(1),
                JSON.getNodeFactory().booleanNode(true));

        assertCode("INVALID_REQUEST", () -> MemberCreateRequest.fromJson(null));
        for (JsonNode input : invalidInputs) {
            assertCode("INVALID_DATA_TYPE", () -> MemberCreateRequest.fromJson(input));
        }
    }

    @Test
    void rejectsMissingNullAndWrongTypeCreateFields() {
        List<String> fields = List.of(
                "login_id", "password", "password_confirm", "member_name", "email");

        for (String field : fields) {
            ObjectNode missing = validCreateInput();
            missing.remove(field);
            assertCode("INVALID_REQUEST", () -> MemberCreateRequest.fromJson(missing));

            ObjectNode nullValue = validCreateInput();
            nullValue.putNull(field);
            assertCode("INVALID_REQUEST", () -> MemberCreateRequest.fromJson(nullValue));

            ObjectNode number = validCreateInput();
            number.put(field, 123);
            assertCode("INVALID_DATA_TYPE", () -> MemberCreateRequest.fromJson(number));

            ObjectNode bool = validCreateInput();
            bool.put(field, true);
            assertCode("INVALID_DATA_TYPE", () -> MemberCreateRequest.fromJson(bool));
        }
    }

    @Test
    void rejectsDisallowedCreateFields() {
        for (String field : List.of("role", "member_id", "password_hash")) {
            ObjectNode input = validCreateInput();
            input.put(field, "not-allowed");
            assertCode("INVALID_REQUEST", () -> MemberCreateRequest.fromJson(input));
        }
    }

    @Test
    void parsesMemberNamePatchAndRejectsEmptyNullWrongTypeAndUnknownField() {
        ObjectNode valid = JSON.createObjectNode().put("member_name", " 회원 이름 ");
        MemberPatchRequest request = MemberPatchRequest.fromJson(valid);

        assertTrue(request.hasMemberName());
        assertEquals(" 회원 이름 ", request.getMemberName());
        assertCode("INVALID_REQUEST", () -> MemberPatchRequest.fromJson(JSON.createObjectNode()));
        assertCode("INVALID_REQUEST", () -> MemberPatchRequest.fromJson(
                JSON.createObjectNode().putNull("member_name")));
        assertCode("INVALID_DATA_TYPE", () -> MemberPatchRequest.fromJson(
                JSON.createObjectNode().put("member_name", 1)));
        assertCode("INVALID_REQUEST", () -> MemberPatchRequest.fromJson(
                JSON.createObjectNode().put("email", "member@example.com")));
    }

    @Test
    void validatesEmailPatchStructureWithoutNormalizingEmail() {
        MemberEmailPatchRequest request = MemberEmailPatchRequest.fromJson(
                JSON.createObjectNode().put("email", " Member@Example.com "));

        assertEquals(" Member@Example.com ", request.getEmail());
        assertCode("INVALID_REQUEST", () -> MemberEmailPatchRequest.fromJson(
                JSON.createObjectNode()));
        assertCode("INVALID_REQUEST", () -> MemberEmailPatchRequest.fromJson(
                JSON.createObjectNode().putNull("email")));
        assertCode("INVALID_DATA_TYPE", () -> MemberEmailPatchRequest.fromJson(
                JSON.createObjectNode().put("email", 1)));
        assertCode("INVALID_REQUEST", () -> MemberEmailPatchRequest.fromJson(
                JSON.createObjectNode()
                        .put("email", "member@example.com")
                        .put("role", "ADMIN")));
    }

    @Test
    void validatesPasswordPatchStructureAndPreservesEveryCharacter() {
        String current = " Current 한글!😀 Password ";
        String decomposed = " New A\u030A 한글!😀 Password ";
        ObjectNode input = JSON.createObjectNode()
                .put("current_password", current)
                .put("new_password", decomposed)
                .put("new_password_confirm", decomposed);

        MemberPasswordPatchRequest request = MemberPasswordPatchRequest.fromJson(input);

        assertEquals(current, request.getCurrentPassword());
        assertEquals(decomposed, request.getNewPassword());
        assertEquals(decomposed, request.getNewPasswordConfirm());
        assertFalse(request.getNewPassword().equals(" New Å 한글!😀 Password "));

        for (String field : List.of(
                "current_password", "new_password", "new_password_confirm")) {
            ObjectNode missing = input.deepCopy();
            missing.remove(field);
            assertCode("INVALID_REQUEST", () -> MemberPasswordPatchRequest.fromJson(missing));

            ObjectNode nullValue = input.deepCopy();
            nullValue.putNull(field);
            assertCode("INVALID_REQUEST", () -> MemberPasswordPatchRequest.fromJson(nullValue));

            ObjectNode wrongType = input.deepCopy();
            wrongType.put(field, false);
            assertCode("INVALID_DATA_TYPE", () -> MemberPasswordPatchRequest.fromJson(wrongType));
        }

        ObjectNode unknown = input.deepCopy();
        unknown.put("role", "ADMIN");
        assertCode("INVALID_REQUEST", () -> MemberPasswordPatchRequest.fromJson(unknown));
    }

    @Test
    void serializesMemberResponseWithOnlyApprovedSnakeCaseFields() throws Exception {
        JsonMapper mapper = JsonMapper.builder()
                .propertyNamingStrategy(tools.jackson.databind.PropertyNamingStrategies.SNAKE_CASE)
                .build();
        MemberResponse response = new MemberResponse(
                "123",
                "member_01",
                "회원 이름",
                "member@example.com",
                "USER",
                LocalDateTime.of(2026, 12, 21, 10, 20, 30),
                LocalDateTime.of(2026, 12, 21, 11, 20, 30));

        JsonNode json = mapper.valueToTree(response);

        assertEquals(7, json.size());
        assertEquals("123", json.get("member_id").stringValue());
        assertEquals("member_01", json.get("login_id").stringValue());
        assertTrue(json.has("member_name"));
        assertTrue(json.has("email"));
        assertTrue(json.has("role"));
        assertTrue(json.has("created_at"));
        assertTrue(json.has("updated_at"));
        assertFalse(json.has("password"));
        assertFalse(json.has("password_hash"));
    }

    private ObjectNode validCreateInput() {
        return JSON.createObjectNode()
                .put("login_id", "Member_01")
                .put("password", "Valid Password 123!")
                .put("password_confirm", "Valid Password 123!")
                .put("member_name", "회원 이름")
                .put("email", "Member01@Example.com");
    }

    private void assertCode(String expectedCode, Runnable action) {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                action::run);
        assertEquals(expectedCode, exception.getReason());
    }
}
