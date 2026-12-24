package com.mahmoud.batteryguard.work;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class WorkerSetup {

    private static final String PERIODIC = "battery_monitor";

    public static void schedule(Context c) {
        try {
            PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(MonitorWorker.class, 15, TimeUnit.MINUTES)
                    .build();
            WorkManager.getInstance(c).enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, req);
        } catch (Throwable ignored) {
        }
    }

    public static void runNow(Context c) {
        try {
            WorkManager.getInstance(c).enqueue(new OneTimeWorkRequest.Builder(MonitorWorker.class).build());
        } catch (Throwable ignored) {
        }
    }
}
