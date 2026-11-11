package pe.udh.gestionestudio.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Tarea;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private List<Tarea> listaTareas;
    private OnTareaClickListener listener;
    public interface OnTareaClickListener {
        void onTareaClick(Tarea tarea);
    }
    public TareaAdapter(List<Tarea> listaTareas,
                        OnTareaClickListener listener) {

        this.listaTareas = listaTareas;
        this.listener = listener;
    }
    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tarea, parent, false);

        return new TareaViewHolder(vista);
    }
    @Override
    public void onBindViewHolder(
            @NonNull TareaViewHolder holder, int position) {

        Tarea tarea = listaTareas.get(position);

        holder.tvTituloTarea.setText(tarea.getTitulo());

        holder.tvAsignatura.setText(
                "Asignatura: " + tarea.getAsignatura()
        );

        holder.tvFechaTarea.setText(
                "Fecha límite: " + tarea.getFechaLimite()
        );

        holder.tvPrioridad.setText(
                "Prioridad: " + tarea.getPrioridad()
        );

        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {
                listener.onTareaClick(tarea);
            }

        });
    }
    @Override
    public int getItemCount() {
        return listaTareas.size();
    }
    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTituloTarea;
        TextView tvAsignatura;
        TextView tvFechaTarea;
        TextView tvPrioridad;
        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTituloTarea = itemView.findViewById(R.id.tvTituloTarea);
            tvAsignatura = itemView.findViewById(R.id.tvAsignatura);
            tvFechaTarea = itemView.findViewById(R.id.tvFechaTarea);
            tvPrioridad = itemView.findViewById(R.id.tvPrioridad);
        }
    }
}
