package com.cibergoliath.mytxis;

import android.os.Bundle;
import android.widget.EditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.widget.TextView;

import android.widget.Toast;
import com.google.android.material.button.MaterialButton;

import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Handler;
import android.os.Looper;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.app.Activity;

import com.cibergoliath.mytxis.utils.GeocoderHelper;

import com.cibergoliath.mytxis.models.DirectionsResponse;

import com.google.android.gms.maps.model.PolylineOptions;
import com.google.maps.android.PolyUtil;

import java.util.List;
import android.graphics.Color;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.LatLngBounds;
import com.cibergoliath.mytxis.models.Route;
import com.cibergoliath.mytxis.models.Leg;
import android.util.Log;
import androidx.appcompat.app.AlertDialog;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.location.Address;
import android.location.Geocoder;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import com.google.android.gms.maps.model.Marker;
import com.cibergoliath.mytxis.models.ConductorDisponible;
import java.util.HashSet;
import java.util.Set;
import java.util.Iterator;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.util.Log;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMapClickListener, GoogleMap.OnMapLongClickListener {
    EditText txtOrigen, txtDestino;
    EditText edtReferencia;
    MaterialButton btnSolicitarViaje;
    TextView txtConductor;
    TextView txtVehiculo;
    TextView txtPlaca;
    TextView txtColor;
    TextView txtDistancia;
    TextView txtTiempo;
    TextView txtEstadoViaje;
    TextView txtConexion;
    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;
    private boolean callbackRegistrado = false;

    GoogleMap mMap;
    private Map<String, Marker> marcadoresConductores = new HashMap<>();
    BottomNavigationView bottomNavigation;
    private FusedLocationProviderClient fusedLocationClient;

    private Polyline rutaActual;

    private String tipoSeleccion = "";

    private double origenLat;
    private double origenLng;

    private double destinoLat;
    private double destinoLng;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private Runnable actualizarEstadoRunnable;

    private boolean consultaViajeActiva = false;
    private boolean viajeFinalizado = false;
    private boolean solicitudEnviada = false;


    private final ActivityResultLauncher<Intent> mapaLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == Activity.RESULT_OK
                                && result.getData() != null) {

                            double latitud =
                                    result.getData().getDoubleExtra("latitud", 0);

                            double longitud =
                                    result.getData().getDoubleExtra("longitud", 0);

                            String direccion =
                                    GeocoderHelper.obtenerDireccion(
                                            MainActivity.this,
                                            latitud,
                                            longitud
                                    );

                            Toast.makeText(
                                    MainActivity.this,
                                    "Dirección: " + direccion,
                                    Toast.LENGTH_LONG
                            ).show();

                            Toast.makeText(
                                    MainActivity.this,
                                    "Tipo seleccionado: " + tipoSeleccion,
                                    Toast.LENGTH_LONG
                            ).show();

                            if ("ORIGEN".equals(tipoSeleccion)) {

                                origenLat = latitud;
                                origenLng = longitud;
                                txtOrigen.setText(direccion);


                                Toast.makeText(
                                        MainActivity.this,
                                        "Campo origen actualizado: " +
                                                txtOrigen.getText().toString(),
                                        Toast.LENGTH_LONG
                                ).show();

                            } else if ("DESTINO".equals(tipoSeleccion)) {

                                destinoLat = latitud;
                                destinoLng = longitud;
                                txtDestino.setText(direccion);

                                Toast.makeText(
                                        MainActivity.this,
                                        "Campo destino actualizado: " +
                                                txtDestino.getText().toString(),
                                        Toast.LENGTH_LONG
                                ).show();


                            }

                            actualizarEstadoBotonSolicitar();

                            if (!txtOrigen.getText().toString().isEmpty()
                                    && !txtDestino.getText().toString().isEmpty()) {

                                solicitarRuta();

                            }

                        }

                    });
    private static final long INTERVALO_CONDUCTORES_MS = 15000;

    private final Handler handlerConductores =
            new Handler(Looper.getMainLooper());

    private final Runnable actualizarConductoresRunnable =
            new Runnable() {
                @Override
                public void run() {
                    if (mMap != null) {
                        consultarConductoresDisponibles();

                        handlerConductores.postDelayed(
                                this,
                                INTERVALO_CONDUCTORES_MS
                        );
                    }
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d("MAIN", "onCreate ejecutado");

        String emailSesion =
                getSharedPreferences("sesion", MODE_PRIVATE)
                        .getString("email", "");

        if (emailSesion.isEmpty()) {

            Intent intent = new Intent(
                    MainActivity.this,
                    Login.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }


        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        txtOrigen = findViewById(R.id.txtOrigen);
        txtDestino = findViewById(R.id.txtDestino);

        txtOrigen.setFocusable(false);
        txtOrigen.setClickable(true);

        txtDestino.setFocusable(false);
        txtDestino.setClickable(true);


        txtOrigen.setOnClickListener(v -> {

            String[] opciones = {
                    "📍 Usar mi ubicación actual",
                    "📝 Escribir dirección",
                    "🗺️ Seleccionar en el mapa",
                    "🗑️ Limpiar origen"
            };

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Seleccionar origen")
                    .setItems(opciones, (dialog, which) -> {

                        switch (which) {

                            case 0:

                                obtenerUbicacionActual();

                                break;

                            case 1:

                                final EditText edtDireccion = new EditText(MainActivity.this);

                                edtDireccion.setHint("Ejemplo: Calle #, CP, Municipio, Estado");

                                new AlertDialog.Builder(MainActivity.this)
                                        .setTitle("Escribir dirección")
                                        .setView(edtDireccion)

                                        .setPositiveButton("Buscar", (dialogInterface, whichButton) -> {

                                            String direccion =
                                                    edtDireccion.getText().toString().trim();

                                            Geocoder geocoder = new Geocoder(
                                                    MainActivity.this,
                                                    Locale.getDefault()
                                            );

                                            try {

                                                List<Address> lista =
                                                        geocoder.getFromLocationName(
                                                                direccion,
                                                                1
                                                        );

                                                if (lista != null && !lista.isEmpty()) {

                                                    Address address = lista.get(0);

                                                    origenLat = address.getLatitude();
                                                    origenLng = address.getLongitude();

                                                    txtOrigen.setText(address.getAddressLine(0));
                                                    actualizarEstadoBotonSolicitar();

                                                    mMap.animateCamera(
                                                            CameraUpdateFactory.newLatLngZoom(
                                                                    new LatLng(origenLat, origenLng),
                                                                    17
                                                            )
                                                    );

                                                } else {

                                                    Toast.makeText(
                                                            MainActivity.this,
                                                            "Dirección no encontrada",
                                                            Toast.LENGTH_SHORT
                                                    ).show();

                                                }

                                            } catch (IOException e) {

                                                e.printStackTrace();

                                            }

                                        })

                                        .setNegativeButton("Cancelar", null)

                                        .show();

                                break;

                            case 2:

                                tipoSeleccion = "ORIGEN";

                                Intent intent = new Intent(
                                        MainActivity.this,
                                        MapaActivity.class
                                );

                                intent.putExtra("tipo", "ORIGEN");

                                mapaLauncher.launch(intent);

                                break;
                            case 3:

                                limpiarOrigen();

                                break;
                        }

                    })
                    .show();

        });


        txtDestino.setOnClickListener(v -> {

            String[] opciones = {
                    "📝 Escribir dirección o lugar",
                    "🗺️ Seleccionar en el mapa",
                    "🗑️ Limpiar destino"
            };

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Seleccionar destino")
                    .setItems(opciones, (dialogInterface, which) -> {

                        switch (which) {

                            case 0:

                                final EditText edtDestino =
                                        new EditText(MainActivity.this);

                                edtDestino.setHint(
                                        "Ejemplo: Terminal de Autobuses de Temascalcingo"
                                );

                                new AlertDialog.Builder(MainActivity.this)
                                        .setTitle("Escribir destino")
                                        .setView(edtDestino)

                                        .setPositiveButton(
                                                "Buscar",
                                                (d, whichButton) -> {

                                                    String destino =
                                                            edtDestino
                                                                    .getText()
                                                                    .toString()
                                                                    .trim();

                                                    Geocoder geocoder = new Geocoder(
                                                            MainActivity.this,
                                                            Locale.getDefault()
                                                    );

                                                    try {

                                                        List<Address> lista =
                                                                geocoder.getFromLocationName(
                                                                        destino,
                                                                        1
                                                                );

                                                        if (lista != null && !lista.isEmpty()) {

                                                            Address address = lista.get(0);

                                                            destinoLat = address.getLatitude();
                                                            destinoLng = address.getLongitude();

                                                            txtDestino.setText(
                                                                    address.getAddressLine(0)
                                                            );

                                                            actualizarEstadoBotonSolicitar();

                                                            mMap.animateCamera(
                                                                    CameraUpdateFactory.newLatLngZoom(
                                                                            new LatLng(
                                                                                    destinoLat,
                                                                                    destinoLng
                                                                            ),
                                                                            17
                                                                    )
                                                            );
                                                            solicitarRuta();

                                                        } else {

                                                            Toast.makeText(
                                                                    MainActivity.this,
                                                                    "Destino no encontrado",
                                                                    Toast.LENGTH_SHORT
                                                            ).show();

                                                        }

                                                    } catch (IOException e) {

                                                        e.printStackTrace();

                                                        Toast.makeText(
                                                                MainActivity.this,
                                                                "Error al buscar el destino",
                                                                Toast.LENGTH_SHORT
                                                        ).show();
                                                    }

                                                })

                                        .setNegativeButton(
                                                "Cancelar",
                                                null
                                        )

                                        .show();

                                break;

                            case 1:

                                tipoSeleccion = "DESTINO";

                                Intent intent = new Intent(
                                        MainActivity.this,
                                        MapaActivity.class
                                );

                                intent.putExtra("tipo", "DESTINO");

                                mapaLauncher.launch(intent);

                                break;

                            case 2:

                                limpiarDestino();

                                break;
                        }

                    })
                    .show();

        });

        edtReferencia = findViewById(R.id.edtReferencia);
        btnSolicitarViaje = findViewById(R.id.btnSolicitarViaje);
        actualizarEstadoBotonSolicitar();

        txtConductor = findViewById(R.id.txtConductor);
        txtVehiculo = findViewById(R.id.txtVehiculo);
        txtPlaca = findViewById(R.id.txtPlaca);
        txtColor = findViewById(R.id.txtColor);
        txtEstadoViaje = findViewById(R.id.txtEstadoViaje);
        txtConexion = findViewById(R.id.txtConexion);

        txtDistancia = findViewById(R.id.txtDistancia);
        txtTiempo = findViewById(R.id.txtTiempo);

        bottomNavigation = findViewById(R.id.bottomNavigation);




        btnSolicitarViaje.setOnClickListener(v -> {

            btnSolicitarViaje.setEnabled(false);

            String referencia = edtReferencia.getText().toString().trim();

            String origen = txtOrigen.getText().toString().trim();
            String destino = txtDestino.getText().toString().trim();

            if (origen.isEmpty()) {

                Toast.makeText(
                        MainActivity.this,
                        "Seleccione un origen",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (destino.isEmpty()) {

                Toast.makeText(
                        MainActivity.this,
                        "Seleccione un destino",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }


            // Recuperar token de la sesión del cliente
            String token = getSharedPreferences(
                    "sesion",
                    MODE_PRIVATE
            ).getString("token", "");

            if (token == null || token.isEmpty()) {

                Toast.makeText(
                        MainActivity.this,
                        "La sesión no es válida. Inicia sesión nuevamente.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            ApiService apiService = RetrofitClient
                    .getClient()
                    .create(ApiService.class);

            Call<String> call = apiService.solicitarViaje(
                    token,
                    origen,
                    destino,
                    referencia
            );

            call.enqueue(new Callback<String>() {

                @Override
                public void onResponse(Call<String> call,
                                       Response<String> response) {

                    if (response.isSuccessful()
                            && response.body() != null
                            && response.body().trim().equals("success")) {

                        solicitudEnviada = true;

                        bloquearPantallaViaje();
                        viajeFinalizado = false;

                        iniciarConsultaEstadoViaje();

                        Toast.makeText(
                                MainActivity.this,
                                "Viaje solicitado correctamente.\nBuscando conductor...",
                                Toast.LENGTH_LONG
                        ).show();

                    } else {
                        btnSolicitarViaje.setEnabled(true);

                        Toast.makeText(
                                MainActivity.this,
                                "Error al solicitar el viaje",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }

                @Override
                public void onFailure(Call<String> call,
                                      Throwable t) {
                    btnSolicitarViaje.setEnabled(true);

                    Toast.makeText(
                            MainActivity.this,
                            "Error: " + t.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

        });

        bottomNavigation.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_home) {

                return true;

            } else if (item.getItemId() == R.id.nav_actividades) {

                Intent intent = new Intent(
                        MainActivity.this,
                        ActividadesActivity.class
                );

                startActivity(intent);

                return true;

            } else if (item.getItemId() == R.id.nav_usuario) {

                Intent intent = new Intent(
                        MainActivity.this,
                        UsuarioActivity.class
                );

                startActivity(intent);

                return true;
            }

            return false;
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);





        // handler.post(actualizarEstadoRunnable);
        actualizarEstadoRunnable = new Runnable() {
            @Override
            public void run() {

                if (consultaViajeActiva) {

                    consultarEstadoViaje();

                    if (consultaViajeActiva) {
                        handler.postDelayed(this, 5000);
                    }
                }
            }
        };
        iniciarConsultaEstadoViaje();

    }
    private void registrarDetectorConexion() {

        connectivityManager = (ConnectivityManager)
                getSystemService(CONNECTIVITY_SERVICE);

        if (callbackRegistrado) {
            return;
        }

        networkCallback = new ConnectivityManager.NetworkCallback() {

            @Override
            public void onCapabilitiesChanged(
                    Network network,
                    NetworkCapabilities capabilities) {

                boolean conectado =
                        capabilities.hasCapability(
                                NetworkCapabilities.NET_CAPABILITY_INTERNET)
                                &&
                                capabilities.hasCapability(
                                        NetworkCapabilities.NET_CAPABILITY_VALIDATED);

                runOnUiThread(() ->
                        actualizarEstadoConexion(conectado));
            }

            @Override
            public void onLost(Network network) {
                runOnUiThread(() ->
                        verificarConexionActual());
            }
        };

        connectivityManager.registerDefaultNetworkCallback(networkCallback);
        callbackRegistrado = true;

        verificarConexionActual();
    }

    private void verificarConexionActual() {

        Network network = connectivityManager.getActiveNetwork();

        NetworkCapabilities capabilities =
                connectivityManager.getNetworkCapabilities(network);

        boolean conectado = network != null
                && capabilities != null
                && capabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_VALIDATED);

        actualizarEstadoConexion(conectado);
    }

    private void actualizarEstadoConexion(boolean conectado) {

        if (conectado) {
            txtConexion.setText("🛜 Con conexión a Internet");
            txtConexion.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            txtConexion.setText("🛜 Sin conexión a Internet");
            txtConexion.setTextColor(Color.parseColor("#D32F2F"));
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        registrarDetectorConexion();
    }

    @Override
    protected void onResume() {
        super.onResume();

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottomNavigation);

        bottomNavigation.setSelectedItemId(R.id.nav_home);

        iniciarActualizacionConductores();
        iniciarConsultaEstadoViaje();
    }

    @Override
    protected void onPause() {
        super.onPause();

        detenerActualizacionConductores();
        detenerConsultaEstadoViaje();
    }

    @Override
    protected void onStop() {

        if (callbackRegistrado && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
            callbackRegistrado = false;
        }

        super.onStop();
    }

    private void consultarConductorAsignado() {


        String emailUsuario =
                getSharedPreferences(
                        "sesion",
                        MODE_PRIVATE)
                        .getString("email", "");

        ApiService apiServiceConductor = RetrofitClient
                .getClient()
                .create(ApiService.class);

        Call<ConductorInfoResponse> callConductor =
                apiServiceConductor.obtenerConductorCliente(emailUsuario);


        callConductor.enqueue(new Callback<ConductorInfoResponse>() {

            @Override
            public void onResponse(
                    Call<ConductorInfoResponse> call,
                    Response<ConductorInfoResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null) {

                    ConductorInfoResponse conductor =
                            response.body();

                    if (conductor.getNombre() == null
                            || conductor.getNombre().isEmpty()) {

                        txtConductor.setText("Conductor:");
                        txtVehiculo.setText("Vehículo:");
                        txtPlaca.setText("Placa:");
                        txtColor.setText("Color:");

                    } else {

                        txtConductor.setText(
                                "Conductor: " +
                                        conductor.getNombre());

                        txtVehiculo.setText(
                                "Vehículo: " +
                                        conductor.getMarca() +
                                        " " +
                                        conductor.getModelo());

                        txtPlaca.setText(
                                "Placa: " +
                                        conductor.getPlaca());

                        txtColor.setText(
                                "Color: " +
                                        conductor.getColor());
                    }
                }
            }

            @Override
            public void onFailure(
                    Call<ConductorInfoResponse> call,
                    Throwable t) {

            }
        });
    }

    private void limpiarDestino() {

        txtDestino.setText("Seleccionar destino");

        destinoLat = 0;
        destinoLng = 0;

        txtDistancia.setText("");
        txtTiempo.setText("");

        if (rutaActual != null) {

            rutaActual.remove();

            rutaActual = null;

        }

    }

    private void limpiarOrigen() {

        txtOrigen.setText("");

        origenLat = 0;
        origenLng = 0;

        txtDistancia.setText("");

        txtTiempo.setText("");

        if (rutaActual != null) {

            rutaActual.remove();

            rutaActual = null;

        }

    }

    private void obtenerUbicacionActual() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    100);

            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {

                    if (location != null) {

                        origenLat = location.getLatitude();
                        origenLng = location.getLongitude();

                        actualizarEstadoBotonSolicitar();

                        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

                        try {

                            List<Address> direcciones =
                                    geocoder.getFromLocation(
                                            origenLat,
                                            origenLng,
                                            1
                                    );

                            if (direcciones != null && !direcciones.isEmpty()) {

                                Address direccion = direcciones.get(0);

                                txtOrigen.setText(
                                        direccion.getAddressLine(0)
                                );

                            }

                        } catch (IOException e) {

                            e.printStackTrace();

                        }

                    } else {

                        Toast.makeText(
                                this,
                                "No fue posible obtener la ubicación",
                                Toast.LENGTH_SHORT
                        ).show();

                    }

                });

    }

    private void consultarEstadoViaje() {

        String email = getSharedPreferences(
                "sesion",
                MODE_PRIVATE
        ).getString("email", "");

        ApiService apiService = RetrofitClient
                .getClient()
                .create(ApiService.class);

        Call<UltimoViajeResponse> call =
                apiService.obtenerUltimoViaje(email);

        call.enqueue(new Callback<UltimoViajeResponse>() {

            @Override
            public void onResponse(
                    Call<UltimoViajeResponse> call,
                    Response<UltimoViajeResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null) {

                    UltimoViajeResponse viaje = response.body();

                    String estado = viaje.getEstado();

                    if (!"finalizado".equals(estado)) {

                        txtOrigen.setText(viaje.getPunto_partida());
                        txtDestino.setText(viaje.getDestino());
                        edtReferencia.setText(viaje.getReferencia());

                    }

                    switch (estado) {

                        case "pendiente":
                            txtEstadoViaje.setText("🟡 Buscando conductor...");
                            break;

                        case "aceptado":
                            txtEstadoViaje.setText("🟢 Conductor asignado");
                            consultarConductorAsignado();
                            break;

                        case "hacia_cliente":

                            txtEstadoViaje.setText("🚖 Conductor va hacia ti");

                            consultarConductorAsignado();

                            break;



                        case "en_camino":
                            txtEstadoViaje.setText("🚖 Viaje en curso");
                            consultarConductorAsignado();
                            break;

                        case "finalizado":
                            viajeFinalizado = true;

                            txtEstadoViaje.setText("✅ Viaje finalizado");

                            detenerConsultaEstadoViaje();

                            limpiarPantallaViaje();
                            desbloquearPantallaViaje();

                            break;

                        default:
                            txtEstadoViaje.setText("Sin viaje");
                            break;
                    }

                }

            }
            @Override
            public void onFailure(
                    Call<UltimoViajeResponse> call,
                    Throwable t) {
            }
        });

    }

    private void actualizarEstadoBotonSolicitar() {

        boolean origenValido =
                origenLat != 0 && origenLng != 0;

        boolean destinoValido =
                destinoLat != 0 && destinoLng != 0;

        btnSolicitarViaje.setEnabled(
                origenValido && destinoValido && !solicitudEnviada
        );
    }

    private void solicitarRuta() {

        String origen = origenLat + "," + origenLng;
        String destino = destinoLat + "," + destinoLng;

        ApiService apiService = RetrofitClient
                .getClient()
                .create(ApiService.class);

        Call<DirectionsResponse> call =
                apiService.obtenerRuta(origen, destino);

        call.enqueue(new Callback<DirectionsResponse>() {

            @Override
            public void onResponse(
                    Call<DirectionsResponse> call,
                    Response<DirectionsResponse> response) {

                Toast.makeText(
                        MainActivity.this,
                        "Código: " + response.code(),
                        Toast.LENGTH_LONG
                ).show();

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getRoutes() != null
                        && !response.body().getRoutes().isEmpty()) {

                    Route route = response.body()
                            .getRoutes()
                            .get(0);

                    Leg leg = route
                            .getLegs()
                            .get(0);

                    String distancia = leg
                            .getDistance()
                            .getText();

                    String tiempo = leg
                            .getDuration()
                            .getText();

                    txtDistancia.setText("📏 Distancia: " + distancia);

                    txtTiempo.setText("⏱ Tiempo: " + tiempo);

                    String polyline =
                            response.body()
                                    .getRoutes()
                                    .get(0)
                                    .getOverviewPolyline()
                                    .getPoints();

                    List<LatLng> puntos =
                            PolyUtil.decode(polyline);
                    LatLngBounds.Builder builder = new LatLngBounds.Builder();

                    for (LatLng punto : puntos) {
                        builder.include(punto);
                    }

                    LatLngBounds bounds = builder.build();

                    if (rutaActual != null) {
                        rutaActual.remove();
                    }

                    rutaActual = mMap.addPolyline(
                            new PolylineOptions()
                                    .addAll(puntos)
                                    .width(12)
                                    .color(Color.BLUE)
                    );
                    mMap.animateCamera(
                            CameraUpdateFactory.newLatLngBounds(
                                    bounds,
                                    150
                            )
                    );
                } else {

                    Toast.makeText(
                            MainActivity.this,
                            "Error del servidor",
                            Toast.LENGTH_SHORT
                    ).show();

                }

            }

            @Override
            public void onFailure(
                    Call<DirectionsResponse> call,
                    Throwable t) {

                Toast.makeText(
                        MainActivity.this,
                        t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();

            }

        });

    }

    private void consultarConductoresDisponibles() {

        ApiService apiService =
                RetrofitClient
                        .getClient()
                        .create(ApiService.class);

        String token = getSharedPreferences("sesion", MODE_PRIVATE)
                .getString("token", "");

        if (token == null || token.isEmpty()) {
            Log.e("CONDUCTORES", "No se encontró el token de sesión");
            return;
        }

        Call<List<ConductorDisponible>> call =
                apiService.obtenerConductoresDisponibles(token);

        call.enqueue(new Callback<List<ConductorDisponible>>() {

            @Override
            public void onResponse(
                    Call<List<ConductorDisponible>> call,
                    Response<List<ConductorDisponible>> response) {

                if (response.isSuccessful()
                        && response.body() != null) {

                    List<ConductorDisponible> conductores =
                            response.body();

                    Log.d(
                            "CONDUCTORES",
                            "Total = " + conductores.size()
                    );
                    Set<String> conductoresActuales = new HashSet<>();

                    for (ConductorDisponible conductor : conductores) {
                        conductoresActuales.add(conductor.getEmail());
                    }

                    for (ConductorDisponible conductor : conductores) {

                        Log.d(
                                "CONDUCTORES",
                                "Nombre = " + conductor.getNombre()
                        );

                        Log.d(
                                "CONDUCTORES",
                                "Lat = " + conductor.getLatitud()
                        );

                        Log.d(
                                "CONDUCTORES",
                                "Lon = " + conductor.getLongitud()
                        );

                        // ==========================================
                        // CREAR MARCADOR DEL CONDUCTOR
                        // ==========================================

                        if (mMap != null) {

                            LatLng ubicacionConductor =
                                    new LatLng(
                                            conductor.getLatitud(),
                                            conductor.getLongitud()
                                    );

                            Marker marcador = marcadoresConductores.get(conductor.getEmail());

                            if (marcador == null) {

                                marcador = mMap.addMarker(
                                        new MarkerOptions()
                                                .position(ubicacionConductor)
                                                .title("🚕 " + conductor.getNombre())
                                                .snippet(
                                                        conductor.getMarca()
                                                                + " "
                                                                + conductor.getModelo()
                                                                + " | Placa: "
                                                                + conductor.getPlaca()
                                                )
                                );

                                Log.d(
                                        "CONDUCTORES",
                                        "Marcador creado = " + (marcador != null)
                                );

                                marcadoresConductores.put(
                                        conductor.getEmail(),
                                        marcador
                                );

                            } else {

                                marcador.setPosition(ubicacionConductor);
                            }


                        }
                    }

                    // ==========================================
                    // ELIMINAR MARCADORES DE CONDUCTORES
                    // QUE YA NO ESTÁN DISPONIBLES
                    // ==========================================

                    Iterator<Map.Entry<String, Marker>> iterator =
                            marcadoresConductores.entrySet().iterator();

                    while (iterator.hasNext()) {

                        Map.Entry<String, Marker> entrada =
                                iterator.next();

                        String email = entrada.getKey();
                        Marker marcador = entrada.getValue();

                        if (!conductoresActuales.contains(email)) {

                            if (marcador != null) {
                                marcador.remove();
                            }

                            iterator.remove();

                            Log.d(
                                    "CONDUCTORES",
                                    "Marcador eliminado = " + email
                            );
                        }
                    }


                } else {

                    Log.e(
                            "CONDUCTORES",
                            "Error HTTP = " + response.code()
                    );
                }
            }


            private void iniciarActualizacionConductores() {
                handlerConductores.removeCallbacks(
                        actualizarConductoresRunnable
                );

                if (mMap != null) {
                    consultarConductoresDisponibles();

                    handlerConductores.postDelayed(
                            actualizarConductoresRunnable,
                            INTERVALO_CONDUCTORES_MS
                    );
                }
            }

            private void detenerActualizacionConductores() {
                handlerConductores.removeCallbacks(
                        actualizarConductoresRunnable
                );
            }


            @Override
            public void onFailure(
                    Call<List<ConductorDisponible>> call,
                    Throwable t) {

                Log.e(
                        "CONDUCTORES",
                        "Error de conexión: " + t.getMessage(),
                        t
                );
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        mMap = googleMap;

        this.mMap.setOnMapClickListener(this);
        this.mMap.setOnMapLongClickListener(this);

        LatLng mexico = new LatLng(19.9492195, -99.9978082);

        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(
                        mexico,
                        10
                )
        );

        iniciarActualizacionConductores();
    }

    private void iniciarActualizacionConductores() {

        handlerConductores.removeCallbacks(
                actualizarConductoresRunnable
        );

        if (mMap != null) {

            consultarConductoresDisponibles();

            handlerConductores.postDelayed(
                    actualizarConductoresRunnable,
                    INTERVALO_CONDUCTORES_MS
            );
        }
    }
    private void detenerActualizacionConductores() {
        handlerConductores.removeCallbacks(
                actualizarConductoresRunnable
        );
    }


    @Override
    public void onMapClick(@NonNull LatLng latLng) {
        txtOrigen.setText(""+latLng.latitude);
        txtDestino.setText(""+latLng.longitude);

    }

    @Override
    public void onMapLongClick(@NonNull LatLng latLng) {
        txtOrigen.setText(""+latLng.latitude);
        txtDestino.setText(""+latLng.longitude);
    }

    private void bloquearPantallaViaje() {

        txtOrigen.setEnabled(false);

        txtDestino.setEnabled(false);

        edtReferencia.setEnabled(false);

        btnSolicitarViaje.setEnabled(false);

    }

    private void desbloquearPantallaViaje() {

        txtOrigen.setEnabled(true);

        txtDestino.setEnabled(true);

        edtReferencia.setEnabled(true);

        actualizarEstadoBotonSolicitar();

    }

    // Con este metodo decidiremos cuando iniciar consulta

    private void iniciarConsultaEstadoViaje() {

        if (actualizarEstadoRunnable != null
                && !consultaViajeActiva
                && !viajeFinalizado) {

            consultaViajeActiva = true;
            handler.post(actualizarEstadoRunnable);

        }

    }

    private void detenerConsultaEstadoViaje() {

        if (actualizarEstadoRunnable != null && consultaViajeActiva) {

            handler.removeCallbacks(actualizarEstadoRunnable);
            consultaViajeActiva = false;

        }

    }

    //*este metodo limpia toda la pantalla de cliente cuando el conductor finaliza*//

    private void limpiarPantallaViaje() {
        solicitudEnviada = false;

        txtOrigen.setText("");
        txtDestino.setText("");

        edtReferencia.setText("");

        txtDistancia.setText("");

        txtTiempo.setText("");

        txtConductor.setText("Conductor:");

        txtVehiculo.setText("Vehículo:");

        txtPlaca.setText("Placa:");

        txtColor.setText("Color:");

        txtEstadoViaje.setText("");

        origenLat = 0;
        origenLng = 0;

        destinoLat = 0;
        destinoLng = 0;

        if (rutaActual != null) {

            rutaActual.remove();

            rutaActual = null;

        }

    }

    @Override
    protected void onDestroy() {
        detenerConsultaEstadoViaje();

        super.onDestroy();
    }

}