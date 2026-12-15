package kim.boot.hearinghealthcare.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.InquiryAnswer;

public interface InquiryAnswerRepository extends JpaRepository<InquiryAnswer, Long> {

    Optional<InquiryAnswer> findByInquiryId(Long inquiryId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InquiryAnswer> findLockedByInquiryId(Long inquiryId);
}
