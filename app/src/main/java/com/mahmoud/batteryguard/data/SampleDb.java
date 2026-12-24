package com.mahmoud.batteryguard.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class SampleDb extends SQLiteOpenHelper {
    private static final String NAME = "battery_samples.db";
    private static final int VERSION = 1;

    public SampleDb(Context c) {
        super(c, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE samples ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "ts INTEGER NOT NULL,"
                + "level INTEGER NOT NULL,"
                + "temp REAL NOT NULL,"
                + "charging INTEGER NOT NULL,"
                + "screen_on INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX idx_samples_ts ON samples(ts)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}
