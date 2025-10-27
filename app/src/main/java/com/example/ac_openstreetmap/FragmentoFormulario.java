package com.example.ac_openstreetmap;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;

public class FragmentoFormulario extends Fragment {

    private EditText campoNombreLugar;
    private EditText campoBusquedaUbicacion;
    private Button botonRegistrar;
    private Button botonBuscar;
    private Button botonLimpiarTodos;
    private ListView listaResultados;
    private TextView textoTituloResultados;
    private TextView contadorMarcadores;
    private RecyclerView recyclerMarcadores;
    private LinearLayout mensajeVacio;

    private ListenerRegistroMarcador listenerRegistro;
    private List<ResultadoBusqueda> resultadosBusqueda = new ArrayList<>();
    private ArrayAdapter<String> adaptadorResultados;
    private List<Marcador> listaMarcadores = new ArrayList<>();
    private AdaptadorMarcadores adaptadorMarcadores;
    private GestorMarcadores gestorMarcadores;

    public static class ResultadoBusqueda {
        public String nombre;
        public String detalle;
        public GeoPoint ubicacion;

        public ResultadoBusqueda(String nombre, String detalle, GeoPoint ubicacion) {
            this.nombre = nombre;
            this.detalle = detalle;
            this.ubicacion = ubicacion;
        }
    }

    public interface ListenerRegistroMarcador {
        void alRegistrarMarcador(String nombreLugar);
        void alBuscarUbicacion(String consulta);
        void alSeleccionarResultado(GeoPoint ubicacion);
        void alIrAMarcador(GeoPoint ubicacion);
        void alEliminarMarcador(Marcador marcador);
        void alRestaurarMarcador(Marcador marcador);
        void alLimpiarTodosMarcadores();
    }

    public void establecerListener(ListenerRegistroMarcador listener) {
        this.listenerRegistro = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragmento_formulario, container, false);

        gestorMarcadores = new GestorMarcadores(requireContext());

        campoNombreLugar = vista.findViewById(R.id.campoNombreLugar);
        campoBusquedaUbicacion = vista.findViewById(R.id.campoBusquedaUbicacion);
        botonRegistrar = vista.findViewById(R.id.botonRegistrar);
        botonBuscar = vista.findViewById(R.id.botonBuscar);
        botonLimpiarTodos = vista.findViewById(R.id.botonLimpiarTodos);
        listaResultados = vista.findViewById(R.id.listaResultados);
        textoTituloResultados = vista.findViewById(R.id.textoTituloResultados);
        contadorMarcadores = vista.findViewById(R.id.contadorMarcadores);
        recyclerMarcadores = vista.findViewById(R.id.recyclerMarcadores);
        mensajeVacio = vista.findViewById(R.id.mensajeVacio);

        recyclerMarcadores.setLayoutManager(new LinearLayoutManager(getContext()));
        adaptadorMarcadores = new AdaptadorMarcadores(listaMarcadores, new AdaptadorMarcadores.OnMarcadorClickListener() {
            @Override
            public void onIrMarcador(Marcador marcador) {
                if (listenerRegistro != null) {
                    listenerRegistro.alIrAMarcador(marcador.getUbicacion());
                    Toast.makeText(getContext(), "Navegando a: " + marcador.getNombre(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onEliminarMarcador(Marcador marcador, int posicion) {
                listaMarcadores.remove(posicion);
                adaptadorMarcadores.notifyItemRemoved(posicion);
                actualizarContador();
                actualizarVisibilidadMensajeVacio();

                if (listenerRegistro != null) {
                    listenerRegistro.alEliminarMarcador(marcador);
                }

                guardarMarcadores();

                Toast.makeText(getContext(), "Marcador eliminado: " + marcador.getNombre(), Toast.LENGTH_SHORT).show();
            }
        });
        recyclerMarcadores.setAdapter(adaptadorMarcadores);

        adaptadorResultados = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_2, android.R.id.text1, new ArrayList<>()) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
                }

                TextView texto1 = convertView.findViewById(android.R.id.text1);
                TextView texto2 = convertView.findViewById(android.R.id.text2);

                if (position < resultadosBusqueda.size()) {
                    ResultadoBusqueda resultado = resultadosBusqueda.get(position);
                    texto1.setText(resultado.nombre);
                    texto2.setText(resultado.detalle);
                }

                return convertView;
            }
        };
        listaResultados.setAdapter(adaptadorResultados);

