package com.intelliroom.app;

import android.app.Application;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.PersistentCacheSettings;
import com.intelliroom.app.utils.NetworkMonitor;

public class IntelliRoomApp extends Application {
    private static IntelliRoomApp instance;
    public static IntelliRoomApp get() { return instance; }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        // OFFLINE: keep a local copy of Firestore data and queue writes until internet returns
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build();
        FirebaseFirestore.getInstance().setFirestoreSettings(settings);

        NetworkMonitor.get(this); // start watching connectivity
    }
}
