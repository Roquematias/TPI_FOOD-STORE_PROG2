package entities;

import enums.Estado;
import enums.FormaPago;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pedido extends Base implements Calculable {
    private LocalDate fecha = LocalDate.now();
    private Estado estado;
    private Double total = 0.0;
    private FormaPago formaPago;
    private Usuario usuario;
    private List<DetallePedido> detalles = new ArrayList<>();
    private Factura factura;

    public Pedido() { super(); }

    public void addDetallePedido(int cantidad, Producto producto) {
        DetallePedido detalle = new DetallePedido();
        detalle.setCantidad(cantidad);
        detalle.setProducto(producto);
        detalle.setSubtotal(producto.getPrecio() * cantidad);
        this.detalles.add(detalle);
        this.total = calcularTotal();
    }

    @Override
    public Double calcularTotal() {
        double sum = 0.0;
        for (DetallePedido det : detalles) {
            sum += det.getSubtotal();
        }
        return sum;
    }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    public FormaPago getFormaPago() { return formaPago; }
    public void setFormaPago(FormaPago formaPago) { this.formaPago = formaPago; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }
    public Factura getFactura() { return factura; }
    public void setFactura(Factura factura) { this.factura = factura; }

    @Override
    public String toString() {
        return "Pedido ID: " + getId() + " | Fecha: " + fecha + " | Cliente ID: " + (usuario != null ? usuario.getId() : "N/A") + " | Total: $" + total + " | Estado: " + estado + " | " + (factura != null ? factura.toString() : "Sin Factura");
    }
}