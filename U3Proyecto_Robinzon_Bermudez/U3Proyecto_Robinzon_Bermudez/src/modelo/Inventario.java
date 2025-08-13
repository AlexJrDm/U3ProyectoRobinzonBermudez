/**
 * Inventario principal usando lista enlazada propia
 * Gestiona colección de productos sin usar ArrayList
 */
package modelo;

public class Inventario {
    private ListaEnlazada<Producto> productos;

    public Inventario() {
        productos = new ListaEnlazada<>();
    }

    public boolean agregarProducto(Producto p) {
        productos.agregar(p);
        return true;
    }

    /**
     * Limpia completamente el inventario
     */
    public void limpiarTodo() {
        productos = new ListaEnlazada<>();
    }

    /**
     * Busca producto por nombre (case insensitive)
     * @return índice del producto o -1 si no existe
     */
    public int buscarPorNombre(String nombre) {
        Nodo<Producto> actual = productos.getCabeza();
        int idx = 0;
        while (actual != null) {
            if (actual.dato.getNombre().equalsIgnoreCase(nombre)) return idx;
            actual = actual.siguiente;
            idx++;
        }
        return -1;
    }

    /**
     * Busca producto por categoría
     */
    public int buscarPorCategoria(String categoria) {
        Nodo<Producto> actual = productos.getCabeza();
        int idx = 0;
        while (actual != null) {
            if (actual.dato.getCategoria().equalsIgnoreCase(categoria)) return idx;
            actual = actual.siguiente;
            idx++;
        }
        return -1;
    }

    public Producto getProducto(int idx) {
        return productos.obtener(idx);
    }

    // Edición básica de producto
    public void editarProducto(int idx, String nombre, double precio, int cantidad) {
        Producto p = productos.obtener(idx);
        if (p != null) {
            p.setNombre(nombre);
            p.setPrecio(precio);
            p.setCantidad(cantidad);
        }
    }

    /**
     * Edición completa incluyendo categoría
     */
    public void editarProductoCompleto(int idx, String nombre, double precio, int cantidad, String categoria) {
        Producto p = productos.obtener(idx);
        if (p != null) {
            p.setNombre(nombre);
            p.setPrecio(precio);
            p.setCantidad(cantidad);
            p.setCategoria(categoria);
        }
    }

    public void eliminarProducto(int idx) {
        productos.eliminar(idx);
    }

    /**
     * Convierte lista enlazada a array para compatibilidad con algoritmos
     */
    public Producto[] getCopiaProductos() {
        Producto[] arr = new Producto[productos.tamano()];
        Nodo<Producto> actual = productos.getCabeza();
        int i = 0;
        while (actual != null) {
            arr[i++] = actual.dato;
            actual = actual.siguiente;
        }
        return arr;
    }

    public int getCantidad() {
        return productos.tamano();
    }

    /**
     * Calcula valor total del inventario (precio * cantidad)
     */
    public double getValorTotalInventario() {
        double total = 0;
        Nodo<Producto> actual = productos.getCabeza();
        while (actual != null) {
            total += actual.dato.getPrecio() * actual.dato.getCantidad();
            actual = actual.siguiente;
        }
        return total;
    }

    /**
     * Suma total de unidades en stock
     */
    public int getStockTotal() {
        int total = 0;
        Nodo<Producto> actual = productos.getCabeza();
        while (actual != null) {
            total += actual.dato.getCantidad();
            actual = actual.siguiente;
        }
        return total;
    }

    /**
     * Filtra productos por categoría específica
     * @return Array con productos de la categoría
     */
    public Producto[] getProductosPorCategoria(String categoria) {
        // Contar productos de la categoría
        int count = 0;
        Nodo<Producto> actual = productos.getCabeza();
        while (actual != null) {
            if (actual.dato.getCategoria().equalsIgnoreCase(categoria)) {
                count++;
            }
            actual = actual.siguiente;
        }
        
        // Crear array del tamaño exacto
        Producto[] resultado = new Producto[count];
        actual = productos.getCabeza();
        int idx = 0;
        while (actual != null) {
            if (actual.dato.getCategoria().equalsIgnoreCase(categoria)) {
                resultado[idx++] = actual.dato;
            }
            actual = actual.siguiente;
        }
        
        return resultado;
    }
}