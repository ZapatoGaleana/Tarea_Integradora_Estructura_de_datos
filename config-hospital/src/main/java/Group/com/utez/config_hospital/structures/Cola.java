package Group.com.utez.config_hospital.structures;

/**
 * ESTRUCTURA PRINCIPAL: Cola (Queue).
 * ROL: Implementa la lógica FIFO (First-In, First-Out) para gestionar datos en orden de llegada.
 * UTILIDAD: Usada en CitaService para guardar las citas en el orden exacto en que fueron solicitadas.
 */
public class Cola {
    // Referencia al primer elemento de la cola por donde se elimina
    public NodoCola frente;
    // Referencia al último elemento de la cola por donde se agrega
    NodoCola finalCola;

    public Cola() {
        frente = null;
        finalCola = null;
    }

    /**
     * MÉTODO: agregar
     * ROL: Añade un elemento al FINAL de la cola.
     */
    public void agregar(Object dato) {
        NodoCola nuevoNodoCola = new NodoCola(dato);
        if (finalCola == null) {
            // Si la cola está vacía, el nuevo nodo es el frente y el final.
            frente = finalCola = nuevoNodoCola;
        } else {
            // El nodo actual del final apunta al nuevo nodo.
            finalCola.siguiente = nuevoNodoCola;
            // El final de la cola se actualiza al nuevo nodo.
            finalCola = nuevoNodoCola;
        }
    }

    /**
     * MÉTODO: eliminar
     * ROL: Remueve y retorna el elemento que se encuentra al FRENTE de la cola.
     */
    public Object eliminar() {
        if (frente == null) {
            System.out.println("La cola está vacía.");
            return null;
        }
        Object valor = frente.dato;
        // El frente avanza al siguiente nodo.
        frente = frente.siguiente;
        if (frente == null) {
            // Si el frente es null, la cola quedó vacía, el final también debe ser null.
            finalCola = null;
        }
        return valor;
    }

    /**
     * MÉTODO: frente
     * ROL: Devuelve el elemento que se encuentra al frente de la cola sin eliminarlo (Operación PEEK).
     */
    public Object frente() {
        if (frente == null) {
            System.out.println("La cola está vacía.");
            return null;
        }
        return frente.dato;
    }

    /**
     * MÉTODO: estaVacia
     * ROL: Verifica si la cola no contiene elementos.
     */
    public boolean estaVacia() {
        return frente == null;
    }

    /**
     * MÉTODO: mostrar
     * ROL: Recorre y muestra los elementos de la cola.
     */
    public void mostrar() {
        NodoCola actual = frente;
        while (actual != null) {
            System.out.print(actual.dato + " ");
            actual = actual.siguiente;
        }
        System.out.println();
    }

    /**
     * MÉTODO: contar
     * ROL: Calcula y devuelve el número total de elementos actualmente en la cola.
     */
    public int contar() {
        int contador = 0;
        NodoCola actual = frente;
        while (actual != null) {
            contador++;
            actual = actual.siguiente;
        }
        return contador;
    }

    /**
     * MÉTODO: toArray
     * ROL: Convierte todos los elementos de la Cola a un arreglo de tipo Object[].
     * JUSTIFICACIÓN: Es vital para los Endpoints REST (Controllers) que requieren devolver
     * una estructura de datos estática (como un arreglo) para la serialización a JSON.
     * @return Un arreglo Object[] con todos los elementos de la cola en orden FIFO.
     */
    public Object[] toArray() {
        // 1. Obtiene el tamaño total de la cola.
        int tamaño = contar();
        Object[] arreglo = new Object[tamaño];
        NodoCola actual = frente;
        int indice = 0;

        // 2. Recorre la cola desde el frente hasta el final.
        while (actual != null) {
            // 3. Asigna el dato al arreglo en la posición actual.
            arreglo[indice] = actual.dato;
            actual = actual.siguiente;
            indice++;
        }

        // 4. Retorna el arreglo, manteniendo el orden de la cola (FIFO).
        return arreglo;
    }
}