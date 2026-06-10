package com.carcarPay.otp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private EditText mobileEd;
    private TextView statusTv;
    private TextView versionTv;
    private MessageAdapter messageAdapter;
    private final List<String> messages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mobileEd = findViewById(R.id.show_mobile_ed);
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

        addMessage("App booted");
        addMessage("Main screen ready");

        uploadBtn.setOnClickListener(v -> {
            String channelCode = mobileEd.getText().toString().trim();
            if (TextUtils.isEmpty(channelCode)) {
                Toast.makeText(this, R.string.input_mobile, Toast.LENGTH_SHORT).show();
                addMessage("upload failed: empty channel code");
                return;
            }
            addMessage("upload tapped, channel code = " + channelCode);
        });

        editBtn.setOnClickListener(v -> {
            String channelCode = mobileEd.getText().toString().trim();
            addMessage("change tapped" + (channelCode.isEmpty() ? "" : ", current code = " + channelCode));
        });

        testBtn.setOnClickListener(v -> {
            addMessage("test tapped");
            Toast.makeText(this, "Test placeholder", Toast.LENGTH_SHORT).show();
        });

        settingTv.setOnClickListener(v -> {
            addMessage("settings tapped");
            Toast.makeText(this, "Settings placeholder", Toast.LENGTH_SHORT).show();
        });
    }

    private void addMessage(String message) {
        messages.add(message);
        messageAdapter.submit(messages);
    }
}
