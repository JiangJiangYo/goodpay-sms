package com.carcarPay.otp;

public class SmsRecord {
    public final String sender;
    public final String messageBody;
    public final long timestampMillis;

    public SmsRecord(String sender, String messageBody, long timestampMillis) {
        this.sender = sender == null ? "" : sender;
        this.messageBody = messageBody == null ? "" : messageBody;
        this.timestampMillis = timestampMillis;
    }

    public String dedupeKey() {
        return sender + "|" + messageBody + "|" + timestampMillis;
    }
}
