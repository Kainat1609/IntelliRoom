package com.intelliroom.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * "Remember me" and local fallback session storage when Firebase API key is offline/placeholder.
 */
public final class SessionPrefs {
    private SessionPrefs() {}
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("intelliroom_session", Context.MODE_PRIVATE);
    }
    public static void setRemember(Context c, boolean value) { prefs(c).edit().putBoolean("remember", value).apply(); }
    public static boolean isRemembered(Context c) { return prefs(c).getBoolean("remember", true); }

    public static void setLocalUser(Context c, String email, String name) {
        prefs(c).edit().putString("local_email", email).putString("local_name", name).putBoolean("local_logged_in", true).apply();
    }
    public static boolean isLocalLoggedIn(Context c) {
        return prefs(c).getBoolean("local_logged_in", false);
    }
    public static String getLocalEmail(Context c) {
        return prefs(c).getString("local_email", "user@intelliroom.com");
    }
    public static String getLocalName(Context c) {
        return prefs(c).getString("local_name", "User");
    }
    public static void clearLocalSession(Context c) {
        prefs(c).edit().remove("local_logged_in").remove("local_email").remove("local_name").apply();
    }
}
