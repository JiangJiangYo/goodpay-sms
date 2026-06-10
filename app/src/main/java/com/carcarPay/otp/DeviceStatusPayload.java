package com.carcarPay.otp;

import android.content.Context;
import android.location.Location;
import android.os.BatteryManager;
import android.os.Build;

import org.json.JSONObject;

public class DeviceStatusPayload {
    public final String phone;
    public final String ip;
    public final double latitude;
    public final double longitude;
    public final String deviceInfo;
    public final int telephonySignal;
    public final int battery;
    public final String telephoneNumber;
    public final String mobile;

    public DeviceStatusPayload(String phone, String ip, double latitude, double longitude, String deviceInfo, int telephonySignal, int battery, String telephoneNumber, String mobile) {
        this.phone = phone;
        this.ip = ip;
        this.latitude = latitude;
        this.longitude = longitude;
        this.deviceInfo = deviceInfo;
        this.telephonySignal = telephonySignal;
        this.battery = battery;
        this.telephoneNumber = telephoneNumber;
        this.mobile = mobile;
    }

    public static DeviceStatusPayload from(Context context, String channelCode, String ip, Location location) {
        return new DeviceStatusPayload(
                channelCode,
                ip == null || ip.isEmpty() ? "192.168.1.1" : ip,
                location == null ? 0.0d : location.getLatitude(),
                location == null ? 0.0d : location.getLongitude(),
                "厂商：" + Build.MANUFACTURER + ";型号:" + Build.MODEL + ";系统版本:" + Build.VERSION.RELEASE,
                -99,
                readBattery(context),
                SmsUtils.getTelephoneNumber(context),
                "************"
        );
    }

    public JSONObject toJsonObject() throws Exception {
        JSONObject object = new JSONObject();
        object.put("phone", phone);
        object.put("ip", ip);
        object.put("latitude", latitude);
        object.put("longitude", longitude);
        object.put("deviceInfo", deviceInfo);
        object.put("telephonySignal", telephonySignal);
        object.put("battery", battery);
        object.put("telephoneNumber", telephoneNumber);
        object.put("mobile", mobile);
        return object;
    }

    private static int readBattery(Context context) {
        BatteryManager batteryManager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        if (batteryManager == null) {
            return -1;
        }
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
    }
}
