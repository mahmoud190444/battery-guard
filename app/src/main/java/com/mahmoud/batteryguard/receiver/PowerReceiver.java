package com.mahmoud.batteryguard.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mahmoud.batteryguard.data.BatteryRepo;
import com.mahmoud.batteryguard.service.ChargeWatchService;
import com.mahmoud.batteryguard.work.WorkerSetup;

public class PowerReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context c, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (action == null) {
            return;
        }
        BatteryRepo repo = BatteryRepo.get(c);
        if (Intent.ACTION_POWER_CONNECTED.equals(action)) {
            repo.setFlag("80", false);
            repo.setFlag("100", false);
            if (repo.alertsEnabled()) {
                ChargeWatchService.startSafely(c);
            }
            WorkerSetup.runNow(c);
        } else if (Intent.ACTION_POWER_DISCONNECTED.equals(action)) {
            ChargeWatchService.stop(c);
            repo.setFlag("30", false);
            repo.setFlag("15", false);
            WorkerSetup.runNow(c);
        } else {
            WorkerSetup.schedule(c);
            WorkerSetup.runNow(c);
        }
    }
}
