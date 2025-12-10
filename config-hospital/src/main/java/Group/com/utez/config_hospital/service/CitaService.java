package Group.com.utez.config_hospital.service;

import Group.com.utez.config_hospital.model.CitaMedica;
import Group.com.utez.config_hospital.model.Paciente;
import Group.com.utez.config_hospital.model.HistorialMedico;
import Group.com.utez.config_hospital.structures.Cola;
import Group.com.utez.config_hospital.structures.ArbolBinario;
import Group.com.utez.config_hospital.structures.NodoArbol;
import Group.com.utez.config_hospital.structures.Lista;
import Group.com.utez.config_hospital.util.GeneradorId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * SERVICIO PRINCIPAL: Maneja la gestión dual de citas médicas (orden de llegada y prioridad).
 * ESTRUCTURAS CLAVE:
 * - Cola (citas): Almacena las citas en orden FIFO (First-In, First-Out).
 * - ArbolBinario (citasPrioritarias): Almacena las citas ordenadas por clave 'urgencia' (Triage).
 */
@Service
public class CitaService {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private HistorialMedicoService historialMedicoService;

    // ESTRUCTURAS: Almacén dual para citas.
    private Cola citas = new Cola(); // Orden de llegada (FIFO)
    private ArbolBinario citasPrioritarias = new ArbolBinario(); // Orden de prioridad (Triage)

    /**
     * MÉTODO: crearCita
     * ENDPOINT: POST /api/citas
     * ROL: Asigna ID y guarda la cita en la Cola y el Árbol Binario.
     */
    public CitaMedica crearCita(CitaMedica cita) {
        //Genera un ID secuencial con prefijo "CIT".
        cita.setIdCita(GeneradorId.generarIdConPrefijo("CIT"));

        // Esta sección asegura que el objeto Paciente exista antes de crear la cita.
        String pacienteId = cita.getNombrePaciente();
        if (pacienteId != null && !pacienteId.isEmpty()) {

            // Si la entrada viene en formato compuesto se extrae ÚNICAMENTE el ID.
            if (pacienteId.contains("(") && pacienteId.contains(")")) {
                int inicio = pacienteId.indexOf("(") + 1;
                int fin = pacienteId.indexOf(")");
                pacienteId = pacienteId.substring(inicio, fin);
            }

            // Intenta encontrar el Paciente llamando al PacienteService.
            // primero, busca en la Lista de Pacientes por ID.
            Paciente pacienteEncontrado = pacienteService.obtenerPacientePorId(pacienteId);

            // segundo, si no lo encuentra por ID, intenta buscar por Nombre.
            if (pacienteEncontrado == null) {
                pacienteEncontrado = pacienteService.obtenerPacientePorNombre(pacienteId);
            }

            //Asignación y validación
            if (pacienteEncontrado != null) {
                // Se establece la referencia del objeto Paciente real.
                cita.setPaciente(pacienteEncontrado);
                // Se corrige el nombre en la cita para el JSON final.
                cita.setNombrePaciente(pacienteEncontrado.getNombre());
            } else {
                throw new RuntimeException("Paciente no encontrado con ID/Nombre: " + pacienteId);
            }
        } else {
            throw new RuntimeException("ID de paciente no proporcionado");
        }

        citas.agregar(cita); //inserción en cola
        citasPrioritarias.insertar(cita); //inserción en Árbol binario

        return cita;
    }

    /**
     * MÉTODO: obtenerTodasLasCitas
     * ENDPOINT: GET /api/citas
     * ROL: Devuelve las citas en orden de llegada (FIFO), usando la Cola.
     */
    public CitaMedica[] obtenerTodasLasCitas() {
        //Transforma la Cola a un arreglo genérico 'Object[]'.
        Object[] objetos = citas.toArray();
        //Crea un arreglo explícito 'CitaMedica[]'.
        CitaMedica[] arrayCitas = new CitaMedica[objetos.length];
        //Recorre y convierte cada 'Object' a 'CitaMedica'.
        for (int i = 0; i < objetos.length; i++) {
            arrayCitas[i] = (CitaMedica) objetos[i];
        }
        return arrayCitas;
    }

