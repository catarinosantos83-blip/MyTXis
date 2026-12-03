
package com.cibergoliath.mytxis;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "viajes_locales")
public class ViajeLocal {

    @PrimaryKey
    private int id;

    private String usuario_email;
    private String punto_partida;
    private String destino;
    private String referencia;
    private String nombre;
    private String estado;

    public ViajeLocal(
            int id,
            String usuario_email,
            String punto_partida,
            String destino,
            String referencia,
            String nombre,
            String estado) {

        this.id = id;
        this.usuario_email = usuario_email;
        this.punto_partida = punto_partida;
        this.destino = destino;
        this.referencia = referencia;
        this.nombre = nombre;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public String getUsuario_email() {
        return usuario_email;
    }

    public String getPunto_partida() {
        return punto_partida;
    }

    public String getDestino() {
        return destino;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
