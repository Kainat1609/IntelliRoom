package com.intelliroom.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.Button;
import android.widget.ProgressBar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.GetTokenResult;
import com.intelliroom.app.R;
import com.intelliroom.app.data.AuthRepository;
import com.intelliroom.app.ui.base.BaseActivity;
import com.intelliroom.app.ui.main.MainActivity;
import com.intelliroom.app.utils.AuthErrors;
import com.intelliroom.app.utils.NetworkMonitor;
import com.intelliroom.app.utils.SessionPrefs;
import com.intelliroom.app.utils.UiUtils;
import com.intelliroom.app.utils.Validator;

import java.util.Locale;

public class LoginActivity extends BaseActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private CheckBox cbRemember;
    private Button btnLogin;
    private ProgressBar progress;
    private final AuthRepository repo = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);

        UiUtils.clearErrorOnType(tilEmail);
        UiUtils.clearErrorOnType(tilPassword);

        btnLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tvForgot).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        findViewById(R.id.tvGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = UiUtils.text(etEmail).trim().toLowerCase(Locale.ROOT);
        String password = UiUtils.text(etPassword);

        String eEmail = Validator.email(email);
        String ePass = password.isEmpty() ? "Password is required" : null;
        UiUtils.setError(tilEmail, eEmail);
        UiUtils.setError(tilPassword, ePass);
        if (eEmail != null || ePass != null) return;

        if (!NetworkMonitor.get(this).isConnected()) {
            UiUtils.snack(btnLogin, AuthErrors.NO_INTERNET);
            return;
        }

        setLoading(true);
        repo.login(email, password, new AuthRepository.Callback<GetTokenResult>() {
            @Override public void onSuccess(GetTokenResult token) {
                SessionPrefs.setRemember(LoginActivity.this, cbRemember.isChecked());
                SessionPrefs.setLocalUser(LoginActivity.this, email, "User");
                Intent i = new Intent(LoginActivity.this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
            @Override public void onError(String message) {
                setLoading(false);
                UiUtils.snack(btnLogin, message);
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }
}
