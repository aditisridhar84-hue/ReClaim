package com.reclaim.service;

import com.reclaim.dto.ProductPassportDto;
import com.reclaim.dto.ProductRegistrationDto;
import com.reclaim.model.*;
import com.reclaim.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WarrantyService warrantyService;

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private DisputeRepository disputeRepository;

    @Autowired
    private LifecycleRequestRepository lifecycleRequestRepository;

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public Product registerProduct(ProductRegistrationDto dto) {
        if (dto.getProductName() == null || dto.getProductName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (dto.getSerialNumber() == null || dto.getSerialNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Hardware serial number is required.");
        }

        String serialNumber = dto.getSerialNumber().trim();
        if (productRepository.existsBySerialNumber(serialNumber)) {
            throw new IllegalArgumentException("A device with serial number '" + serialNumber + "' is already registered.");
        }

        // Resolve or create owner
        User owner;
        if (dto.getOwnerEmail() != null && !dto.getOwnerEmail().trim().isEmpty()) {
            owner = userRepository.findByEmail(dto.getOwnerEmail().trim())
                    .orElseGet(() -> {
                        User newUser = new User();
                        newUser.setName("Customer (" + dto.getOwnerEmail().split("@")[0] + ")");
                        newUser.setEmail(dto.getOwnerEmail().trim());
                        newUser.setPasswordHash(passwordEncoder.encode("password123"));
                        newUser.setRole("CUSTOMER");
                        newUser.setStatus("ACTIVE");
                        return userRepository.save(newUser);
                    });
        } else {
            owner = userRepository.findByRole("CUSTOMER").stream().findFirst()
                    .orElseThrow(() -> new RuntimeException("No customer found"));
        }

        String qrToken = "REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Product product = new Product();
        product.setProductName(dto.getProductName().trim());
        product.setBrand(dto.getBrand() != null && !dto.getBrand().trim().isEmpty() ? dto.getBrand().trim() : "OEM Global");
        product.setModel(dto.getModel() != null && !dto.getModel().trim().isEmpty() ? dto.getModel().trim() : dto.getProductName().trim());
        product.setCategory(dto.getCategory() != null && !dto.getCategory().trim().isEmpty() ? dto.getCategory().trim() : "Electronics");
        product.setSerialNumber(serialNumber);
        product.setOwner(owner);
        product.setQrToken(qrToken);
        product.setLifecycleStatus("REGISTERED");
        product.setPurchaseDate(dto.getPurchaseDate() != null ? dto.getPurchaseDate() : LocalDate.now());
        product.setInvoiceRef(dto.getInvoiceRef() != null ? dto.getInvoiceRef() : "INV-" + System.currentTimeMillis() % 100000);
        product.setImageUrl(dto.getImageUrl());
        product.setTampered(false);

        product = productRepository.save(product);

        // Create Warranty
        Warranty warranty = warrantyService.createWarranty(product, product.getPurchaseDate(), dto.getDurationMonths());

        // Append Genesis block to Hash Ledger
        String payload = String.format(
                "{\"event\":\"PRODUCT_REGISTRATION\",\"productId\":%d,\"name\":\"%s\",\"serial\":\"%s\",\"ownerEmail\":\"%s\",\"purchaseDate\":\"%s\",\"warrantyDuration\":%d,\"warrantyExpiry\":\"%s\"}",
                product.getId(),
                product.getProductName(),
                product.getSerialNumber(),
                owner.getEmail(),
                product.getPurchaseDate(),
                warranty.getDurationMonths(),
                warranty.getExpiryDate()
        );

        ledgerService.appendEntry(product, "REGISTRATION", "GENESIS", payload, "ADMIN_AUTHORITY");

        return product;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsByOwner(Long ownerId) {
        return productRepository.findByOwnerId(ownerId);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Optional<Product> getProductByQrToken(String token) {
        return productRepository.findByQrToken(token);
    }

    public Optional<Product> getProductBySerialNumber(String serial) {
        return productRepository.findBySerialNumber(serial);
    }

    public ProductPassportDto getProductPassport(Product product, boolean buyerMode) {
        ProductPassportDto dto = new ProductPassportDto();
        dto.setProduct(product);
        dto.setBuyerMode(buyerMode);

        Warranty warranty = warrantyService.getWarrantyByProduct(product.getId()).orElse(null);
        dto.setWarranty(warranty);
        if (warranty != null) {
            dto.setDaysWarrantyRemaining(warrantyService.getRemainingDays(warranty));
            dto.setUnderWarranty(warrantyService.isUnderWarranty(warranty));
        }

        List<Repair> repairs = repairRepository.findByProductIdOrderByRepairDateDesc(product.getId());
        dto.setRepairs(repairs);

        List<Dispute> disputes = disputeRepository.findAll().stream()
                .filter(d -> d.getRepair() != null && d.getRepair().getProduct().getId().equals(product.getId()))
                .toList();
        dto.setDisputes(disputes);

        List<LifecycleRequest> requests = lifecycleRequestRepository.findByProductId(product.getId());
        dto.setLifecycleRequests(requests);

        List<Certificate> certs = requests.stream()
                .map(r -> certificateRepository.findByRequestId(r.getId()).orElse(null))
                .filter(c -> c != null)
                .toList();
        dto.setCertificates(certs);

        List<LedgerEntry> entries = ledgerService.getEntriesByProduct(product.getId());
        dto.setLedgerEntries(entries);

        dto.setVerification(ledgerService.verifyLedger(product.getId()));

        if (buyerMode) {
            // Mask personal data
            String name = product.getOwner().getName();
            dto.setMaskedOwnerName(maskName(name));
            dto.setMaskedOwnerEmail(maskEmail(product.getOwner().getEmail()));
        } else {
            dto.setMaskedOwnerName(product.getOwner().getName());
            dto.setMaskedOwnerEmail(product.getOwner().getEmail());
        }

        return dto;
    }

    private String maskName(String name) {
        if (name == null || name.isEmpty()) return "***";
        String[] parts = name.split(" ");
        StringBuilder masked = new StringBuilder();
        for (String p : parts) {
            if (p.length() <= 1) masked.append(p).append("*** ");
            else masked.append(p.charAt(0)).append("*** ");
        }
        return masked.toString().trim();
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***@***.com";
        String[] parts = email.split("@");
        String prefix = parts[0];
        String maskedPrefix = prefix.length() <= 2 ? prefix.charAt(0) + "***" : prefix.substring(0, 2) + "***";
        return maskedPrefix + "@" + parts[1];
    }
}
