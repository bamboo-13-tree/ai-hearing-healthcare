package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.Faq;

public interface FaqRepository extends JpaRepository<Faq, Long> {

    List<Faq> findByStatusOrderByDisplayOrderAscFaqIdAsc(String status);

    List<Faq> findAllByOrderByDisplayOrderAscFaqIdAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Faq> findLockedByFaqId(Long faqId);
}
