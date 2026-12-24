package com.mahmoud.batteryguard.util;

import com.mahmoud.batteryguard.data.Sample;

import java.util.List;

public class Stats {

    /** Average drop per hour over screen-off, unplugged gaps. 0 when there is not enough data. */
    public static double idleDrainPerHour(List<Sample> samples) {
        double drop = 0;
        double hours = 0;
        for (int i = 1; i < samples.size(); i++) {
            Sample a = samples.get(i - 1);
            Sample b = samples.get(i);
            if (a.screenOn || b.screenOn || a.charging || b.charging) {
                continue;
            }
            long gap = b.ts - a.ts;
            if (gap < 60000L || gap > 6L * 3600 * 1000) {
                continue;
            }
            int delta = a.level - b.level;
            if (delta < 0) {
                continue;
            }
            drop += delta;
            hours += gap / 3600000.0;
        }
        if (hours < 0.5) {
            return 0;
        }
        return drop / hours;
    }

    public static double maxTemp(List<Sample> samples) {
        double max = 0;
        for (Sample s : samples) {
            if (s.temp > max) {
                max = s.temp;
            }
        }
        return max;
    }

    public static int chargeCount(List<Sample> samples) {
        int count = 0;
        boolean was = false;
        for (Sample s : samples) {
            if (s.charging && !was) {
                count++;
            }
            was = s.charging;
        }
        return count;
    }
}
