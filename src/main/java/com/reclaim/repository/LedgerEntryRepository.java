package com.reclaim.repository;

import com.reclaim.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByProductIdOrderByBlockIndexAsc(Long productId);
    Optional<LedgerEntry> findTopByProductIdOrderByBlockIndexDesc(Long productId);
    long countByProductId(Long productId);
}
