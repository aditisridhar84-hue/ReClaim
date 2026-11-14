package com.reclaim.repository;

import com.reclaim.model.Dispute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisputeRepository extends JpaRepository<Dispute, Long> {
    List<Dispute> findByRepairId(Long repairId);
    List<Dispute> findByCustomerId(Long customerId);
    List<Dispute> findByStatus(String status);
}
