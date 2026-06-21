package entities;

import java.time.LocalDate;

public class Factura extends Base {
    private String nroComprobante;
    private LocalDate fechaEmision;

    public Factura() {
        super();
    }

    public String getNroComprobante() { return nroComprobante; }
    public void setNroComprobante(String nroComprobante) { this.nroComprobante = nroComprobante; }

    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }

    @Override
    public String toString() {
        return "Factura Nro: " + nroComprobante + " | Emitida: " + fechaEmision;
    }
}