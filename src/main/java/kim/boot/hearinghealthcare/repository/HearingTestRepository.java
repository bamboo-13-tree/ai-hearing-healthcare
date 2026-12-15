package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.HearingTest;

public interface HearingTestRepository extends JpaRepository<HearingTest, Long> {

    List<HearingTest> findByMemberIdOrderByTestDateDesc(Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<HearingTest> findLockedByHearingTestId(Long hearingTestId);
}
