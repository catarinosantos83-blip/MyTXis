
package com.cibergoliath.mytxis;

import android.content.Context;

import androidx.room.Room;

public class DatabaseClient {

    private static DatabaseClient instancia;

    private final AppDatabase appDatabase;

    private DatabaseClient(Context context) {

        appDatabase = Room.databaseBuilder(
                context.getApplicationContext(),
                AppDatabase.class,
                "mytxis_database"
        ).build();
    }

    public static synchronized DatabaseClient getInstance(Context context) {

        if (instancia == null) {
            instancia = new DatabaseClient(context);
        }

        return instancia;
    }

    public AppDatabase getAppDatabase() {
        return appDatabase;
    }
}
