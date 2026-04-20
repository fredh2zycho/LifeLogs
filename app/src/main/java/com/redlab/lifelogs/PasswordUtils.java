package com.redlab.lifelogs;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility for hashing passwords with SHA-256.
 * We never store the plain-text password — only the hash.
 */
public class PasswordUtils {

    private static final String SALT = "LifeLogs_RedLab_2024";

    /** Returns a hex SHA-256 hash of (salt + password). */
    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String salted    = SALT + password;
            byte[] bytes     = md.digest(salted.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is always available on Android
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
