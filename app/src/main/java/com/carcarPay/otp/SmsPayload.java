package com.carcarPay.otp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SmsPayload {
    public final String deviceId;
    public final String content;
    public final String upiAccount;

    public SmsPayload(String deviceId, String content, String upiAccount) {
        this.deviceId = deviceId;
        this.content = content;
        this.upiAccount = upiAccount;
    }

    public static SmsPayload mock(String channelCode) {
        return new SmsPayload(channelCode, "Your OTP is 123456", "test@local");
    }

    public static SmsPayload manual(String channelCode, String message) {
        return new SmsPayload("jk159", message, "JKBMERC00760681@jkb");
    }

    public String toJson() {
        return "{"
                + "\"deviceId\":\"" + escape(deviceId) + "\","
                + "\"content\":\"" + escape(content) + "\","
                + "\"upiAccount\":\"" + escape(upiAccount) + "\""
                + "}";
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}
