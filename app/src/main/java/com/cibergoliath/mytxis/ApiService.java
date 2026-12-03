package com.cibergoliath.mytxis;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

import retrofit2.http.GET;
import retrofit2.http.Query;
import com.cibergoliath.mytxis.models.DirectionsResponse;
import com.cibergoliath.mytxis.models.PerfilConductorResponse;
import com.cibergoliath.mytxis.models.ConductorDisponible;
import java.util.List;

public interface ApiService {

    @FormUrlEncoded
    @POST("insertar.php")
    Call<String> insertarUsuario(
            @Field("nombre") String nombre,
            @Field("email") String email,
            @Field("telefono") String telefono,
            @Field("pass") String pass
    );

    @FormUrlEncoded
    @POST("login.php")
    Call<String> loginUsuario(
            @Field("email") String email,
            @Field("pass") String pass
    );

    @FormUrlEncoded
    @POST("login_seguro.php")
    Call<LoginResponse> loginSeguro(
            @Field("email") String email,
            @Field("pass") String pass
    );

    @FormUrlEncoded
    @POST("actualizar_tipo_usuario.php")
    Call<String> actualizarTipoUsuario(
            @Field("email") String email
    );

    @FormUrlEncoded
    @POST("solicitar_viaje.php")
    Call<String> solicitarViaje(
            @Field("token") String token,
            @Field("punto_partida") String puntoPartida,
            @Field("destino") String destino,
            @Field("referencia") String referencia
    );

    @FormUrlEncoded
    @POST("obtener_viaje_pendiente.php")
    Call<List<ViajeResponse>> obtenerViajePendiente(
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("aceptar_viaje.php")
    Call<String> aceptarViaje(
            @Field("id") int id,
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("guardar_datos_conductor.php")
    Call<String> guardarDatosConductor(
            @Field("email") String email,
            @Field("placa") String placa,
            @Field("marca") String marca,
            @Field("modelo") String modelo,
            @Field("color") String color
    );

    @FormUrlEncoded
    @POST("obtener_conductor_cliente.php")
    Call<ConductorInfoResponse> obtenerConductorCliente(
            @Field("usuario_email") String usuarioEmail
    );

    @FormUrlEncoded
    @POST("actualizar_estado_en_camino.php")
    Call<String> iniciarViaje(
            @Field("id") int id,
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("ir_hacia_cliente.php")
    Call<String> irHaciaCliente(
            @Field("id") int id,
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("actualizar_estado_finalizado.php")
    Call<String> finalizarViaje(
            @Field("id") int id,
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("obtener_ultimo_viaje.php")
    Call<UltimoViajeResponse> obtenerUltimoViaje(
            @Field("usuario_email") String usuarioEmail
    );

    @FormUrlEncoded
    @POST("obtener_usuario.php")
    Call<UsuarioResponse> obtenerUsuario(
            @Field("email") String email
    );

    @GET("obtener_ruta.php")
    Call<DirectionsResponse> obtenerRuta(
            @Query("origen") String origen,
            @Query("destino") String destino
    );

    @FormUrlEncoded
    @POST("actualizar_ubicacion_conductor.php")
    Call<String> actualizarUbicacionConductor(
            @Field("token") String token,
            @Field("latitud") double latitud,
            @Field("longitud") double longitud
    );
    @FormUrlEncoded
    @POST("actualizar_disponibilidad_conductor.php")
    Call<String> actualizarDisponibilidadConductor(
            @Field("token") String token,
            @Field("disponible") int disponible
    );
    @FormUrlEncoded
    @POST("obtener_conductores_disponibles.php")
    Call<List<ConductorDisponible>> obtenerConductoresDisponibles(
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("obtener_perfil_conductor.php")
    Call<PerfilConductorResponse> obtenerPerfilConductor(
            @Field("email") String email
    );

    @FormUrlEncoded
    @POST("obtener_viaje_aceptado.php")
    Call<ViajeResponse> obtenerViajeAceptado(
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("rechazar_viaje.php")
    Call<String> rechazarViaje(
            @Field("viaje_id") int viajeId,
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("cerrar_sesion.php")
    Call<String> cerrarSesion(
            @Field("token") String token
    );

    @FormUrlEncoded
    @POST("validar_sesion.php")
    Call<LoginResponse> validarSesion(
            @Field("token") String token
    );


}
