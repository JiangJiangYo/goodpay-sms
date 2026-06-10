package com.carcarPay.otp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

public class RemoteForegroundService extends Service {
    private final IBinder binder = new Binder();
    private ServiceConnection connection;

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(AppConstants.FOREGROUND_NOTIFICATION_ID + 1, buildNotification());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        bindPrimaryService();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (connection != null) {
            try {
                unbindService(connection);
            } catch (Exception ignored) {
            }
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    private void bindPrimaryService() {
        if (connection != null) {
            return;
        }
        connection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                startService(new Intent(RemoteForegroundService.this, SmsMonitorService.class));
                bindPrimaryService();
            }
        };
        bindService(new Intent(this, SmsMonitorService.class), connection, BIND_AUTO_CREATE);
    }

    private Notification buildNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager != null) {
            NotificationChannel channel = new NotificationChannel(
                    AppConstants.NOTIFICATION_CHANNEL_ID,
                    AppConstants.NOTIFICATION_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
            );
            manager.createNotificationChannel(channel);
        }
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                1,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );
        return new NotificationCompat.Builder(this, AppConstants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.keep_alive_running))
                .setOngoing(true)
                .setContentIntent(pendingIntent)
                .build();
    }
}
