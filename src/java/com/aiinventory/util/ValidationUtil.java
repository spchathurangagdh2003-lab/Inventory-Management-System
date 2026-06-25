package com.aiinventory.util;

public class ValidationUtil {

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidUsername(String username) {
        if (isEmpty(username)) {
            return false;
        }

        username = username.trim();

        return username.length() >= 3 && username.length() <= 50;
    }

    public static boolean isValidPassword(String password) {
        if (isEmpty(password)) {
            return false;
        }

        return password.length() >= 5;
    }

    public static boolean isPositiveDouble(String value) {
        try {
            if (isEmpty(value)) {
                return false;
            }

            double number = Double.parseDouble(value.trim());
            return number > 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isNonNegativeDouble(String value) {
        try {
            if (isEmpty(value)) {
                return false;
            }

            double number = Double.parseDouble(value.trim());
            return number >= 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isPositiveInt(String value) {
        try {
            if (isEmpty(value)) {
                return false;
            }

            int number = Integer.parseInt(value.trim());
            return number > 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isNonNegativeInt(String value) {
        try {
            if (isEmpty(value)) {
                return false;
            }

            int number = Integer.parseInt(value.trim());
            return number >= 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidStatus(String status) {
        if (isEmpty(status)) {
            return false;
        }

        status = status.trim().toUpperCase();

        return status.equals("ACTIVE") || status.equals("INACTIVE");
    }

    public static boolean isValidRole(String role) {
        if (isEmpty(role)) {
            return false;
        }

        role = role.trim().toUpperCase();

        return role.equals("ADMIN") || role.equals("STAFF");
    }

    public static int toInt(String value) {
        return Integer.parseInt(value.trim());
    }

    public static double toDouble(String value) {
        return Double.parseDouble(value.trim());
    }
}