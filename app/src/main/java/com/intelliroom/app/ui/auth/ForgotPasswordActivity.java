package com.intelliroom.app.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.intelliroom.app.R;
import com.intelliroom.app.data.AuthRepository;
import com.intelliroom.app.ui.base.BaseActivity;
import com.intelliroom.app.utils.UiUtils;
import com.intelliroom.app.utils.Validator;

import java.util.Locale;

public class ForgotPasswordActivity extends BaseActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private Button btnSend;
    private ProgressBar progress;
    private final AuthRepository repo = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        btnSend = findViewById(R.id.btnSend);
        progress = findViewById(R.id.progress);
        UiUtils.clearErrorOnType(tilEmail);

        btnSend.setOnClickListener(v -> send());
        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
    }

    private void send() {
        String email = UiUtils.text(etEmail).trim().toLowerCase(Locale.ROOT);
        String error = Validator.email(email);
        UiUtils.setError(tilEmail, error);
        if (error != null) return;

        setLoading(true);
        repo.sendPasswordReset(email, new AuthRepository.Callback<Void>() {
            @Override public void onSuccess(Void r) {
                setLoading(false);
                UiUtils.snack(btnSend, "If this email is registered, a reset link has been sent.");
            }
            @Override public void onError(String message) {
                setLoading(false);
                UiUtils.snack(btnSend, message);
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSend.setEnabled(!loading);
    }
}
