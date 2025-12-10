package Group.com.utez.config_hospital.structures;

import Group.com.utez.config_hospital.model.CitaMedica;

public class NodoArbol
{
    protected CitaMedica dato;
    // Usaremos la urgencia como la clave de ordenamiento (prioridad)
    protected int prioridad;
    protected NodoArbol izquierdo;
    protected NodoArbol derecho;

    public NodoArbol(CitaMedica dato) {
        this.dato = dato;
        // Obtenemos la prioridad del objeto CitaMedica
        this.prioridad = dato.getUrgencia();
        izquierdo = derecho = null;
    }

    public CitaMedica getDato() {
        return dato;
    }

    public void setDato(CitaMedica dato) {
        this.dato = dato;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(int prioridad) {
        this.prioridad = prioridad;
    }

    public NodoArbol getIzquierdo() {
        return izquierdo;
    }

    public void setIzquierdo(NodoArbol izquierdo) {
        this.izquierdo = izquierdo;
    }

    public NodoArbol getDerecho() {
        return derecho;
    }

    public void setDerecho(NodoArbol derecho) {
        this.derecho = derecho;
    }
}
