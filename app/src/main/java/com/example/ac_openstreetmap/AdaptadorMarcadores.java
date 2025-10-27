package com.example.ac_openstreetmap;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdaptadorMarcadores extends RecyclerView.Adapter<AdaptadorMarcadores.MarcadorViewHolder> {

    private List<Marcador> listaMarcadores;
    private OnMarcadorClickListener listener;

    public interface OnMarcadorClickListener {
        void onIrMarcador(Marcador marcador);
        void onEliminarMarcador(Marcador marcador, int posicion);
    }

    public AdaptadorMarcadores(List<Marcador> listaMarcadores, OnMarcadorClickListener listener) {
        this.listaMarcadores = listaMarcadores;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MarcadorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_marcador, parent, false);
        return new MarcadorViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull MarcadorViewHolder holder, int position) {
        Marcador marcador = listaMarcadores.get(position);
        holder.textoNombre.setText(marcador.getNombre());
        holder.textoCoordenadas.setText(marcador.getCoordenadas());

        holder.botonIr.setOnClickListener(v -> {
            if (listener != null) {
                listener.onIrMarcador(marcador);
            }
        });

        holder.botonEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminarMarcador(marcador, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaMarcadores.size();
    }

    static class MarcadorViewHolder extends RecyclerView.ViewHolder {
        TextView textoNombre;
        TextView textoCoordenadas;
        ImageButton botonIr;
        ImageButton botonEliminar;

        public MarcadorViewHolder(@NonNull View itemView) {
            super(itemView);
            textoNombre = itemView.findViewById(R.id.textoNombreMarcador);
            textoCoordenadas = itemView.findViewById(R.id.textoCoordenadas);
            botonIr = itemView.findViewById(R.id.botonIrMarcador);
            botonEliminar = itemView.findViewById(R.id.botonEliminarMarcador);
        }
    }
}