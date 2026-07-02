package com.sergio.misfinanzas;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import database.DBHelper;
import model.Transaccion;

public class FormularioActivity extends AppCompatActivity {

    private EditText etConcepto, etMonto;
    private RadioButton rbIngreso, rbGasto;
    private Button btnGuardar;
    private DBHelper dbHelper;
    private int idTransaccion = -1; // -1 indica que es una nueva transacción

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        // Inicializar vistas
        etConcepto = findViewById(R.id.etConcepto);
        etMonto = findViewById(R.id.etMonto);
        rbIngreso = findViewById(R.id.rbIngreso);
        rbGasto = findViewById(R.id.rbGasto);
        btnGuardar = findViewById(R.id.btnGuardar);

        dbHelper = new DBHelper(this);

        // Verificar si estamos editando (recibimos un ID)
        if (getIntent().hasExtra("ID_TRANSACCION")) {
            idTransaccion = getIntent().getIntExtra("ID_TRANSACCION", -1);
            cargarDatosTransaccion();
        }

        btnGuardar.setOnClickListener(v -> guardarTransaccion());
    }

    private void cargarDatosTransaccion() {
        Transaccion t = dbHelper.obtenerTransaccionPorId(idTransaccion);
        if (t != null) {
            etConcepto.setText(t.getConcepto());
            etMonto.setText(String.valueOf(t.getMonto()));
            if (t.getTipo().equals(getString(R.string.ingreso))) {
                rbIngreso.setChecked(true);
            } else {
                rbGasto.setChecked(true);
            }
            btnGuardar.setText(R.string.actualizar);
        }
    }

    private void guardarTransaccion() {
        String concepto = etConcepto.getText().toString().trim();
        String montoStr = etMonto.getText().toString().trim();

        if (concepto.isEmpty() || montoStr.isEmpty()) {
            Toast.makeText(this, getString(R.string.campos_vacios), Toast.LENGTH_SHORT).show();
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(montoStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String tipo = rbIngreso.isChecked() ? getString(R.string.ingreso) : getString(R.string.gasto);

        boolean exito;
        if (idTransaccion == -1) {
            // Insertar nueva
            Transaccion nueva = new Transaccion(concepto, monto, tipo);
            exito = dbHelper.insertarTransaccion(nueva);
        } else {
            // Actualizar existente
            Transaccion editada = new Transaccion(idTransaccion, concepto, monto, tipo);
            exito = dbHelper.actualizarTransaccion(editada);
        }

        if (exito) {
            Toast.makeText(this, getString(R.string.guardado_exito), Toast.LENGTH_SHORT).show();
            finish(); // Volver a la pantalla anterior
        } else {
            Toast.makeText(this, getString(R.string.error_guardar), Toast.LENGTH_SHORT).show();
        }
    }
}