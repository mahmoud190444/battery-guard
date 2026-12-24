package com.mahmoud.batteryguard.util;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

public class BatteryInfo {

    public int percent = -1;
    public int health = BatteryManager.BATTERY_HEALTH_UNKNOWN;
    public int status = BatteryManager.BATTERY_STATUS_UNKNOWN;
    public int plugType = 0;
    public int voltageMv = -1;
    public int temperatureTenths = Integer.MIN_VALUE;
    public long currentNowUa = Long.MIN_VALUE;
    public long chargeCounterUah = Long.MIN_VALUE;
    public boolean present = true;

    public static BatteryInfo read(Context ctx) {
        BatteryInfo info = new BatteryInfo();
        try {
            Intent i = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (i != null) {
                int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                info.percent = (level >= 0 && scale > 0) ? Math.round(level * 100f / scale) : -1;
                info.health = i.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN);
                info.status = i.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN);
                info.plugType = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
                info.voltageMv = i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
                info.temperatureTenths = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
                info.present = i.getBooleanExtra(BatteryManager.EXTRA_PRESENT, true);
            }
        } catch (Throwable ignored) {
        }
        try {
            BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                info.currentNowUa = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
                info.chargeCounterUah = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER);
            }
        } catch (Throwable ignored) {
        }
        return info;
    }

    public boolean charging() {
        return status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL
                || plugType != 0;
    }

    public boolean plugged() {
        return plugType != 0;
    }

    public float tempC() {
        return temperatureTenths == Integer.MIN_VALUE ? Float.NaN : temperatureTenths / 10f;
    }

    public String statusText() {
        switch (status) {
            case BatteryManager.BATTERY_STATUS_CHARGING:
                return plugTypeText() + " — بيشحن";
            case BatteryManager.BATTERY_STATUS_FULL:
                return "مكتمل";
            case BatteryManager.BATTERY_STATUS_DISCHARGING:
                return "بيستهلك";
            case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                return "موصول ومش بيشحن";
            default:
                return "غير معروف";
        }
    }

    public String plugTypeText() {
        switch (plugType) {
            case BatteryManager.BATTERY_PLUGGED_AC:
                return "شاحن";
            case BatteryManager.BATTERY_PLUGGED_USB:
                return "USB";
            case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                return "شحن لاسلكي";
            default:
                return "مش موصول";
        }
    }

    public String healthText() {
        switch (health) {
            case BatteryManager.BATTERY_HEALTH_GOOD:
                return "كويسة";
            case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                return "سخنة";
            case BatteryManager.BATTERY_HEALTH_COLD:
                return "باردة";
            case BatteryManager.BATTERY_HEALTH_DEAD:
                return "تالفة";
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:
                return "جهد عالي";
            case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE:
                return "في مشكلة";
            default:
                return "غير معروفة";
        }
    }
}
