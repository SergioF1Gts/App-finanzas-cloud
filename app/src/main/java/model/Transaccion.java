package model;

public class Transaccion {

    private String idDocumento; // Document ID de Firestore (nube)
    private int id;             // Se mantiene solo por compatibilidad con DBHelper/SQLite
    private String concepto;
    private double monto;
    private String tipo; // "Ingreso" o "Gasto"

    // Constructor vacío OBLIGATORIO: Firestore lo necesita para "armar"
    // el objeto Java automáticamente a partir de un documento.
    public Transaccion() {
    }

    // Constructor SIN id: lo usamos al INSERTAR (SQLite o Firestore le asignan el id/idDocumento solos)
    public Transaccion(String concepto, double monto, String tipo) {
        this.concepto = concepto;
        this.monto = monto;
        this.tipo = tipo;
    }

    // Constructor CON id numérico: se mantiene por compatibilidad con DBHelper (SQLite)
    public Transaccion(int id, String concepto, double monto, String tipo) {
        this.id = id;
        this.concepto = concepto;
        this.monto = monto;
        this.tipo = tipo;
    }

    public String getIdDocumento() {
        return idDocumento;
    }

    public void setIdDocumento(String idDocumento) {
        this.idDocumento = idDocumento;
    }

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