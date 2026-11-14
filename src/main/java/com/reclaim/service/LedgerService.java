package com.reclaim.service;

import com.reclaim.dto.BlockDetailDto;
import com.reclaim.dto.LedgerVerificationResult;
import com.reclaim.model.LedgerEntry;
import com.reclaim.model.Product;
import com.reclaim.repository.LedgerEntryRepository;
import com.reclaim.repository.ProductRepository;
import com.reclaim.util.HashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class LedgerService {

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private ProductRepository productRepository;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Transactional
    public LedgerEntry appendEntry(Product product, String eventType, String eventReference,
                                   String payload, String signerId) {
        Optional<LedgerEntry> lastEntryOpt = ledgerEntryRepository.findTopByProductIdOrderByBlockIndexDesc(product.getId());

        long nextIndex = 0L;
        String previousHash = HashUtil.GENESIS_PREV_HASH;

        if (lastEntryOpt.isPresent()) {
            LedgerEntry lastEntry = lastEntryOpt.get();
            nextIndex = lastEntry.getBlockIndex() + 1;
            previousHash = lastEntry.getCurrentHash();
        }

        LocalDateTime now = LocalDateTime.now().withNano(0);
        String timestampStr = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String payloadHash = HashUtil.sha256(payload);
        String currentHash = HashUtil.calculateLedgerHash(
                product.getId(),
                eventType,
                eventReference,
                payloadHash,
                previousHash,
                timestampStr
        );

        LedgerEntry entry = new LedgerEntry();
        entry.setProduct(product);
        entry.setBlockIndex(nextIndex);
        entry.setEventType(eventType);
        entry.setEventReference(eventReference);
        entry.setPayload(payload);
        entry.setOriginalPayload(payload);
        entry.setPayloadHash(payloadHash);
        entry.setPreviousHash(previousHash);
        entry.setCurrentHash(currentHash);
        entry.setCreatedAt(now);
        entry.setSignerId(signerId != null ? signerId : "SYSTEM_AUTHORITY");
        entry.setTampered(false);

        return ledgerEntryRepository.save(entry);
    }

    public List<LedgerEntry> getEntriesByProduct(Long productId) {
        return ledgerEntryRepository.findByProductIdOrderByBlockIndexAsc(productId);
    }

    public List<LedgerEntry> getAllEntries() {
        return ledgerEntryRepository.findAll();
    }

    public LedgerVerificationResult verifyLedger(Long productId) {
        List<LedgerEntry> entries = ledgerEntryRepository.findByProductIdOrderByBlockIndexAsc(productId);
        LedgerVerificationResult result = new LedgerVerificationResult();
        result.setTotalBlocks(entries.size());
        result.setVerificationTimestamp(LocalDateTime.now().format(ISO_FORMATTER));

        if (entries.isEmpty()) {
            result.setValid(true);
            result.setStatusMessage("Ledger empty. No blocks to verify.");
            return result;
        }

        String expectedPreviousHash = HashUtil.GENESIS_PREV_HASH;
        boolean allValid = true;
        Integer firstTamperedIndex = null;
        List<BlockDetailDto> details = new ArrayList<>();

        for (int i = 0; i < entries.size(); i++) {
            LedgerEntry entry = entries.get(i);
            BlockDetailDto blockDetail = new BlockDetailDto();
            blockDetail.setBlockIndex(entry.getBlockIndex());
            blockDetail.setEventType(entry.getEventType());
            blockDetail.setEventReference(entry.getEventReference());
            blockDetail.setTimestamp(entry.getCreatedAt());
            blockDetail.setSignerId(entry.getSignerId());
            blockDetail.setPayloadSummary(entry.getPayload().length() > 100 
                    ? entry.getPayload().substring(0, 97) + "..." 
                    : entry.getPayload());

            // 1. Recalculate expected payload hash
            String recalculatedPayloadHash = HashUtil.sha256(entry.getPayload());
            blockDetail.setPayloadHash(entry.getPayloadHash());
            blockDetail.setExpectedPayloadHash(recalculatedPayloadHash);

            // 2. Check previous hash link
            blockDetail.setPreviousHash(entry.getPreviousHash());
            blockDetail.setExpectedPreviousHash(expectedPreviousHash);

            // 3. Recalculate block current hash
            String timestampStr = entry.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String recalculatedCurrentHash = HashUtil.calculateLedgerHash(
                    productId,
                    entry.getEventType(),
                    entry.getEventReference(),
                    entry.getPayloadHash(), // what was originally signed
                    entry.getPreviousHash(),
                    timestampStr
            );
            blockDetail.setCurrentHash(entry.getCurrentHash());
            blockDetail.setExpectedCurrentHash(recalculatedCurrentHash);

            // Validation checks
            boolean payloadMatches = recalculatedPayloadHash.equals(entry.getPayloadHash());
            boolean prevHashMatches = entry.getPreviousHash().equals(expectedPreviousHash);
            boolean currentHashMatches = recalculatedCurrentHash.equals(entry.getCurrentHash());

            if (!payloadMatches) {
                blockDetail.setValid(false);
                blockDetail.setErrorMessage("TAMPER DETECTED: Payload SHA-256 hash does not match block stored hash! Content was modified.");
                allValid = false;
                if (firstTamperedIndex == null) firstTamperedIndex = i;
            } else if (!prevHashMatches) {
                blockDetail.setValid(false);
                blockDetail.setErrorMessage("CHAIN LINK BROKEN: Previous block hash does not match predecessor's current hash.");
                allValid = false;
                if (firstTamperedIndex == null) firstTamperedIndex = i;
            } else if (!currentHashMatches) {
                blockDetail.setValid(false);
                blockDetail.setErrorMessage("INTEGRITY COMPROMISED: Block hash recalculation failed.");
                allValid = false;
                if (firstTamperedIndex == null) firstTamperedIndex = i;
            } else {
                blockDetail.setValid(true);
            }

            details.add(blockDetail);
            // Expected previous hash for next iteration is this block's currentHash
            expectedPreviousHash = entry.getCurrentHash();
        }

        result.setBlocks(details);
        result.setValid(allValid);
        result.setTamperedBlockIndex(firstTamperedIndex);

        if (allValid) {
            result.setStatusMessage("LEDGER INTEGRITY VERIFIED: All " + entries.size() + 
                    " block hashes and chain links are cryptographically valid (SHA-256). No alterations detected.");
        } else {
            result.setStatusMessage("CRITICAL INTEGRITY FAILURE: Tampering or corrupted link detected at Block #" + 
                    firstTamperedIndex + "! The ledger audit has rejected the current state.");
        }

        return result;
    }

    @Transactional
    public boolean simulateTamper(Long productId) {
        List<LedgerEntry> entries = ledgerEntryRepository.findByProductIdOrderByBlockIndexAsc(productId);
        if (entries.isEmpty()) return false;

        // Choose a block to tamper (prefer a repair block if exists, or block 1/0)
        LedgerEntry target = null;
        for (LedgerEntry e : entries) {
            if (e.getEventType().contains("REPAIR") || e.getBlockIndex() > 0) {
                target = e;
                break;
            }
        }
        if (target == null) target = entries.get(0);

        if (target.getOriginalPayload() == null) {
            target.setOriginalPayload(target.getPayload());
        }

        // Alter the payload illicitly without updating hashes
        target.setPayload(target.getOriginalPayload() + " [TAMPERED_UNAUTHORIZED_MODIFICATION: Part SN switched to NON-OEM COUNTERFEIT #FAKE-999]");
        target.setTampered(true);
        ledgerEntryRepository.save(target);

        // Also update product flag
        Product p = productRepository.findById(productId).orElse(null);
        if (p != null) {
            p.setTampered(true);
            productRepository.save(p);
        }
        return true;
    }

    @Transactional
    public boolean restoreTamper(Long productId) {
        List<LedgerEntry> entries = ledgerEntryRepository.findByProductIdOrderByBlockIndexAsc(productId);
        for (LedgerEntry e : entries) {
            if (e.isTampered() && e.getOriginalPayload() != null) {
                e.setPayload(e.getOriginalPayload());
                e.setTampered(false);
                ledgerEntryRepository.save(e);
            }
        }
        Product p = productRepository.findById(productId).orElse(null);
        if (p != null) {
            p.setTampered(false);
            productRepository.save(p);
        }
        return true;
    }
}
