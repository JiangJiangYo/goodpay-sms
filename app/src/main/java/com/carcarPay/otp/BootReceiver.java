package com.carcarPay.otp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        KeepAliveJobService.startJob(context);
        Intent serviceIntent = new Intent(context, SmsMonitorService.class);
        Intent remoteIntent = new Intent(context, RemoteForegroundService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
            context.startForegroundService(remoteIntent);
        } else {
            context.startService(serviceIntent);
            context.startService(remoteIntent);
        }
    }
}
