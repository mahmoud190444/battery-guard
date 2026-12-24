package com.mahmoud.batteryguard.data;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BatteryRepo {

    private static final String PREFS = "battery_guard";
    private static final long KEEP_MS = 14L * 24 * 3600 * 1000;

    private static BatteryRepo sInstance;

    public static synchronized BatteryRepo get(Context c) {
        if (sInstance == null) {
            sInstance = new BatteryRepo(c.getApplicationContext());
        }
        return sInstance;
    }

    private final SharedPreferences prefs;
    private final SampleDb db;

    private BatteryRepo(Context c) {
        prefs = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        db = new SampleDb(c);
    }

    private Set<String> protectedSet() {
        return new HashSet<>(prefs.getStringSet("protected", new HashSet<String>()));
    }

    public Set<String> protectedApps() {
        return protectedSet();
    }

    public boolean isProtected(String pkg) {
        return prefs.getStringSet("protected", new HashSet<String>()).contains(pkg);
    }

    public void setProtected(String pkg, boolean on) {
        Set<String> s = protectedSet();
        if (on) {
            s.add(pkg);
        } else {
            s.remove(pkg);
        }
        prefs.edit().putStringSet("protected", s).apply();
    }

    public boolean alertsEnabled() {
        return prefs.getBoolean("alerts", true);
    }

    public void setAlertsEnabled(boolean v) {
        prefs.edit().putBoolean("alerts", v).apply();
    }

    public boolean flag(String key) {
        return prefs.getBoolean("flag_" + key, false);
    }

    public void setFlag(String key, boolean v) {
        prefs.edit().putBoolean("flag_" + key, v).apply();
    }

    public void addSample(int level, float temp, boolean charging, boolean screenOn) {
        try {
            SQLiteDatabase w = db.getWritableDatabase();
            ContentValues cv = new ContentValues();
            long now = System.currentTimeMillis();
            cv.put("ts", now);
            cv.put("level", level);
            cv.put("temp", Float.isNaN(temp) ? 0f : temp);
            cv.put("charging", charging ? 1 : 0);
            cv.put("screen_on", screenOn ? 1 : 0);
            w.insert("samples", null, cv);
            w.delete("samples", "ts < ?", new String[]{String.valueOf(now - KEEP_MS)});
        } catch (Throwable ignored) {
        }
    }

    public List<Sample> samplesSince(long since) {
        List<Sample> out = new ArrayList<>();
        try (Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT ts, level, temp, charging, screen_on FROM samples WHERE ts >= ? ORDER BY ts ASC",
                new String[]{String.valueOf(since)})) {
            while (c.moveToNext()) {
                out.add(new Sample(c.getLong(0), c.getInt(1), c.getFloat(2), c.getInt(3) == 1, c.getInt(4) == 1));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }
}
