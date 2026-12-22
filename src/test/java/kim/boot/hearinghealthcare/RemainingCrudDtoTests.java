package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import tools.jackson.databind.json.JsonMapper;

class RemainingCrudDtoTests {
    private final JsonMapper json = JsonMapper.builder().build();

    @Test void noticeRequiredFieldsDefaultsAndPatchContract() {
        var valid = json.createObjectNode().put("title", "title").put("content", "line 1\nline 2");
        var request = NoticeCreateRequest.fromJson(valid);
        assertEquals("line 1\nline 2", request.content());
        assertNull(request.status());
        assertEquals("HIDDEN", NoticePatchRequest.fromJson(json.createObjectNode().put("status", "HIDDEN")).status());
        assertNull(NoticePatchRequest.fromJson(json.createObjectNode().put("title", "new")).content());
        reject("INVALID_REQUEST", () -> NoticeCreateRequest.fromJson(json.createObjectNode().put("title", "x")));
        reject("INVALID_REQUEST", () -> NoticePatchRequest.fromJson(json.createObjectNode().putNull("status")));
        reject("INVALID_VALUE", () -> NoticeCreateRequest.fromJson(valid.deepCopy().put("title", "x".repeat(201))));
        reject("INVALID_VALUE", () -> NoticeCreateRequest.fromJson(valid.deepCopy().put("content", "   ")));
        reject("INVALID_DATA_TYPE", () -> NoticePatchRequest.fromJson(json.createObjectNode().put("title", 4)));
        reject("INVALID_VALUE", () -> NoticeCreateRequest.fromJson(valid.deepCopy().put("status", "ACTIVE")));
        reject("INVALID_REQUEST", () -> NoticeCreateRequest.fromJson(valid.deepCopy().put("member_id", "1")));
        reject("INVALID_VALUE", () -> NoticePatchRequest.fromJson(json.createObjectNode()));
    }

    @Test void faqCategoryOrderRequiredTextAndPatchContract() {
        var valid = json.createObjectNode().put("category", "AI_ML").put("question", "question").put("answer", "answer");
        assertNull(FaqCreateRequest.fromJson(valid).displayOrder());
        assertNull(FaqCreateRequest.fromJson(valid).status());
        assertEquals(Integer.MAX_VALUE, FaqPatchRequest.fromJson(json.createObjectNode().put("display_order", Integer.MAX_VALUE)).displayOrder());
        reject("INVALID_VALUE", () -> FaqCreateRequest.fromJson(valid.deepCopy().put("category", "UNKNOWN")));
        reject("INVALID_VALUE", () -> FaqCreateRequest.fromJson(valid.deepCopy().put("question", "a".repeat(501))));
        reject("INVALID_VALUE", () -> FaqCreateRequest.fromJson(valid.deepCopy().put("answer", "")));
        reject("INVALID_VALUE", () -> FaqPatchRequest.fromJson(json.createObjectNode().put("display_order", -1)));
        reject("INVALID_DATA_TYPE", () -> FaqPatchRequest.fromJson(json.createObjectNode().put("display_order", 1.5)));
        reject("INVALID_REQUEST", () -> FaqPatchRequest.fromJson(json.createObjectNode().putNull("answer")));
        reject("INVALID_REQUEST", () -> FaqCreateRequest.fromJson(valid.deepCopy().put("faq_id","1")));
        reject("INVALID_VALUE", () -> FaqPatchRequest.fromJson(json.createObjectNode()));
        reject("INVALID_VALUE", () -> FaqPatchRequest.fromJson(json.createObjectNode().put("status","ACTIVE")));
    }

    @Test void companyInfoSupportsMultipleOrderedSectionsAndValidatesFields() {
        var valid = json.createObjectNode().put("title", "소개").put("content", "a".repeat(1000));
        assertEquals(1000, CompanyInfoCreateRequest.fromJson(valid).content().length());
        assertNull(CompanyInfoCreateRequest.fromJson(valid).displayOrder());
        var patch = CompanyInfoPatchRequest.fromJson(json.createObjectNode().put("display_order", 0));
        assertEquals(0,patch.displayOrder());
        assertNull(patch.title());
        reject("INVALID_VALUE", () -> CompanyInfoCreateRequest.fromJson(valid.deepCopy().put("title", "a".repeat(201))));
        reject("INVALID_VALUE", () -> CompanyInfoPatchRequest.fromJson(json.createObjectNode().put("display_order", 2147483648L)));
        reject("INVALID_DATA_TYPE", () -> CompanyInfoPatchRequest.fromJson(json.createObjectNode().put("display_order", "1")));
        reject("INVALID_REQUEST", () -> CompanyInfoPatchRequest.fromJson(json.createObjectNode().putNull("content")));
        reject("INVALID_VALUE", () -> CompanyInfoPatchRequest.fromJson(json.createObjectNode().put("status", "UNKNOWN")));
        reject("INVALID_VALUE", () -> CompanyInfoPatchRequest.fromJson(json.createObjectNode()));
    }

    @Test void inquiryAndAnswerRejectClientStateIdentityAndInvalidBody() {
        var valid = json.createObjectNode().put("category","ACCOUNT").put("title","title").put("content","body");
        assertEquals("ACCOUNT", InquiryCreateRequest.fromJson(valid).category());
        assertNull(InquiryPatchRequest.fromJson(json.createObjectNode().put("content","edit")).title());
        assertEquals("answer",InquiryAnswerRequest.fromJson(json.createObjectNode().put("content","answer")).content());
        reject("INVALID_REQUEST", () -> InquiryCreateRequest.fromJson(valid.deepCopy().put("status","ANSWERED")));
        reject("INVALID_REQUEST", () -> InquiryPatchRequest.fromJson(json.createObjectNode().put("member_id","1")));
        reject("INVALID_VALUE", () -> InquiryCreateRequest.fromJson(valid.deepCopy().put("category","BAD")));
        reject("INVALID_VALUE", () -> InquiryCreateRequest.fromJson(valid.deepCopy().put("title","t".repeat(201))));
        reject("INVALID_REQUEST", () -> InquiryPatchRequest.fromJson(json.createObjectNode().putNull("content")));
        reject("INVALID_VALUE", () -> InquiryPatchRequest.fromJson(json.createObjectNode()));
        reject("INVALID_REQUEST", () -> InquiryAnswerRequest.fromJson(json.createObjectNode()));
        reject("INVALID_REQUEST", () -> InquiryAnswerRequest.fromJson(json.createObjectNode().put("content","answer").put("member_id","1")));
        reject("INVALID_VALUE", () -> InquiryAnswerRequest.fromJson(json.createObjectNode().put("content","  ")));
        reject("INVALID_DATA_TYPE", () -> InquiryAnswerRequest.fromJson(json.createObjectNode().put("content", 1)));
    }

    private void reject(String reason, org.junit.jupiter.api.function.Executable action) {
        assertEquals(reason, assertThrows(ResponseStatusException.class, action).getReason());
    }
}
