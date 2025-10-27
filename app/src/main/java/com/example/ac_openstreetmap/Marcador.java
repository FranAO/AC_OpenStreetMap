package com.example.ac_openstreetmap;

import org.osmdroid.util.GeoPoint;

public class Marcador {
    private String nombre;
    private GeoPoint ubicacion;
    private long timestamp;

    public Marcador(String nombre, GeoPoint ubicacion) {
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.timestamp = System.currentTimeMillis();
    }

    public String getNombre() {
        return nombre;
    }

    public GeoPoint getUbicacion() {
        return ubicacion;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getCoordenadas() {
        return String.format("Lat: %.4f, Lon: %.4f",
                ubicacion.getLatitude(),
                ubicacion.getLongitude());
    }
}