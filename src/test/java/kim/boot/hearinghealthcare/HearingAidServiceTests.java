package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.HearingAidCreateRequest;
import kim.boot.hearinghealthcare.dto.HearingAidPatchRequest;
import kim.boot.hearinghealthcare.dto.HearingAidResponse;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.Product;
import kim.boot.hearinghealthcare.repository.HearingAidRepository;
import kim.boot.hearinghealthcare.repository.HearingAidSettingRepository;
import kim.boot.hearinghealthcare.repository.HearingAidStatusLogRepository;
import kim.boot.hearinghealthcare.repository.HearingAidUsageLogRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.MlAnalysisResultRepository;
import kim.boot.hearinghealthcare.repository.ProductRepository;
import kim.boot.hearinghealthcare.repository.RecommendationRepository;
import kim.boot.hearinghealthcare.repository.UserFeedbackRepository;
import kim.boot.hearinghealthcare.service.HearingAidService;

class HearingAidServiceTests {

    private final HearingAidRepository hearingAids = mock(HearingAidRepository.class);
    private final MemberRepository members = mock(MemberRepository.class);
    private final ProductRepository products = mock(ProductRepository.class);
    private final HearingAidSettingRepository settings = mock(HearingAidSettingRepository.class);
    private final HearingAidUsageLogRepository usageLogs = mock(HearingAidUsageLogRepository.class);
    private final HearingAidStatusLogRepository statusLogs = mock(HearingAidStatusLogRepository.class);
    private final UserFeedbackRepository feedbacks = mock(UserFeedbackRepository.class);
    private final MlAnalysisResultRepository analyses = mock(MlAnalysisResultRepository.class);
    private final RecommendationRepository recommendations = mock(RecommendationRepository.class);
    private final HearingAidService service = new HearingAidService(
            hearingAids, members, products, settings, usageLogs, statusLogs,
            feedbacks, analyses, recommendations);

