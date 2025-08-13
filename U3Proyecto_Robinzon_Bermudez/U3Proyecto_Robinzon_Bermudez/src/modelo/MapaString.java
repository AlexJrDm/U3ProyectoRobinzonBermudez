/**
 * Mapa simple String->Integer para reemplazar HashMap
 * Usado para contar categorías en gráficos
 */
package modelo;

public class MapaString {
    private String[] claves;
    private Integer[] valores;
    private int capacidad;
    private int size;

    public MapaString() {
        capacidad = 16;
        claves = new String[capacidad];
        valores = new Integer[capacidad];
        size = 0;
    }

    /**
     * Inserta o actualiza clave-valor
     */
    public void put(String clave, Integer valor) {
        int index = buscarIndice(clave);
        if (index != -1) {
            valores[index] = valor;
        } else {
            if (size >= capacidad) redimensionar();
            claves[size] = clave;
            valores[size] = valor;
            size++;
        }
    }

    /**
     * Obtiene valor por clave, devuelve 0 si no existe
     */
    public Integer get(String clave) {
        int index = buscarIndice(clave);
        return index != -1 ? valores[index] : 0;
    }

    public boolean containsKey(String clave) {
        return buscarIndice(clave) != -1;
    }

    public int size() { return size; }

    // Métodos para obtener arrays de claves y valores
    public String[] getClaves() {
        String[] resultado = new String[size];
        for (int i = 0; i < size; i++) {
            resultado[i] = claves[i];
        }
        return resultado;
    }

    public Integer[] getValores() {
        Integer[] resultado = new Integer[size];
        for (int i = 0; i < size; i++) {
            resultado[i] = valores[i];
        }
        return resultado;
    }

    // Búsqueda lineal de clave
    private int buscarIndice(String clave) {
        for (int i = 0; i < size; i++) {
            if (claves[i].equals(clave)) return i;
        }
        return -1;
    }

    // Redimensiona arrays cuando se llenan
    private void redimensionar() {
        capacidad *= 2;
        String[] nuevasClaves = new String[capacidad];
        Integer[] nuevosValores = new Integer[capacidad];
        for (int i = 0; i < size; i++) {
            nuevasClaves[i] = claves[i];
            nuevosValores[i] = valores[i];
        }
        claves = nuevasClaves;
        valores = nuevosValores;
    }
}