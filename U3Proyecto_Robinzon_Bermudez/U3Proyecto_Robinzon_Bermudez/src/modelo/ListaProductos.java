/**
 * Lista dinámica para productos usando array redimensionable
 */
package modelo;

public class ListaProductos {
    private Producto[] array;
    private int size;

    public ListaProductos() {
        array = new Producto[32];
        size = 0;
    }

    public void add(Producto p) {
        if (size == array.length) resize();
        array[size++] = p;
    }

    public Producto get(int i) {
        if (i < 0 || i >= size) return null;
        return array[i];
    }

    public void clear() { size = 0; }
    public int size() { return size; }

    /**
     * Elimina elemento por índice compactando array
     */
    public void removeAt(int i) {
        if (i < 0 || i >= size) return;
        for (int j = i; j < size - 1; ++j) array[j] = array[j + 1];
        array[--size] = null;
    }

    private void resize() {
        Producto[] nuevo = new Producto[array.length * 2];
        for (int i = 0; i < size; ++i) nuevo[i] = array[i];
        array = nuevo;
    }
}