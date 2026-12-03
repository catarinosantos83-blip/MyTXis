package com.cibergoliath.mytxis;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import android.widget.TextView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.widget.Toast;

public class UsuarioActivity extends AppCompatActivity {

    Button btnCerrarSesion;
    Button btnConductor;

    TextView txtNombreUsuario;
    TextView txtTelefonoUsuario;
    TextView txtCorreoUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_usuario);



        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnConductor = findViewById(R.id.btnConductor);

        txtNombreUsuario = findViewById(R.id.txtNombreUsuario);
        txtTelefonoUsuario = findViewById(R.id.txtTelefonoUsuario);
        txtCorreoUsuario = findViewById(R.id.txtCorreoUsuario);


        String emailUsuario =
                getSharedPreferences("sesion", MODE_PRIVATE)
                        .getString("email", "");

        ApiService apiCierre = RetrofitClient.getClient()
                .create(ApiService.class);

        Call<UsuarioResponse> call =
                apiCierre.obtenerUsuario(emailUsuario);

        call.enqueue(new Callback<UsuarioResponse>() {

            @Override
            public void onResponse(Call<UsuarioResponse> call,
                                   Response<UsuarioResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null) {

                    UsuarioResponse usuario = response.body();

                    txtNombreUsuario.setText(
                            "Nombre: " + usuario.getNombre());

                    txtTelefonoUsuario.setText(
                            "Teléfono: " + usuario.getTelefono());

                    txtCorreoUsuario.setText(
                            "Correo: " + usuario.getEmail());
                }
            }

            @Override
            public void onFailure(Call<UsuarioResponse> call, Throwable t) {
                Toast.makeText(
                        UsuarioActivity.this,
                        "No se pudieron cargar los datos del perfil.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });


        BottomNavigationView bottomNavigation;

        bottomNavigation = findViewById(R.id.bottomNavigation);

        bottomNavigation.setSelectedItemId(R.id.nav_usuario);

        bottomNavigation.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_home) {

                finish();

                return true;

            } else if (item.getItemId() == R.id.nav_actividades) {

                startActivity(new Intent(
                        UsuarioActivity.this,
                        ActividadesActivity.class));
                finish();

                return true;

            } else if (item.getItemId() == R.id.nav_usuario) {

                return true;
            }

            return false;
        });

        btnConductor.setOnClickListener(v -> {

            Intent intent = new Intent(
                    UsuarioActivity.this,
                    RegistroConductorActivity.class
            );

            startActivity(intent);

        });

        btnCerrarSesion.setOnClickListener(v -> {

            SharedPreferences preferencias =
                    getSharedPreferences("sesion", MODE_PRIVATE);

            String token = preferencias.getString("token", "");

            if (token != null && !token.isEmpty()) {

                ApiService apiService = RetrofitClient.getClient()
                        .create(ApiService.class);

                apiService.cerrarSesion(token).enqueue(
                        new Callback<String>() {
                            @Override
                            public void onResponse(
                                    Call<String> call,
                                    Response<String> response) {

                                if (response.isSuccessful()) {
                                    cerrarSesionLocal();
                                } else {
                                    Toast.makeText(
                                            UsuarioActivity.this,
                                            "El servidor no pudo cerrar la sesión.",
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }

                            @Override
                            public void onFailure(
                                    Call<String> call,
                                    Throwable t) {

                                Toast.makeText(
                                        UsuarioActivity.this,
                                        "No se pudo conectar para cerrar sesión. Revisa tu conexión.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );

            } else {
                cerrarSesionLocal();
            }
        });


    }
    private void cerrarSesionLocal() {

        getSharedPreferences("sesion", MODE_PRIVATE)
                .edit()
                .clear()
                .apply();

        Intent intent = new Intent(
                UsuarioActivity.this,
                Login.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }


}