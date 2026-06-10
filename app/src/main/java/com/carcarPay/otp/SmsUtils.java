package com.carcarPay.otp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class SmsUtils {
    private SmsUtils() {
    }

    public static SmsRecord readLatestSms(Context context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }
        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(
                    Uri.parse("content://sms/inbox"),
                    new String[]{"address", "body", "date"},
                    null,
                    null,
                    "date DESC LIMIT 1"
            );
            if (cursor != null && cursor.moveToFirst()) {
                int addressIndex = cursor.getColumnIndex("address");
                int bodyIndex = cursor.getColumnIndex("body");
                int dateIndex = cursor.getColumnIndex("date");
                return new SmsRecord(
                        addressIndex >= 0 ? cursor.getString(addressIndex) : "",
                        bodyIndex >= 0 ? cursor.getString(bodyIndex) : "",
                        dateIndex >= 0 ? cursor.getLong(dateIndex) : 0L
                );
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public static void deleteSmsFromDate(Context context, long timestampMillis) {
        try {
            context.getContentResolver().delete(
                    Uri.parse("content://sms"),
                    "date <= ?",
                    new String[]{String.valueOf(timestampMillis)}
            );
        } catch (Exception ignored) {
        }
    }

    public static String getStoredValue(Context context, String key) {
        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(AppConstants.CONTENT_URI, null, key, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return "";
    }

    public static void putStoredValue(Context context, String key, String value) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("value", value);
        try {
            context.getContentResolver().update(AppConstants.CONTENT_URI, contentValues, key, null);
        } catch (Exception ignored) {
            AppPrefs.putString(context, key, value);
        }
    }

    public static String formatSmsTime(long timestampMillis) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(timestampMillis));
    }

    public static int readBattery(Context context) {
        BatteryManager batteryManager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        if (batteryManager == null) {
            return -1;
        }
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
    }

    public static String getDeviceInfo() {
        return "厂商：" + Build.MANUFACTURER
                + ";型号:" + Build.MODEL
                + ";系统版本:" + Build.VERSION.RELEASE;
    }

    @SuppressLint("MissingPermission")
    public static String getTelephoneNumber(Context context) {
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_NUMBERS) != PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                return "";
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                SubscriptionManager subscriptionManager = context.getSystemService(SubscriptionManager.class);
                if (subscriptionManager != null) {
                    List<SubscriptionInfo> infos = subscriptionManager.getActiveSubscriptionInfoList();
                    if (infos != null) {
                        for (SubscriptionInfo info : infos) {
                            CharSequence number = info.getNumber();
                            if (number != null && number.length() > 0) {
                                return number.toString();
                            }
                        }
                    }
                }
            }
            TelephonyManager telephonyManager = context.getSystemService(TelephonyManager.class);
            if (telephonyManager == null) {
                return "";
            }
            String line1Number = telephonyManager.getLine1Number();
            return line1Number == null ? "" : line1Number;
        } catch (Exception ignored) {
            return "";
        }
    }

    @SuppressLint("MissingPermission")
    public static Location getLastKnownLocation(Context context) {
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                return null;
            }
            LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (manager == null) {
                return null;
            }
            List<String> providers = manager.getProviders(true);
            Location bestLocation = null;
            for (String provider : providers) {
                Location location = manager.getLastKnownLocation(provider);
                if (location != null && (bestLocation == null || location.getTime() > bestLocation.getTime())) {
                    bestLocation = location;
                }
            }
            return bestLocation;
        } catch (Exception ignored) {
            return null;
        }
    }
}
