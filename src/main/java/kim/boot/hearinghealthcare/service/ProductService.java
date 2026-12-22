package kim.boot.hearinghealthcare.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.ProductCreateRequest;
import kim.boot.hearinghealthcare.dto.ProductPatchRequest;
import kim.boot.hearinghealthcare.dto.ProductResponse;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.Product;
import kim.boot.hearinghealthcare.repository.HearingAidRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.ProductRepository;

@Service
public class ProductService {

    private static final String ACTIVE = "ACTIVE";
    private static final String ADMIN = "ADMIN";
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Seoul");

    private final ProductRepository productRepository;
    private final HearingAidRepository hearingAidRepository;
    private final MemberRepository memberRepository;

    public ProductService(
            ProductRepository productRepository,
            HearingAidRepository hearingAidRepository,
            MemberRepository memberRepository) {
        this.productRepository = productRepository;
        this.hearingAidRepository = hearingAidRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listActive() {
        return productRepository.findByStatus(ACTIVE).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getActive(Long productId) {
        Product product = productRepository.findById(productId)
                .filter(candidate -> ACTIVE.equals(candidate.getStatus()))
                .orElseThrow(ProductService::notFound);
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list(Long memberId) {
        return isAdmin(memberId) ? productRepository.findAll().stream().map(this::toResponse).toList() : listActive();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long memberId, Long productId) {
        if (!isAdmin(memberId)) return getActive(productId);
        return productRepository.findById(productId).map(this::toResponse).orElseThrow(ProductService::notFound);
    }

    private boolean isAdmin(Long memberId) {
        return memberId != null && memberRepository.findById(memberId)
                .filter(member -> ADMIN.equals(member.getRole())).isPresent();
    }

    @Transactional
    public ProductResponse create(Long memberId, ProductCreateRequest request) {
        requireAdmin(memberId);

        String manufacturer = normalizeRequired(request.getManufacturer());
        String modelName = normalizeRequired(request.getModelName());
        rejectExactDuplicate(
                null,
                manufacturer,
                modelName,
                request.getProductName(),
                request.getHearingAidType());

        Product product = new Product();
        product.setManufacturer(manufacturer);
        product.setProductName(request.getProductName());
        product.setModelName(modelName);
        product.setHearingAidType(request.getHearingAidType());
        product.setDescription(request.getDescription());
        product.setStatus(request.getStatus() == null ? ACTIVE : request.getStatus());

        LocalDateTime now = now();
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse patch(
            Long memberId,
            Long productId,
            ProductPatchRequest request) {
        requireAdmin(memberId);
        Product product = productRepository.findLockedByProductId(productId)
                .orElseThrow(ProductService::notFound);

        String manufacturer = request.hasManufacturer()
                ? normalizeRequired(request.getManufacturer())
                : product.getManufacturer();
        String productName = request.hasProductName()
                ? request.getProductName()
                : product.getProductName();
        String modelName = request.hasModelName()
                ? normalizeRequired(request.getModelName())
                : product.getModelName();
        String hearingAidType = request.hasHearingAidType()
                ? request.getHearingAidType()
                : product.getHearingAidType();

        rejectExactDuplicate(
                productId,
                manufacturer,
                modelName,
                productName,
                hearingAidType);

        product.setManufacturer(manufacturer);
        product.setProductName(productName);
        product.setModelName(modelName);
        product.setHearingAidType(hearingAidType);
        if (request.hasDescription()) {
            product.setDescription(request.getDescription());
        }
        if (request.hasStatus()) {
            product.setStatus(request.getStatus());
        }

        validateCompleteProduct(product);
        product.setUpdatedAt(now());
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long memberId, Long productId) {
        requireAdmin(memberId);
        Product product = productRepository.findLockedByProductId(productId)
                .orElseThrow(ProductService::notFound);
        if (hearingAidRepository.existsByProductId(productId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "RESOURCE_IN_USE");
        }
        productRepository.delete(product);
    }

    private void requireAdmin(Long memberId) {
        if (memberId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED");
        }
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "UNAUTHENTICATED"));
        if (!ADMIN.equals(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
    }

    private void validateCompleteProduct(Product product) {
        normalizeRequired(product.getManufacturer());
        normalizeRequired(product.getModelName());
        if (product.getProductName() == null
                || product.getProductName().isBlank()
                || product.getHearingAidType() == null
                || product.getHearingAidType().isBlank()
                || product.getStatus() == null
                || product.getStatus().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        }
    }

    private void rejectExactDuplicate(
            Long excludedProductId,
            String manufacturer,
            String modelName,
            String productName,
            String hearingAidType) {
        boolean duplicate = productRepository
                .findByManufacturerAndModelName(manufacturer, modelName)
                .stream()
                .filter(candidate -> !Objects.equals(
                        candidate.getProductId(),
                        excludedProductId))
                .anyMatch(candidate -> manufacturer.equals(candidate.getManufacturer())
                        && modelName.equals(candidate.getModelName())
                        && productName.equals(candidate.getProductName())
                        && hearingAidType.equals(candidate.getHearingAidType()));
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        }
    }

    private String normalizeRequired(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        }
        return value.trim();
    }

    private LocalDateTime now() {
        return LocalDateTime.now(BUSINESS_ZONE).truncatedTo(ChronoUnit.MICROS);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getProductId().toString(),
                product.getManufacturer(),
                product.getProductName(),
                product.getModelName(),
                product.getHearingAidType(),
                product.getDescription(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }
}
