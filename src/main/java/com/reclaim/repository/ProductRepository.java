package com.reclaim.repository;

import com.reclaim.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByQrToken(String qrToken);
    Optional<Product> findBySerialNumber(String serialNumber);
    List<Product> findByOwnerId(Long ownerId);
    List<Product> findByLifecycleStatus(String lifecycleStatus);
    boolean existsBySerialNumber(String serialNumber);
}
