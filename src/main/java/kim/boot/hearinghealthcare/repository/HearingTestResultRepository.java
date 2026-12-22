package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.HearingTestResult;

public interface HearingTestResultRepository extends JpaRepository<HearingTestResult, Long> {

    List<HearingTestResult> findByHearingTestId(Long hearingTestId);

    boolean existsByHearingTestIdAndEarSideAndFrequencyHzAndMeasurementMethod(
            Long hearingTestId, String earSide, Integer frequencyHz, String measurementMethod);

    boolean existsByHearingTestIdAndEarSideAndFrequencyHzAndMeasurementMethodAndHearingTestResultIdNot(
            Long hearingTestId, String earSide, Integer frequencyHz, String measurementMethod,
            Long hearingTestResultId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<HearingTestResult> findLockedByHearingTestResultId(Long hearingTestResultId);
}
