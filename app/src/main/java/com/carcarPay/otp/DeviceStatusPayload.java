package com.carcarPay.otp;

import android.content.Context;
import android.os.BatteryManager;
import android.os.Build;

public class DeviceStatusPayload {
    public final String channelCode;
    public final String ip;
    public final double latitude;
    public final double longitude;
    public final String deviceInfo;
    public final int battery;

    public DeviceStatusPayload(String channelCode, String ip, double latitude, double longitude, String deviceInfo, int battery) {
        this.channelCode = channelCode;
        this.ip = ip;
        this.latitude = latitude;
        this.longitude = longitude;
        this.deviceInfo = deviceInfo;
        this.battery = battery;
    }

    public static DeviceStatusPayload from(Context context, String channelCode) {
        return new DeviceStatusPayload(
                channelCode,
                "127.0.0.1",
                0.0d,
                0.0d,
                Build.MANUFACTURER + " / " + Build.MODEL + " / Android " + Build.VERSION.RELEASE,
                readBattery(context)
        );
    }

    private static int readBattery(Context context) {
        BatteryManager batteryManager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        if (batteryManager == null) {
            return -1;
        }
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
    }
}
