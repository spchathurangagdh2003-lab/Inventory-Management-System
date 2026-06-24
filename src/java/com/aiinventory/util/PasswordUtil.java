package com.aiinventory.util;

import java.security.MessageDigest;

public class PasswordUtil {

    public static String encryptPassword(String password) {

        try {

            MessageDigest md =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash =
                    md.digest(password.getBytes("UTF-8"));

            StringBuilder sb =
                    new StringBuilder();

            for (byte b : hash) {

                sb.append(
                        String.format("%02x", b)
                );
            }

            return sb.toString();

        } catch (Exception e) {

            e.printStackTrace();
            return null;
        }
    }

    public static boolean verifyPassword(String password,
                                         String encryptedPassword) {

        String hashedPassword =
                encryptPassword(password);

        return hashedPassword.equals(encryptedPassword);
    }
}