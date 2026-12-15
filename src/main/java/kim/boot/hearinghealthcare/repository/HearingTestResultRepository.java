package kim.boot.hearinghealthcare.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import kim.boot.hearinghealthcare.entity.HearingTestResult;

public interface HearingTestResultRepository extends JpaRepository<HearingTestResult, Long> {

    List<HearingTestResult> findByHearingTestId(Long hearingTestId);
}