    /**
     * MÉTODO: eliminarCita
     * ROL: Función auxiliar que garantiza la eliminación en las dos estructuras.
     */
    public void eliminarCita(String id) {
        //Remueve el nodo de la estructura de prioridad.
        citasPrioritarias.eliminarCitaPorId(id);

        // Se utiliza una Cola Temporal para filtrar y reconstruir la Cola original sin la cita eliminada.
        Cola colaTemporal = new Cola();
        while (!citas.estaVacia()) {
            CitaMedica citaActual = (CitaMedica) citas.eliminar();
            // Si el ID de la cita no coincide con el ID a eliminar
            if (!citaActual.getIdCita().equals(id)) {
                //se agrega a la Cola Temporal. ¡Esto lo "filtra" y mantiene el orden original!
                colaTemporal.agregar(citaActual);
            }
        }
        // Se reestablece la Cola original con los elementos filtrados.
        while (!colaTemporal.estaVacia()) {
            citas.agregar(colaTemporal.eliminar());
        }
        // Resultado: La Cola 'citas' queda restaurada, sin el elemento eliminado y con el orden FIFO intacto.
    }

    /**
     * MÉTODO: obtenerCitaPorId
     * ROL: Busca una cita por ID recorriendo la Cola.
     */
    public CitaMedica obtenerCitaPorId(String id) {

        // Utiliza una Cola Temporal para buscar el elemento sin perder el orden FIFO original.
        Cola colaTemporal = new Cola();
        CitaMedica encontrada = null;

        while (!citas.estaVacia()) {
            CitaMedica cita = (CitaMedica) citas.eliminar();
            if (cita.getIdCita().equals(id)) {
                encontrada = cita;
            }
            colaTemporal.agregar(cita);
        }

        //Se reestablece la Cola original.
        while (!colaTemporal.estaVacia()) {
            citas.agregar(colaTemporal.eliminar());
        }

        return encontrada;
    }


    /**
     * MÉTODO: obtenerCitaMasUrgente
     * ENDPOINT: GET /api/citas/urgente
     * ROL: Consulta la cita de mayor prioridad sin atenderla.
     */
    public CitaMedica obtenerCitaMasUrgente() {
        //Llama a la función del Árbol Binario que encuentra la cita de mayor prioridad (clave de urgencia mínima).
        return citasPrioritarias.obtenerCitaMasUrgente();
    }

    /**
     * MÉTODO: atenderCitaUrgente
     * ENDPOINT: PUT /api/citas/urgente/atender
     * ROL: Atiende la cita de mayor prioridad, eliminándola del Árbol Binario y la Cola, y crea el Historial Médico.
     */
    public CitaMedica atenderCitaUrgente() {
        // El Árbol Binario extrae y elimina el nodo más urgente.
        CitaMedica citaAtendida = citasPrioritarias.atenderCitaMasUrgente();

        if (citaAtendida != null) {
            // Reconstruye la Cola (citas) usando una Cola Temporal para quitar la cita atendida y mantener el orden FIFO de las restantes.
            Cola colaTemporal = new Cola();
            while (!citas.estaVacia()) {
                CitaMedica citaActual = (CitaMedica) citas.eliminar();
                if (!citaActual.getIdCita().equals(citaAtendida.getIdCita())) {
                    colaTemporal.agregar(citaActual);
                }
            }
            while (!colaTemporal.estaVacia()) {
                citas.agregar(colaTemporal.eliminar());
            }

            //Crea automáticamente un Historial Médico para la trazabilidad.
            if (citaAtendida.getPaciente() != null) {
                HistorialMedico historial = new HistorialMedico();
                historial.setPaciente(citaAtendida.getPaciente());
                historial.setFecha(new Date());
                historial.setDiagnostico("Consulta atendida - Motivo: " + (citaAtendida.getMotivo() != null ? citaAtendida.getMotivo() : "No especificado"));
                historial.setTratamiento("Atención médica realizada");
                historial.setNotas("Cita atendida el " + new Date() + ". Urgencia: " +
                        (citaAtendida.getUrgencia() == 1 ? "Alta" :
                                citaAtendida.getUrgencia() == 2 ? "Media" : "Baja"));

                historialMedicoService.crearHistorial(historial);
            }
        }

        return citaAtendida;
    }

