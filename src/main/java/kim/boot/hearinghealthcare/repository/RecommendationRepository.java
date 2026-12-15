package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kim.boot.hearinghealthcare.entity.Recommendation;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    Optional<Recommendation> findByAnalysisId(Long analysisId);

    Optional<Recommendation> findByRecommendationKey(String recommendationKey);

    boolean existsByHearingAidId(Long hearingAidId);

    boolean existsBySettingId(Long settingId);

    List<Recommendation> findByHearingAidId(Long hearingAidId);
}
