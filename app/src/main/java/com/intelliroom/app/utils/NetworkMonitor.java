package com.intelliroom.app.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/** Tells the app whether the internet is available (used for the offline banner). */
public class NetworkMonitor {
    private static NetworkMonitor instance;
    private final ConnectivityManager cm;
    private final MutableLiveData<Boolean> online = new MutableLiveData<>();

    public static synchronized NetworkMonitor get(Context context) {
        if (instance == null) instance = new NetworkMonitor(context.getApplicationContext());
        return instance;
    }

    private NetworkMonitor(Context context) {
        cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        online.setValue(isConnected());
        cm.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
            @Override public void onAvailable(Network network) { online.postValue(true); }
            @Override public void onLost(Network network) { online.postValue(false); }
        });
    }

    public LiveData<Boolean> isOnline() { return online; }

    public boolean isConnected() {
        Network n = cm.getActiveNetwork();
        if (n == null) return false;
        NetworkCapabilities c = cm.getNetworkCapabilities(n);
        return c != null && c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
