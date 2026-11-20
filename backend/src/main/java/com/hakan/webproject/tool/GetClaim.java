package com.hakan.webproject.tool;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Reads user claims from a claims map (e.g. decoded JWT claims).
 * Claim names mirror the standard JWT names used in place of .NET ClaimTypes.
 */
public final class GetClaim {

    public static final String NAME_IDENTIFIER = "sub";
    public static final String NAME = "name";
    public static final String ROLE = "role";
    public static final String EMAIL = "email";

    private static final String UNKNOWN = "Unknown";

    private GetClaim() {
    }

    public static Optional<UUID> nullableAccountId(Map<String, ?> claims) {
        return parseUuid(find(claims, NAME_IDENTIFIER));
    }

    public static UUID accountId(Map<String, ?> claims) {
        return parseUuid(find(claims, NAME_IDENTIFIER))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or missing user identifier claim"));
    }

    public static String username(Map<String, ?> claims) {
        return orUnknown(find(claims, NAME));
    }

    public static String role(Map<String, ?> claims) {
        return orUnknown(find(claims, ROLE));
    }

    public static String email(Map<String, ?> claims) {
        return orUnknown(find(claims, EMAIL));
    }

    private static String find(Map<String, ?> claims, String type) {
        if (claims == null) {
            return null;
        }
        Object value = claims.get(type);
        return value == null ? null : value.toString();
    }

    private static String orUnknown(String value) {
        return value != null ? value : UNKNOWN;
    }

    private static Optional<UUID> parseUuid(String value) {
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
