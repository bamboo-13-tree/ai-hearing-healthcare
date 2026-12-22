package kim.boot.hearinghealthcare.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import kim.boot.hearinghealthcare.entity.CompanyInfo;

public interface CompanyInfoRepository extends JpaRepository<CompanyInfo, Long> {

    List<CompanyInfo> findByStatusOrderByDisplayOrderAscCompanyInfoIdAsc(String status);

    List<CompanyInfo> findAllByOrderByDisplayOrderAscCompanyInfoIdAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CompanyInfo> findLockedByCompanyInfoId(Long companyInfoId);
}
