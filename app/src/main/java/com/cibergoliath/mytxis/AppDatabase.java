
package com.cibergoliath.mytxis;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
        entities = {ViajeLocal.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ViajeDao viajeDao();
}
