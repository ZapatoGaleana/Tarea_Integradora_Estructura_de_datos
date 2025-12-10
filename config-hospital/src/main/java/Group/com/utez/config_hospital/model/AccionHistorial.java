package Group.com.utez.config_hospital.model;

import Group.com.utez.config_hospital.model.HistorialMedico;

/**
 * Clase para almacenar información de una acción realizada sobre un historial médico.
 * Permite revertir la acción cuando se deshace.
 */
public class AccionHistorial {
    private String tipo; // "CREACIÓN", "ELIMINACIÓN", "ACTUALIZACIÓN"
    private String historialId;
    private HistorialMedico historialAnterior; // Para restaurar en caso de eliminación o actualización
    
    public AccionHistorial(String tipo, String historialId) {
        this.tipo = tipo;
        this.historialId = historialId;
    }
    
    public AccionHistorial(String tipo, String historialId, HistorialMedico historialAnterior) {
        this.tipo = tipo;
        this.historialId = historialId;
        this.historialAnterior = historialAnterior;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public String getHistorialId() {
        return historialId;
    }
    
    public HistorialMedico getHistorialAnterior() {
        return historialAnterior;
    }
    
    @Override
    public String toString() {
        return tipo + " - Historial ID: " + historialId;
    }
}

