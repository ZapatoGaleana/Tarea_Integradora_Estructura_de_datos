package Group.com.utez.config_hospital.service;

import Group.com.utez.config_hospital.model.HistorialMedico;
import Group.com.utez.config_hospital.model.Paciente;
import Group.com.utez.config_hospital.model.AccionHistorial;
import Group.com.utez.config_hospital.structures.Lista;
import Group.com.utez.config_hospital.structures.NodoLista;
import Group.com.utez.config_hospital.structures.Pila;
import Group.com.utez.config_hospital.util.GeneradorId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * SERVICIO PRINCIPAL: Maneja la lógica de negocio del Historial Médico.
 * ESTRUCTURAS CLAVE:
 * - Lista (historiales): Almacén de datos principal (en memoria).
 * - Pila (historialAcciones): Implementa el registro de acciones y la funcionalidad de Deshacer (Undo) LIFO.
 */
@Service
public class HistorialMedicoService {

    // Necesitamos el servicio de pacientes para buscar a quién pertenece el historial
    @Autowired
    private PacienteService pacienteService;

    // ESTRUCTURA 1: Lista Enlazada para guardar todos los historiales médicos (Almacén principal).
    private Lista historiales = new Lista();
    // ESTRUCTURA 2: Pila para guardar un registro de las acciones (CREACIÓN, ELIMINACIÓN, ACTUALIZACIÓN).
    private Pila historialAcciones = new Pila();

    /**
     * MÉTODO: crearHistorial
     * ROL: Asigna ID, valida el paciente, inserta el historial en la Lista y registra la acción en la Pila.
     */
    public HistorialMedico crearHistorial(HistorialMedico historial) {
        // Le damos un ID único al historial
        historial.setIdHistorial(GeneradorId.generarIdConPrefijo("HIS"));

        // Lógica de Búsqueda y Validación del Paciente
        if (historial.getPaciente() != null) {
            // El paciente ya está asignado.
        }
        else if (historial.getPacienteId() != null && !historial.getPacienteId().isEmpty()) {
            String pacienteId = historial.getPacienteId();

            // Si viene con formato "nombre (ID)", extraer solo el ID
            if (pacienteId.contains("(") && pacienteId.contains(")")) {
                int inicio = pacienteId.indexOf("(") + 1;
                int fin = pacienteId.indexOf(")");
                pacienteId = pacienteId.substring(inicio, fin);
            }

            // Búsqueda en el PacienteService (que usa su propia Lista).
            Paciente paciente = pacienteService.obtenerPacientePorId(pacienteId);
            if (paciente == null) {
                paciente = pacienteService.obtenerPacientePorNombre(pacienteId);
            }

            if (paciente != null) {
                historial.setPaciente(paciente);
            } else {
                throw new RuntimeException("Paciente no encontrado: " + historial.getPacienteId());
            }
        } else {
            throw new RuntimeException("No se puede crear historial sin paciente");
        }

        // Usa el método 'agregar()' de la Lista para almacenar el historial.
        historiales.agregar(historial);

        // Usa el método 'agregar()' de la Pila para registrar la acción "CREACIÓN".
        AccionHistorial accion = new AccionHistorial("CREACIÓN", historial.getIdHistorial());
        historialAcciones.agregar(accion);

        return historial;
    }

    /**
     * MÉTODO: obtenerTodosLosHistoriales
     * ROL: Devuelve todos los historiales en orden de inserción (orden de la Lista).
     */
    public HistorialMedico[] obtenerTodosLosHistoriales() {
        // Convierte la Lista a un arreglo Object[].
        Object[] objetos = historiales.toArray();
        HistorialMedico[] arrayHistoriales = new HistorialMedico[objetos.length];

        // Convierte cada Object a HistorialMedico.
        for (int i = 0; i < objetos.length; i++) {
            arrayHistoriales[i] = (HistorialMedico) objetos[i];
        }
        return arrayHistoriales;
    }

