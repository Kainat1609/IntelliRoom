package com.intelliroom.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseUser;
import com.intelliroom.app.R;
import com.intelliroom.app.data.AuthRepository;
import com.intelliroom.app.ui.base.BaseActivity;
import com.intelliroom.app.utils.AuthErrors;
import com.intelliroom.app.utils.NetworkMonitor;
import com.intelliroom.app.utils.UiUtils;
import com.intelliroom.app.utils.Validator;

import java.util.Locale;

public class RegisterActivity extends BaseActivity {

    private TextInputLayout tilFirst, tilLast, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etFirst, etLast, etEmail, etPassword, etConfirm;
    private Button btnRegister;
    private ProgressBar progress;
    private final AuthRepository repo = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilFirst = findViewById(R.id.tilFirstName);
        tilLast = findViewById(R.id.tilLastName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etFirst = findViewById(R.id.etFirstName);
        etLast = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        progress = findViewById(R.id.progress);

        for (TextInputLayout t : new TextInputLayout[]{tilFirst, tilLast, tilEmail, tilPassword, tilConfirm}) {
            UiUtils.clearErrorOnType(t);
        }

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tvGoLogin).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String first = UiUtils.text(etFirst).trim();
        String last = UiUtils.text(etLast).trim();
        String email = UiUtils.text(etEmail).trim().toLowerCase(Locale.ROOT);
        String password = UiUtils.text(etPassword);
        String confirm = UiUtils.text(etConfirm);

        // Validate everything first. Firebase is NOT called until all checks pass.
        String eFirst = Validator.name(first, "First name");
        String eLast = Validator.name(last, "Last name");
        String eEmail = Validator.email(email);
        String ePass = Validator.password(password);
        String eConfirm = Validator.confirmPassword(password, confirm);

        UiUtils.setError(tilFirst, eFirst);
        UiUtils.setError(tilLast, eLast);
        UiUtils.setError(tilEmail, eEmail);
        UiUtils.setError(tilPassword, ePass);
        UiUtils.setError(tilConfirm, eConfirm);

        if (eFirst != null || eLast != null || eEmail != null || ePass != null || eConfirm != null) return;

        if (!NetworkMonitor.get(this).isConnected()) {
            UiUtils.snack(btnRegister, AuthErrors.NO_INTERNET);
            return;
        }

        setLoading(true);
        repo.register(first, last, email, password, new AuthRepository.Callback<FirebaseUser>() {
            @Override public void onSuccess(FirebaseUser user) {
                // FR-01 / Flow step 7: Redirect to Login screen after successful registration
                repo.logout();
                Toast.makeText(RegisterActivity.this, "Registration successful. Please log in.", Toast.LENGTH_LONG).show();
                Intent i = new Intent(RegisterActivity.this, LoginActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
            @Override public void onError(String message) {
                setLoading(false);
                if (message.contains("already registered")) {
                    UiUtils.setError(tilEmail, message);
                }
                UiUtils.snack(btnRegister, message);
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}
