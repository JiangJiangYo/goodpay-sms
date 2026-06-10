package com.carcarPay.otp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final String KEY_CHANNEL_CODE = "channel_code";
    private static final String SMS_RECORDS_ENDPOINT = "http://43.205.112.236:8080/otp/api/v1/sms-records";

    private EditText mobileEd;
    private EditText testSmsEd;
    private TextView statusTv;
    private TextView versionTv;
    private MessageAdapter messageAdapter;
    private final List<String> messages = new ArrayList<>();
    private final MockOtpApi mockOtpApi = new MockOtpApi();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService networkExecutor = Executors.newSingleThreadExecutor();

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
        TextView settingTv = findViewById(R.id.go_setting);
        RecyclerView detailRv = findViewById(R.id.detail_ry);

        detailRv.setLayoutManager(new LinearLayoutManager(this));
        messageAdapter = new MessageAdapter();
        detailRv.setAdapter(messageAdapter);

        versionTv.setText("V 2.4.0-sms");
        statusTv.setText(R.string.online_status_on);
        mobileEd.setText(getSharedPreferences("otp_local", MODE_PRIVATE).getString(KEY_CHANNEL_CODE, ""));

        addMessage("App booted");
        addMessage("Main screen ready");
        addMessage("Mock API base url: local://mock-api");
        addMessage("Local SMS endpoint: " + SMS_RECORDS_ENDPOINT);

        uploadBtn.setOnClickListener(v -> {
            String channelCode = mobileEd.getText().toString().trim();
            if (TextUtils.isEmpty(channelCode)) {
                Toast.makeText(this, R.string.input_mobile, Toast.LENGTH_SHORT).show();
                addMessage("upload failed: empty channel code");
                return;
            }
            saveChannelCode(channelCode);
            DeviceStatusPayload payload = DeviceStatusPayload.from(this, channelCode);
            setBusy(true);
            addMessage("POST local://mock-api/deviceStatus/saveSmsDeviceLog");
            mockOtpApi.uploadDeviceStatus(payload, new MockOtpApi.Callback<DeviceStatusResult>() {
                @Override
                public void onSuccess(DeviceStatusResult result) {
                    setBusy(false);
                    addMessage("device status saved: channel=" + result.channelCode + ", battery=" + result.battery + "%");
                }

                @Override
                public void onError(String errorMessage) {
                    setBusy(false);
                    addMessage("device status failed: " + errorMessage);
                }
            });
        });

        editBtn.setOnClickListener(v -> {
            String channelCode = mobileEd.getText().toString().trim();
            if (TextUtils.isEmpty(channelCode)) {
                Toast.makeText(this, R.string.input_mobile, Toast.LENGTH_SHORT).show();
                addMessage("change failed: empty channel code");
                return;
            }
            saveChannelCode(channelCode);
            addMessage("channel code saved locally = " + channelCode);
            Toast.makeText(this, "Saved locally", Toast.LENGTH_SHORT).show();
        });

        testBtn.setOnClickListener(v -> {
            String channelCode = mobileEd.getText().toString().trim();
            String testMessage = testSmsEd.getText().toString().trim();
            if (TextUtils.isEmpty(channelCode)) {
                Toast.makeText(this, R.string.input_mobile, Toast.LENGTH_SHORT).show();
                addMessage("test failed: empty channel code");
                return;
            }
            if (TextUtils.isEmpty(testMessage)) {
                Toast.makeText(this, R.string.test_message_hint, Toast.LENGTH_SHORT).show();
                addMessage("test failed: empty sms message");
                return;
            }
            saveChannelCode(channelCode);
            SmsPayload payload = SmsPayload.manual(channelCode, testMessage);
            setBusy(true);
            addMessage("POST " + SMS_RECORDS_ENDPOINT);
            addMessage("payload = " + payload.toJson());
            sendSmsRecordToLocalEndpoint(payload);
        });

        settingTv.setOnClickListener(v -> {
            addMessage("settings tapped, mock mode enabled");
            Toast.makeText(this, "Mock API mode", Toast.LENGTH_SHORT).show();
        });
    }

    private void saveChannelCode(String channelCode) {
        getSharedPreferences("otp_local", MODE_PRIVATE)
                .edit()
                .putString(KEY_CHANNEL_CODE, channelCode)
                .apply();
    }

    private void setBusy(boolean busy) {
        statusTv.setText(busy ? "mocking..." : getString(R.string.online_status_on));
    }

    private void sendSmsRecordToLocalEndpoint(SmsPayload payload) {
        networkExecutor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(SMS_RECORDS_ENDPOINT);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");

                String requestBody = payload.toJson();
                try (OutputStream outputStream = connection.getOutputStream()) {
                    outputStream.write(requestBody.getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = connection.getResponseCode();
                String responseBody = readResponseBody(responseCode >= 200 && responseCode < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream());

                mainHandler.post(() -> {
                    setBusy(false);
                    if (responseCode >= 200 && responseCode < 300) {
                        addMessage("local sms POST success: HTTP " + responseCode);
                        if (!responseBody.isEmpty()) {
                            addMessage("response: " + responseBody);
                        }
                    } else {
                        addMessage("local sms POST failed: HTTP " + responseCode);
                        if (!responseBody.isEmpty()) {
                            addMessage("error: " + responseBody);
                        }
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    setBusy(false);
                    addMessage("local sms POST exception: " + e.getMessage());
                    addMessage("If your server runs on your Mac, try 10.0.2.2 instead of 127.0.0.1.");
                });
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private String readResponseBody(InputStream inputStream) {
        if (inputStream == null) {
            return "";
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (builder.length() > 0) {
                    builder.append('\n');
                }
                builder.append(line);
            }
            return builder.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    private void addMessage(String message) {
        messages.add(message);
        messageAdapter.submit(messages);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        networkExecutor.shutdownNow();
    }
}
