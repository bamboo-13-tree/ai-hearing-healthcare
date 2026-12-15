package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.HearingAidSetting;

public interface HearingAidSettingRepository extends JpaRepository<HearingAidSetting, Long> {

    List<HearingAidSetting> findByHearingAidIdOrderBySettingAtDescSettingIdDesc(Long hearingAidId);

    boolean existsByHearingAidId(Long hearingAidId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<HearingAidSetting> findLockedBySettingId(Long settingId);
}
