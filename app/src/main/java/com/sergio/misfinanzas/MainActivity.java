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

import java.util.List;

import adapter.TransaccionAdapter;
import database.DBHelper;
import model.Transaccion;

public class MainActivity extends AppCompatActivity implements TransaccionAdapter.OnItemClickListener {

    private RecyclerView recyclerViewTransacciones;
    private TextView tvListaVacia;
    private FloatingActionButton fabAgregar;

    private DBHelper dbHelper;
    private TransaccionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar vistas
        recyclerViewTransacciones = findViewById(R.id.recyclerViewTransacciones);
        tvListaVacia = findViewById(R.id.tvListaVacia);
        fabAgregar = findViewById(R.id.fabAgregar);

        dbHelper = new DBHelper(this);

        // Configurar RecyclerView
        recyclerViewTransacciones.setLayoutManager(new LinearLayoutManager(this));

        // Creamos el Adapter con una lista vacía inicial; se llena de verdad en cargarTransacciones()
        adapter = new TransaccionAdapter(dbHelper.obtenerTodasLasTransacciones(), this);
        recyclerViewTransacciones.setAdapter(adapter);

        // Click en el botón "+": abrir el formulario en modo "nueva transacción"
        fabAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormularioActivity.class);
            startActivity(intent);
        });

        actualizarVistaLista();
    }

    // onResume se ejecuta cada vez que esta pantalla vuelve a estar visible,
    // por ejemplo al volver desde FormularioActivity después de guardar.
    // Así garantizamos que la lista se actualice en tiempo real (criterio de evaluación).
    @Override
    protected void onResume() {
        super.onResume();
        cargarTransacciones();
    }

    private void cargarTransacciones() {
        List<Transaccion> lista = dbHelper.obtenerTodasLasTransacciones();
        adapter.actualizarLista(lista);
        actualizarVistaLista(lista.isEmpty());
    }

    // Sobrecarga sin parámetro, para el primer llamado en onCreate
    private void actualizarVistaLista() {
        actualizarVistaLista(dbHelper.obtenerTodasLasTransacciones().isEmpty());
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

    // Click normal en un ítem -> abrir el formulario en modo "editar"
    @Override
    public void onItemClick(Transaccion transaccion) {
        Intent intent = new Intent(MainActivity.this, FormularioActivity.class);
        intent.putExtra("ID_TRANSACCION", transaccion.getId());
        startActivity(intent);
    }

    // Click largo en un ítem -> confirmar y eliminar
    @Override
    public void onItemLongClick(Transaccion transaccion) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar transacción")
                .setMessage("¿Seguro que deseas eliminar \"" + transaccion.getConcepto() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    boolean exito = dbHelper.eliminarTransaccion(transaccion.getId());
                    if (exito) {
                        cargarTransacciones();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}