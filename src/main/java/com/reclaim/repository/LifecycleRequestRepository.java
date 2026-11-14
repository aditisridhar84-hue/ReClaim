package com.reclaim.repository;

import com.reclaim.model.LifecycleRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LifecycleRequestRepository extends JpaRepository<LifecycleRequest, Long> {
    List<LifecycleRequest> findByProductId(Long productId);
    List<LifecycleRequest> findByOwnerIdOrderByRequestedAtDesc(Long ownerId);
    List<LifecycleRequest> findByPartnerIdOrderByRequestedAtDesc(Long partnerId);
    Optional<LifecycleRequest> findFirstByProductIdOrderByRequestedAtDesc(Long productId);
    List<LifecycleRequest> findByStatus(String status);
}
