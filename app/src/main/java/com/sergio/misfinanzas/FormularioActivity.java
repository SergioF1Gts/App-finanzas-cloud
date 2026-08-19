package com.sergio.misfinanzas;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FormularioActivity extends AppCompatActivity {

    private TextInputLayout tilConcepto, tilMonto;
    private TextInputEditText etConcepto, etMonto;
    private RadioButton rbIngreso, rbGasto;
    private Button btnGuardar;

    private FirebaseFirestore db;
    private static final String COLECCION = "transacciones";
    private String idDocumento = null; // null = nueva; con valor = edición

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        tilConcepto = findViewById(R.id.tilConcepto);
        tilMonto = findViewById(R.id.tilMonto);
        etConcepto = findViewById(R.id.etConcepto);
        etMonto = findViewById(R.id.etMonto);
        rbIngreso = findViewById(R.id.rbIngreso);
        rbGasto = findViewById(R.id.rbGasto);
        btnGuardar = findViewById(R.id.btnGuardar);

        db = FirebaseFirestore.getInstance();

        if (getIntent().hasExtra("ID_DOCUMENTO")) {
            idDocumento = getIntent().getStringExtra("ID_DOCUMENTO");
            etConcepto.setText(getIntent().getStringExtra("CONCEPTO"));
            etMonto.setText(String.valueOf(getIntent().getDoubleExtra("MONTO", 0)));
            if (getString(R.string.ingreso).equals(getIntent().getStringExtra("TIPO"))) {
                rbIngreso.setChecked(true);
            } else {
                rbGasto.setChecked(true);
            }
            btnGuardar.setText(R.string.actualizar);
        }

        agregarValidacionesEnVivo();
        btnGuardar.setOnClickListener(v -> guardarTransaccion());
    }

    // El TextWatcher es como un corrector ortográfico: revisa cada
    // letra mientras escribes y avisa en el momento, sin esperar al clic en Guardar.
    private void agregarValidacionesEnVivo() {
        etConcepto.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (s.length() > 0 && s.length() < 3) {
                    tilConcepto.setError("El concepto es muy corto");
                } else {
                    tilConcepto.setError(null);
                }
            }
        });

        etMonto.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (s.length() == 0) {
                    tilMonto.setError(null);
                    return;
                }
                try {
                    double valor = Double.parseDouble(s.toString());
                    tilMonto.setError(valor <= 0 ? "El monto no puede ser $0" : null);
                } catch (NumberFormatException e) {
                    tilMonto.setError("Ingresa un número válido");
                }
            }
        });
    }

    private boolean esValido() {
        String concepto = etConcepto.getText() != null ? etConcepto.getText().toString().trim() : "";
        String montoTexto = etMonto.getText() != null ? etMonto.getText().toString().trim() : "";

        if (concepto.length() < 3) {
            tilConcepto.setError("Escribe un concepto de al menos 3 caracteres");
            return false;
        }

        double monto;
        try {
            monto = Double.parseDouble(montoTexto);
        } catch (NumberFormatException e) {
            tilMonto.setError("Ingresa un monto válido");
            return false;
        }

        if (monto <= 0) {
            tilMonto.setError("El monto debe ser mayor a $0");
            return false;
        }

        return true;
    }

    private void guardarTransaccion() {
        if (!esValido()) return;

        // Anti doble clic: apagamos el botón como un semáforo en rojo
        // hasta que Firestore confirme que ya terminó de guardar.
        btnGuardar.setEnabled(false);

        String concepto = etConcepto.getText().toString().trim();
        double monto = Double.parseDouble(etMonto.getText().toString().trim());
        String tipo = rbIngreso.isChecked() ? getString(R.string.ingreso) : getString(R.string.gasto);

        Map<String, Object> datos = new HashMap<>();
        datos.put("concepto", concepto);
        datos.put("monto", monto);
        datos.put("tipo", tipo);

        if (idDocumento == null) {
            // CREATE: Firestore genera el Document ID automáticamente
            db.collection(COLECCION)
                    .add(datos)
                    .addOnSuccessListener(docRef -> {
                        Toast.makeText(this, getString(R.string.guardado_exito), Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, getString(R.string.error_guardar), Toast.LENGTH_SHORT).show();
                    });
        } else {
            // UPDATE: apuntamos directo al Document ID, como escribir
            // sobre una hoja que ya existe en vez de crear una nueva.
            db.collection(COLECCION).document(idDocumento)
                    .update(datos)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, getString(R.string.guardado_exito), Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, getString(R.string.error_guardar), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}