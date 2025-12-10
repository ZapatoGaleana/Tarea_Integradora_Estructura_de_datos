package Group.com.utez.config_hospital.structures;

// Nodo: Clase que representa cada elemento dentro de la pila
class NodoPila {
    Object dato;  // Puede ser cualquier tipo de dato
    NodoPila siguiente;  // Apunta al siguiente nodo

    // Constructor del nodo
    public NodoPila(Object dato) {
        this.dato = dato;
        this.siguiente = null;  // Al principio, el nodo no apunta a ningún nodo siguiente
    }
}
