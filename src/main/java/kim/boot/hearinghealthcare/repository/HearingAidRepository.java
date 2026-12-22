package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.HearingAid;

public interface HearingAidRepository extends JpaRepository<HearingAid, Long> {

    List<HearingAid> findByMemberId(Long memberId);

    List<HearingAid> findByMemberIdOrderByCreatedAtDescHearingAidIdDesc(Long memberId);

    Optional<HearingAid> findByHearingAidIdAndMemberId(Long hearingAidId, Long memberId);

    boolean existsByProductId(Long productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<HearingAid> findLockedByHearingAidId(Long hearingAidId);
}
