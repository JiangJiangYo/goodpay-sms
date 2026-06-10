package com.carcarPay.otp;

public class DeviceStatusResult {
    public final String channelCode;
    public final int battery;

    public DeviceStatusResult(String channelCode, int battery) {
        this.channelCode = channelCode;
        this.battery = battery;
    }
}
