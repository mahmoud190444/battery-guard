package com.mahmoud.batteryguard.work;

import android.content.Context;
import android.os.PowerManager;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.mahmoud.batteryguard.data.BatteryRepo;
import com.mahmoud.batteryguard.util.AlertEngine;
import com.mahmoud.batteryguard.util.BatteryInfo;

public class MonitorWorker extends Worker {

    public MonitorWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context c = getApplicationContext();
        try {
            BatteryInfo info = BatteryInfo.read(c);
            if (info.percent >= 0) {
                boolean screenOn = false;
                PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    screenOn = pm.isInteractive();
                }
                BatteryRepo.get(c).addSample(info.percent, info.tempC(), info.charging(), screenOn);
            }
            AlertEngine.evaluate(c, info);
        } catch (Throwable ignored) {
        }
        return Result.success();
    }
}
