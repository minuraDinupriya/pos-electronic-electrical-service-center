package edu.icet.crm.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public final class PasswordHash {
    public static final int MINIMUM_LENGTH = 12;
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BYTES = 32;
    private static final String SCHEME = "pbkdf2-sha256";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHash() {
    }

    public static String create(String password) {
        char[] characters = password.toCharArray();
        try {
            return create(characters);
        } finally {
            Arrays.fill(characters, '\0');
        }
    }

    public static String create(char[] password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder().withoutPadding();
        return SCHEME + "$" + ITERATIONS + "$" + encoder.encodeToString(salt)
                + "$" + encoder.encodeToString(deriveKey(password, salt));
    }

    public static boolean matches(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }
        if (isLegacy(storedHash)) {
            return matchesLegacy(password, storedHash);
        }

        String[] fields = storedHash.split("\\$", -1);
        if (fields.length != 4 || !SCHEME.equals(fields[0]) || !String.valueOf(ITERATIONS).equals(fields[1])) {
            return false;
        }

        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] salt = decoder.decode(fields[2]);
            byte[] storedKey = decoder.decode(fields[3]);
            if (salt.length != SALT_BYTES || storedKey.length != KEY_BYTES) {
                return false;
            }
            char[] characters = password.toCharArray();
            try {
                return MessageDigest.isEqual(storedKey, deriveKey(characters, salt));
            } finally {
                Arrays.fill(characters, '\0');
            }
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isLegacy(String storedHash) {
        return storedHash != null && storedHash.matches("[0-9a-f]{32}");
    }

    private static boolean matchesLegacy(String password, String storedHash) {
        try {
            // The original application used the JVM's default encoding when hashing passwords.
            byte[] digest = MessageDigest.getInstance("MD5").digest(password.getBytes(Charset.defaultCharset()));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hex.append(Character.forDigit((value & 0xFF) >>> 4, 16));
                hex.append(Character.forDigit(value & 0xF, 16));
            }
            return MessageDigest.isEqual(storedHash.getBytes(StandardCharsets.US_ASCII),
                    hex.toString().getBytes(StandardCharsets.US_ASCII));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Legacy password verification is unavailable.", e);
        }
    }

    private static byte[] deriveKey(char[] password, byte[] salt) {
        PBEKeySpec specification = new PBEKeySpec(password, salt, ITERATIONS, KEY_BYTES * Byte.SIZE);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(specification).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is unavailable.", e);
        } finally {
            specification.clearPassword();
        }
    }
}
