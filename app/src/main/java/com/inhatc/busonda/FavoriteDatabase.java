package com.inhatc.busonda;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

@Database(entities = {Favorite.class}, version = 1)
public abstract class FavoriteDatabase extends RoomDatabase { // 클래스 이름 변경
    public abstract FavoriteDao favoriteDao();

    private static volatile FavoriteDatabase INSTANCE; // 변수 타입 변경

    public static FavoriteDatabase getDatabase(final Context context) { // 메서드 리턴 타입 변경
        if (INSTANCE == null) {
            synchronized (FavoriteDatabase.class) { // 클래스 이름 변경
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    FavoriteDatabase.class, "favorites_database") // 클래스 이름 변경
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}


