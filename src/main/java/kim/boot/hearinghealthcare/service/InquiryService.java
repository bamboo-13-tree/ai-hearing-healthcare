package kim.boot.hearinghealthcare.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import kim.boot.hearinghealthcare.dto.*;
import kim.boot.hearinghealthcare.entity.Inquiry;
import kim.boot.hearinghealthcare.entity.InquiryAnswer;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.InquiryRepository;
import kim.boot.hearinghealthcare.repository.InquiryAnswerRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;

@Service
public class InquiryService {
    private final InquiryRepository inquiries;
    private final InquiryAnswerRepository answers;
    private final MemberRepository members;

    public InquiryService(InquiryRepository inquiries, InquiryAnswerRepository answers, MemberRepository members) {
        this.inquiries = inquiries;
        this.answers = answers;
        this.members = members;
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> list(Long memberId) {
        Member actor = actor(memberId, false);
        List<Inquiry> rows = "ADMIN".equals(actor.getRole()) ? inquiries.findAll() : inquiries.findByMemberId(memberId);
        return rows.stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public InquiryResponse get(Long memberId, Long id) {
        return response(visible(actor(memberId, false), id, false));
    }

    @Transactional
    public InquiryResponse create(Long memberId, InquiryCreateRequest request) {
        requireRole(actor(memberId, true), "USER");
        if (request == null) throw invalid();
        Inquiry row = new Inquiry();
        row.setMemberId(memberId);
        row.setCategory(request.category());
        row.setTitle(request.title());
        row.setContent(request.content());
        row.setStatus("WAITING");
        LocalDateTime now = now();
        row.setCreatedAt(now);
        row.setUpdatedAt(now);
        return response(inquiries.saveAndFlush(row));
    }

    @Transactional
    public InquiryResponse patch(Long memberId, Long id, InquiryPatchRequest request) {
        Member actor = actor(memberId, true);
        requireRole(actor, "USER");
        Inquiry row = visible(actor, id, true);
        requireWaiting(row);
        if (request == null) throw invalid();
        String category = request.category() == null ? row.getCategory() : request.category();
        String title = request.title() == null ? row.getTitle() : request.title();
        String content = request.content() == null ? row.getContent() : request.content();
        if (Objects.equals(category, row.getCategory()) && Objects.equals(title, row.getTitle())
                && Objects.equals(content, row.getContent())) return response(row);
        row.setCategory(category);
        row.setTitle(title);
        row.setContent(content);
        row.setUpdatedAt(now());
        inquiries.flush();
        return response(row);
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        Member actor = actor(memberId, true);
        requireRole(actor, "USER");
        Inquiry row = visible(actor, id, true);
        requireWaiting(row);
        inquiries.delete(row);
        inquiries.flush();
    }

    @Transactional(readOnly = true)
    public InquiryAnswerResponse getAnswer(Long memberId, Long id) {
        Member actor = actor(memberId, false);
        visible(actor, id, false);
        return response(answers.findByInquiryId(id).orElseThrow(InquiryService::notFound),
                "ADMIN".equals(actor.getRole()));
    }

    @Transactional
    public InquiryAnswerResponse createAnswer(Long memberId, Long id, InquiryAnswerRequest request) {
        Member actor = actor(memberId, true);
        requireRole(actor, "ADMIN");
        Inquiry inquiry = visible(actor, id, true);
        requireWaiting(inquiry);
        if (request == null) throw invalid();
        InquiryAnswer answer = new InquiryAnswer();
        answer.setInquiryId(id);
        answer.setMemberId(memberId);
        answer.setContent(request.content());
        LocalDateTime now = now();
        answer.setCreatedAt(now);
        answer.setUpdatedAt(now);
        InquiryAnswer saved;
        try {
            saved = answers.saveAndFlush(answer);
        } catch (DataIntegrityViolationException exception) {
            if (isDuplicateAnswer(exception)) throw alreadyAnswered();
            throw exception;
        }
        inquiry.setStatus("ANSWERED");
        inquiry.setUpdatedAt(now);
        inquiries.flush();
        return response(saved, true);
    }

    @Transactional
    public InquiryAnswerResponse patchAnswer(Long memberId, Long id, InquiryAnswerRequest request) {
        Member actor = actor(memberId, true);
        requireRole(actor, "ADMIN");
        Inquiry parent = visible(actor, id, true);
        InquiryAnswer answer = answers.findLockedByInquiryId(id).orElseThrow(InquiryService::notFound);
        if (!"ANSWERED".equals(parent.getStatus())) throw notFound();
        if (request == null) throw invalid();
        if (!Objects.equals(request.content(), answer.getContent())) {
            answer.setContent(request.content());
            answer.setUpdatedAt(now());
            answers.flush();
        }
        return response(answer, true);
    }

    @Transactional
    public void deleteAnswer(Long memberId, Long id) {
        Member actor = actor(memberId, true);
        requireRole(actor, "ADMIN");
        Inquiry parent = visible(actor, id, true);
        InquiryAnswer answer = answers.findLockedByInquiryId(id).orElseThrow(InquiryService::notFound);
        if (!"ANSWERED".equals(parent.getStatus())) throw notFound();
        answers.delete(answer);
        answers.flush();
        parent.setStatus("WAITING");
        parent.setUpdatedAt(now());
        inquiries.flush();
    }

    private Member actor(Long id, boolean lock) {
        if (id == null || id <= 0) throw unauthenticated();
        Member member = (lock ? members.findLockedByMemberId(id) : members.findById(id))
                .orElseThrow(InquiryService::unauthenticated);
        if (!"USER".equals(member.getRole()) && !"ADMIN".equals(member.getRole())) throw forbidden();
        return member;
    }

    private void requireRole(Member actor, String role) {
        if (!role.equals(actor.getRole())) throw forbidden();
    }

    private Inquiry visible(Member actor, Long id, boolean lock) {
        if (id == null || id <= 0) throw notFound();
        Inquiry row = (lock ? inquiries.findLockedByInquiryId(id) : inquiries.findById(id))
                .orElseThrow(InquiryService::notFound);
        if (!"ADMIN".equals(actor.getRole()) && !Objects.equals(actor.getMemberId(), row.getMemberId())) throw notFound();
        return row;
    }

    private void requireWaiting(Inquiry row) {
        if (!"WAITING".equals(row.getStatus()) || answers.findByInquiryId(row.getInquiryId()).isPresent()) {
            throw alreadyAnswered();
        }
    }

    private boolean isDuplicateAnswer(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && sql.getErrorCode() == 1 && sql.getMessage() != null
                    && sql.getMessage().toUpperCase(Locale.ROOT).contains("UNIQUE_INQUIRY_ANSWERS_57")) return true;
        }
        return false;
    }

    private InquiryResponse response(Inquiry row) {
        return new InquiryResponse(row.getInquiryId().toString(), row.getMemberId().toString(), row.getCategory(),
                row.getTitle(), row.getContent(), row.getStatus(), row.getCreatedAt(), row.getUpdatedAt());
    }

    private InquiryAnswerResponse response(InquiryAnswer row, boolean admin) {
        return new InquiryAnswerResponse(row.getAnswerId().toString(), row.getInquiryId().toString(),
                admin ? row.getMemberId().toString() : null, row.getContent(), row.getCreatedAt(), row.getUpdatedAt());
    }

    private LocalDateTime now() { return LocalDateTime.now(ZoneId.of("Asia/Seoul")).truncatedTo(ChronoUnit.MICROS); }
    private static ResponseStatusException invalid() { return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE"); }
    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND"); }
    private static ResponseStatusException unauthenticated() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED"); }
    private static ResponseStatusException forbidden() { return new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN"); }
    private static ResponseStatusException alreadyAnswered() { return new ResponseStatusException(HttpStatus.CONFLICT, "INQUIRY_ALREADY_ANSWERED"); }
}
