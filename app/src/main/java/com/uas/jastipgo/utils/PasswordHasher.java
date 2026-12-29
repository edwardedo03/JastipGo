
package com.uas.jastipgo.utils;

import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    private static final int ITERATIONS = 210_000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;

    private static final String FORMAT = "pbkdf2_sha256";

    private PasswordHasher() {
        // Prevent object creation
    }

    // =========================
    // HASH PASSWORD
    // =========================

    public static String hashPassword(String password)
            throws GeneralSecurityException {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password tidak boleh kosong."
            );
        }

        // Generate random salt
        byte[] salt = new byte[SALT_LENGTH];

        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(salt);

        // Generate password hash
        byte[] hash = generateHash(
                password,
                salt,
                ITERATIONS
        );

        // Encode salt and hash
        String encodedSalt = Base64.encodeToString(
                salt,
                Base64.NO_WRAP
        );

        String encodedHash = Base64.encodeToString(
                hash,
                Base64.NO_WRAP
        );

        // Store algorithm, iteration, salt and hash
        return FORMAT + "$" +
                ITERATIONS + "$" +
                encodedSalt + "$" +
                encodedHash;
    }

    // =========================
    // VERIFY PASSWORD
    // =========================

    public static boolean verifyPassword(
            String password,
            String storedHash
    ) throws GeneralSecurityException {

        if (password == null || storedHash == null) {
            return false;
        }

        try {

            String[] parts = storedHash.split("\\$");

            if (parts.length != 4) {
                return false;
            }

            String algorithm = parts[0];

            if (!FORMAT.equals(algorithm)) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations <= 0 || iterations > 1_000_000) {
                return false;
            }

            byte[] salt = Base64.decode(
                    parts[2],
                    Base64.NO_WRAP
            );

            byte[] expectedHash = Base64.decode(
                    parts[3],
                    Base64.NO_WRAP
            );

            // Generate hash from entered password
            byte[] actualHash = generateHash(
                    password,
                    salt,
                    iterations
            );

            // Constant-time comparison
            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    // =========================
    // GENERATE PBKDF2 HASH
    // =========================

    private static byte[] generateHash(
            String password,
            byte[] salt,
            int iterations
    ) throws GeneralSecurityException {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(spec).getEncoded();

        } finally {

            spec.clearPassword();
        }
    }
}
