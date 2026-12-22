package kim.boot.hearinghealthcare.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.HearingAidCreateRequest;
import kim.boot.hearinghealthcare.dto.HearingAidPatchRequest;
import kim.boot.hearinghealthcare.dto.HearingAidResponse;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.Product;

import kim.boot.hearinghealthcare.repository.HearingAidRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.ProductRepository;
import kim.boot.hearinghealthcare.repository.HearingAidSettingRepository;
import kim.boot.hearinghealthcare.repository.HearingAidUsageLogRepository;
import kim.boot.hearinghealthcare.repository.HearingAidStatusLogRepository;
import kim.boot.hearinghealthcare.repository.UserFeedbackRepository;
import kim.boot.hearinghealthcare.repository.MlAnalysisResultRepository;
import kim.boot.hearinghealthcare.repository.RecommendationRepository;

@Service
public class HearingAidService {

    private static final String USER = "USER";
    private static final String ACTIVE = "ACTIVE";
    private static final String INACTIVE = "INACTIVE";
    private static final String LEFT = "LEFT";
    private static final String RIGHT = "RIGHT";
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Seoul");

    private final HearingAidRepository hearingAidRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final HearingAidSettingRepository hearingAidSettingRepository;
    private final HearingAidUsageLogRepository hearingAidUsageLogRepository;
    private final HearingAidStatusLogRepository hearingAidStatusLogRepository;
    private final UserFeedbackRepository userFeedbackRepository;
    private final MlAnalysisResultRepository mlAnalysisResultRepository;
    private final RecommendationRepository recommendationRepository;

    public HearingAidService(
            HearingAidRepository hearingAidRepository,
            MemberRepository memberRepository,
            ProductRepository productRepository,
            HearingAidSettingRepository hearingAidSettingRepository,
            HearingAidUsageLogRepository hearingAidUsageLogRepository,
            HearingAidStatusLogRepository hearingAidStatusLogRepository,
            UserFeedbackRepository userFeedbackRepository,
            MlAnalysisResultRepository mlAnalysisResultRepository,
            RecommendationRepository recommendationRepository) {

        this.hearingAidRepository = hearingAidRepository;
        this.memberRepository = memberRepository;
        this.productRepository = productRepository;
        this.hearingAidSettingRepository = hearingAidSettingRepository;
        this.hearingAidUsageLogRepository = hearingAidUsageLogRepository;
        this.hearingAidStatusLogRepository = hearingAidStatusLogRepository;
        this.userFeedbackRepository = userFeedbackRepository;
        this.mlAnalysisResultRepository = mlAnalysisResultRepository;
        this.recommendationRepository = recommendationRepository;
    }