    // MÉTODO: mostrarPrioridadCitas (Debug/Consola)
    public void mostrarPrioridadCitas() {
        // Función de debug para imprimir el recorrido InOrder del Árbol Binario en la consola del servidor.
        System.out.println("--- Citas ordenadas por prioridad (Inorden) ---");
        citasPrioritarias.inorden(citasPrioritarias.raiz);
        System.out.println("\n------------------------------------------------");
    }

    /**
     * MÉTODO: obtenerOrdenPrioridades
     * ENDPOINT: GET /api/citas/priorizadas
     * ROL: Devuelve todas las citas ordenadas por urgencia (recorrido InOrder del Árbol Binario).
     */
    public CitaMedica[] obtenerOrdenPrioridades() {
        //Utiliza la función recursiva para llenar una 'Lista' auxiliar con los datos ordenados.
        Lista listaOrdenada = new Lista();
        obtenerOrdenRecursivo(citasPrioritarias.raiz, listaOrdenada);

        //Transforma la Lista auxiliar en un arreglo 'CitaMedica[]' para el frontend.
        Object[] objetos = listaOrdenada.toArray();
        CitaMedica[] arrayOrdenado = new CitaMedica[objetos.length];
        for (int i = 0; i < objetos.length; i++) {
            arrayOrdenado[i] = (CitaMedica) objetos[i];
        }
        return arrayOrdenado;
    }

    // MÉTODO AUXILIAR: obtenerOrdenRecursivo
    private void obtenerOrdenRecursivo(NodoArbol nodo, Lista lista) {
        // Implementación del recorrido InOrder (Izquierda -> Raíz -> Derecha) para ordenar por prioridad.
        if (nodo != null) {
            // Llama recursivamente a sí mismo con el nodo izquierdo. Esto fuerza a la función
            // a ir hasta la cita de más baja prioridad en la rama antes de procesar la actual.
            obtenerOrdenRecursivo(nodo.getIzquierdo(), lista); //Izquierda (menor prioridad)

            // Cuando ya no puede ir más a la izquierda, agrega el dato (CitaMedica) del nodo actual a la Lista.
            lista.agregar(nodo.getDato()); //Raiz

            // Llama recursivamente a sí mismo con el nodo DERECHO. Esto permite que se procesen
            // las citas de mayor prioridad (más urgentes) inmediatamente después.
            obtenerOrdenRecursivo(nodo.getDerecho(), lista); //Derecha (mayor prioridad)
        }
    }

    /**
     * MÉTODO: atenderCitaPorId
     * ENDPOINT: PUT /api/citas/atender/{id}
     * ROL: Atiende cualquier cita por ID. Ejecuta la 'eliminacion dual' y registra el historial.
     */
    public CitaMedica atenderCitaPorId(String id) {
        CitaMedica citaAtendida = obtenerCitaPorId(id);

        if (citaAtendida != null) {
            //Llama a la función auxiliar para eliminar de la Cola y el Árbol.
            eliminarCita(id);

            //Crea el Historial Médico de forma automática.
            if (citaAtendida.getPaciente() != null) {
                HistorialMedico historial = new HistorialMedico();
                historial.setPaciente(citaAtendida.getPaciente());
                historial.setFecha(new Date());
                historial.setDiagnostico("Consulta atendida - Motivo: " + (citaAtendida.getMotivo() != null ? citaAtendida.getMotivo() : "No especificado"));
                historial.setTratamiento("Atención médica realizada");
                historial.setNotas("Cita atendida el " + new Date() + ". Urgencia: " +
                        (citaAtendida.getUrgencia() == 1 ? "Alta" :
                                citaAtendida.getUrgencia() == 2 ? "Media" : "Baja"));

                historialMedicoService.crearHistorial(historial);
            }
        }

        return citaAtendida;
    }
}