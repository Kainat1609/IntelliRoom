package com.intelliroom.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.intelliroom.app.R;
import com.intelliroom.app.ui.base.BaseActivity;
import com.intelliroom.app.ui.main.MainActivity;
import com.intelliroom.app.utils.SessionPrefs;

public class SplashActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!SessionPrefs.isLocalLoggedIn(this)) {
                SessionPrefs.setLocalUser(this, "user@intelliroom.com", "User");
            }
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }, 900);
    }
}
