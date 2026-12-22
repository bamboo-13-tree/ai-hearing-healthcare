package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.Notice;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findByStatusOrderByCreatedAtDesc(String status);

    List<Notice> findAllByOrderByCreatedAtDescNoticeIdDesc();

    List<Notice> findByStatusOrderByCreatedAtDescNoticeIdDesc(String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Notice> findLockedByNoticeId(Long noticeId);
}
