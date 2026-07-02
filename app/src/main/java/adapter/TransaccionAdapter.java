package adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import com.sergio.misfinanzas.R;

import model.Transaccion;

public class TransaccionAdapter extends RecyclerView.Adapter<TransaccionAdapter.TransaccionViewHolder> {

    // Interfaz para "avisarle" a la Activity cuando el usuario toca o mantiene presionado un ítem.
    // Así el Adapter no necesita saber NADA de SQLite ni de Activities: solo notifica el evento.
    public interface OnItemClickListener {
        void onItemClick(Transaccion transaccion);       // click normal -> editar
        void onItemLongClick(Transaccion transaccion);    // click largo -> eliminar
    }

    private List<Transaccion> listaTransacciones;
    private final OnItemClickListener listener;

    public TransaccionAdapter(List<Transaccion> listaTransacciones, OnItemClickListener listener) {
        this.listaTransacciones = listaTransacciones;
        this.listener = listener;
    }

    // Permite reemplazar toda la lista cuando se recarguen los datos desde SQLite
    public void actualizarLista(List<Transaccion> nuevaLista) {
        this.listaTransacciones = nuevaLista;
        notifyDataSetChanged(); // le dice al RecyclerView "vuelve a dibujar todo"
    }

    // 1. Se llama una vez por cada nueva fila que se necesita crear (no por cada dato)
    @NonNull
    @Override
    public TransaccionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaccion, parent, false);
        return new TransaccionViewHolder(vista);
    }

    // 2. Se llama cada vez que una fila (reciclada o nueva) necesita mostrar datos de una posición
    @Override
    public void onBindViewHolder(@NonNull TransaccionViewHolder holder, int position) {
        Transaccion transaccion = listaTransacciones.get(position);

        holder.tvConcepto.setText(transaccion.getConcepto());
        holder.tvTipo.setText(transaccion.getTipo());

        // Formatear monto como Peso Colombiano (COP)
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        holder.tvMonto.setText(formatoMoneda.format(transaccion.getMonto()));

        // Indicador visual: verde para Ingreso, rojo para Gasto
        boolean esIngreso = transaccion.getTipo().equalsIgnoreCase("Ingreso");
        if (esIngreso) {
            holder.viewIndicadorTipo.setBackgroundColor(Color.parseColor("#4CAF50")); // verde
            holder.tvMonto.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            holder.viewIndicadorTipo.setBackgroundColor(Color.parseColor("#F44336")); // rojo
            holder.tvMonto.setTextColor(Color.parseColor("#F44336"));
        }

        // Eventos de click, delegados a quien use el Adapter (MainActivity)
        holder.itemView.setOnClickListener(v -> listener.onItemClick(transaccion));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(transaccion);
            return true; // true = "consumido", evita que también dispare el click normal
        });
    }

    // 3. Le dice al RecyclerView cuántos elementos hay en total
    @Override
    public int getItemCount() {
        return listaTransacciones.size();
    }

    // El ViewHolder "cachea" las referencias a las vistas de UNA fila,
    // para no llamar findViewById() repetidamente (por eso optimiza el reciclaje).
    static class TransaccionViewHolder extends RecyclerView.ViewHolder {
        TextView tvConcepto, tvTipo, tvMonto;
        View viewIndicadorTipo;

        public TransaccionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvConcepto = itemView.findViewById(R.id.tvConcepto);
            tvTipo = itemView.findViewById(R.id.tvTipo);
            tvMonto = itemView.findViewById(R.id.tvMonto);
            viewIndicadorTipo = itemView.findViewById(R.id.viewIndicadorTipo);
        }
    }
}