/**
 * Implementación de MergeSort para ordenar productos por precio
 * Complejidad: O(n log n)
 */
package algoritmo;
import modelo.Producto;

public class MergeSortProductos {
    private long tiempoEjecucion;

    /**
     * Ordena array de productos por precio usando MergeSort
     * @param arr Array de productos a ordenar
     */
    public void ordenar(Producto[] arr) {
        long ini = System.nanoTime();
        mergeSort(arr, 0, arr.length - 1);
        tiempoEjecucion = System.nanoTime() - ini;
    }

    public long getTiempoEjecucion() {
        return tiempoEjecucion;
    }

    // Divide recursivamente el array
    private void mergeSort(Producto[] arr, int izq, int der) {
        if (izq < der) {
            int mid = (izq + der) / 2;
            mergeSort(arr, izq, mid);
            mergeSort(arr, mid + 1, der);
            merge(arr, izq, mid, der);
        }
    }

    // Combina y ordena las mitades por precio
    private void merge(Producto[] arr, int izq, int mid, int der) {
        int n1 = mid - izq + 1;
        int n2 = der - mid;
        Producto[] L = new Producto[n1];
        Producto[] R = new Producto[n2];
        
        for (int i = 0; i < n1; i++) L[i] = arr[izq + i];
        for (int j = 0; j < n2; j++) R[j] = arr[mid + 1 + j];
        
        int i = 0, j = 0, k = izq;
        while (i < n1 && j < n2) {
            if (L[i].getPrecio() <= R[j].getPrecio()) arr[k++] = L[i++];
            else arr[k++] = R[j++];
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }
}