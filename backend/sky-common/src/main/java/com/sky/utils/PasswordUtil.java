package com.sky.utils;

import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;
import java.util.Objects;

/**
 * Password hashing utility with PBKDF2 support and MD5 fallback for legacy data.
 */
public final class PasswordUtil {

    private static final String PBKDF2_PREFIX = "pbkdf2";
    private static final String DELIMITER = "$";
    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hashPassword(String rawPassword) {
        Objects.requireNonNull(rawPassword, "rawPassword must not be null");

        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, ITERATIONS, KEY_LENGTH);

        return String.join(
                DELIMITER,
                PBKDF2_PREFIX,
                String.valueOf(ITERATIONS),
                Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash)
        );
    }

    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || !StringUtils.hasText(storedPassword)) {
            return false;
        }

        String candidate = storedPassword.trim();
        if (isPbkdf2Hash(candidate)) {
            return matchesPbkdf2(rawPassword, candidate);
        }

        return DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8)).equals(candidate);
    }

    public static boolean needsUpgrade(String storedPassword) {
        return !isPbkdf2Hash(storedPassword);
    }

    private static boolean isPbkdf2Hash(String storedPassword) {
        return StringUtils.hasText(storedPassword) && storedPassword.startsWith(PBKDF2_PREFIX + DELIMITER);
    }

    private static boolean matchesPbkdf2(String rawPassword, String storedPassword) {
        String[] parts = storedPassword.split("\\$");
        if (parts.length != 4) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
            byte[] actualHash = pbkdf2(rawPassword.toCharArray(), salt, iterations, expectedHash.length * 8);
            return MessageDigest.isEqual(actualHash, expectedHash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLength) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(password, salt, iterations, keyLength);
            return factory.generateSecret(spec).getEncoded();
        } catch (InvalidKeySpecException | java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Password hashing is not available", ex);
        }
    }
}
