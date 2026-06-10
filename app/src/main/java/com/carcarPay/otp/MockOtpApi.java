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
            if (payload.phone == null || payload.phone.isEmpty()) {
                callback.onError("missing channel code");
                return;
            }
            callback.onSuccess(new DeviceStatusResult(payload.phone, payload.phone, payload.battery));
        }, 700L);
    }

    public void uploadSmsLog(SmsPayload payload, Callback<SmsResult> callback) {
        handler.postDelayed(() -> {
            if (payload.phone == null || payload.phone.isEmpty()) {
                callback.onError("missing phone");
                return;
            }
            callback.onSuccess(new SmsResult(payload.phone, payload.message));
        }, 700L);
    }
}
