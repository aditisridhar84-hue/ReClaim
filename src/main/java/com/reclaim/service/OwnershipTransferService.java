package com.reclaim.service;

import com.reclaim.model.OwnershipTransfer;
import com.reclaim.model.Product;
import com.reclaim.model.User;
import com.reclaim.repository.OwnershipTransferRepository;
import com.reclaim.repository.ProductRepository;
import com.reclaim.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OwnershipTransferService {

    @Autowired
    private OwnershipTransferRepository transferRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LedgerService ledgerService;

    @Transactional
    public OwnershipTransfer requestTransfer(Long productId, Long fromUserId, String toEmail) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        User fromUser = (fromUserId != null)
                ? userRepository.findById(fromUserId).orElse(product.getOwner())
                : product.getOwner();

        String transferCode = "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        OwnershipTransfer transfer = new OwnershipTransfer();
        transfer.setProduct(product);
        transfer.setFromUser(fromUser);
        transfer.setToEmail(toEmail.trim());
        transfer.setTransferCode(transferCode);
        transfer.setStatus("PENDING");
        transfer.setRequestedAt(LocalDateTime.now());

        transfer = transferRepository.save(transfer);

        product.setLifecycleStatus("TRANSFER_PENDING");
        productRepository.save(product);

        String payload = String.format(
                "{\"event\":\"OWNERSHIP_TRANSFER_REQUESTED\",\"transferCode\":\"%s\",\"fromUser\":\"%s\",\"toEmail\":\"%s\",\"productId\":%d}",
                transferCode,
                fromUser.getName(),
                toEmail,
                product.getId()
        );
        ledgerService.appendEntry(product, "TRANSFER_REQUESTED", transferCode, payload, fromUser.getName());

        return transfer;
    }

    @Transactional
    public OwnershipTransfer acceptTransfer(String transferCode, Long toUserId) {
        OwnershipTransfer transfer = transferRepository.findByTransferCode(transferCode)
                .orElseThrow(() -> new RuntimeException("Invalid transfer code"));

        if (!"PENDING".equalsIgnoreCase(transfer.getStatus())) {
            throw new RuntimeException("Transfer is already " + transfer.getStatus());
        }

        User toUser = null;
        if (toUserId != null) {
            toUser = userRepository.findById(toUserId).orElse(null);
        }
        if (toUser == null) {
            toUser = userRepository.findByEmail(transfer.getToEmail()).orElseGet(() -> {
                User u = new User();
                u.setName("Buyer (" + transfer.getToEmail().split("@")[0] + ")");
                u.setEmail(transfer.getToEmail());
                u.setPasswordHash("$2a$10$demo");
                u.setRole("CUSTOMER");
                u.setStatus("ACTIVE");
                return userRepository.save(u);
            });
        }

        transfer.setToUser(toUser);
        transfer.setStatus("ACCEPTED");
        transfer.setAcceptedAt(LocalDateTime.now());
        transferRepository.save(transfer);

        Product product = transfer.getProduct();
        User previousOwner = product.getOwner();
        product.setOwner(toUser);
        product.setLifecycleStatus("ACTIVE");
        productRepository.save(product);

        String payload = String.format(
                "{\"event\":\"OWNERSHIP_TRANSFERRED\",\"transferCode\":\"%s\",\"previousOwner\":\"%s\",\"newOwner\":\"%s\",\"productId\":%d}",
                transferCode,
                previousOwner.getName(),
                toUser.getName(),
                product.getId()
        );
        ledgerService.appendEntry(product, "OWNERSHIP_TRANSFERRED", transferCode, payload, toUser.getName());

        return transfer;
    }

    public List<OwnershipTransfer> getTransfersByProduct(Long productId) {
        return transferRepository.findByProductId(productId);
    }

    public List<OwnershipTransfer> getTransfersByOwner(Long ownerId) {
        return transferRepository.findByFromUserId(ownerId);
    }
}
