package com.carcarPay.otp;

import android.net.Uri;

public final class AppConstants {
    public static final String PREFS_NAME = "otp_local";
    public static final String AUTHORITY = "com.carcarPay.otp.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY);
    public static final String MOBILE_KEY = "mobile_number";
    public static final String LOCATION_KEY = "location_key";
    public static final String ACTION_STATUS_EVENT = "com.carcarPay.otp.STATUS_EVENT";
    public static final String EXTRA_EVENT_TYPE = "event_type";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_PAYLOAD = "payload";
    public static final String EVENT_INFO = "info";
    public static final String EVENT_DEVICE_STATUS_OK = "device_status_ok";
    public static final String EVENT_DEVICE_STATUS_ERROR = "device_status_error";
    public static final String EVENT_SMS_OK = "sms_ok";
    public static final String EVENT_SMS_ERROR = "sms_error";
    public static final String EVENT_PUBLIC_IP = "public_ip";
    public static final String BASE_URL = "https://43.205.112.236/otp/api/v1/sms-records/";
    public static final String DEVICE_STATUS_PATH = "deviceStatus/saveSmsDeviceLog";
    public static final String SMS_LOG_PATH = "sms/records/saveSmsLog";
    public static final String NOTIFICATION_CHANNEL_ID = "service";
    public static final String NOTIFICATION_CHANNEL_NAME = "SmsService";
    public static final int FOREGROUND_NOTIFICATION_ID = 10;
    public static final int KEEP_ALIVE_JOB_ID = 10;

    private AppConstants() {
    }
}
