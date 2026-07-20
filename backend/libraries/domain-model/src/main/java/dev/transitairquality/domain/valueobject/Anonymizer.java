package dev.transitairquality.domain.valueobject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

public final class Anonymizer {

    private Anonymizer() {
    }

    public static String anonymizeIdentifier(String raw, String salt) {
        String normalized = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        String material = (salt == null ? "" : salt) + normalized;
        byte[] digest = sha256(material.getBytes(StandardCharsets.UTF_8));
        return "anon_" + toHex(digest).substring(0, 16);
    }

    public static String checksumSha256(byte[] payload) {
        return toHex(sha256(payload == null ? new byte[0] : payload));
    }

    private static byte[] sha256(byte[] input) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(input);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(Locale.ROOT, "%02x", b));
        }
        return sb.toString();
    }
}