    /**
     * MÉTODO: obtenerHistorialPorId
     * ROL: Busca un historial recorriendo la Lista.
     */
    public HistorialMedico obtenerHistorialPorId(String id) {
        // Comienza desde el primer nodo ('cabeza') de la Lista.
        NodoLista actual = historiales.cabeza;
        // Recorre la Lista nodo por nodo hasta encontrar el ID.
        while (actual != null) {
            HistorialMedico h = (HistorialMedico) actual.dato;
            if (h.getIdHistorial().equals(id)) {
                return h; // Retorna el objeto encontrado.
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /**
     * MÉTODO: eliminarHistorial
     * ROL: Elimina el historial de la Lista y guarda una copia de respaldo en la Pila.
     */
    public boolean eliminarHistorial(String id) {
        HistorialMedico historialAEliminar = obtenerHistorialPorId(id);
        if (historialAEliminar != null) {

            // 1. RESPALDO (UNDO): Crea una copia exacta del historial antes de eliminarlo.
            HistorialMedico copiaHistorial = new HistorialMedico();
            copiaHistorial.setIdHistorial(historialAEliminar.getIdHistorial());
            copiaHistorial.setFecha(historialAEliminar.getFecha());
            copiaHistorial.setDiagnostico(historialAEliminar.getDiagnostico());
            copiaHistorial.setTratamiento(historialAEliminar.getTratamiento());
            copiaHistorial.setNotas(historialAEliminar.getNotas());
            copiaHistorial.setPaciente(historialAEliminar.getPaciente());

            //Remueve el historial del almacén principal.
            historiales.eliminar(historialAEliminar);

            //Registra la "eliminacion" con la copia adjunta para la restauración.
            AccionHistorial accion = new AccionHistorial("ELIMINACIÓN", id, copiaHistorial);
            historialAcciones.agregar(accion);
            return true;
        }
        return false;
    }

    /**
     * MÉTODO: actualizarHistorial
     * ROL: Actualiza un historial existente, guardando su estado anterior en la Pila para reversión.
     */
    public HistorialMedico actualizarHistorial(HistorialMedico historialActualizado) {
        HistorialMedico historialExistente = obtenerHistorialPorId(historialActualizado.getIdHistorial());
        if (historialExistente != null) {

            // Lógica para re-buscar y asignar paciente si viene su ID (omitida para enfoque en la estructura).
            if (historialActualizado.getPacienteId() != null) {
                // ... (Lógica de búsqueda y asignación) ...
            }

            // 1. RESPALDO (UNDO): Crea una copia del estado ANTERIOR del historial.
            HistorialMedico estadoAnterior = new HistorialMedico();
            estadoAnterior.setIdHistorial(historialExistente.getIdHistorial());
            estadoAnterior.setFecha(historialExistente.getFecha());
            estadoAnterior.setDiagnostico(historialExistente.getDiagnostico());
            estadoAnterior.setTratamiento(historialExistente.getTratamiento());
            estadoAnterior.setNotas(historialExistente.getNotas());
            estadoAnterior.setPaciente(historialExistente.getPaciente());

            // 2. ACTUALIZACIÓN EN LISTA: Sobrescribe los campos del objeto existente.
            historialExistente.setFecha(historialActualizado.getFecha());
            historialExistente.setDiagnostico(historialActualizado.getDiagnostico());
            historialExistente.setTratamiento(historialActualizado.getTratamiento());
            historialExistente.setNotas(historialActualizado.getNotas());
            if (historialActualizado.getPaciente() != null) {
                historialExistente.setPaciente(historialActualizado.getPaciente());
            }

            // 3. REGISTRO (PUSH): Registra la "ACTUALIZACIÓN" con el estado anterior para la reversión.
            AccionHistorial accion = new AccionHistorial("ACTUALIZACIÓN", historialExistente.getIdHistorial(), estadoAnterior);
            historialAcciones.agregar(accion);
            return historialExistente;
        }
        return null;
    }

    // --- MÉTODOS DE LA PILA REQUERIDOS POR EL CONTROLLER ---

    /**
     * MÉTODO: verUltimaAccion
     * ROL: Muestra la última acción registrada sin removerla
     */
    public String verUltimaAccion() {
        // Utiliza el método 'ultimo()' de la Pila para ver el elemento en la cima
        Object result = historialAcciones.ultimo();
        if (result == null) {
            return "No hay acciones recientes registradas.";
        }
        if (result instanceof AccionHistorial) {
            return ((AccionHistorial) result).toString();
        }
        return result.toString();
    }

    /**
     * MÉTODO: deshacerUltimaAccion
     * ROL: Implementa el "Ctrl+Z". Extrae la última acción de la Pila y revierte su efecto en la Lista.
     */
    public String deshacerUltimaAccion() {
        // Utiliza el método 'eliminar()' de la Pila para extraer y remover la última acción (POP).
        Object result = historialAcciones.eliminar();
        if (result == null) {
            return "No hay acciones para deshacer.";
        }

        if (result instanceof AccionHistorial) {
            AccionHistorial accion = (AccionHistorial) result;
            String mensaje = "";

            try {
                // El switch evalúa el tipo de acción extraída para aplicar la lógica inversa:
                switch (accion.getTipo()) {
                    case "CREACIÓN":
                        // Revertir creación: Se elimina el historial de la Lista.
                        HistorialMedico historialAEliminar = obtenerHistorialPorId(accion.getHistorialId());
                        if (historialAEliminar != null) {
                            String nombrePaciente = historialAEliminar.getPaciente() != null ?
                                    historialAEliminar.getPaciente().getNombre() : "N/D";
                            // Se llama al método auxiliar para eliminarlo SIN registrar esta reversión en la Pila.
                            eliminarHistorialSinRegistrar(accion.getHistorialId());
                            mensaje = "Se revirtió la creación del historial ID: " + accion.getHistorialId() +
                                    " del paciente: " + nombrePaciente;
                        } else {
                            mensaje = "No se encontró el historial para revertir la creación";
                        }
                        break;

                    case "ELIMINACIÓN":
                        // Revertir eliminación: Se restaura el historial a la Lista.
                        if (accion.getHistorialAnterior() != null) {
                            HistorialMedico historialRestaurado = accion.getHistorialAnterior();
                            // LISTA (RESTAURACIÓN): Se vuelve a agregar el objeto a la Lista.
                            historiales.agregar(historialRestaurado);
                            mensaje = "Se restauró el historial ID: " + accion.getHistorialId() + " del paciente: " +
                                    (historialRestaurado.getPaciente() != null ? historialRestaurado.getPaciente().getNombre() : "N/D");
                        } else {
                            mensaje = "No se pudo restaurar el historial (datos no disponibles)";
                        }
                        break;

                    case "ACTUALIZACIÓN":
                        // Revertir actualización: Se restauran los valores del estado anterior guardado.
                        if (accion.getHistorialAnterior() != null) {
                            HistorialMedico historialActual = obtenerHistorialPorId(accion.getHistorialId());
                            if (historialActual != null) {
                                HistorialMedico estadoAnterior = accion.getHistorialAnterior();
                                // LISTA (REVERSIÓN): Se sobrescriben los campos del objeto actual con los valores del respaldo.
                                historialActual.setFecha(estadoAnterior.getFecha());
                                historialActual.setDiagnostico(estadoAnterior.getDiagnostico());
                                historialActual.setTratamiento(estadoAnterior.getTratamiento());
                                historialActual.setNotas(estadoAnterior.getNotas());
                                historialActual.setPaciente(estadoAnterior.getPaciente());
                                mensaje = "Se revirtió la actualización del historial ID: " + accion.getHistorialId();
                            } else {
                                mensaje = "No se encontró el historial para revertir la actualización";
                            }
                        } else {
                            mensaje = "No se pudo revertir la actualización (datos no disponibles)";
                        }
                        break;

                    default:
                        mensaje = "Acción deshecha: " + accion.toString();
                }
            } catch (Exception e) {
                mensaje = "Error al revertir la acción: " + e.getMessage();
            }

            return mensaje;
        }

        // Fallback para acciones antiguas (solo texto)
        return "Acción deshecha: " + result.toString();
    }

    /**
     * MÉTODO AUXILIAR: eliminarHistorialSinRegistrar
     * ROL: Elimina un historial de la Lista sin registrar la acción en la Pila.
     */
    private void eliminarHistorialSinRegistrar(String id) {
        HistorialMedico historialAEliminar = obtenerHistorialPorId(id);
        if (historialAEliminar != null) {
            historiales.eliminar(historialAEliminar);
        }
    }
}