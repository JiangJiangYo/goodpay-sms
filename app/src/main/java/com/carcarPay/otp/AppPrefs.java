package com.carcarPay.otp;

import android.content.Context;
import android.content.SharedPreferences;

public final class AppPrefs {
    private AppPrefs() {
    }

    public static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getString(Context context, String key, String fallback) {
        return prefs(context).getString(key, fallback);
    }

    public static void putString(Context context, String key, String value) {
        prefs(context).edit().putString(key, value).apply();
    }
}
