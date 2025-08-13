/**
 * Algoritmo Divide y Vencerás para cálculo de stock
 * Complejidad: O(n)
 */
package algoritmo;
import modelo.Producto;

public class SumaStockDivideYVenceras {
    
    /**
     * Suma total de stock usando divide y vencerás
     * @param arr Array de productos
     * @param izq Índice izquierdo
     * @param der Índice derecho
     * @return Suma total de cantidades
     */
    public int sumarStock(Producto[] arr, int izq, int der) {
        if (izq > der) return 0;
        if (izq == der) return arr[izq].getCantidad();
        
        int mid = (izq + der) / 2;
        return sumarStock(arr, izq, mid) + sumarStock(arr, mid + 1, der);
    }

    /**
     * Suma stock por categoría específica
     * @param arr Array de productos
     * @param izq Índice izquierdo
     * @param der Índice derecho
     * @param categoria Categoría a buscar
     * @return Suma de stock de la categoría
     */
    public int sumarStockPorCategoria(Producto[] arr, int izq, int der, String categoria) {
        if (izq > der) return 0;
        if (izq == der) {
            if (arr[izq].getCategoria().equalsIgnoreCase(categoria))
                return arr[izq].getCantidad();
            else return 0;
        }
        
        int mid = (izq + der) / 2;
        return sumarStockPorCategoria(arr, izq, mid, categoria) + 
               sumarStockPorCategoria(arr, mid + 1, der, categoria);
    }
}