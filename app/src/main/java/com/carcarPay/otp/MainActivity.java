package com.carcarPay.otp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private EditText mobileEd;
    private EditText testSmsEd;
    private TextView statusTv;
    private TextView versionTv;
    private MessageAdapter messageAdapter;
    private final List<String> messages = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final OtpApiClient apiClient = new OtpApiClient();
    private SmsRecord latestSms;

    private final BroadcastReceiver statusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String eventType = intent.getStringExtra(AppConstants.EXTRA_EVENT_TYPE);
            String message = intent.getStringExtra(AppConstants.EXTRA_MESSAGE);
            if (!TextUtils.isEmpty(message)) {
                addMessage(message);
            }
            if (AppConstants.EVENT_DEVICE_STATUS_OK.equals(eventType) || AppConstants.EVENT_SMS_OK.equals(eventType)) {
                setOnline(true);
            } else if (AppConstants.EVENT_DEVICE_STATUS_ERROR.equals(eventType) || AppConstants.EVENT_SMS_ERROR.equals(eventType)) {
                setOnline(false);
            }
            if (AppConstants.EVENT_SMS_OK.equals(eventType) || AppConstants.EVENT_SMS_ERROR.equals(eventType)) {
                readLatestSms();
            }
        }
    };

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                addMessage("Permissions updated");
                readLatestSms();
                startMonitoringStack();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mobileEd = findViewById(R.id.show_mobile_ed);
        testSmsEd = findViewById(R.id.test_sms_ed);
        statusTv = findViewById(R.id.status);
        versionTv = findViewById(R.id.tv_version);
        Button uploadBtn = findViewById(R.id.commit_mobile_btn);
        Button editBtn = findViewById(R.id.edit_mobile_btn);
        Button testBtn = findViewById(R.id.text_connect_btn);
        Button clearBtn = findViewById(R.id.clear_sms_btn);
        TextView settingTv = findViewById(R.id.go_setting);
        RecyclerView detailRv = findViewById(R.id.detail_ry);

        detailRv.setLayoutManager(new LinearLayoutManager(this));
        messageAdapter = new MessageAdapter();
        detailRv.setAdapter(messageAdapter);

        versionTv.setText("V 2.4.0-sms");
        setOnline(true);

        String storedChannelCode = SmsUtils.getStoredValue(this, AppConstants.MOBILE_KEY);
        mobileEd.setText(storedChannelCode);
        if (!storedChannelCode.isEmpty()) {
            lockChannelCodeField();
        }

        addMessage("The app is running, please allow relevant permissions and keep the app active");
        addMessage("PublicIP: Updating...");
        addMessage("Connecting...");

        uploadBtn.setOnClickListener(v -> submitChannelCode());
        editBtn.setOnClickListener(v -> enableChannelCodeEditing());
        testBtn.setOnClickListener(v -> uploadLatestSms());
        clearBtn.setOnClickListener(v -> clearRecentSms());
        settingTv.setOnClickListener(v -> openSettings());

        requestDefaultSmsRole();
        requestRequiredPermissions();
        readLatestSms();
        startMonitoringStack();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(AppConstants.ACTION_STATUS_EVENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(statusReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(statusReceiver, filter);
        }
    }

    @Override
    protected void onStop() {
        unregisterReceiver(statusReceiver);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private void requestRequiredPermissions() {
        List<String> permissions = new ArrayList<>();
        addPermissionIfMissing(permissions, Manifest.permission.READ_SMS);
        addPermissionIfMissing(permissions, Manifest.permission.RECEIVE_SMS);
        addPermissionIfMissing(permissions, Manifest.permission.READ_PHONE_NUMBERS);
        addPermissionIfMissing(permissions, Manifest.permission.READ_PHONE_STATE);
        addPermissionIfMissing(permissions, Manifest.permission.ACCESS_FINE_LOCATION);
        addPermissionIfMissing(permissions, Manifest.permission.ACCESS_COARSE_LOCATION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            addPermissionIfMissing(permissions, Manifest.permission.POST_NOTIFICATIONS);
        }
        if (!permissions.isEmpty()) {
            permissionLauncher.launch(permissions.toArray(new String[0]));
        }
    }

    private void addPermissionIfMissing(List<String> permissions, String permission) {
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(permission);
        }
    }

    private void requestDefaultSmsRole() {
        try {
            Intent intent = new Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT);
            intent.putExtra("package", getPackageName());
            startActivity(intent);
        } catch (Exception ignored) {
        }
    }

    private void submitChannelCode() {
        String channelCode = mobileEd.getText().toString().trim();
        if (channelCode.isEmpty()) {
            Toast.makeText(this, R.string.input_mobile, Toast.LENGTH_SHORT).show();
            addMessage("Channel Code cannot be empty");
            return;
        }
        if (channelCode.length() < 4) {
            addMessage("The length of the Channel Code is incorrect");
            Toast.makeText(this, R.string.channel_code_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        SmsUtils.putStoredValue(this, AppConstants.MOBILE_KEY, channelCode);
        SmsUtils.putStoredValue(this, AppConstants.LOCATION_KEY, "true");
        addMessage("Submit Connecting");
        lockChannelCodeField();
        uploadDeviceStatus(channelCode);
        startMonitoringStack();
    }

    private void uploadLatestSms() {
        String channelCode = mobileEd.getText().toString().trim();
        if (channelCode.isEmpty()) {
            addMessage("Channel Code cannot be empty");
            return;
        }
        if (channelCode.length() < 4) {
            addMessage("The length of the Channel Code is incorrect");
            return;
        }

        SmsRecord record = latestSms;
        if (record == null && !TextUtils.isEmpty(testSmsEd.getText().toString().trim())) {
            record = new SmsRecord("manual", testSmsEd.getText().toString().trim(), System.currentTimeMillis());
        }
        if (record == null) {
            addMessage("Please check SMS permissions");
            return;
        }
        final SmsRecord recordToUpload = record;
        addMessage("Test connect request started");
        executor.execute(() -> {
            try {
                OtpApiClient.ApiResponse response = apiClient.postJson(
                        AppConstants.SMS_LOG_PATH,
                        SmsPayload.fromRecord(channelCode, recordToUpload).toJsonObject()
                );
                runOnUiThread(() -> {
                    if (response.successful) {
                        setOnline(true);
                        addMessage("Test connect Success : " + recordToUpload.messageBody);
                    } else {
                        setOnline(false);
                        addMessage("Test uploadSmsToCloud Failed: HTTP " + response.code);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setOnline(false);
                    addMessage("Test uploadSmsToCloud Failed: " + e.getMessage());
                });
            }
        });
    }

    private void uploadDeviceStatus(String channelCode) {
        executor.execute(() -> {
            try {
                OtpApiClient.ApiResponse response = apiClient.postJson(
                        AppConstants.DEVICE_STATUS_PATH,
                        DeviceStatusPayload.from(
                                this,
                                channelCode,
                                "127.0.0.1",
                                SmsUtils.getLastKnownLocation(this)
                        ).toJsonObject()
                );
                runOnUiThread(() -> {
                    if (response.successful) {
                        setOnline(true);
                        addMessage("upload mobile number Success");
                    } else {
                        setOnline(false);
                        addMessage("upload mobile number Failed: HTTP " + response.code);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setOnline(false);
                    addMessage("upload mobile number Failed: " + e.getMessage());
                });
            }
        });
    }

    private void clearRecentSms() {
        SmsUtils.deleteSmsFromDate(this, System.currentTimeMillis());
        addMessage("Clear Success");
        readLatestSms();
    }

    private void openSettings() {
        if (TextUtils.equals(testSmsEd.getText().toString().trim(), "__config__")) {
            showSettingsDialog();
            return;
        }
        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", getPackageName(), null));
        startActivity(intent);
    }

    private void startMonitoringStack() {
        KeepAliveJobService.startJob(this);
        startCompatService(new Intent(this, SmsMonitorService.class));
        startCompatService(new Intent(this, RemoteForegroundService.class));
    }

    private void startCompatService(Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void readLatestSms() {
        latestSms = SmsUtils.readLatestSms(this);
        if (latestSms != null) {
            addMessage("sender：" + latestSms.sender
                    + "\ncontent：" + latestSms.messageBody
                    + "\ntime：" + latestSms.timestampMillis);
        }
    }

    private void enableChannelCodeEditing() {
        addMessage("edit Channel Code");
        mobileEd.setClickable(true);
        mobileEd.setFocusable(true);
        mobileEd.setFocusableInTouchMode(true);
        mobileEd.requestFocus();
        mobileEd.setSelection(mobileEd.getText().length());
    }

    private void lockChannelCodeField() {
        mobileEd.clearFocus();
        mobileEd.setFocusable(false);
        mobileEd.setClickable(false);
    }

    private void setOnline(boolean online) {
        statusTv.setText(online ? R.string.online_status_on : R.string.online_status_off);
        statusTv.setTextColor(ContextCompat.getColor(this, online ? R.color.home_select : R.color.color_red_star));
    }

    private void addMessage(@NonNull String message) {
        messages.add(message);
        if (messages.size() > 20) {
            messages.remove(0);
        }
        messageAdapter.submit(messages);
    }

    private void showSettingsDialog() {
        LayoutInflater inflater = LayoutInflater.from(this);
        android.view.View view = inflater.inflate(R.layout.dialog_mock_settings, null, false);
        EditText deviceIdEd = view.findViewById(R.id.device_id_ed);
        EditText upiAccountEd = view.findViewById(R.id.upi_account_ed);

        deviceIdEd.setText(SmsUtils.getStoredValue(this, "custom_phone"));
        upiAccountEd.setText(SmsUtils.getStoredValue(this, "custom_mobile_mask"));

        new AlertDialog.Builder(this)
                .setTitle(R.string.open_settings)
                .setView(view)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    SmsUtils.putStoredValue(this, "custom_phone", deviceIdEd.getText().toString().trim());
                    SmsUtils.putStoredValue(this, "custom_mobile_mask", upiAccountEd.getText().toString().trim());
                    addMessage("Settings saved");
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
