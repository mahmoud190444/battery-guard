package com.mahmoud.batteryguard.util;

import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Process;
import android.provider.Settings;

import com.mahmoud.batteryguard.data.BatteryRepo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UsageHelper {

    public static class AppUsage {
        public String pkg = "";
        public String label = "";
        public long fgMillis = 0;
        public long lastUsed = 0;
        public int launches = 0;
        public double score = 0;
        public Drawable icon = null;
    }

    public static boolean hasUsageAccess(Context c) {
        try {
            AppOpsManager ops = (AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE);
            if (ops == null) {
                return false;
            }
            int mode = ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), c.getPackageName());
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (Throwable t) {
            return false;
        }
    }

    public static Intent usageSettingsIntent() {
        return new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
    }

    public static Intent appDetailsIntent(String pkg) {
        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        i.setData(android.net.Uri.parse("package:" + pkg));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return i;
    }

    public static long totalForegroundMillis(Context c, long since) {
        long total = 0;
        for (AppUsage u : rank(c, since, 200, false)) {
            total += u.fgMillis;
        }
        return total;
    }

    /**
     * Ranks installed launchable apps by how much they were used in the window.
     * The score is an estimate built from foreground time, launch count and recency;
     * Android gives no per-app mAh figure to ordinary apps.
     */
    public static List<AppUsage> rank(Context c, long since, int limit, boolean skipProtected) {
        List<AppUsage> out = new ArrayList<>();
        if (!hasUsageAccess(c)) {
            return out;
        }
        UsageStatsManager usm = (UsageStatsManager) c.getSystemService(Context.USAGE_STATS_SERVICE);
        if (usm == null) {
            return out;
        }
        long now = System.currentTimeMillis();
        long from = Math.max(since, now - 24L * 3600 * 1000);
        Map<String, long[]> acc = new HashMap<>();
        Map<String, Long> lastUsed = new HashMap<>();
        String currentPkg = null;
        long resumedAt = 0;
        try {
            UsageEvents ev = usm.queryEvents(from, now);
            UsageEvents.Event e = new UsageEvents.Event();
            while (ev != null && ev.hasNextEvent()) {
                ev.getNextEvent(e);
                String pkg = e.getPackageName();
                if (pkg == null) {
                    continue;
                }
                int type = e.getEventType();
                if (type == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    long[] a = acc.get(pkg);
                    if (a == null) {
                        a = new long[2];
                        acc.put(pkg, a);
                    }
                    a[1]++;
                    lastUsed.put(pkg, e.getTimeStamp());
                    currentPkg = pkg;
                    resumedAt = e.getTimeStamp();
                } else if (type == UsageEvents.Event.MOVE_TO_BACKGROUND) {
                    if (pkg.equals(currentPkg) && resumedAt > 0) {
                        long[] a = acc.get(pkg);
                        if (a == null) {
                            a = new long[2];
                            acc.put(pkg, a);
                        }
                        a[0] += Math.max(0, e.getTimeStamp() - resumedAt);
                        currentPkg = null;
                        resumedAt = 0;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (currentPkg != null && resumedAt > 0) {
            long[] a = acc.get(currentPkg);
            if (a == null) {
                a = new long[2];
                acc.put(currentPkg, a);
            }
            a[0] += Math.max(0, now - resumedAt);
        }

        PackageManager pm = c.getPackageManager();
        BatteryRepo repo = BatteryRepo.get(c);
        for (Map.Entry<String, long[]> en : acc.entrySet()) {
            String pkg = en.getKey();
            if (pkg == null || pkg.equals(c.getPackageName())) {
                continue;
            }
            if (skipProtected && repo.isProtected(pkg)) {
                continue;
            }
            if (pm.getLaunchIntentForPackage(pkg) == null) {
                continue;
            }
            AppUsage u = new AppUsage();
            u.pkg = pkg;
            u.fgMillis = en.getValue()[0];
            u.launches = (int) en.getValue()[1];
            Long lu = lastUsed.get(pkg);
            u.lastUsed = lu == null ? 0 : lu;
            double fgMin = u.fgMillis / 60000.0;
            double hoursSince = u.lastUsed == 0 ? 24 : Math.max(0.5, (now - u.lastUsed) / 3600000.0);
            u.score = fgMin + u.launches * 1.5 + Math.max(0, 6 - hoursSince) * 0.8;
            try {
                ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
                u.label = pm.getApplicationLabel(ai).toString();
                u.icon = pm.getApplicationIcon(ai);
            } catch (Throwable t) {
                u.label = pkg;
            }
            out.add(u);
        }
        Collections.sort(out, (a, b) -> Double.compare(b.score, a.score));
        if (limit > 0 && out.size() > limit) {
            return new ArrayList<>(out.subList(0, limit));
        }
        return out;
    }
}
