
package com.cibergoliath.mytxis;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("usuario_id")
    private int usuarioId;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("email")
    private String email;

    @SerializedName("tipo_usuario")
    private String tipoUsuario;

    @SerializedName("token")
    private String token;

    @SerializedName("mensaje")
    private String mensaje;

    public boolean isSuccess() {
        return success;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public String getToken() {
        return token;
    }

    public String getMensaje() {
        return mensaje;
    }
}
