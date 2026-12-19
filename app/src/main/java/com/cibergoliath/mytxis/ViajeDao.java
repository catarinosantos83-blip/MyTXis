
package com.cibergoliath.mytxis;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface ViajeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void guardarViaje(ViajeLocal viaje);

    @Query("SELECT * FROM viajes_locales WHERE id = :id LIMIT 1")
    ViajeLocal obtenerViajePorId(int id);

    @Query("SELECT * FROM viajes_locales WHERE estado != 'finalizado' ORDER BY id DESC LIMIT 1")
    ViajeLocal obtenerViajeActivo();

    @Query("UPDATE viajes_locales SET estado = :estado WHERE id = :id")
    void actualizarEstado(int id, String estado);

    @Query("DELETE FROM viajes_locales WHERE id = :id")
    void eliminarViaje(int id);
}
