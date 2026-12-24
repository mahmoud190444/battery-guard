package com.mahmoud.batteryguard;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mahmoud.batteryguard.ui.AppListAdapter;
import com.mahmoud.batteryguard.util.UsageHelper;

import java.util.List;

public class CleanupActivity extends AppCompatActivity {

    private AppListAdapter adapter;
    private TextView tvEmpty;
    private TextView tvIntro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cleanup);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        tvEmpty = findViewById(R.id.tv_empty);
        tvIntro = findViewById(R.id.tv_intro);

        RecyclerView rv = findViewById(R.id.rv_cleanup);
        adapter = new AppListAdapter(item -> {
            startActivity(UsageHelper.appDetailsIntent(item.pkg));
            Toast.makeText(this, R.string.cleanup_how, Toast.LENGTH_LONG).show();
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        findViewById(R.id.btn_how).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.cleanup_how)
                        .setMessage(R.string.cleanup_intro)
                        .setPositiveButton(R.string.dialog_close, null)
                        .show());

        load();
    }

    private void load() {
        if (!UsageHelper.hasUsageAccess(this)) {
            tvIntro.setText(R.string.usage_perm_body);
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(R.string.usage_empty);
            findViewById(R.id.pb_cleanup).setVisibility(View.GONE);
            findViewById(R.id.btn_grant_cleanup).setVisibility(View.VISIBLE);
            findViewById(R.id.btn_grant_cleanup).setOnClickListener(v -> {
                try {
                    startActivity(UsageHelper.usageSettingsIntent());
                } catch (Throwable ignored) {
                }
            });
            return;
        }
        new Thread(() -> {
            final List<UsageHelper.AppUsage> list =
                    UsageHelper.rank(getApplicationContext(), System.currentTimeMillis() - 24L * 3600 * 1000, 15, true);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                adapter.submit(list);
                findViewById(R.id.pb_cleanup).setVisibility(View.GONE);
                tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }).start();
    }
}
