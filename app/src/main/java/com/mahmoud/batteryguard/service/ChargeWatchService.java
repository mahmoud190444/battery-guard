package com.mahmoud.batteryguard.service;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;

import androidx.core.content.ContextCompat;

import com.mahmoud.batteryguard.R;
import com.mahmoud.batteryguard.notify.Notifications;
import com.mahmoud.batteryguard.util.AlertEngine;
import com.mahmoud.batteryguard.util.BatteryInfo;

/**
 * Light foreground watcher that runs only while the phone is charging, so the
 * 80% and 100% alerts land close to the moment instead of waiting for the
 * 15 minute periodic check. It is best effort: when Android refuses the start
 * (background start limits), the periodic worker still covers the alerts.
 */
public class ChargeWatchService extends Service {

    private BroadcastReceiver receiver;

    public static void startSafely(Context c) {
        try {
            ContextCompat.startForegroundService(c, new Intent(c, ChargeWatchService.class));
        } catch (Throwable ignored) {
        }
    }

    public static void stop(Context c) {
        try {
            c.stopService(new Intent(c, ChargeWatchService.class));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            Notifications.ensureChannels(this);
            startForeground(Notifications.ID_WATCH, Notifications.watch(this, getString(R.string.notif_watch_body)));
        } catch (Throwable ignored) {
        }
        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                BatteryInfo info = BatteryInfo.read(context);
                AlertEngine.evaluate(context, info);
                if (!info.plugged()) {
                    stopSelf();
                }
            }
        };
        try {
            registerReceiver(receiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (receiver != null) {
            try {
                unregisterReceiver(receiver);
            } catch (Throwable ignored) {
            }
            receiver = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
