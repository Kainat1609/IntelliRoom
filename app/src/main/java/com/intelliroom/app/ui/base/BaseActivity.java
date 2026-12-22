package com.intelliroom.app.ui.base;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.intelliroom.app.R;
import com.intelliroom.app.utils.NetworkMonitor;

/**
 * Every screen extends this. It gives each screen:
 *  - correct spacing around status bar / keyboard (all Android versions)
 *  - the offline banner (any view with id "offlineBanner")
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public void onContentChanged() {
        super.onContentChanged();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        final View banner = findViewById(R.id.offlineBanner);
        if (banner != null) {
            NetworkMonitor.get(this).isOnline().observe(this,
                    online -> banner.setVisibility(Boolean.TRUE.equals(online) ? View.GONE : View.VISIBLE));
        }
    }
}
