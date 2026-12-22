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
import kim.boot.hearinghealthcare.dto.NoticeCreateRequest;
import kim.boot.hearinghealthcare.dto.NoticePatchRequest;
import kim.boot.hearinghealthcare.dto.NoticeResponse;
import kim.boot.hearinghealthcare.entity.Notice;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.NoticeRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;

@Service
public class NoticeService {
    private final NoticeRepository repository;
    private final MemberRepository members;

    public NoticeService(NoticeRepository repository, MemberRepository members) {
        this.repository = repository;
        this.members = members;
    }

    @Transactional(readOnly = true)
    public List<NoticeResponse> list(Long memberId) {
        List<Notice> rows = isAdmin(memberId)
                ? repository.findAllByOrderByCreatedAtDescNoticeIdDesc()
                : repository.findByStatusOrderByCreatedAtDescNoticeIdDesc("PUBLISHED");
        return rows.stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public NoticeResponse get(Long memberId, Long id) {
        boolean admin = isAdmin(memberId);
        Notice entity = repository.findById(id)
                .filter(row -> admin || "PUBLISHED".equals(row.getStatus()))
                .orElseThrow(NoticeService::notFound);
        return response(entity);
    }

    @Transactional
    public NoticeResponse create(Long memberId, NoticeCreateRequest request) {
        requireAdmin(memberId);
        if (request == null) throw invalid();
        Notice entity = new Notice();
        entity.setMemberId(memberId);
        entity.setTitle(request.title());
        entity.setContent(request.content());
        entity.setStatus(request.status() == null ? "PUBLISHED" : request.status());
        LocalDateTime now = now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return response(repository.saveAndFlush(entity));
    }

    @Transactional
    public NoticeResponse patch(Long memberId, Long id, NoticePatchRequest request) {
        requireAdmin(memberId);
        if (request == null) throw invalid();
        Notice entity = repository.findLockedByNoticeId(id).orElseThrow(NoticeService::notFound);
        String title = request.title() == null ? entity.getTitle() : request.title();
        String content = request.content() == null ? entity.getContent() : request.content();
        String status = request.status() == null ? entity.getStatus() : request.status();
        if (Objects.equals(title, entity.getTitle())
                && Objects.equals(content, entity.getContent())
                && Objects.equals(status, entity.getStatus())) {
            return response(entity);
        }
        entity.setTitle(title);
        entity.setContent(content);
        entity.setStatus(status);
        entity.setUpdatedAt(now());
        repository.flush();
        return response(entity);
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        requireAdmin(memberId);
        Notice entity = repository.findLockedByNoticeId(id).orElseThrow(NoticeService::notFound);
        repository.delete(entity);
        repository.flush();
    }

    private boolean isAdmin(Long memberId) {
        if (memberId == null) return false;
        if (memberId <= 0) throw unauthenticated();
        return members.findById(memberId)
                .map(member -> "ADMIN".equals(member.getRole()))
                .orElseThrow(NoticeService::unauthenticated);
    }

    private void requireAdmin(Long memberId) {
        if (memberId == null || memberId <= 0) throw unauthenticated();
        Member member = members.findLockedByMemberId(memberId).orElseThrow(NoticeService::unauthenticated);
        if (!"ADMIN".equals(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
    }

    private NoticeResponse response(Notice entity) {
        return new NoticeResponse(entity.getNoticeId().toString(), entity.getMemberId().toString(),
                entity.getTitle(), entity.getContent(), entity.getStatus(), entity.getCreatedAt(), entity.getUpdatedAt());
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
