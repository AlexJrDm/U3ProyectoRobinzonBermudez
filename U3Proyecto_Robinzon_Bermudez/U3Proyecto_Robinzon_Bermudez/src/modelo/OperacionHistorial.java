/**
 * Registro de operación en historial
 */
package modelo;
import java.util.Date;

public class OperacionHistorial {
    private String usuario;
    private String operacion;      // ALTA, BAJA, MODIFICACION, etc.
    private String nombreProducto;
    private String categoria;
    private int cantidad;
    private double precio;
    private Date fecha;

    public OperacionHistorial(String usuario, String operacion, String nombreProducto, 
                             String categoria, int cantidad, double precio, Date fecha) {
        this.usuario = usuario;
        this.operacion = operacion;
        this.nombreProducto = nombreProducto;
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.precio = precio;
        this.fecha = fecha;
    }

    // Getters
    public String getUsuario() { return usuario; }
    public String getOperacion() { return operacion; }
    public String getNombreProducto() { return nombreProducto; }
    public String getCategoria() { return categoria; }
    public int getCantidad() { return cantidad; }
    public double getPrecio() { return precio; }
    public Date getFecha() { return fecha; }

    /**
     * Formato legible para mostrar en historial
     */
    @Override
    public String toString() {
        return String.format("[%1$tF %1$tR] %2$s - %3$s (%4$s) x%5$d $%6$.2f",
                fecha, operacion, nombreProducto, categoria, cantidad, precio);
    }
}