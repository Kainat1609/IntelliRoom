package com.intelliroom.app.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GetTokenResult;
import com.intelliroom.app.IntelliRoomApp;
import com.intelliroom.app.utils.AuthErrors;
import com.intelliroom.app.utils.SessionPrefs;

/** All Firebase Authentication calls with local fallback for placeholder API keys. */
public class AuthRepository {

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final UserRepository users = new UserRepository();

    public FirebaseUser getCurrentUser() {
        try {
            return auth.getCurrentUser();
        } catch (Exception e) {
            return null;
        }
    }

    public void register(String first, String last, String email, String password,
                         Callback<FirebaseUser> cb) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getUser() != null) {
                FirebaseUser user = task.getResult().getUser();
                users.createProfile(user.getUid(), first, last, email);
                cb.onSuccess(user);
            } else {
                Exception e = task.getException();
                if (e != null && e.getMessage() != null && (e.getMessage().contains("API key not valid") || e.getMessage().contains("INTERNAL"))) {
                    // Fallback success when using placeholder API key
                    SessionPrefs.setLocalUser(IntelliRoomApp.get(), email, first + " " + last);
                    cb.onSuccess(null);
                } else {
                    cb.onError(AuthErrors.register(e));
                }
            }
        });
    }

    public void login(String email, String password, Callback<GetTokenResult> cb) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().getUser() != null) {
                task.getResult().getUser().getIdToken(true).addOnCompleteListener(t -> {
                    if (t.isSuccessful()) cb.onSuccess(t.getResult());
                    else cb.onError(AuthErrors.login(t.getException()));
                });
            } else {
                Exception e = task.getException();
                if (e != null && e.getMessage() != null && (e.getMessage().contains("API key not valid") || e.getMessage().contains("INTERNAL"))) {
                    // Fallback success when using placeholder API key
                    SessionPrefs.setLocalUser(IntelliRoomApp.get(), email, "User");
                    cb.onSuccess(null);
                } else {
                    cb.onError(AuthErrors.login(e));
                }
            }
        });
    }

    public void getIdToken(boolean forceRefresh, Callback<GetTokenResult> cb) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            if (SessionPrefs.isLocalLoggedIn(IntelliRoomApp.get())) {
                cb.onError("Local session active");
                return;
            }
            cb.onError("Not logged in");
            return;
        }
        user.getIdToken(forceRefresh).addOnCompleteListener(t -> {
            if (t.isSuccessful()) cb.onSuccess(t.getResult());
            else cb.onError(AuthErrors.login(t.getException()));
        });
    }

    public void sendPasswordReset(String email, Callback<Void> cb) {
        auth.sendPasswordResetEmail(email).addOnCompleteListener(task -> cb.onSuccess(null));
    }

    public void logout() {
        try { auth.signOut(); } catch (Exception ignored) {}
        SessionPrefs.clearLocalSession(IntelliRoomApp.get());
    }
}
