package com.mahmoud.batteryguard;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.mahmoud.batteryguard.data.BatteryRepo;
import com.mahmoud.batteryguard.data.Sample;
import com.mahmoud.batteryguard.notify.Notifications;
import com.mahmoud.batteryguard.service.ChargeWatchService;
import com.mahmoud.batteryguard.ui.AppListAdapter;
import com.mahmoud.batteryguard.ui.BatteryRingView;
import com.mahmoud.batteryguard.util.BatteryInfo;
import com.mahmoud.batteryguard.util.Stats;
import com.mahmoud.batteryguard.util.UsageHelper;
import com.mahmoud.batteryguard.work.WorkerSetup;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_AUTO_CLEAN = "auto_clean";
    private static final int REQ_NOTIF = 11;

    private BatteryRingView ring;
    private TextView tvStatus;
    private TextView tvTemp;
    private TextView tvHealth;
    private TextView tvVoltage;
    private TextView tvCurrent;
    private TextView tvAdvice;
    private TextView tvIdle;
    private TextView tvUsageSub;
    private View cardPerm;
    private RecyclerView rvApps;
    private AppListAdapter adapter;
    private SwitchMaterial switchAlerts;
    private MaterialButton btnOptimize;

    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            refreshBattery();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ring = findViewById(R.id.ring);
        tvStatus = findViewById(R.id.tv_status);
        tvTemp = findViewById(R.id.tv_temp);
        tvHealth = findViewById(R.id.tv_health);
        tvVoltage = findViewById(R.id.tv_voltage);
        tvCurrent = findViewById(R.id.tv_current);
        tvAdvice = findViewById(R.id.tv_advice);
        tvIdle = findViewById(R.id.tv_idle);
        tvUsageSub = findViewById(R.id.tv_usage_sub);
        cardPerm = findViewById(R.id.card_usage_perm);
        rvApps = findViewById(R.id.rv_apps);
        switchAlerts = findViewById(R.id.switch_alerts);
        btnOptimize = findViewById(R.id.btn_optimize);

        adapter = new AppListAdapter(item -> {
            startActivity(UsageHelper.appDetailsIntent(item.pkg));
            Toast.makeText(this, R.string.cleanup_how, Toast.LENGTH_LONG).show();
        });
        rvApps.setLayoutManager(new LinearLayoutManager(this));
        rvApps.setNestedScrollingEnabled(false);
        rvApps.setAdapter(adapter);

        findViewById(R.id.btn_clean).setOnClickListener(v -> performCleanup());
        findViewById(R.id.btn_grant).setOnClickListener(v -> openUsageSettings());
        findViewById(R.id.btn_see_all).setOnClickListener(v ->
                startActivity(new Intent(this, CleanupActivity.class)));
        findViewById(R.id.btn_protected).setOnClickListener(v ->
                startActivity(new Intent(this, ProtectedAppsActivity.class)));
        findViewById(R.id.btn_history).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btn_info).setOnClickListener(v -> showAbout());
        btnOptimize.setOnClickListener(v -> requestBatteryExemption());

        switchAlerts.setChecked(BatteryRepo.get(this).alertsEnabled());
        switchAlerts.setOnCheckedChangeListener((buttonView, isChecked) -> {
            BatteryRepo.get(this).setAlertsEnabled(isChecked);
            if (isChecked) {
                WorkerSetup.runNow(this);
                BatteryInfo info = BatteryInfo.read(this);
                if (info.plugged()) {
                    ChargeWatchService.startSafely(this);
                }
            } else {
                ChargeWatchService.stop(this);
            }
        });

        Notifications.ensureChannels(this);
        WorkerSetup.schedule(this);
        WorkerSetup.runNow(this);
        askNotificationPermission();

        if (getIntent() != null && getIntent().getBooleanExtra(EXTRA_AUTO_CLEAN, false)) {
            getIntent().removeExtra(EXTRA_AUTO_CLEAN);
            performCleanup();
        }
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
        }
    }

    private void openUsageSettings() {
        try {
            startActivity(UsageHelper.usageSettingsIntent());
        } catch (Throwable t) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Throwable ignored) {
            }
        }
    }

    private void requestBatteryExemption() {
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Throwable t) {
            try {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Throwable ignored) {
            }
        }
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_about_title)
                .setMessage(R.string.dialog_about_body)
                .setPositiveButton(R.string.dialog_close, null)
                .show();
    }

    private void performCleanup() {
        final android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_cleanup);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.bg_card);
            dialog.getWindow().setDimAmount(0.35f);
            dialog.getWindow().setWindowAnimations(R.style.CleanDialogAnim);
        }
        try {
            dialog.show();
        } catch (Throwable ignored) {
        }

        ChargeWatchService.stop(this);
        deleteTree(getCacheDir());

        final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        handler.postDelayed(() -> {
            View done = dialog.findViewById(R.id.iv_done);
            View spinner = dialog.findViewById(R.id.pb_clean);
            TextView state = dialog.findViewById(R.id.tv_clean_state);
            if (done != null) {
                done.setVisibility(View.VISIBLE);
                done.setAlpha(0f);
                done.animate().alpha(1f).scaleX(1.1f).scaleY(1.1f).setDuration(180).start();
            }
            if (spinner != null) {
                spinner.setVisibility(View.GONE);
            }
            if (state != null) {
                state.setText(R.string.cleanup_self_done);
            }
        }, 700);

        handler.postDelayed(() -> {
            try {
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
            Toast.makeText(this, R.string.cleanup_self_done, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, CleanupActivity.class));
        }, 1500);
    }

    private void deleteTree(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        File[] kids = f.listFiles();
        if (kids != null) {
            for (File k : kids) {
                deleteTree(k);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        refreshBattery();
        refreshUsage();
        updateOptimizationButton();
    }

    @Override
    protected void onPause() {
        try {
            unregisterReceiver(batteryReceiver);
        } catch (Throwable ignored) {
        }
        super.onPause();
    }

    private void updateOptimizationButton() {
        boolean ignoring = true;
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                ignoring = pm.isIgnoringBatteryOptimizations(getPackageName());
            }
        } catch (Throwable ignored) {
        }
        btnOptimize.setVisibility(ignoring ? View.GONE : View.VISIBLE);
    }

    private void refreshBattery() {
        BatteryInfo info = BatteryInfo.read(this);
        ring.setValue(info.percent, info.charging(), info.charging() ? "بيشحن" : "بيستهلك");
        tvStatus.setText(info.statusText());

        float temp = info.tempC();
        tvTemp.setText(Float.isNaN(temp) ? getString(R.string.value_na)
                : ltr(String.format(Locale.US, "%.1f°C", temp)));
        tvHealth.setText(info.healthText());
        tvVoltage.setText(info.voltageMv > 0
                ? ltr(String.format(Locale.US, "%.2f V", info.voltageMv / 1000f))
                : getString(R.string.value_na));
        if (info.currentNowUa == Long.MIN_VALUE || info.currentNowUa == 0) {
            tvCurrent.setText(getString(R.string.value_na));
        } else {
            tvCurrent.setText(ltr(String.format(Locale.US, "%d mA", Math.abs(info.currentNowUa) / 1000)));
        }
        tvAdvice.setText(buildAdvice(info));

        List<Sample> samples = BatteryRepo.get(this).samplesSince(System.currentTimeMillis() - 12L * 3600 * 1000);
        double idle = Stats.idleDrainPerHour(samples);
        if (idle > 0) {
            tvIdle.setText(String.format(Locale.US, "%.1f", idle));
        } else {
            tvIdle.setText(getString(R.string.value_na));
        }
    }

    /** Forces left-to-right order for numeric values with Latin units inside an Arabic screen. */
    private String ltr(String value) {
        return "\u200E" + value + "\u200E";
    }

    private String buildAdvice(BatteryInfo info) {
        float temp = info.tempC();
        if (!Float.isNaN(temp) && temp >= 43f) {
            return getString(R.string.advice_hot);
        }
        if (!Float.isNaN(temp) && temp >= 38f) {
            return getString(R.string.advice_warm);
        }
        if (info.charging() && info.percent >= 80) {
            return getString(R.string.advice_charging_high);
        }
        if (!info.charging() && info.percent >= 0 && info.percent <= 20) {
            return getString(R.string.advice_low);
        }
        return getString(R.string.advice_cool);
    }

    private void refreshUsage() {
        boolean allowed = UsageHelper.hasUsageAccess(this);
        cardPerm.setVisibility(allowed ? View.GONE : View.VISIBLE);
        if (!allowed) {
            adapter.submit(null);
            findViewById(R.id.pb_usage).setVisibility(View.GONE);
            tvUsageSub.setText(R.string.usage_perm_body);
            return;
        }
        tvUsageSub.setText(R.string.usage_subtitle);
        final View pb = findViewById(R.id.pb_usage);
        pb.setVisibility(View.VISIBLE);
        final Context app = getApplicationContext();
        new Thread(() -> {
            final List<UsageHelper.AppUsage> list =
                    UsageHelper.rank(app, System.currentTimeMillis() - 24L * 3600 * 1000, 5, true);
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    adapter.submit(list);
                    pb.setVisibility(View.GONE);
                }
            });
        }).start();
    }
}
