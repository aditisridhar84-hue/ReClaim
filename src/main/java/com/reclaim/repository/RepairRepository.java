package com.reclaim.repository;

import com.reclaim.model.Repair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairRepository extends JpaRepository<Repair, Long> {
    List<Repair> findByProductIdOrderByRepairDateDesc(Long productId);
    List<Repair> findByRepairCentreIdOrderByRepairDateDesc(Long repairCentreId);
    List<Repair> findByStatus(String status);
}
