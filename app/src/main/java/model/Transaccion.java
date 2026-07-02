package model;

public class Transaccion {

    private int id;
    private String concepto;
    private double monto;
    private String tipo; // Guardaremos "Ingreso" o "Gasto" como texto

    // Constructor vacío (útil en algunos casos, por ejemplo formularios nuevos)
    public Transaccion() {
    }

    // Constructor SIN id: lo usamos cuando vamos a INSERTAR un registro nuevo,
    // porque el id lo genera SQLite automáticamente (autoincremental)
    public Transaccion(String concepto, double monto, String tipo) {
        this.concepto = concepto;
        this.monto = monto;
        this.tipo = tipo;
    }

    // Constructor CON id: lo usamos cuando LEEMOS un registro que ya existe en la BD
    public Transaccion(int id, String concepto, double monto, String tipo) {
        this.id = id;
        this.concepto = concepto;
        this.monto = monto;
        this.tipo = tipo;
    }

    // --- Getters y Setters ---
    // Son necesarios porque los atributos son 'private'.
    // El Adapter y las Activities van a usar estos métodos para leer/escribir los datos.

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}