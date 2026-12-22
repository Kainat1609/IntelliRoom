package com.intelliroom.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GetTokenResult;
import com.google.firebase.firestore.ListenerRegistration;
import com.intelliroom.app.R;
import com.intelliroom.app.data.AuthRepository;
import com.intelliroom.app.data.UserRepository;
import com.intelliroom.app.model.UserProfile;
import com.intelliroom.app.ui.auth.LoginActivity;
import com.intelliroom.app.ui.base.ProtectedActivity;
import com.intelliroom.app.utils.SessionPrefs;

import java.util.Date;

/**
 * Placeholder home screen (protected).
 */
public class DashboardActivity extends ProtectedActivity {

    private final AuthRepository auth = new AuthRepository();
    private final UserRepository users = new UserRepository();
    private ListenerRegistration profileListener;
    private TextView tvWelcome, tvEmail, tvSync, tvToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmail = findViewById(R.id.tvEmail);
        tvSync = findViewById(R.id.tvSync);
        tvToken = findViewById(R.id.tvToken);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            auth.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (SessionPrefs.isLocalLoggedIn(this)) {
            tvWelcome.setText(getString(R.string.welcome_user, SessionPrefs.getLocalName(this)));
            tvEmail.setText(SessionPrefs.getLocalEmail(this));
            tvSync.setText(R.string.sync_cached);
            tvToken.setText("Secure session active");
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        // Profile from Firestore
        profileListener = users.listenProfile(user.getUid(), (snapshot, error) -> {
            if (snapshot == null) return;
            UserProfile p = UserProfile.from(snapshot);
            if (p != null) {
                tvWelcome.setText(getString(R.string.welcome_user, p.firstName));
                tvEmail.setText(p.email);
            }
            tvSync.setText(snapshot.getMetadata().isFromCache()
                    ? R.string.sync_cached : R.string.sync_cloud);
        });

        // JWT status
        auth.getIdToken(false, new AuthRepository.Callback<GetTokenResult>() {
            @Override public void onSuccess(GetTokenResult t) {
                String until = DateFormat.format("dd MMM yyyy HH:mm",
                        new Date(t.getExpirationTimestamp() * 1000L)).toString();
                tvToken.setText(getString(R.string.token_valid, until));
            }
            @Override public void onError(String message) {
                tvToken.setText(R.string.token_unavailable);
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (profileListener != null) { profileListener.remove(); profileListener = null; }
    }
}
