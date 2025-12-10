package Group.com.utez.config_hospital.structures;

/**
 * ESTRUCTURA PRINCIPAL: Lista (Linked List / Lista Enlazada Simple).
 * ROL: Es el almacén de datos fundamental del sistema. Permite almacenar objetos de forma
 * secuencial en memoria, manteniendo el orden de inserción.
 * UTILIDAD: Usada en PacienteService y HistorialMedicoService como repositorio principal.
 */
public class Lista {
    // Referencia al primer nodo de la lista. Fundamental para iniciar cualquier recorrido o acceso.
    public NodoLista cabeza;

    public Lista() {
        cabeza = null;
    }

    /**
     * MÉTODO: agregar
     * ROL: Añade un nuevo elemento al FINAL de la lista.
     */
    public void agregar(Object dato) {
        NodoLista nuevoNodoLista = new NodoLista(dato);
        if (cabeza == null) {
            // Caso 1: Si la lista está vacía, el nuevo nodo se convierte en la cabeza.
            cabeza = nuevoNodoLista;
        } else {
            // Caso 2: Recorre la lista hasta encontrar el último nodo.
            NodoLista actual = cabeza;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            // El último nodo ahora apunta al nuevo nodo, que se convierte en el nuevo final.
            actual.siguiente = nuevoNodoLista;
        }
    }

    /**
     * MÉTODO: mostrar
     * ROL: Recorre y muestra todos los elementos de la lista.
     */
    public void mostrar() {
        NodoLista actual = cabeza;
        while (actual != null) {
            System.out.print(actual.dato + " ");
            actual = actual.siguiente;
        }
        System.out.println();
    }

    /**
     * MÉTODO: buscar
     * ROL: Busca la existencia de un elemento específico dentro de la lista.
     */
    public boolean buscar(Object dato) {
        NodoLista actual = cabeza;
        while (actual != null) {
            if (actual.dato.equals(dato)) {
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    /**
     * MÉTODO: eliminar
     * ROL: Remueve un nodo que contiene el dato especificado de la lista.
     */
    public void eliminar(Object dato) {
        if (cabeza == null) {
            System.out.println("La lista está vacía.");
            return;
        }

        // Caso 1: El nodo a eliminar es la CABEZA.
        if (cabeza.dato.equals(dato)) {
            cabeza = cabeza.siguiente; // La cabeza se mueve al siguiente nodo.
            return;
        }

        // Caso 2: El nodo a eliminar está en el cuerpo de la lista.
        NodoLista actual = cabeza;
        while (actual.siguiente != null) {
            if (actual.siguiente.dato.equals(dato)) {
                // Se salta el nodo a eliminar: el nodo 'actual' apunta al nodo que sigue al nodo a eliminar.
                actual.siguiente = actual.siguiente.siguiente;
                return;
            }
            actual = actual.siguiente;
        }
        System.out.println("Elemento no encontrado.");
    }

    /**
     * MÉTODO: contar
     * ROL: Calcula y devuelve el número total de nodos en la lista.
     */
    public int contar() {
        int contador = 0;
        NodoLista actual = cabeza;
        while (actual != null) {
            contador++;
            actual = actual.siguiente;
        }
        return contador;
    }

    /**
     * MÉTODO: toArray
     * ROL: Convierte todos los elementos de la Lista a un arreglo de tipo Object[].
     * JUSTIFICACIÓN: Este método es critico para los Endpoints REST que deben devolver
     * una colección (como /api/pacientes o /api/historiales) en un formato serializable
     * a JSON (los arreglos son el formato estándar de retorno).
     * @return Un arreglo Object[] con todos los elementos de la lista en orden de inserción.
     */
    public Object[] toArray() {
        // 1. Determina el tamaño del arreglo.
        int tamaño = contar();
        Object[] arreglo = new Object[tamaño];

        // 2. Inicia el recorrido desde la cabeza.
        NodoLista actual = cabeza;
        int indice = 0;

        // 3. Copia los datos de los nodos al arreglo.
        while (actual != null) {
            arreglo[indice] = actual.dato;
            actual = actual.siguiente;
            indice++;
        }

        // 4. Retorna el arreglo, manteniendo el orden secuencial.
        return arreglo;
    }
}