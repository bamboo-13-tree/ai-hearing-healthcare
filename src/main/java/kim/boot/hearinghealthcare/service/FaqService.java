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
import kim.boot.hearinghealthcare.dto.FaqCreateRequest;
import kim.boot.hearinghealthcare.dto.FaqPatchRequest;
import kim.boot.hearinghealthcare.dto.FaqResponse;
import kim.boot.hearinghealthcare.entity.Faq;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.FaqRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;

@Service
public class FaqService {
    private final FaqRepository repository;
    private final MemberRepository members;

    public FaqService(FaqRepository repository, MemberRepository members) {
        this.repository = repository;
        this.members = members;
    }

    @Transactional(readOnly = true)
    public List<FaqResponse> list(Long memberId) {
        List<Faq> rows = isAdmin(memberId)
                ? repository.findAllByOrderByDisplayOrderAscFaqIdAsc()
                : repository.findByStatusOrderByDisplayOrderAscFaqIdAsc("PUBLISHED");
        return rows.stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public FaqResponse get(Long memberId, Long id) {
        boolean admin = isAdmin(memberId);
        Faq entity = repository.findById(id)
                .filter(row -> admin || "PUBLISHED".equals(row.getStatus()))
                .orElseThrow(FaqService::notFound);
        return response(entity);
    }

    @Transactional
    public FaqResponse create(Long memberId, FaqCreateRequest request) {
        requireAdmin(memberId);
        if (request == null) throw invalid();
        Faq entity = new Faq();
        entity.setMemberId(memberId);
        entity.setCategory(request.category());
        entity.setQuestion(request.question());
        entity.setAnswer(request.answer());
        entity.setDisplayOrder(request.displayOrder() == null ? 0 : request.displayOrder());
        entity.setStatus(request.status() == null ? "PUBLISHED" : request.status());
        LocalDateTime now = now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return response(repository.saveAndFlush(entity));
    }

    @Transactional
    public FaqResponse patch(Long memberId, Long id, FaqPatchRequest request) {
        requireAdmin(memberId);
        if (request == null) throw invalid();
        Faq entity = repository.findLockedByFaqId(id).orElseThrow(FaqService::notFound);
        String category = request.category() == null ? entity.getCategory() : request.category();
        String question = request.question() == null ? entity.getQuestion() : request.question();
        String answer = request.answer() == null ? entity.getAnswer() : request.answer();
        Integer displayOrder = request.displayOrder() == null ? entity.getDisplayOrder() : request.displayOrder();
        String status = request.status() == null ? entity.getStatus() : request.status();
        if (Objects.equals(category, entity.getCategory())
                && Objects.equals(question, entity.getQuestion())
                && Objects.equals(answer, entity.getAnswer())
                && Objects.equals(displayOrder, entity.getDisplayOrder())
                && Objects.equals(status, entity.getStatus())) {
            return response(entity);
        }
        entity.setCategory(category);
        entity.setQuestion(question);
        entity.setAnswer(answer);
        entity.setDisplayOrder(displayOrder);
        entity.setStatus(status);
        entity.setUpdatedAt(now());
        repository.flush();
        return response(entity);
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        requireAdmin(memberId);
        Faq entity = repository.findLockedByFaqId(id).orElseThrow(FaqService::notFound);
        repository.delete(entity);
        repository.flush();
    }

    private boolean isAdmin(Long memberId) {
        if (memberId == null) return false;
        if (memberId <= 0) throw unauthenticated();
        return members.findById(memberId)
                .map(member -> "ADMIN".equals(member.getRole()))
                .orElseThrow(FaqService::unauthenticated);
    }

    private void requireAdmin(Long memberId) {
        if (memberId == null || memberId <= 0) throw unauthenticated();
        Member member = members.findLockedByMemberId(memberId).orElseThrow(FaqService::unauthenticated);
        if (!"ADMIN".equals(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
    }

    private FaqResponse response(Faq entity) {
        return new FaqResponse(entity.getFaqId().toString(), entity.getMemberId().toString(),
                entity.getCategory(), entity.getQuestion(), entity.getAnswer(), entity.getDisplayOrder(), entity.getStatus(), entity.getCreatedAt(), entity.getUpdatedAt());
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
