package com.sergio.misfinanzas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

import adapter.TransaccionAdapter;
import model.Transaccion;

public class MainActivity extends AppCompatActivity implements TransaccionAdapter.OnItemClickListener {

    private RecyclerView recyclerViewTransacciones;
    private TextView tvListaVacia;
    private FloatingActionButton fabAgregar;

    // Ya NO usamos DBHelper aquí: la "bodega" ahora es Firestore
    private FirebaseFirestore db;
    private ListenerRegistration listenerRegistration; // nuestra "suscripción" en tiempo real
    private static final String COLECCION = "transacciones";

    private TransaccionAdapter adapter;
    private final List<Transaccion> listaTransacciones = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerViewTransacciones = findViewById(R.id.recyclerViewTransacciones);
        tvListaVacia = findViewById(R.id.tvListaVacia);
        fabAgregar = findViewById(R.id.fabAgregar);

        db = FirebaseFirestore.getInstance();

        recyclerViewTransacciones.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransaccionAdapter(listaTransacciones, this);
        recyclerViewTransacciones.setAdapter(adapter);

        fabAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormularioActivity.class);
            startActivity(intent);
        });
    }

    // onStart en vez de onResume: nos "suscribimos" al abrir la pantalla.
    // Ya no necesitamos recargar manualmente al volver del formulario:
    // el SnapshotListener se entera solo de cualquier cambio, desde cualquier teléfono.
    @Override
    protected void onStart() {
        super.onStart();
        escucharCambiosEnTiempoReal();
    }

    private void escucharCambiosEnTiempoReal() {
        listenerRegistration = db.collection(COLECCION)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        return; // Aquí podrías mostrar un Toast si quieres avisar del error
                    }

                    listaTransacciones.clear();
                    if (snapshots != null) {
                        snapshots.forEach(documento -> {
                            Transaccion t = documento.toObject(Transaccion.class); // mapeo automático (POJO)
                            t.setIdDocumento(documento.getId());
                            listaTransacciones.add(t);
                        });
                    }
                    adapter.notifyDataSetChanged();
                    actualizarVistaLista(listaTransacciones.isEmpty());
                });
    }

    private void actualizarVistaLista(boolean listaVacia) {
        if (listaVacia) {
            recyclerViewTransacciones.setVisibility(View.GONE);
            tvListaVacia.setVisibility(View.VISIBLE);
        } else {
            recyclerViewTransacciones.setVisibility(View.VISIBLE);
            tvListaVacia.setVisibility(View.GONE);
        }
    }

    // --- Implementación de la interfaz OnItemClickListener del Adapter ---

    @Override
    public void onItemClick(Transaccion transaccion) {
        Intent intent = new Intent(MainActivity.this, FormularioActivity.class);
        intent.putExtra("ID_DOCUMENTO", transaccion.getIdDocumento());
        intent.putExtra("CONCEPTO", transaccion.getConcepto());
        intent.putExtra("MONTO", transaccion.getMonto());
        intent.putExtra("TIPO", transaccion.getTipo());
        startActivity(intent);
    }

    @Override
    public void onItemLongClick(Transaccion transaccion) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar transacción")
                .setMessage("¿Seguro que deseas eliminar \"" + transaccion.getConcepto() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) ->
                        db.collection(COLECCION).document(transaccion.getIdDocumento()).delete())
                // No hace falta refrescar la lista a mano: el SnapshotListener lo hace solo
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // Como cortar la llamada cuando ya colgaste: si no cancelas la
    // suscripción, la app se queda "escuchando" a Firestore aunque
    // el usuario ya salió de la pantalla, gastando memoria y batería.
    @Override
    protected void onStop() {
        super.onStop();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}