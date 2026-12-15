package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.MlAnalysisResult;

public interface MlAnalysisResultRepository extends JpaRepository<MlAnalysisResult, Long> {

    Optional<MlAnalysisResult> findByAnalysisKey(String analysisKey);

    List<MlAnalysisResult> findByMemberId(Long memberId);

    boolean existsByHearingAidId(Long hearingAidId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MlAnalysisResult> findLockedByAnalysisId(Long analysisId);
}
