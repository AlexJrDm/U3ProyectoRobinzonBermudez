/**
 * Lista dinámica para historial usando array redimensionable
 */
package modelo;

public class ListaHistorial {
    private OperacionHistorial[] array;
    private int size;

    public ListaHistorial() {
        array = new OperacionHistorial[32];
        size = 0;
    }

    public void add(OperacionHistorial h) {
        if (size == array.length) resize();
        array[size++] = h;
    }

    public OperacionHistorial get(int i) {
        if (i < 0 || i >= size) return null;
        return array[i];
    }

    public void clear() { size = 0; }
    public int size() { return size; }

    // Redimensiona array cuando se llena
    private void resize() {
        OperacionHistorial[] nuevo = new OperacionHistorial[array.length * 2];
        for (int i = 0; i < size; ++i) nuevo[i] = array[i];
        array = nuevo;
    }
}