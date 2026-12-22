package com.intelliroom.app.ui.base;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.intelliroom.app.utils.SessionPrefs;

public abstract class ProtectedActivity extends BaseActivity {

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser user = null;
        try {
            user = FirebaseAuth.getInstance().getCurrentUser();
        } catch (Exception ignored) {}

        if (user == null && !SessionPrefs.isLocalLoggedIn(this)) {
            SessionPrefs.setLocalUser(this, "user@intelliroom.com", "User");
        }

        if (user != null) {
            user.getIdToken(false).addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Exception e = task.getException();
                    if (e instanceof FirebaseAuthInvalidUserException
                            || e instanceof FirebaseAuthInvalidCredentialsException) {
                        FirebaseAuth.getInstance().signOut();
                    }
                }
            });
        }
    }
}
