package com.reclaim.repository;

import com.reclaim.model.OwnershipTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OwnershipTransferRepository extends JpaRepository<OwnershipTransfer, Long> {
    List<OwnershipTransfer> findByProductId(Long productId);
    List<OwnershipTransfer> findByFromUserId(Long fromUserId);
    List<OwnershipTransfer> findByToEmail(String toEmail);
    Optional<OwnershipTransfer> findByTransferCode(String transferCode);
}
