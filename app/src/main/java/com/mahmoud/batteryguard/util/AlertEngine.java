package com.mahmoud.batteryguard.util;

import android.content.Context;

import com.mahmoud.batteryguard.R;
import com.mahmoud.batteryguard.data.BatteryRepo;
import com.mahmoud.batteryguard.notify.Notifications;

/**
 * Decides which charging / low-battery notifications are due.
 * Shared by the periodic worker and the charging watcher service.
 */
public class AlertEngine {

    public static void evaluate(Context c, BatteryInfo info) {
        BatteryRepo repo = BatteryRepo.get(c);
        if (!repo.alertsEnabled() || info.percent < 0) {
            return;
        }
        Notifications.ensureChannels(c);
        int level = info.percent;
        if (info.charging()) {
            repo.setFlag("30", false);
            repo.setFlag("15", false);
            if (level < 75) {
                repo.setFlag("80", false);
            }
            if (level < 95) {
                repo.setFlag("100", false);
            }
            if (level >= 80 && !repo.flag("80")) {
                Notifications.alert(c, Notifications.ID_ALERT_80,
                        c.getString(R.string.notif_80_title), c.getString(R.string.notif_80_body));
                repo.setFlag("80", true);
            }
            if (level >= 100 && !repo.flag("100")) {
                Notifications.alert(c, Notifications.ID_ALERT_100,
                        c.getString(R.string.notif_100_title), c.getString(R.string.notif_100_body));
                repo.setFlag("100", true);
            }
        } else {
            repo.setFlag("80", false);
            repo.setFlag("100", false);
            if (level > 35) {
                repo.setFlag("30", false);
            }
            if (level > 20) {
                repo.setFlag("15", false);
            }
            if (level <= 30 && level > 15 && !repo.flag("30")) {
                Notifications.alert(c, Notifications.ID_ALERT_30,
                        c.getString(R.string.notif_30_title), c.getString(R.string.notif_30_body));
                repo.setFlag("30", true);
            }
            if (level <= 15 && !repo.flag("15")) {
                Notifications.alert(c, Notifications.ID_ALERT_15,
                        c.getString(R.string.notif_15_title), c.getString(R.string.notif_15_body));
                repo.setFlag("15", true);
            }
        }
    }
}
