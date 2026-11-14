package com.reclaim.service;

import com.reclaim.model.Product;
import com.reclaim.model.Warranty;
import com.reclaim.repository.WarrantyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class WarrantyService {

    @Autowired
    private WarrantyRepository warrantyRepository;

    @Transactional
    public Warranty createWarranty(Product product, LocalDate purchaseDate, Integer durationMonths) {
        if (purchaseDate == null) purchaseDate = LocalDate.now();
        if (durationMonths == null || durationMonths <= 0) durationMonths = 12;

        LocalDate expiryDate = purchaseDate.plusMonths(durationMonths);
        Warranty warranty = new Warranty();
        warranty.setProduct(product);
        warranty.setPurchaseDate(purchaseDate);
        warranty.setDurationMonths(durationMonths);
        warranty.setExpiryDate(expiryDate);

        if (LocalDate.now().isAfter(expiryDate)) {
            warranty.setStatus("EXPIRED");
        } else {
            warranty.setStatus("ACTIVE");
        }

        return warrantyRepository.save(warranty);
    }

    public Optional<Warranty> getWarrantyByProduct(Long productId) {
        Optional<Warranty> opt = warrantyRepository.findByProductId(productId);
        opt.ifPresent(this::refreshWarrantyStatus);
        return opt;
    }

    public long getRemainingDays(Warranty warranty) {
        if (warranty == null || warranty.getExpiryDate() == null) return 0;
        LocalDate now = LocalDate.now();
        if (now.isAfter(warranty.getExpiryDate())) return 0;
        return ChronoUnit.DAYS.between(now, warranty.getExpiryDate());
    }

    public boolean isUnderWarranty(Warranty warranty) {
        if (warranty == null || warranty.getExpiryDate() == null) return false;
        return !"EXPIRED".equalsIgnoreCase(warranty.getStatus()) 
                && !"VOID".equalsIgnoreCase(warranty.getStatus()) 
                && !LocalDate.now().isAfter(warranty.getExpiryDate());
    }

    @Transactional
    public void refreshWarrantyStatus(Warranty warranty) {
        if (warranty.getExpiryDate() != null && LocalDate.now().isAfter(warranty.getExpiryDate())) {
            if ("ACTIVE".equalsIgnoreCase(warranty.getStatus())) {
                warranty.setStatus("EXPIRED");
                warrantyRepository.save(warranty);
            }
        }
    }
}
