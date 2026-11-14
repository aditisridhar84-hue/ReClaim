package com.reclaim.repository;

import com.reclaim.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByRequestId(Long requestId);
    Optional<Certificate> findByCertificateNumber(String certificateNumber);
}
