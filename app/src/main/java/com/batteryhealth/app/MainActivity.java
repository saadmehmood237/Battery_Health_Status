package com.batteryhealth.app;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.progressindicator.CircularProgressIndicator;

public class MainActivity extends AppCompatActivity {


    private CircularProgressIndicator batteryProgress;
    private TextView tvBatteryPercent;
    private ImageView ivBatteryIcon;
    private TextView tvHealthValue;
    private TextView tvStatusValue;
    private TextView tvTempValue;
    private TextView tvVoltageValue;
    private TextView tvPlugValue;

    private BroadcastReceiver batteryReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.background));
        batteryProgress = findViewById(R.id.batteryProgress);
        tvBatteryPercent = findViewById(R.id.tvBatteryPercent);
        ivBatteryIcon = findViewById(R.id.ivBatteryIcon);
        tvHealthValue = findViewById(R.id.tvHealthValue);
        tvStatusValue = findViewById(R.id.tvStatusValue);
        tvTempValue = findViewById(R.id.tvTempValue);
        tvVoltageValue = findViewById(R.id.tvVoltageValue);
        tvPlugValue = findViewById(R.id.tvPlugValue);


        batteryProgress.setMax(100);

        Intent sticky = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (sticky != null) {
            updateUI(sticky);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerBatteryReceiver();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterBatteryReceiver();
    }

    private void registerBatteryReceiver() {
        if (batteryReceiver != null) {
            return;
        }
        batteryReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                updateUI(intent);
            }
        };
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(batteryReceiver, filter);
        }
    }

    private void unregisterBatteryReceiver() {
        if (batteryReceiver != null) {
            unregisterReceiver(batteryReceiver);
            batteryReceiver = null;
        }
    }

    private void updateUI(Intent intent) {
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int percent = scale > 0 ? (level * 100) / scale : 0;

        batteryProgress.setProgress(percent);
        tvBatteryPercent.setText(getString(R.string.battery_percent_format, percent));

        int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
        boolean isPlugged = plugged == BatteryManager.BATTERY_PLUGGED_USB
                || plugged == BatteryManager.BATTERY_PLUGGED_AC
                || plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS;
        ivBatteryIcon.setImageResource(isPlugged ? R.drawable.ic_battery_charging : R.drawable.ic_battery);

        int health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN);
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN);
        int tempRaw = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
        int voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0);

        tvHealthValue.setText(getHealthString(health));
        tvStatusValue.setText(getStatusString(status));

        float tempC = tempRaw / 10.0f;
        tvTempValue.setText(getString(R.string.temperature_format, tempC));

        float volts = voltage / 1000.0f;
        tvVoltageValue.setText(getString(R.string.voltage_format, volts, voltage));

        tvPlugValue.setText(getPlugString(plugged));
    }

    private String getHealthString(int health) {
        switch (health) {
            case BatteryManager.BATTERY_HEALTH_GOOD:
                return getString(R.string.health_good);
            case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                return getString(R.string.health_overheat);
            case BatteryManager.BATTERY_HEALTH_DEAD:
                return getString(R.string.health_dead);
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:
                return getString(R.string.health_over_voltage);
            case BatteryManager.BATTERY_HEALTH_COLD:
                return getString(R.string.health_cold);
            default:
                return getString(R.string.health_unknown);
        }
    }

    private String getStatusString(int status) {
        switch (status) {
            case BatteryManager.BATTERY_STATUS_CHARGING:
                return getString(R.string.status_charging);
            case BatteryManager.BATTERY_STATUS_DISCHARGING:
                return getString(R.string.status_discharging);
            case BatteryManager.BATTERY_STATUS_FULL:
                return getString(R.string.status_full);
            case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                return getString(R.string.status_not_charging);
            default:
                return getString(R.string.status_unknown);
        }
    }

    private String getPlugString(int plugged) {
        switch (plugged) {
            case BatteryManager.BATTERY_PLUGGED_USB:
                return getString(R.string.plug_usb);
            case BatteryManager.BATTERY_PLUGGED_AC:
                return getString(R.string.plug_ac);
            case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                return getString(R.string.plug_wireless);
            default:
                return getString(R.string.plug_none);
        }
    }
}
