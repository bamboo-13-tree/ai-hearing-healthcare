package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.HearingAidStatusLog;

public interface HearingAidStatusLogRepository extends JpaRepository<HearingAidStatusLog, Long> {

    List<HearingAidStatusLog> findByHearingAidIdOrderByMeasuredAtDesc(Long hearingAidId);

    boolean existsByHearingAidId(Long hearingAidId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<HearingAidStatusLog> findLockedByStatusLogId(Long statusLogId);
}
