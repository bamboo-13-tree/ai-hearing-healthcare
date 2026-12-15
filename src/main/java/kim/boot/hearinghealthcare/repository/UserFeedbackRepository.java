package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.UserFeedback;

public interface UserFeedbackRepository extends JpaRepository<UserFeedback, Long> {

    List<UserFeedback> findByHearingAidId(Long hearingAidId);

    boolean existsByHearingAidId(Long hearingAidId);

    boolean existsBySettingId(Long settingId);

    boolean existsByUsageLogId(Long usageLogId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserFeedback> findLockedByFeedbackId(Long feedbackId);
}
