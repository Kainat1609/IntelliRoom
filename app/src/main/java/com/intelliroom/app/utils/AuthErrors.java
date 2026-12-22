package com.intelliroom.app.utils;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

/** Turns Firebase exceptions into clear user messages. */
public final class AuthErrors {
    private AuthErrors() {}

    public static final String NO_INTERNET = "No internet connection. Please connect and try again.";
    public static final String INVALID_LOGIN = "Invalid email or password";   // FR-10 (detailed list)

    public static String register(Exception e) {
        if (e instanceof FirebaseAuthUserCollisionException) return "This email is already registered."; // FR-05
        if (e instanceof FirebaseAuthWeakPasswordException) return "Password is too weak.";
        if (e instanceof FirebaseAuthInvalidCredentialsException) return "Please enter a valid email address.";
        if (e instanceof FirebaseNetworkException) return NO_INTERNET;
        if (e != null && e.getMessage() != null && !e.getMessage().isEmpty()) {
            return "Registration failed: " + e.getMessage();
        }
        return "Registration failed. Please try again.";
    }

    public static String login(Exception e) {
        if (e instanceof FirebaseNetworkException) return NO_INTERNET;
        if (e instanceof FirebaseTooManyRequestsException) return "Too many attempts. Please try again later.";
        if (e instanceof FirebaseAuthInvalidUserException
                && "ERROR_USER_DISABLED".equals(((FirebaseAuthInvalidUserException) e).getErrorCode())) {
            return "This account has been disabled.";
        }
        return INVALID_LOGIN; // wrong password, unknown email, bad credentials: same message
    }
}
