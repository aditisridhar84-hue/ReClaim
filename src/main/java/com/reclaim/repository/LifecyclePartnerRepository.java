package com.reclaim.repository;

import com.reclaim.model.LifecyclePartner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LifecyclePartnerRepository extends JpaRepository<LifecyclePartner, Long> {
    List<LifecyclePartner> findByPartnerType(String partnerType);
    List<LifecyclePartner> findByStatus(String status);
}