        listaResultados.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < resultadosBusqueda.size()) {
                    ResultadoBusqueda seleccionado = resultadosBusqueda.get(position);
                    if (listenerRegistro != null) {
                        listenerRegistro.alSeleccionarResultado(seleccionado.ubicacion);
                    }
                    Toast.makeText(getContext(), "Navegando a: " + seleccionado.nombre, Toast.LENGTH_SHORT).show();
                }
            }
        });

        botonBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String consulta = campoBusquedaUbicacion.getText().toString().trim();

                if (consulta.isEmpty()) {
                    Toast.makeText(getContext(), "Ingresa una ubicación para buscar", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (listenerRegistro != null) {
                    listenerRegistro.alBuscarUbicacion(consulta);
                }
            }
        });

        botonRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombreLugar = campoNombreLugar.getText().toString().trim();

                if (nombreLugar.isEmpty()) {
                    Toast.makeText(getContext(), "Por favor ingresa un nombre", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (listenerRegistro != null) {
                    listenerRegistro.alRegistrarMarcador(nombreLugar);
                    campoNombreLugar.setText("");
                }
            }
        });

        botonLimpiarTodos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!listaMarcadores.isEmpty()) {
                    if (listenerRegistro != null) {
                        listenerRegistro.alLimpiarTodosMarcadores();
                    }

                    listaMarcadores.clear();
                    adaptadorMarcadores.notifyDataSetChanged();
                    actualizarContador();
                    actualizarVisibilidadMensajeVacio();

                    gestorMarcadores.limpiarMarcadores();

                    Toast.makeText(getContext(), "Todos los marcadores han sido eliminados", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "No hay marcadores para eliminar", Toast.LENGTH_SHORT).show();
                }
            }
        });

        actualizarContador();
        actualizarVisibilidadMensajeVacio();

        return vista;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cargarMarcadoresGuardados();
    }

    public void mostrarResultados(List<ResultadoBusqueda> resultados) {
        resultadosBusqueda.clear();
        resultadosBusqueda.addAll(resultados);

        adaptadorResultados.clear();
        for (ResultadoBusqueda resultado : resultados) {
            adaptadorResultados.add(resultado.nombre);
        }
        adaptadorResultados.notifyDataSetChanged();

        if (resultados.isEmpty()) {
            listaResultados.setVisibility(View.GONE);
            textoTituloResultados.setVisibility(View.GONE);
            Toast.makeText(getContext(), "No se encontraron resultados", Toast.LENGTH_SHORT).show();
        } else {
            listaResultados.setVisibility(View.VISIBLE);
            textoTituloResultados.setVisibility(View.VISIBLE);
            Toast.makeText(getContext(), "Se encontraron " + resultados.size() + " resultados", Toast.LENGTH_SHORT).show();
        }
    }

    public void agregarMarcadorALista(Marcador marcador) {
        listaMarcadores.add(0, marcador);
        adaptadorMarcadores.notifyItemInserted(0);
        recyclerMarcadores.smoothScrollToPosition(0);
        actualizarContador();
        actualizarVisibilidadMensajeVacio();

        guardarMarcadores();
    }

    private void guardarMarcadores() {
        gestorMarcadores.guardarMarcadores(listaMarcadores);
    }

    private void cargarMarcadoresGuardados() {
        List<Marcador> marcadoresGuardados = gestorMarcadores.cargarMarcadores();

        if (!marcadoresGuardados.isEmpty() && listenerRegistro != null) {
            for (Marcador marcador : marcadoresGuardados) {
                listaMarcadores.add(marcador);
                listenerRegistro.alRestaurarMarcador(marcador);
            }
            adaptadorMarcadores.notifyDataSetChanged();
            actualizarContador();
            actualizarVisibilidadMensajeVacio();

            Toast.makeText(getContext(), "Se cargaron " + marcadoresGuardados.size() + " marcadores guardados", Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizarContador() {
        contadorMarcadores.setText(String.valueOf(listaMarcadores.size()));
    }

    private void actualizarVisibilidadMensajeVacio() {
        if (listaMarcadores.isEmpty()) {
            mensajeVacio.setVisibility(View.VISIBLE);
            recyclerMarcadores.setVisibility(View.GONE);
        } else {
            mensajeVacio.setVisibility(View.GONE);
            recyclerMarcadores.setVisibility(View.VISIBLE);
        }
    }

    public List<Marcador> obtenerListaMarcadores() {
        return listaMarcadores;
    }
}