package com.carcarPay.otp;

public class DeviceStatusResult {
    public final String deviceId;
    public final String channelCode;
    public final int battery;

    public DeviceStatusResult(String deviceId, String channelCode, int battery) {
        this.deviceId = deviceId;
        this.channelCode = channelCode;
        this.battery = battery;
    }
}
