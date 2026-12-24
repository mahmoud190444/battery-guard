package com.mahmoud.batteryguard;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.mahmoud.batteryguard.data.BatteryRepo;
import com.mahmoud.batteryguard.data.Sample;
import com.mahmoud.batteryguard.ui.ChartView;
import com.mahmoud.batteryguard.util.Stats;
import com.mahmoud.batteryguard.util.UsageHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        long week = 7L * 24 * 3600 * 1000;
        List<Sample> samples = BatteryRepo.get(this).samplesSince(System.currentTimeMillis() - week);

        ChartView chart = findViewById(R.id.chart);
        chart.setData(samples, false);

        TextView tvDrain = findViewById(R.id.tv_stat_drain);
        TextView tvTemp = findViewById(R.id.tv_stat_temp);
        TextView tvCharges = findViewById(R.id.tv_stat_charges);
        TextView tvScreen = findViewById(R.id.tv_stat_screen);
        TextView tvEmpty = findViewById(R.id.tv_empty);

        tvEmpty.setVisibility(samples.size() < 2 ? View.VISIBLE : View.GONE);

        double idle = Stats.idleDrainPerHour(samples);
        tvDrain.setText(idle > 0 ? String.format(Locale.US, "%.1f", idle) : getString(R.string.value_na));
        double maxTemp = Stats.maxTemp(samples);
        tvTemp.setText(maxTemp > 0 ? "\u200E" + String.format(Locale.US, "%.1f°", maxTemp) : getString(R.string.value_na));
        tvCharges.setText(String.valueOf(Stats.chargeCount(samples)));

        if (UsageHelper.hasUsageAccess(this)) {
            Calendar midnight = Calendar.getInstance();
            midnight.set(Calendar.HOUR_OF_DAY, 0);
            midnight.set(Calendar.MINUTE, 0);
            midnight.set(Calendar.SECOND, 0);
            long fg = UsageHelper.totalForegroundMillis(this, midnight.getTimeInMillis());
            tvScreen.setText(formatDuration(fg));
        } else {
            tvScreen.setText(getString(R.string.value_na));
        }

        buildWeeklyReport(samples);
    }

    private String formatDuration(long millis) {
        long minutes = millis / 60000L;
        long h = minutes / 60;
        long m = minutes % 60;
        if (h > 0) {
            return h + " س " + m + " د";
        }
        return m + " د";
    }

    private void buildWeeklyReport(List<Sample> samples) {
        LinearLayout container = findViewById(R.id.report_container);
        container.removeAllViews();
        SimpleDateFormat dayFmt = new SimpleDateFormat("EEEE d/M", new Locale("ar"));
        for (int d = 6; d >= 0; d--) {
            Calendar start = Calendar.getInstance();
            start.set(Calendar.HOUR_OF_DAY, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
            start.add(Calendar.DAY_OF_YEAR, -d);
            long from = start.getTimeInMillis();
            long to = from + 24L * 3600 * 1000;
            List<Sample> day = new ArrayList<>();
            for (Sample s : samples) {
                if (s.ts >= from && s.ts < to) {
                    day.add(s);
                }
            }
            if (day.size() < 2) {
                continue;
            }
            double idle = Stats.idleDrainPerHour(day);
            double temp = Stats.maxTemp(day);
            TextView row = new TextView(this);
            row.setTextSize(14);
            row.setGravity(Gravity.START);
            row.setPadding(0, dp(6), 0, dp(6));
            row.setTextColor(ContextCompat.getColor(this, R.color.ink));
            row.setText(dayFmt.format(new Date(from))
                    + "   ·   " + getString(R.string.report_day_drain) + " "
                    + "\u200E" + (idle > 0 ? String.format(Locale.US, "%.1f", idle) : "—") + "٪/س" + "\u200E"
                    + "   ·   " + getString(R.string.report_day_temp) + " "
                    + "\u200E" + (temp > 0 ? String.format(Locale.US, "%.1f", temp) : "—") + "°" + "\u200E");
            container.addView(row);
        }
        if (container.getChildCount() == 0) {
            TextView row = new TextView(this);
            row.setText(R.string.history_empty);
            row.setTextSize(13);
            row.setTextColor(ContextCompat.getColor(this, R.color.ink_muted));
            container.addView(row);
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
