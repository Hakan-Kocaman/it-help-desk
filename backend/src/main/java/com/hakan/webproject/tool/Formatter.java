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
    private static final byte[] HASHING_KEY = loadHashingKey();

    private Formatter() {
    }

    private static byte[] loadHashingKey() {
        String secret = System.getenv("HASHING_SECRET");
        if (secret == null) {
            throw new IllegalStateException("HASHING_SECRET is not set");
        }
        return secret.getBytes(StandardCharsets.UTF_8);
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
