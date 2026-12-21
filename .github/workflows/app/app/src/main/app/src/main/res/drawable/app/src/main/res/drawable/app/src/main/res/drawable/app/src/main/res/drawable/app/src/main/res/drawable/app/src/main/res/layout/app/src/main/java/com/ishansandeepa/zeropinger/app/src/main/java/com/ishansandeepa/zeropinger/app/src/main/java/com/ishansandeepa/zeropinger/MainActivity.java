package com.ishansandeepa.zeropinger;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnPower;
    private CircuitBusView circuitBus;
    private Spinner spinnerTarget, spinnerInterval;
    private TextView tvLog;
    private ScrollView scrollLog;

    private final String[] targetNames = {
            "Hutch", "Dialog", "Mobitel", "Airtel",
            "Google (Default)", "Cloudflare (1.1.1.1)",
            "Google DNS (8.8.8.8)", "YouTube", "Fast.com (Speed)"
    };

    private final String[] targetHosts = {
            "hutch.lk", "dialog.lk", "mobitel.lk", "airtel.lk",
            "google.com", "1.1.1.1", "8.8.8.8", "youtube.com", "fast.com"
    };

    private final String[] intervalLabels = {"1 Second", "1.5 Seconds", "2 Seconds", "3 Seconds"};
    private final long[] intervalValues = {1000L, 1500L, 2000L, 3000L};

    private final BroadcastReceiver logReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String msg = intent.getStringExtra("MSG");
            if (msg != null) {
                tvLog.append(msg + "\n");
                scrollLog.post(() -> scrollLog.fullScroll(ScrollView.FOCUS_DOWN));
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPower = findViewById(R.id.btnPower);
        circuitBus = findViewById(R.id.circuitBus);
        spinnerTarget = findViewById(R.id.spinnerTarget);
        spinnerInterval = findViewById(R.id.spinnerInterval);
        tvLog = findViewById(R.id.tvLog);
        scrollLog = findViewById(R.id.scrollLog);

        ArrayAdapter<String> targetAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, targetNames);
        spinnerTarget.setAdapter(targetAdapter);

        ArrayAdapter<String> intervalAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, intervalLabels);
        spinnerInterval.setAdapter(intervalAdapter);

        updateButtonUI(PingService.isRunning);

        btnPower.setOnClickListener(v -> {
            if (!PingService.isRunning) {
                String host = targetHosts[spinnerTarget.getSelectedItemPosition()];
                long interval = intervalValues[spinnerInterval.getSelectedItemPosition()];

                Intent serviceIntent = new Intent(this, PingService.class);
                serviceIntent.putExtra("HOST", host);
                serviceIntent.putExtra("INTERVAL", interval);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent);
                } else {
                    startService(serviceIntent);
                }
                tvLog.append("> LINK ACTIVE: " + host + "\n");
                updateButtonUI(true);
            } else {
                stopService(new Intent(this, PingService.class));
                tvLog.append("> LINK TERMINATED\n");
                updateButtonUI(false);
            }
        });
    }

    private void updateButtonUI(boolean running) {
        if (circuitBus != null) {
            circuitBus.setActive(running);
        }
        if (running) {
            btnPower.setText("PWR\nON");
            btnPower.setTextColor(Color.WHITE);
            btnPower.setBackgroundResource(R.drawable.btn_circuit_power_active);
        } else {
            btnPower.setText("PWR\nOFF");
            btnPower.setTextColor(Color.parseColor("#FF5252"));
            btnPower.setBackgroundResource(R.drawable.btn_circuit_power_idle);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(PingService.ACTION_LOG);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(logReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(logReceiver, filter);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(logReceiver);
    }
}
