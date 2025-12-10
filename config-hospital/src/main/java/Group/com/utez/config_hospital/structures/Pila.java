package Group.com.utez.config_hospital.structures;

/**
 * ESTRUCTURA PRINCIPAL: Pila (Stack).
 * ROL: Implementa la lógica LIFO para gestionar una secuencia de acciones.
 * UTILIDAD: Usada en HistorialMedicoService (historialAcciones) para permitir la funcionalidad de Deshacer (Undo),
 * ya que la última acción registrada es siempre la primera en ser revertida.
 */
public class Pila {
    // Referencia al nodo superior de la pila (la CIMA).
    NodoPila cima;

    public Pila() {
        cima = null; // Inicialmente la pila está vacía.
    }

    /**
     * MÉTODO: agregar
     * ROL: Añade un nuevo elemento a la CIMA de la pila.
     */
    public void agregar(Object dato) {
        NodoPila nuevoNodoPila = new NodoPila(dato);
        // El nuevo nodo apunta al nodo que actualmente está en la cima.
        nuevoNodoPila.siguiente = cima;
        // El puntero de la cima se actualiza al nuevo nodo (LIFO).
        cima = nuevoNodoPila;
    }

    /**
     * MÉTODO: eliminar
     * ROL: Remueve y retorna el elemento que se encuentra en la CIMA de la pila.
     */
    public Object eliminar() {
        if (cima == null) {
            System.out.println("La pila está vacía.");
            return null;
        }
        Object valor = cima.dato;
        // La cima pasa a ser el nodo siguiente (el que estaba debajo).
        cima = cima.siguiente;
        return valor; // Retorna el valor eliminado.
    }

    /**
     * MÉTODO: ultimo
     * ROL: Devuelve el elemento que se encuentra en la CIMA sin removerlo.
     */
    public Object ultimo() {
        if (cima == null) {
            System.out.println("La pila está vacía.");
            return null;
        }
        return cima.dato;
    }

    /**
     * MÉTODO: estaVacia
     * ROL: Verifica si la pila no contiene elementos.
     */
    public boolean estaVacia() {
        return cima == null;
    }

    /**
     * MÉTODO: mostrar
     * ROL: Recorre y muestra los elementos de la pila desde la cima hasta la base (para fines de depuración).
     */
    public void mostrar() {
        NodoPila actual = cima;
        while (actual != null) {
            System.out.print(actual.dato + " ");
            actual = actual.siguiente;
        }
        System.out.println();
    }
}