/**
 * Algoritmo voraz para selección de productos en promoción
 * Sin usar ArrayList ni Arrays.sort - implementación propia
 */
package algoritmo;
import modelo.Producto;
import modelo.ListaProductos;

public class SeleccionVorazPromocion {
    
    /**
     * Selecciona productos que maximicen cantidad dentro del presupuesto
     * @param arr Array de productos disponibles
     * @param presupuesto Límite de presupuesto
     * @return Array con productos seleccionados
     */
    public Producto[] seleccionarProductos(Producto[] arr, double presupuesto) {
        // Crear copia para no modificar original
        Producto[] copia = new Producto[arr.length];
        for (int i = 0; i < arr.length; i++) {
            copia[i] = arr[i];
        }
        
        // Ordenar por precio (menor a mayor) usando QuickSort propio
        quickSortPorPrecio(copia, 0, copia.length - 1);
        
        // Algoritmo voraz: seleccionar productos más baratos primero
        ListaProductos seleccionados = new ListaProductos();
        double total = 0;
        
        for (Producto p : copia) {
            if (total + p.getPrecio() <= presupuesto) {
                seleccionados.add(p);
                total += p.getPrecio();
            }
        }
        
        // Convertir a array
        Producto[] resultado = new Producto[seleccionados.size()];
        for (int i = 0; i < seleccionados.size(); i++) {
            resultado[i] = seleccionados.get(i);
        }
        
        return resultado;
    }
    
    // QuickSort implementación propia para ordenar por precio
    private void quickSortPorPrecio(Producto[] arr, int bajo, int alto) {
        if (bajo < alto) {
            int pi = particion(arr, bajo, alto);
            quickSortPorPrecio(arr, bajo, pi - 1);
            quickSortPorPrecio(arr, pi + 1, alto);
        }
    }
    
    // Partición para QuickSort usando precio como criterio
    private int particion(Producto[] arr, int bajo, int alto) {
        double pivot = arr[alto].getPrecio();
        int i = bajo - 1;
        
        for (int j = bajo; j < alto; j++) {
            if (arr[j].getPrecio() <= pivot) {
                i++;
                Producto temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        
        Producto temp = arr[i + 1];
        arr[i + 1] = arr[alto];
        arr[alto] = temp;
        
        return i + 1;
    }
}