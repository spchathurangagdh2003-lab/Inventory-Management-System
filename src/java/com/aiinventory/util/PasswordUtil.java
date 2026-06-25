package com.aiinventory.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final String PREFIX = "PBKDF2";
    private static final int ITERATIONS = 120000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;

    private PasswordUtil() {
        // Utility class
    }

    public static String hashPassword(String plainPassword) {

        try {
            byte[] salt = generateSalt();
            byte[] hash = pbkdf2(plainPassword.toCharArray(), salt);

            String saltText = Base64.getEncoder().encodeToString(salt);
            String hashText = Base64.getEncoder().encodeToString(hash);

            return PREFIX + "$" + ITERATIONS + "$" + saltText + "$" + hashText;

        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    public static boolean verifyPassword(String plainPassword, String storedPassword) {

        if (plainPassword == null || storedPassword == null) {
            return false;
        }

        if (!isHashedPassword(storedPassword)) {
            return false;
        }

        try {
            String[] parts = storedPassword.split("\\$");

            if (parts.length != 4) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] storedHash = Base64.getDecoder().decode(parts[3]);

            byte[] inputHash = pbkdf2WithIterations(
                    plainPassword.toCharArray(),
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(storedHash, inputHash);

        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isHashedPassword(String password) {

        if (password == null) {
            return false;
        }

        return password.startsWith(PREFIX + "$");
    }

    private static byte[] generateSalt() {

        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);

        return salt;
    }

    private static byte[] pbkdf2(char[] password, byte[] salt) throws Exception {

        return pbkdf2WithIterations(password, salt, ITERATIONS);
    }

    private static byte[] pbkdf2WithIterations(char[] password,
                                               byte[] salt,
                                               int iterations)
            throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                iterations,
                KEY_LENGTH
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        return factory.generateSecret(spec).getEncoded();
    }
}