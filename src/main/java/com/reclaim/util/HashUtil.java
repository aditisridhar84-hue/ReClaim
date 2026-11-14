package com.reclaim.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtil {

    public static final String GENESIS_PREV_HASH = "0000000000000000000000000000000000000000000000000000000000000000";

    public static String sha256(String input) {
        if (input == null) {
            input = "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(encodedHash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    public static String calculateLedgerHash(Long productId, String eventType, String eventReference,
                                            String payloadHash, String previousHash, String timestamp) {
        String canonical = String.format("%s|%s|%s|%s|%s|%s",
                productId != null ? productId.toString() : "",
                eventType != null ? eventType : "",
                eventReference != null ? eventReference : "",
                payloadHash != null ? payloadHash : "",
                previousHash != null ? previousHash : GENESIS_PREV_HASH,
                timestamp != null ? timestamp : "");
        return sha256(canonical);
    }

    private static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