    @Transactional(readOnly = true)
    public List<HearingAidResponse> listMine(Long memberId) {
        requireUser(memberId, false);
        List<HearingAidResponse> responses = new ArrayList<>();
        for (HearingAid hearingAid : hearingAidRepository
                .findByMemberIdOrderByCreatedAtDescHearingAidIdDesc(memberId)) {
            responses.add(toResponse(hearingAid));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    public HearingAidResponse getMine(Long memberId, Long hearingAidId) {
        requireUser(memberId, false);
        return toResponse(hearingAidRepository
                .findByHearingAidIdAndMemberId(validId(hearingAidId), memberId)
                .orElseThrow(HearingAidService::notFound));
    }

    @Transactional
    public HearingAidResponse create(Long memberId, HearingAidCreateRequest request) {
        requireUser(memberId, true);
        if (request == null) {
            throw invalidValue();
        }

        Long productId = request.getProductId();
        String manufacturer = normalizeRequiredWhenPresent(request.getManufacturer());
        String modelName = normalizeRequiredWhenPresent(request.getModelName());
        String nickname = normalizeNickname(request.getNickname());
        String earSide = validateEarSide(request.getEarSide());
        LocalDate purchaseDate = validatePurchaseDate(request.getPurchaseDate());
        String status = request.getStatus() == null
                ? ACTIVE : validateStatus(request.getStatus());

        validateMode(productId, manufacturer, modelName);
        if (productId != null) {
            requireActiveProduct(productId);
        }

        HearingAid hearingAid = new HearingAid();
        hearingAid.setMemberId(memberId);
        hearingAid.setProductId(productId);
        hearingAid.setManufacturer(manufacturer);
        hearingAid.setModelName(modelName);
        hearingAid.setNickname(nickname);
        hearingAid.setEarSide(earSide);
        hearingAid.setPurchaseDate(purchaseDate);
        hearingAid.setStatus(status);
        LocalDateTime now = now();
        hearingAid.setCreatedAt(now);
        hearingAid.setUpdatedAt(now);
        return toResponse(hearingAidRepository.save(hearingAid));
    }

    @Transactional
    public HearingAidResponse patch(
            Long memberId,
            Long hearingAidId,
            HearingAidPatchRequest request) {
        requireUser(memberId, true);
        if (request == null || !hasAnyField(request)) {
            throw invalidValue();
        }

        HearingAid hearingAid = requireOwnedLocked(memberId, hearingAidId);
        Long productId = request.hasProductId()
                ? request.getProductId() : hearingAid.getProductId();
        String manufacturer = request.hasManufacturer()
                ? normalizeRequiredWhenPresent(request.getManufacturer())
                : hearingAid.getManufacturer();
        String modelName = request.hasModelName()
                ? normalizeRequiredWhenPresent(request.getModelName())
                : hearingAid.getModelName();
        String nickname = request.hasNickname()
                ? normalizeNickname(request.getNickname()) : hearingAid.getNickname();
        String earSide = request.hasEarSide()
                ? validateEarSide(request.getEarSide()) : hearingAid.getEarSide();
        LocalDate purchaseDate = request.hasPurchaseDate()
                ? validatePurchaseDate(request.getPurchaseDate()) : hearingAid.getPurchaseDate();
        String status = request.hasStatus()
                ? validateStatus(request.getStatus()) : hearingAid.getStatus();

        validateMode(productId, manufacturer, modelName);
        boolean productChanged = !Objects.equals(productId, hearingAid.getProductId());
        if (productChanged && productId != null) {
            requireActiveProduct(productId);
        }

        if (Objects.equals(productId, hearingAid.getProductId())
                && Objects.equals(manufacturer, hearingAid.getManufacturer())
                && Objects.equals(modelName, hearingAid.getModelName())
                && Objects.equals(nickname, hearingAid.getNickname())
                && Objects.equals(earSide, hearingAid.getEarSide())
                && Objects.equals(purchaseDate, hearingAid.getPurchaseDate())
                && Objects.equals(status, hearingAid.getStatus())) {
            return toResponse(hearingAid);
        }

        hearingAid.setProductId(productId);
        hearingAid.setManufacturer(manufacturer);
        hearingAid.setModelName(modelName);
        hearingAid.setNickname(nickname);
        hearingAid.setEarSide(earSide);
        hearingAid.setPurchaseDate(purchaseDate);
        hearingAid.setStatus(status);
        hearingAid.setUpdatedAt(now());
        return toResponse(hearingAidRepository.save(hearingAid));
    }

    @Transactional
    public void delete(Long memberId, Long hearingAidId) {
        requireUser(memberId, true);
        HearingAid hearingAid = requireOwnedLocked(memberId, hearingAidId);
        Long id = hearingAid.getHearingAidId();
        if (hearingAidSettingRepository.existsByHearingAidId(id)
                || hearingAidUsageLogRepository.existsByHearingAidId(id)
                || hearingAidStatusLogRepository.existsByHearingAidId(id)
                || userFeedbackRepository.existsByHearingAidId(id)
                || mlAnalysisResultRepository.existsByHearingAidId(id)
                || recommendationRepository.existsByHearingAidId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "RESOURCE_IN_USE");
        }
        hearingAidRepository.delete(hearingAid);
    }

    private Member requireUser(Long memberId, boolean locked) {
        if (memberId == null || memberId <= 0) {
            throw unauthenticated();
        }
        Member member = (locked
                ? memberRepository.findLockedByMemberId(memberId)
                : memberRepository.findById(memberId))
                .orElseThrow(HearingAidService::unauthenticated);
        if (!USER.equals(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        return member;
    }

    private HearingAid requireOwnedLocked(Long memberId, Long hearingAidId) {
        HearingAid hearingAid = hearingAidRepository
                .findLockedByHearingAidId(validId(hearingAidId))
                .orElseThrow(HearingAidService::notFound);
        if (!memberId.equals(hearingAid.getMemberId())) {
            throw notFound();
        }
        return hearingAid;
    }

    private Product requireActiveProduct(Long productId) {
        Product product = productRepository.findLockedByProductId(validId(productId))
                .orElseThrow(HearingAidService::notFound);
        if (!ACTIVE.equals(product.getStatus())) {
            throw invalidValue();
        }
        return product;
    }

    private void validateMode(Long productId, String manufacturer, String modelName) {
        boolean productMode = productId != null && manufacturer == null && modelName == null;
        boolean directMode = productId == null && manufacturer != null && modelName != null;
        if (!productMode && !directMode) {
            throw invalidValue();
        }
    }

    private String normalizeRequiredWhenPresent(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw invalidValue();
        }
        return normalized;
    }

    private String normalizeNickname(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw invalidValue();
        }
        return normalized;
    }

    private String validateEarSide(String value) {
        if (!LEFT.equals(value) && !RIGHT.equals(value)) {
            throw invalidValue();
        }
        return value;
    }

    private String validateStatus(String value) {
        if (!ACTIVE.equals(value) && !INACTIVE.equals(value)) {
            throw invalidValue();
        }
        return value;
    }

    private LocalDate validatePurchaseDate(LocalDate value) {
        if (value != null && value.isAfter(LocalDate.now(BUSINESS_ZONE))) {
            throw invalidValue();
        }
        return value;
    }

    private boolean hasAnyField(HearingAidPatchRequest request) {
        return request.hasProductId()
                || request.hasManufacturer()
                || request.hasModelName()
                || request.hasNickname()
                || request.hasEarSide()
                || request.hasPurchaseDate()
                || request.hasStatus();
    }

    private Long validId(Long id) {
        if (id == null || id <= 0) {
            throw notFound();
        }
        return id;
    }

    private LocalDateTime now() {
        return LocalDateTime.now(BUSINESS_ZONE).truncatedTo(ChronoUnit.MICROS);
    }

    private HearingAidResponse toResponse(HearingAid hearingAid) {
        return new HearingAidResponse(
                hearingAid.getHearingAidId().toString(),
                hearingAid.getMemberId().toString(),
                hearingAid.getProductId() == null
                        ? null : hearingAid.getProductId().toString(),
                hearingAid.getManufacturer(),
                hearingAid.getModelName(),
                hearingAid.getNickname(),
                hearingAid.getEarSide(),
                hearingAid.getPurchaseDate(),
                hearingAid.getStatus(),
                hearingAid.getCreatedAt(),
                hearingAid.getUpdatedAt());
    }

    private static ResponseStatusException invalidValue() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }

    private static ResponseStatusException unauthenticated() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED");
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }
}
