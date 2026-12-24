package com.mahmoud.batteryguard.notify;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.mahmoud.batteryguard.MainActivity;
import com.mahmoud.batteryguard.R;

public class Notifications {

    public static final String CH_ALERTS = "alerts";
    public static final String CH_WATCH = "watch";

    public static final int ID_WATCH = 100;
    public static final int ID_ALERT_80 = 1001;
    public static final int ID_ALERT_100 = 1002;
    public static final int ID_ALERT_30 = 1003;
    public static final int ID_ALERT_15 = 1004;

    public static void ensureChannels(Context c) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) {
            return;
        }
        NotificationChannel alerts = new NotificationChannel(CH_ALERTS,
                c.getString(R.string.notif_channel_alerts), NotificationManager.IMPORTANCE_HIGH);
        alerts.setDescription(c.getString(R.string.notif_channel_alerts_desc));
        nm.createNotificationChannel(alerts);

        NotificationChannel watch = new NotificationChannel(CH_WATCH,
                c.getString(R.string.notif_channel_watch), NotificationManager.IMPORTANCE_LOW);
        watch.setDescription(c.getString(R.string.notif_channel_watch_desc));
        watch.setShowBadge(false);
        nm.createNotificationChannel(watch);
    }

    private static PendingIntent openApp(Context c) {
        Intent i = new Intent(c, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getActivity(c, 1, i, flags);
    }

    public static void alert(Context c, int id, String title, String body) {
        try {
            Notification n = new NotificationCompat.Builder(c, CH_ALERTS)
                    .setSmallIcon(R.drawable.ic_bolt)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(openApp(c))
                    .build();
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.notify(id, n);
            }
        } catch (Throwable ignored) {
        }
    }

    public static Notification watch(Context c, String text) {
        return new NotificationCompat.Builder(c, CH_WATCH)
                .setSmallIcon(R.drawable.ic_bolt)
                .setContentTitle(c.getString(R.string.notif_watch_title))
                .setContentText(text)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(openApp(c))
                .build();
    }
}
