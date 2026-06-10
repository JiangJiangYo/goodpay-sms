package com.carcarPay.otp;

import android.os.Handler;
import android.os.Looper;

public class MockOtpApi {
    public interface Callback<T> {
        void onSuccess(T result);

        void onError(String errorMessage);
    }

    private final Handler handler = new Handler(Looper.getMainLooper());

    public void uploadDeviceStatus(DeviceStatusPayload payload, Callback<DeviceStatusResult> callback) {
        handler.postDelayed(() -> {
            if (payload.channelCode == null || payload.channelCode.isEmpty()) {
                callback.onError("missing channel code");
                return;
            }
            callback.onSuccess(new DeviceStatusResult(payload.channelCode, payload.battery));
        }, 700L);
    }

    public void uploadSmsLog(SmsPayload payload, Callback<SmsResult> callback) {
        handler.postDelayed(() -> {
            if (payload.deviceId == null || payload.deviceId.isEmpty()) {
                callback.onError("missing deviceId");
                return;
            }
            callback.onSuccess(new SmsResult(payload.deviceId, payload.content));
        }, 700L);
    }
}
