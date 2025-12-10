package Group.com.utez.config_hospital.structures;

import Group.com.utez.config_hospital.model.CitaMedica;

/**
 * ESTRUCTURA PRINCIPAL: ArbolBinario (Árbol Binario de Búsqueda).
 * ROL: Actúa como una Cola de Prioridad Dinámica para las Citas Médicas.
 * ORDENAMIENTO: Se ordena por el campo 'urgencia' de CitaMedica, donde la prioridad es inversa:
 * - Urgencia menor (1 = Alta) tiene MÁS prioridad y se mueve a la DERECHA.
 * - Urgencia mayor (3 = Baja) tiene MENOS prioridad y se mueve a la IZQUIERDA.
 */
public class ArbolBinario {

    public NodoArbol raiz;
    private int numNodos;

    public ArbolBinario() {
        raiz = null;
        numNodos = 0;
    }

    /**
     * MÉTODO: insertar
     * ROL: Método público para insertar una nueva CitaMedica, manteniendo el orden del Árbol (Prioridad).
     */
    public void insertar(CitaMedica cita) {
        raiz = insertarRecursivo(raiz, cita);
    }

    /**
     * MÉTODO: insertarRecursivo
     * ROL: Método auxiliar recursivo que gestiona la lógica de ordenamiento por urgencia.
     */
    private NodoArbol insertarRecursivo(NodoArbol actual, CitaMedica cita) {
        if (actual == null) {
            this.numNodos++;
            return new NodoArbol(cita);
        }

        int prioridadNueva = cita.getUrgencia();
        int prioridadActual = actual.getPrioridad();

        // LÓGICA DE PRIORIDAD: Si la urgencia es MENOR (más urgente), va a la DERECHA.
        if (prioridadNueva < prioridadActual) {
            actual.derecho = insertarRecursivo(actual.derecho, cita);
        } else {
            // Si la urgencia es MAYOR O IGUAL (menos urgente), va a la IZQUIERDA.
            actual.izquierdo = insertarRecursivo(actual.izquierdo, cita);
        }

        return actual;
    }

    /**
     * MÉTODO: obtenerCitaMasUrgente
     * ROL: Obtiene la Cita con la máxima prioridad (valor de urgencia más bajo) sin eliminarla.
     */
    public CitaMedica obtenerCitaMasUrgente() {
        // La cita más urgente siempre estará en el extremo DERECHO del árbol.
        if (raiz == null) {
            return null;
        }

        NodoArbol actual = raiz;
        // Recorremos la rama derecha hasta el último nodo (Hoja o sin hijo derecho).
        while (actual.derecho != null) {
            actual = actual.derecho;
        }
        return actual.dato; // Retorna el objeto CitaMedica.
    }

    /**
     * MÉTODO: visitar
     * ROL: Imprime la información de un nodo (ID de Cita y Prioridad) en la consola.
     */
    public void visitar(NodoArbol R) {
        System.out.print("[ID: " + R.getDato().getIdCita() + ", Prioridad: " + R.getPrioridad() + "] ");
    }

    /**
     * MÉTODO: inorden
     * ROL: Recorrido estándar Inorden (Izquierda -> Raíz -> Derecha) para fines de prueba o visualización.
     */
    public void inorden(NodoArbol r) {
        if(r != null) {
            inorden(r.getIzquierdo());
            visitar(r);
            inorden(r.getDerecho());
        }
    }

    /**
     * MÉTODO: atenderCitaMasUrgente
     * ROL: Implementa la lógica de "Dequeue". Extrae y elimina la Cita con la MÁXIMA prioridad del Árbol.
     * @return La CitaMedica más urgente (del extremo derecho).
     */
    public CitaMedica atenderCitaMasUrgente() {
        if (raiz == null) {
            return null;
        }

        // CASO 1: La raíz es la cita más urgente (no tiene hijo derecho).
        if (raiz.derecho == null) {
            CitaMedica citaUrgente = raiz.dato;
            // La nueva raíz es el hijo izquierdo (o null).
            raiz = raiz.izquierdo;
            numNodos--;
            return citaUrgente;
        }

        // CASO 2: La cita más urgente está anidada.
        NodoArbol padre = raiz;
        NodoArbol actual = raiz.derecho;

        // Búsqueda del último nodo a la derecha y su padre.
        while (actual.derecho != null) {
            padre = actual;
            actual = actual.derecho;
        }

        CitaMedica citaUrgente = actual.dato;

        // ELIMINACIÓN: El padre enlaza al hijo izquierdo del nodo más urgente.
        padre.derecho = actual.izquierdo;

        numNodos--;
        return citaUrgente;
    }

    /**
     * MÉTODO: eliminarCitaPorId
     * ROL: Método público para eliminar una cita específica buscando por su ID.
     */
    public void eliminarCitaPorId(String id) {
        raiz = eliminarRecursivo(raiz, id);
    }

    /**
     * MÉTODO: eliminarRecursivo
     * ROL: Método privado recursivo que busca el nodo por ID y lo elimina gestionando sus hijos.
     */
    private NodoArbol eliminarRecursivo(NodoArbol actual, String id) {
        if (actual == null) {
            return null; // Cita no encontrada
        }

        if (actual.dato.getIdCita().equals(id)) {
            //Logica de eliminacion de nodo de arbol binario

            // Caso 1: Cero o un hijo.
            if (actual.izquierdo == null) {
                numNodos--;
                return actual.derecho;
            }
            if (actual.derecho == null) {
                numNodos--;
                return actual.izquierdo;
            }

            // Caso 2: Dos hijos.
            // Encuentra el sucesor inorden (el menor de la rama derecha).
            CitaMedica sucesor = encontrarMenorValor(actual.derecho);

            // Reemplaza el dato del nodo actual con el dato del sucesor.
            actual.dato = sucesor;

            // Elimina el nodo sucesor original de la rama derecha (por ID).
            actual.derecho = eliminarRecursivo(actual.derecho, sucesor.getIdCita());
            return actual;
        }

        // Si el ID no coincide, se busca en las ramas (compromiso de búsqueda).
        // Se busca en ambas ramas y se reasignan los resultados.
        NodoArbol resultadoIzquierdo = eliminarRecursivo(actual.izquierdo, id);
        if (resultadoIzquierdo != actual.izquierdo) {
            actual.izquierdo = resultadoIzquierdo;
            return actual;
        }

        NodoArbol resultadoDerecho = eliminarRecursivo(actual.derecho, id);
        if (resultadoDerecho != actual.derecho) {
            actual.derecho = resultadoDerecho;
            return actual;
        }

        return actual;
    }

    /**
     * MÉTODO: encontrarMenorValor
     * ROL: Auxiliar para el caso de eliminación de dos hijos. Encuentra el nodo con el valor más bajo (más a la izquierda).
     */
    private CitaMedica encontrarMenorValor(NodoArbol raiz) {
        NodoArbol actual = raiz;
        while (actual.izquierdo != null) {
            actual = actual.izquierdo;
        }
        return actual.dato;
    }
}