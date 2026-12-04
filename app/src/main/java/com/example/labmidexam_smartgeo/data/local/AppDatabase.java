package com.example.labmidexam_smartgeo.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.Arrays;
import java.util.concurrent.Executors;

@Database(entities = {LandmarkEntity.class, VisitEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract LandmarkDao landmarkDao();
    public abstract VisitDao visitDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "smart_geo_landmarks.db"
                    )
                    .addCallback(new RoomDatabase.Callback() {
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            super.onCreate(db);
                            Executors.newSingleThreadExecutor().execute(() -> {
                                AppDatabase database = getInstance(context);
                                database.landmarkDao().insertOrUpdateLandmarks(Arrays.asList(
                                    new LandmarkEntity(1, "Cox's Bazar Sea Beach", 21.4272, 92.0058, "uploads/1796202261_3967.jpg", 1, 8, 320.5, 85.0, false),
                                    new LandmarkEntity(2, "Sundarbans Mangrove Forest", 21.9497, 89.1833, "uploads/1796202261_5834.jpg", 1, 12, 450.0, 92.5, false),
                                    new LandmarkEntity(3, "Saint Martin's Island", 20.6229, 92.3220, "uploads/1796202261_1934.jpg", 1, 5, 210.0, 78.0, false),
                                    new LandmarkEntity(4, "Jaflong Sylhet", 25.1644, 92.0175, "uploads/1796202261_4430.jpg", 1, 6, 310.0, 64.0, false),
                                    new LandmarkEntity(5, "Sajek Valley Rangamati", 23.3810, 92.2936, "uploads/1796202261_8757.jpg", 1, 15, 180.0, 88.0, false),
                                    new LandmarkEntity(7, "National Parliament House", 23.7625, 90.3782, "uploads/1796202262_2062.jpg", 1, 20, 15.0, 55.0, false),
                                    new LandmarkEntity(8, "Ahsan Manzil Dhaka", 23.7086, 90.4060, "uploads/1796202262_9123.jpg", 1, 9, 25.0, 42.0, false),
                                    new LandmarkEntity(9, "Lalbagh Fort Dhaka", 23.7189, 90.3882, "uploads/1796202262_9922.jpg", 1, 4, 30.0, 28.0, false)
                                ));
                            });
                        }
                    })
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
