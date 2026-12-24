package com.mahmoud.batteryguard.data;

public class Sample {
    public final long ts;
    public final int level;
    public final float temp;
    public final boolean charging;
    public final boolean screenOn;

    public Sample(long ts, int level, float temp, boolean charging, boolean screenOn) {
        this.ts = ts;
        this.level = level;
        this.temp = temp;
        this.charging = charging;
        this.screenOn = screenOn;
    }
}
