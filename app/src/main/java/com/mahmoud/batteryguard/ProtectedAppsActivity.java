package com.mahmoud.batteryguard;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mahmoud.batteryguard.data.BatteryRepo;
import com.mahmoud.batteryguard.ui.ProtectedAdapter;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProtectedAppsActivity extends AppCompatActivity {

    private ProtectedAdapter adapter;
    private final List<ProtectedAdapter.Row> all = new ArrayList<>();
    private TextView tvEmpty;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_protected);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        tvEmpty = findViewById(R.id.tv_empty);
        adapter = new ProtectedAdapter((pkg, on) -> {
            BatteryRepo.get(this).setProtected(pkg, on);
            Toast.makeText(this, on ? R.string.protected_added : R.string.protected_removed, Toast.LENGTH_SHORT).show();
            updateEmpty();
        });
        RecyclerView rv = findViewById(R.id.rv_protected);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        EditText search = findViewById(R.id.et_search);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString().trim();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadApps();
    }

    private void loadApps() {
        new Thread(() -> {
            PackageManager pm = getPackageManager();
            Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> resolved = pm.queryIntentActivities(main, 0);
            Set<String> seen = new HashSet<>();
            BatteryRepo repo = BatteryRepo.get(this);
            List<ProtectedAdapter.Row> rows = new ArrayList<>();
            for (ResolveInfo ri : resolved) {
                if (ri.activityInfo == null) {
                    continue;
                }
                String pkg = ri.activityInfo.packageName;
                if (pkg == null || pkg.equals(getPackageName()) || seen.contains(pkg)) {
                    continue;
                }
                seen.add(pkg);
                String label;
                android.graphics.drawable.Drawable icon = null;
                try {
                    label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
                    icon = pm.getApplicationIcon(pkg);
                } catch (Throwable t) {
                    label = pkg;
                }
                rows.add(new ProtectedAdapter.Row(pkg, label, icon, repo.isProtected(pkg)));
            }
            Collator collator = Collator.getInstance(new Locale("ar"));
            Collections.sort(rows, (a, b) -> collator.compare(a.label, b.label));
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                all.clear();
                all.addAll(rows);
                applyFilter();
                findViewById(R.id.pb_protected).setVisibility(android.view.View.GONE);
            });
        }).start();
    }

    private void applyFilter() {
        List<ProtectedAdapter.Row> filtered = new ArrayList<>();
        String q = query.toLowerCase(Locale.ROOT);
        for (ProtectedAdapter.Row row : all) {
            if (q.length() == 0 || row.label.toLowerCase(Locale.ROOT).contains(q) || row.pkg.contains(q)) {
                filtered.add(row);
            }
        }
        adapter.submit(filtered);
        updateEmpty();
    }

    private void updateEmpty() {
        tvEmpty.setVisibility(adapter.getItemCount() == 0 ? android.view.View.VISIBLE : android.view.View.GONE);
    }
}
