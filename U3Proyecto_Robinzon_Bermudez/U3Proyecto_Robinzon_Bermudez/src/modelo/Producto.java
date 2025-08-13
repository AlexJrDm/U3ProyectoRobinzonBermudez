/**
 * Modelo principal de producto
 */
package modelo;

public class Producto {
    private String id;        // ID de MongoDB
    private String nombre;
    private double precio;
    private int cantidad;
    private String categoria;
    private String usuario;   // Propietario del producto

    // Constructor completo
    public Producto(String id, String nombre, double precio, int cantidad, String categoria, String usuario) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.categoria = categoria;
        this.usuario = usuario;
    }
    
    // Constructor sin ID (para nuevos productos)
    public Producto(String nombre, double precio, int cantidad, String categoria, String usuario) {
        this(null, nombre, precio, cantidad, categoria, usuario);
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getCantidad() { return cantidad; }
    public String getCategoria() { return categoria; }
    public String getUsuario() { return usuario; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    /**
     * Formato tabular para mostrar en consola
     */
    @Override
    public String toString() {
        return String.format("%-15s | %8.2f | %5d | %-12s", nombre, precio, cantidad, categoria);
    }
}