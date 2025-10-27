package com.example.ac_openstreetmap;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FragmentoMapa extends Fragment {

    private MapView vistaDelMapa;
    private GeoPoint ubicacionSeleccionada;
    private String nombreLugarPendiente;
    private boolean esperandoUbicacion = false;

    private Map<String, Marker> mapaMarcadores = new HashMap<>();
    private List<Marcador> marcadoresPendientes = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragmento_mapa, container, false);

        Configuration.getInstance().setUserAgentValue(requireContext().getPackageName());

        vistaDelMapa = vista.findViewById(R.id.vistaDelMapa);
        vistaDelMapa.setTileSource(TileSourceFactory.MAPNIK);
        vistaDelMapa.setMultiTouchControls(true);

        GeoPoint puntoInicial = new GeoPoint(-16.5000, -68.1500);
        vistaDelMapa.getController().setZoom(15.0);
        vistaDelMapa.getController().setCenter(puntoInicial);

        MapEventsReceiver receptorEventosMapa = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint puntoClickeado) {
                if (esperandoUbicacion && nombreLugarPendiente != null) {
                    ubicacionSeleccionada = puntoClickeado;
                    colocarMarcadorEnMapa(nombreLugarPendiente, ubicacionSeleccionada);
                    esperandoUbicacion = false;
                    nombreLugarPendiente = null;
                } else {
                    Toast.makeText(getContext(), "Primero activa el modo marcador desde el formulario", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        };

        MapEventsOverlay overlayEventosMapa = new MapEventsOverlay(receptorEventosMapa);
        vistaDelMapa.getOverlays().add(0, overlayEventosMapa);

        procesarMarcadoresPendientes();

        return vista;
    }

    public void agregarMarcador(String nombreLugar) {
        nombreLugarPendiente = nombreLugar;
        esperandoUbicacion = true;
        Toast.makeText(getContext(), "✓ Modo marcador activado. Toca en el mapa: " + nombreLugar, Toast.LENGTH_LONG).show();
    }

    public void buscarUbicacion(String consulta) {
        new BuscarUbicacionTask().execute(consulta);
    }

    public void navegarAUbicacion(GeoPoint ubicacion) {
        vistaDelMapa.getController().animateTo(ubicacion);
        vistaDelMapa.getController().setZoom(16.0);
    }

    private void colocarMarcadorEnMapa(String nombreLugar, GeoPoint ubicacion) {
        Marker nuevoMarcador = new Marker(vistaDelMapa);
        nuevoMarcador.setPosition(ubicacion);
        nuevoMarcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        nuevoMarcador.setTitle(nombreLugar);
        nuevoMarcador.setSnippet("Lugar registrado: " + nombreLugar);

        Drawable iconoMarcador = ContextCompat.getDrawable(requireContext(), R.drawable.marcador);
        if (iconoMarcador != null) {
            Drawable iconoRedimensionado = redimensionarIcono(iconoMarcador, 64, 64);
            nuevoMarcador.setIcon(iconoRedimensionado);
        }

        vistaDelMapa.getOverlays().add(nuevoMarcador);
        vistaDelMapa.invalidate();

        Marcador marcador = new Marcador(nombreLugar, ubicacion);

        String claveMarcador = generarClaveMarcador(marcador);
        mapaMarcadores.put(claveMarcador, nuevoMarcador);

        if (getActivity() != null && getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.agregarMarcadorALista(marcador);
        }

        Toast.makeText(getContext(), "✓ Marcador guardado: " + nombreLugar, Toast.LENGTH_SHORT).show();
    }

    public void restaurarMarcador(Marcador marcador) {
        if (vistaDelMapa == null) {
            marcadoresPendientes.add(marcador);
        } else {
            dibujarMarcadorRestaurado(marcador);
        }
    }

    private void dibujarMarcadorRestaurado(Marcador marcador) {
        if (vistaDelMapa == null) return;

        Marker nuevoMarcador = new Marker(vistaDelMapa);
        nuevoMarcador.setPosition(marcador.getUbicacion());
        nuevoMarcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        nuevoMarcador.setTitle(marcador.getNombre());
        nuevoMarcador.setSnippet("Lugar registrado: " + marcador.getNombre());

        Drawable iconoMarcador = ContextCompat.getDrawable(requireContext(), R.drawable.marcador);
        if (iconoMarcador != null) {
            Drawable iconoRedimensionado = redimensionarIcono(iconoMarcador, 64, 64);
            nuevoMarcador.setIcon(iconoRedimensionado);
        }

        vistaDelMapa.getOverlays().add(nuevoMarcador);
        vistaDelMapa.invalidate();

        String claveMarcador = generarClaveMarcador(marcador);
        mapaMarcadores.put(claveMarcador, nuevoMarcador);
    }

    private void procesarMarcadoresPendientes() {
        if (vistaDelMapa == null || marcadoresPendientes.isEmpty()) {
            return;
        }

        for (Marcador marcador : marcadoresPendientes) {
            dibujarMarcadorRestaurado(marcador);
        }
        marcadoresPendientes.clear();
    }

    public void eliminarMarcadorDelMapa(Marcador marcador) {
        String claveMarcador = generarClaveMarcador(marcador);
        Marker markerEnMapa = mapaMarcadores.get(claveMarcador);

        if (markerEnMapa != null) {
            vistaDelMapa.getOverlays().remove(markerEnMapa);
            vistaDelMapa.invalidate();
            mapaMarcadores.remove(claveMarcador);
        }
    }

    public void limpiarTodosMarcadores() {
        for (Marker marker : mapaMarcadores.values()) {
            vistaDelMapa.getOverlays().remove(marker);
        }
        mapaMarcadores.clear();
        vistaDelMapa.invalidate();
    }

    private String generarClaveMarcador(Marcador marcador) {
        return String.format("%.6f_%.6f",
                marcador.getUbicacion().getLatitude(),
                marcador.getUbicacion().getLongitude());
    }

    private Drawable redimensionarIcono(Drawable drawable, int anchoDeseado, int altoDeseado) {
        Bitmap bitmap = Bitmap.createBitmap(anchoDeseado, altoDeseado, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return new BitmapDrawable(getResources(), bitmap);
    }

    private class BuscarUbicacionTask extends AsyncTask<String, Void, List<FragmentoFormulario.ResultadoBusqueda>> {
        private String mensajeError = null;

        @Override
        protected List<FragmentoFormulario.ResultadoBusqueda> doInBackground(String... params) {
            String consulta = params[0];
            List<FragmentoFormulario.ResultadoBusqueda> resultados = new ArrayList<>();

            try {
                String urlConsulta = "https://nominatim.openstreetmap.org/search?q=" +
                        URLEncoder.encode(consulta, "UTF-8") +
                        "&format=json&limit=10";

                URL url = new URL(urlConsulta);
                HttpURLConnection conexion = (HttpURLConnection) url.openConnection();
                conexion.setRequestMethod("GET");
                conexion.setRequestProperty("User-Agent", requireContext().getPackageName());

                BufferedReader lector = new BufferedReader(new InputStreamReader(conexion.getInputStream()));
                StringBuilder respuesta = new StringBuilder();
                String linea;

                while ((linea = lector.readLine()) != null) {
                    respuesta.append(linea);
                }
                lector.close();

                JSONArray arrayResultados = new JSONArray(respuesta.toString());

                for (int i = 0; i < arrayResultados.length(); i++) {
                    JSONObject resultado = arrayResultados.getJSONObject(i);
                    double latitud = resultado.getDouble("lat");
                    double longitud = resultado.getDouble("lon");
                    String nombreCompleto = resultado.getString("display_name");

                    String[] partes = nombreCompleto.split(",", 2);
                    String nombre = partes[0].trim();
                    String detalle = partes.length > 1 ? partes[1].trim() : "";

                    GeoPoint ubicacion = new GeoPoint(latitud, longitud);
                    resultados.add(new FragmentoFormulario.ResultadoBusqueda(nombre, detalle, ubicacion));
                }

                if (resultados.isEmpty()) {
                    mensajeError = "No se encontraron resultados para: " + consulta;
                }

            } catch (Exception e) {
                e.printStackTrace();
                mensajeError = "Error al buscar: " + e.getMessage();
            }
            return resultados;
        }

        @Override
        protected void onPostExecute(List<FragmentoFormulario.ResultadoBusqueda> resultados) {
            if (getActivity() != null && getActivity() instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) getActivity();
                mainActivity.mostrarResultadosBusqueda(resultados);

                if (mensajeError != null) {
                    Toast.makeText(getContext(), mensajeError, Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (vistaDelMapa != null) {
            vistaDelMapa.onResume();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (vistaDelMapa != null) {
            vistaDelMapa.onPause();
        }
    }
}