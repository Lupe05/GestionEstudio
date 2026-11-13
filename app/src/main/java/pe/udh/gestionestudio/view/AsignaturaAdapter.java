package pe.udh.gestionestudio.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Asignatura;

public class AsignaturaAdapter extends RecyclerView.Adapter<AsignaturaAdapter.AsignaturaViewHolder> {

    private ArrayList<Asignatura> listaAsignaturas;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Asignatura asignatura);
    }

    public AsignaturaAdapter(
            ArrayList<Asignatura> listaAsignaturas,
            OnItemClickListener listener
    ) {
        this.listaAsignaturas = listaAsignaturas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AsignaturaViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_asignatura, parent, false);

        return new AsignaturaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(
            @NonNull AsignaturaViewHolder holder,
            int position
    ) {
        Asignatura asignatura = listaAsignaturas.get(position);

        holder.tvNombre.setText(asignatura.getNombre());
        holder.tvTipo.setText(asignatura.getTipo());
        holder.tvFecha.setText(asignatura.getFechaCreacion());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(asignatura);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaAsignaturas.size();
    }

    public static class AsignaturaViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre;
        TextView tvTipo;
        TextView tvFecha;

        public AsignaturaViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNombre = itemView.findViewById(R.id.tvNombreAsignatura);
            tvTipo = itemView.findViewById(R.id.tvTipoAsignatura);
            tvFecha = itemView.findViewById(R.id.tvFechaAsignatura);
        }
    }
}
