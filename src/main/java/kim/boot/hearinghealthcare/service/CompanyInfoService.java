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
import kim.boot.hearinghealthcare.dto.CompanyInfoCreateRequest;
import kim.boot.hearinghealthcare.dto.CompanyInfoPatchRequest;
import kim.boot.hearinghealthcare.dto.CompanyInfoResponse;
import kim.boot.hearinghealthcare.entity.CompanyInfo;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.CompanyInfoRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;

@Service
public class CompanyInfoService {
    private final CompanyInfoRepository repository;
    private final MemberRepository members;

    public CompanyInfoService(CompanyInfoRepository repository, MemberRepository members) {
        this.repository = repository;
        this.members = members;
    }

    @Transactional(readOnly = true)
    public List<CompanyInfoResponse> list(Long memberId) {
        List<CompanyInfo> rows = isAdmin(memberId)
                ? repository.findAllByOrderByDisplayOrderAscCompanyInfoIdAsc()
                : repository.findByStatusOrderByDisplayOrderAscCompanyInfoIdAsc("PUBLISHED");
        return rows.stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public CompanyInfoResponse get(Long memberId, Long id) {
        boolean admin = isAdmin(memberId);
        CompanyInfo entity = repository.findById(id)
                .filter(row -> admin || "PUBLISHED".equals(row.getStatus()))
                .orElseThrow(CompanyInfoService::notFound);
        return response(entity);
    }

    @Transactional
    public CompanyInfoResponse create(Long memberId, CompanyInfoCreateRequest request) {
        requireAdmin(memberId);
        if (request == null) throw invalid();
        CompanyInfo entity = new CompanyInfo();
        entity.setMemberId(memberId);
        entity.setTitle(request.title());
        entity.setContent(request.content());
        entity.setDisplayOrder(request.displayOrder() == null ? 0 : request.displayOrder());
        entity.setStatus(request.status() == null ? "PUBLISHED" : request.status());
        LocalDateTime now = now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return response(repository.saveAndFlush(entity));
    }

    @Transactional
    public CompanyInfoResponse patch(Long memberId, Long id, CompanyInfoPatchRequest request) {
        requireAdmin(memberId);
        if (request == null) throw invalid();
        CompanyInfo entity = repository.findLockedByCompanyInfoId(id).orElseThrow(CompanyInfoService::notFound);
        String title = request.title() == null ? entity.getTitle() : request.title();
        String content = request.content() == null ? entity.getContent() : request.content();
        Integer displayOrder = request.displayOrder() == null ? entity.getDisplayOrder() : request.displayOrder();
        String status = request.status() == null ? entity.getStatus() : request.status();
        if (Objects.equals(title, entity.getTitle())
                && Objects.equals(content, entity.getContent())
                && Objects.equals(displayOrder, entity.getDisplayOrder())
                && Objects.equals(status, entity.getStatus())) {
            return response(entity);
        }
        entity.setTitle(title);
        entity.setContent(content);
        entity.setDisplayOrder(displayOrder);
        entity.setStatus(status);
        entity.setUpdatedAt(now());
        repository.flush();
        return response(entity);
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        requireAdmin(memberId);
        CompanyInfo entity = repository.findLockedByCompanyInfoId(id).orElseThrow(CompanyInfoService::notFound);
        repository.delete(entity);
        repository.flush();
    }

    private boolean isAdmin(Long memberId) {
        if (memberId == null) return false;
        if (memberId <= 0) throw unauthenticated();
        return members.findById(memberId)
                .map(member -> "ADMIN".equals(member.getRole()))
                .orElseThrow(CompanyInfoService::unauthenticated);
    }

    private void requireAdmin(Long memberId) {
        if (memberId == null || memberId <= 0) throw unauthenticated();
        Member member = members.findLockedByMemberId(memberId).orElseThrow(CompanyInfoService::unauthenticated);
        if (!"ADMIN".equals(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
    }

    private CompanyInfoResponse response(CompanyInfo entity) {
        return new CompanyInfoResponse(entity.getCompanyInfoId().toString(), entity.getMemberId().toString(),
                entity.getTitle(), entity.getContent(), entity.getDisplayOrder(), entity.getStatus(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    private LocalDateTime now() {
        return LocalDateTime.now(ZoneId.of("Asia/Seoul")).truncatedTo(ChronoUnit.MICROS);
    }
    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }
    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }
    private static ResponseStatusException unauthenticated() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED");
    }
}
