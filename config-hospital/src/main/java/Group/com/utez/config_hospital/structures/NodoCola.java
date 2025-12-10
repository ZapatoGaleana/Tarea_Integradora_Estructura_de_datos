package Group.com.utez.config_hospital.structures;

// Nodo: Clase que representa cada elemento dentro de la cola
public class NodoCola {
    public Object dato;  // Puede ser cualquier tipo de dato
    public NodoCola siguiente;  // Apunta al siguiente nodo

    // Constructor del nodo
    public NodoCola(Object dato) {
        this.dato = dato;
        this.siguiente = null;  // Al principio, el nodo no apunta a ningún nodo siguiente
    }
}