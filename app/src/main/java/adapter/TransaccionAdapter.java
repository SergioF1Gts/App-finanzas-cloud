package adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import com.sergio.misfinanzas.R;

import model.Transaccion;

public class TransaccionAdapter extends RecyclerView.Adapter<TransaccionAdapter.TransaccionViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Transaccion transaccion);
        void onItemLongClick(Transaccion transaccion);
    }

    private final List<Transaccion> listaTransacciones;
    private final OnItemClickListener listener;

    public TransaccionAdapter(List<Transaccion> listaTransacciones, OnItemClickListener listener) {
        this.listaTransacciones = listaTransacciones;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransaccionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaccion, parent, false);
        return new TransaccionViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull TransaccionViewHolder holder, int position) {
        Transaccion transaccion = listaTransacciones.get(position);

        holder.tvConcepto.setText(transaccion.getConcepto());
        holder.tvTipo.setText(transaccion.getTipo());

        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        holder.tvMonto.setText(formatoMoneda.format(transaccion.getMonto()));

        boolean esIngreso = transaccion.getTipo().equalsIgnoreCase("Ingreso");
        int color = Color.parseColor(esIngreso ? "#4CAF50" : "#F44336");

        holder.viewIndicadorTipo.setBackgroundColor(color);
        holder.tvMonto.setTextColor(color);
        holder.imgIcono.setImageResource(esIngreso ? R.drawable.ic_ingreso : R.drawable.ic_gasto);
        holder.imgIcono.setColorFilter(color);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(transaccion));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(transaccion);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaTransacciones.size();
    }

    static class TransaccionViewHolder extends RecyclerView.ViewHolder {
        TextView tvConcepto, tvTipo, tvMonto;
        View viewIndicadorTipo;
        ImageView imgIcono;

        public TransaccionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvConcepto = itemView.findViewById(R.id.tvConcepto);
            tvTipo = itemView.findViewById(R.id.tvTipo);
            tvMonto = itemView.findViewById(R.id.tvMonto);
            viewIndicadorTipo = itemView.findViewById(R.id.viewIndicadorTipo);
            imgIcono = itemView.findViewById(R.id.imgIcono);
        }
    }
}