    @BeforeEach
    void commonStubs() {
        Member user = member(1L, "USER");
        when(members.findById(1L)).thenReturn(Optional.of(user));
        when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(user));
        when(hearingAids.save(any(HearingAid.class))).thenAnswer(invocation -> {
            HearingAid value = invocation.getArgument(0);
            if (value.getHearingAidId() == null) {
                setId(value, "hearingAidId", 10L);
            }
            return value;
        });
    }

    @Test
    void listsInRepositoryOrderAndGetsOnlyOwnedDevice() {
        HearingAid first = hearingAid(3L, 1L, null, "A", "M", "LEFT");
        HearingAid second = hearingAid(2L, 1L, 7L, null, null, "RIGHT");
        when(hearingAids.findByMemberIdOrderByCreatedAtDescHearingAidIdDesc(1L))
                .thenReturn(List.of(first, second));
        when(hearingAids.findByHearingAidIdAndMemberId(3L, 1L)).thenReturn(Optional.of(first));

        List<HearingAidResponse> list = service.listMine(1L);
        assertEquals(List.of("3", "2"), List.of(
                list.get(0).getHearingAidId(), list.get(1).getHearingAidId()));
        assertEquals("3", service.getMine(1L, 3L).getHearingAidId());
        verify(hearingAids).findByHearingAidIdAndMemberId(3L, 1L);
    }

    @Test
    void createsProductModeWithLocksDefaultAndTimestamps() {
        Product product = product(7L, "ACTIVE");
        when(products.findLockedByProductId(7L)).thenReturn(Optional.of(product));

        HearingAidResponse response = service.create(1L,
                new HearingAidCreateRequest(7L, null, null, "  오른쪽  ",
                        "RIGHT", LocalDate.now(), null));

        assertEquals("7", response.getProductId());
        assertEquals("오른쪽", response.getNickname());
        assertEquals("ACTIVE", response.getStatus());
        assertEquals(response.getCreatedAt(), response.getUpdatedAt());
        InOrder order = inOrder(members, products, hearingAids);
        order.verify(members).findLockedByMemberId(1L);
        order.verify(products).findLockedByProductId(7L);
        order.verify(hearingAids).save(any(HearingAid.class));
    }

    @Test
    void createsDirectModeAfterTrimmingAndAllowsDuplicates() {
        HearingAidResponse first = service.create(1L,
                new HearingAidCreateRequest(null, " 제조사 ", " 모델 ", null,
                        "LEFT", null, "INACTIVE"));
        HearingAidResponse second = service.create(1L,
                new HearingAidCreateRequest(null, " 제조사 ", " 모델 ", null,
                        "LEFT", null, "INACTIVE"));

        assertEquals("제조사", first.getManufacturer());
        assertEquals("모델", second.getModelName());
        verify(hearingAids, org.mockito.Mockito.times(2)).save(any(HearingAid.class));
        verify(products, never()).findLockedByProductId(any());
    }

    @Test
    void rejectsInvalidModesValuesFutureDateAndInactiveProduct() {
        when(products.findLockedByProductId(7L)).thenReturn(Optional.of(product(7L, "INACTIVE")));
        assertCode("INVALID_VALUE", () -> service.create(1L,
                new HearingAidCreateRequest(7L, "M", null, null, "LEFT", null, null)));
        assertCode("INVALID_VALUE", () -> service.create(1L,
                new HearingAidCreateRequest(null, " ", "Model", null, "LEFT", null, null)));
        assertCode("INVALID_VALUE", () -> service.create(1L,
                new HearingAidCreateRequest(null, "M", "N", null, "BOTH", null, null)));
        assertCode("INVALID_VALUE", () -> service.create(1L,
                new HearingAidCreateRequest(null, "M", "N", null, "LEFT",
                        LocalDate.now().plusDays(1), null)));
        assertCode("INVALID_VALUE", () -> service.create(1L,
                new HearingAidCreateRequest(7L, null, null, null, "LEFT", null, null)));
    }

    @Test
    void patchesBetweenModesAndLocksOnlyChangedProduct() {
        HearingAid device = hearingAid(10L, 1L, 7L, null, null, "LEFT");
        when(hearingAids.findLockedByHearingAidId(10L)).thenReturn(Optional.of(device));

        HearingAidResponse direct = service.patch(1L, 10L, patch(
                null, " New maker ", " New model ", null, null, null, null,
                true, true, true, false, false, false, false));
        assertNull(direct.getProductId());
        assertEquals("New maker", direct.getManufacturer());

        Product active = product(8L, "ACTIVE");
        when(products.findLockedByProductId(8L)).thenReturn(Optional.of(active));
        HearingAidResponse selected = service.patch(1L, 10L, patch(
                8L, null, null, null, null, null, null,
                true, true, true, false, false, false, false));
        assertEquals("8", selected.getProductId());
        assertNull(selected.getManufacturer());
        verify(products).findLockedByProductId(8L);
    }

    @Test
    void allowsOtherPatchForExistingInactiveProductAndNoOpDoesNotSave() {
        HearingAid device = hearingAid(10L, 1L, 7L, null, null, "LEFT");
        device.setNickname("mine");
        when(hearingAids.findLockedByHearingAidId(10L)).thenReturn(Optional.of(device));
        LocalDateTime original = device.getUpdatedAt();

        HearingAidResponse noOp = service.patch(1L, 10L, patch(
                null, null, null, "mine", null, null, null,
                false, false, false, true, false, false, false));
        assertEquals(original, noOp.getUpdatedAt());
        verify(hearingAids, never()).save(any(HearingAid.class));
        verify(products, never()).findLockedByProductId(7L);
    }

    @Test
    void enforcesAuthenticationRoleExistenceAndOwnership() {
        when(members.findById(2L)).thenReturn(Optional.of(member(2L, "ADMIN")));
        when(members.findLockedByMemberId(2L)).thenReturn(Optional.of(member(2L, "ADMIN")));
        when(hearingAids.findLockedByHearingAidId(10L))
                .thenReturn(Optional.of(hearingAid(10L, 9L, null, "M", "N", "LEFT")));

        assertCode("UNAUTHENTICATED", () -> service.listMine(null));
        assertCode("UNAUTHENTICATED", () -> service.listMine(99L));
        assertCode("FORBIDDEN", () -> service.listMine(2L));
        assertCode("RESOURCE_NOT_FOUND", () -> service.patch(1L, 10L, patch(
                null, null, null, "x", null, null, null,
                false, false, false, true, false, false, false)));
    }

    @Test
    void blocksDeletionForEveryChildReferenceAndDeletesUnreferencedDevice() {
        List<Object> repositories = List.of(settings, usageLogs, statusLogs,
                feedbacks, analyses, recommendations);
        for (int index = 0; index < repositories.size(); index++) {
            HearingAidService isolated = isolatedServiceWithReference(index);
            assertCode("RESOURCE_IN_USE", () -> isolated.delete(1L, 10L));
        }

        HearingAid device = hearingAid(10L, 1L, null, "M", "N", "LEFT");
        when(hearingAids.findLockedByHearingAidId(10L)).thenReturn(Optional.of(device));
        service.delete(1L, 10L);
        verify(hearingAids).delete(device);
    }

    private HearingAidService isolatedServiceWithReference(int index) {
        HearingAidRepository ha = mock(HearingAidRepository.class);
        MemberRepository mr = mock(MemberRepository.class);
        HearingAidSettingRepository sr = mock(HearingAidSettingRepository.class);
        HearingAidUsageLogRepository ur = mock(HearingAidUsageLogRepository.class);
        HearingAidStatusLogRepository str = mock(HearingAidStatusLogRepository.class);
        UserFeedbackRepository fr = mock(UserFeedbackRepository.class);
        MlAnalysisResultRepository ar = mock(MlAnalysisResultRepository.class);
        RecommendationRepository rr = mock(RecommendationRepository.class);
        when(mr.findLockedByMemberId(1L)).thenReturn(Optional.of(member(1L, "USER")));
        when(ha.findLockedByHearingAidId(10L)).thenReturn(Optional.of(
                hearingAid(10L, 1L, null, "M", "N", "LEFT")));
        if (index == 0) when(sr.existsByHearingAidId(10L)).thenReturn(true);
        if (index == 1) when(ur.existsByHearingAidId(10L)).thenReturn(true);
        if (index == 2) when(str.existsByHearingAidId(10L)).thenReturn(true);
        if (index == 3) when(fr.existsByHearingAidId(10L)).thenReturn(true);
        if (index == 4) when(ar.existsByHearingAidId(10L)).thenReturn(true);
        if (index == 5) when(rr.existsByHearingAidId(10L)).thenReturn(true);
        return new HearingAidService(ha, mr, products, sr, ur, str, fr, ar, rr);
    }

    private HearingAidPatchRequest patch(
            Long productId, String manufacturer, String modelName, String nickname,
            String earSide, LocalDate purchaseDate, String status,
            boolean product, boolean maker, boolean model, boolean nick,
            boolean ear, boolean purchase, boolean state) {
        return new HearingAidPatchRequest(productId, manufacturer, modelName, nickname,
                earSide, purchaseDate, status, product, maker, model, nick, ear, purchase, state);
    }

    private Member member(Long id, String role) {
        Member member = new Member();
        setId(member, "memberId", id);
        member.setRole(role);
        return member;
    }

    private Product product(Long id, String status) {
        Product product = new Product();
        setId(product, "productId", id);
        product.setStatus(status);
        return product;
    }

    private HearingAid hearingAid(
            Long id, Long memberId, Long productId, String manufacturer,
            String modelName, String earSide) {
        HearingAid value = new HearingAid();
        setId(value, "hearingAidId", id);
        value.setMemberId(memberId);
        value.setProductId(productId);
        value.setManufacturer(manufacturer);
        value.setModelName(modelName);
        value.setEarSide(earSide);
        value.setStatus("ACTIVE");
        value.setCreatedAt(LocalDateTime.of(2026, 12, 22, 10, 0));
        value.setUpdatedAt(LocalDateTime.of(2026, 12, 22, 10, 0));
        return value;
    }

    private static void setId(Object target, String fieldName, Long id) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    private void assertCode(String code, Runnable action) {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(code, exception.getReason());
    }
}
