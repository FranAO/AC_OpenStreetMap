package com.example.ac_openstreetmap;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.osmdroid.util.GeoPoint;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class GestorMarcadores {
    private static final String PREFS_NAME = "MarcadoresPrefs";
    private static final String KEY_MARCADORES = "marcadores_guardados";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public GestorMarcadores(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Guardar lista de marcadores
    public void guardarMarcadores(List<Marcador> marcadores) {
        List<MarcadorSerializable> marcadoresSerializables = new ArrayList<>();

        for (Marcador marcador : marcadores) {
            MarcadorSerializable ms = new MarcadorSerializable();
            ms.nombre = marcador.getNombre();
            ms.latitud = marcador.getUbicacion().getLatitude();
            ms.longitud = marcador.getUbicacion().getLongitude();
            ms.timestamp = marcador.getTimestamp();
            marcadoresSerializables.add(ms);
        }

        String json = gson.toJson(marcadoresSerializables);
        sharedPreferences.edit().putString(KEY_MARCADORES, json).apply();
    }

    // Cargar lista de marcadores
    public List<Marcador> cargarMarcadores() {
        String json = sharedPreferences.getString(KEY_MARCADORES, null);
        List<Marcador> marcadores = new ArrayList<>();

        if (json != null) {
            Type type = new TypeToken<List<MarcadorSerializable>>(){}.getType();
            List<MarcadorSerializable> marcadoresSerializables = gson.fromJson(json, type);

            for (MarcadorSerializable ms : marcadoresSerializables) {
                GeoPoint ubicacion = new GeoPoint(ms.latitud, ms.longitud);
                Marcador marcador = new Marcador(ms.nombre, ubicacion);
                marcadores.add(marcador);
            }
        }

        return marcadores;
    }

    // Limpiar todos los marcadores guardados
    public void limpiarMarcadores() {
        sharedPreferences.edit().remove(KEY_MARCADORES).apply();
    }

    // Clase interna para serialización
    private static class MarcadorSerializable {
        String nombre;
        double latitud;
        double longitud;
        long timestamp;
    }
}