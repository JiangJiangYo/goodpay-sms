package com.carcarPay.otp;

import org.json.JSONObject;

public class SmsPayload {
    public final String phone;
    public final String message;
    public final String sendTime;

    public SmsPayload(String phone, String message, String sendTime) {
        this.phone = phone;
        this.message = message;
        this.sendTime = sendTime;
    }

    public static SmsPayload fromRecord(String channelCode, SmsRecord record) {
        return new SmsPayload(channelCode, record.messageBody, SmsUtils.formatSmsTime(record.timestampMillis));
    }

    public static SmsPayload manual(String channelCode, String message) {
        return new SmsPayload(channelCode, message, SmsUtils.formatSmsTime(System.currentTimeMillis()));
    }

    public JSONObject toJsonObject() throws Exception {
        JSONObject object = new JSONObject();
        object.put("phone", phone);
        object.put("message", message);
        object.put("sendTime", sendTime);
        return object;
    }
}
