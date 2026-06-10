package com.carcarPay.otp;

public class SmsResult {
    public final String deviceId;
    public final String content;

    public SmsResult(String deviceId, String content) {
        this.deviceId = deviceId;
        this.content = content;
    }
}
