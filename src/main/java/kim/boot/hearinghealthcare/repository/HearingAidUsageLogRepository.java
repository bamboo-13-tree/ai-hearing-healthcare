package kim.boot.hearinghealthcare.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.HearingAidUsageLog;

public interface HearingAidUsageLogRepository extends JpaRepository<HearingAidUsageLog, Long> {

    boolean existsByHearingAidIdAndStartedAtLessThanAndEndedAtGreaterThan(
            Long hearingAidId,
            LocalDateTime newEndedAt,
            LocalDateTime newStartedAt);

    boolean existsByHearingAidIdAndUsageLogIdNotAndStartedAtLessThanAndEndedAtGreaterThan(
            Long hearingAidId,
            Long usageLogId,
            LocalDateTime newEndedAt,
            LocalDateTime newStartedAt);

    boolean existsByHearingAidId(Long hearingAidId);

    boolean existsBySettingId(Long settingId);

    List<HearingAidUsageLog> findByHearingAidId(Long hearingAidId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<HearingAidUsageLog> findLockedByUsageLogId(Long usageLogId);
}
