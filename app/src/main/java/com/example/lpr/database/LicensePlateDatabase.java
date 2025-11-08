package com.example.lpr.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.lpr.model.HistoryRecord;
import com.example.lpr.model.LicensePlateResult;
import com.example.lpr.utils.Constants;

/**
 * Room数据库类
 */
@Database(entities = {HistoryRecord.class, LicensePlateResult.class}, version = 1, exportSchema = false)
public abstract class LicensePlateDatabase extends RoomDatabase {
    
    private static LicensePlateDatabase instance;
    
    public abstract LicensePlateDao licensePlateDao();
    
    public static synchronized LicensePlateDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    LicensePlateDatabase.class, Constants.DATABASE_NAME)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}