package com.hakan.webproject.tool;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class Formatter {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static byte[] HASHING_KEY;

    private Formatter() {
    }

    static void setHashingKey(byte[] key) {
        HASHING_KEY = key;
    }

    private static byte[] getHashingKey() {
        if (HASHING_KEY == null) {
            throw new IllegalStateException("Hashing key is not loaded");
        }
        return HASHING_KEY;
    }

    public static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return email;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static String hash(String value) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(HASHING_KEY, HMAC_ALGORITHM));
            byte[] digest = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HMAC-SHA256 hashing failed", e);
        }
    }
}
