package com.example.ac_openstreetmap;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import org.osmdroid.util.GeoPoint;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FragmentoFormulario fragmentoFormulario;
    private FragmentoMapa fragmentoMapa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fragmentoFormulario = new FragmentoFormulario();
        fragmentoMapa = new FragmentoMapa();

        FragmentTransaction transaccion = getSupportFragmentManager().beginTransaction();
        transaccion.replace(R.id.contenedorFormulario, fragmentoFormulario);
        transaccion.replace(R.id.contenedorMapa, fragmentoMapa);
        transaccion.commit();

        fragmentoFormulario.establecerListener(new FragmentoFormulario.ListenerRegistroMarcador() {
            @Override
            public void alRegistrarMarcador(String nombreLugar) {
                fragmentoMapa.agregarMarcador(nombreLugar);
            }

            @Override
            public void alBuscarUbicacion(String consulta) {
                fragmentoMapa.buscarUbicacion(consulta);
            }

            @Override
            public void alSeleccionarResultado(GeoPoint ubicacion) {
                fragmentoMapa.navegarAUbicacion(ubicacion);
            }

            @Override
            public void alIrAMarcador(GeoPoint ubicacion) {
                fragmentoMapa.navegarAUbicacion(ubicacion);
            }

            @Override
            public void alEliminarMarcador(Marcador marcador) {
                fragmentoMapa.eliminarMarcadorDelMapa(marcador);
            }

            @Override
            public void alRestaurarMarcador(Marcador marcador) {
                fragmentoMapa.restaurarMarcador(marcador);
            }

            @Override
            public void alLimpiarTodosMarcadores() {
                fragmentoMapa.limpiarTodosMarcadores();
            }
        });
    }

    public void mostrarResultadosBusqueda(List<FragmentoFormulario.ResultadoBusqueda> resultados) {
        if (fragmentoFormulario != null) {
            fragmentoFormulario.mostrarResultados(resultados);
        }
    }

    public void agregarMarcadorALista(Marcador marcador) {
        if (fragmentoFormulario != null) {
            fragmentoFormulario.agregarMarcadorALista(marcador);
        }
    }
}