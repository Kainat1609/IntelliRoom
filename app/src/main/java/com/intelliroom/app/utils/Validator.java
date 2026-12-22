package com.intelliroom.app.utils;

import java.util.Objects;
import java.util.regex.Pattern;

/** All input rules in one place. Each method returns an error message, or null when valid. */
public final class Validator {
    private Validator() {}

    private static final Pattern NAME = Pattern.compile("^[A-Za-z]+(\\s+[A-Za-z]+)*$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern UPPER = Pattern.compile(".*[A-Z].*");
    private static final Pattern LOWER = Pattern.compile(".*[a-z].*");
    private static final Pattern NUMBER = Pattern.compile(".*[0-9].*");
    private static final Pattern SPECIAL = Pattern.compile(".*[^A-Za-z0-9].*");

    /** FR-03: First Name / Last Name alphabets only, spaces allowed between names, no numbers/special characters, auto trim */
    public static String name(String value, String label) {
        String trimmed = value != null ? value.trim() : "";
        if (trimmed.isEmpty()) return label + " is required";
        if (!NAME.matcher(trimmed).matches()) return label + " must contain letters only";
        return null;
    }

    /** FR-04: Email valid format (@ and domain with dot) */
    public static String email(String value) {
        if (value.isEmpty()) return "Email is required";
        if (!EMAIL.matcher(value).matches()) return "Enter a valid email (e.g. name@example.com)";
        return null;
    }

    /** FR-06, FR-07, FR-08, FR-09: Password min 8 chars, uppercase, lowercase, number, special char */
    public static String password(String value) {
        if (value.isEmpty()) return "Password is required";
        if (value.length() < 8) return "Password must be at least 8 characters";
        if (!UPPER.matcher(value).matches()) return "Add at least one uppercase letter";
        if (!LOWER.matcher(value).matches()) return "Add at least one lowercase letter";
        if (!NUMBER.matcher(value).matches()) return "Add at least one number (0-9)";
        if (!SPECIAL.matcher(value).matches()) return "Add at least one special character (e.g. @ # $ !)";
        return null;
    }

    public static String confirmPassword(String password, String confirm) {
        if (confirm.isEmpty()) return "Please confirm your password";
        if (!Objects.equals(confirm, password)) return "Passwords do not match";
        return null;
    }
}
