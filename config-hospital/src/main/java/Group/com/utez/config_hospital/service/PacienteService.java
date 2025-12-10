package Group.com.utez.config_hospital.service;

import Group.com.utez.config_hospital.model.Paciente;
import Group.com.utez.config_hospital.structures.Lista;
import Group.com.utez.config_hospital.structures.NodoLista;
import Group.com.utez.config_hospital.util.GeneradorId;
import org.springframework.stereotype.Service;

/**
 * SERVICIO PRINCIPAL: Maneja la lógica de negocio del paciente.
 * ESTRUCTURA CLAVE: Utiliza la Lista Enlazada ('Lista') como almacén de datos principal (en memoria).
 */
@Service
public class PacienteService {

    // ESTRUCTURA: Lista Enlazada personalizada para guardar todos los objetos Paciente.
    private Lista pacientes = new Lista();

    /**
     * MÉTODO: crearPaciente
     * ENDPOINT: POST /api/pacientes
     * ROL: Asigna ID y almacena el paciente en la Lista principal.
     */
    public Paciente crearPaciente(Paciente paciente) {
        // Llama a la utilidad para asignar un ID secuencial (Ej: PAC-1).
        paciente.setIdPaciente(GeneradorId.generarIdConPrefijo("PAC"));
        // Usa el método 'agregar()' de la Lista para añadir el nodo al final.
        pacientes.agregar(paciente);
        return paciente;
    }

    /**
     * MÉTODO: obtenerTodosLosPacientes
     * ENDPOINT: GET /api/pacientes
     * ROL: Devuelve todos los pacientes en orden de inserción (orden de la Lista).
     */
    public Paciente[] obtenerTodosLosPacientes() {

        // Llama al método 'toArray()' de nuestra Lista. Retorna un arreglo genérico de tipo 'Object[]'.
        Object[] objetos = pacientes.toArray();

        // Crea un nuevo arreglo, explícitamente de tipo 'Paciente[]', con el tamaño correcto.
        Paciente[] arrayPacientes = new Paciente[objetos.length];

        // El bucle recorre el arreglo genérico 'Object[]'.
        for (int i = 0; i < objetos.length; i++) {
            // En cada iteración, convierte el Object al tipo Paciente para insertarlo en el arreglo final.
            arrayPacientes[i] = (Paciente) objetos[i];
        }

        //Devuelve el arreglo 'Paciente[]', listo para ser serializado a JSON.
        return arrayPacientes;
    }

    /**
     * MÉTODO: obtenerPacientePorId
     * ROL: Busca un paciente recorriendo la Lista.
     */
    public Paciente obtenerPacientePorId(String id) {
        //Comienza desde el primer nodo ('cabeza') de la Lista.
        NodoLista actual = pacientes.cabeza;
        // Recorre la Lista nodo por nodo hasta encontrar el ID.
        while (actual != null) {
            Paciente p = (Paciente) actual.dato;
            if (p.getIdPaciente().equals(id)) {
                return p;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /**
     * MÉTODO: obtenerPacientePorNombre
     * ROL: Busca un paciente por su nombre, útil para las consultas de Citas.
     */
    public Paciente obtenerPacientePorNombre(String nombre) {
        //Recorre la Lista desde el inicio.
        NodoLista actual = pacientes.cabeza;
        while (actual != null) {
            Paciente p = (Paciente) actual.dato;
            // La búsqueda no distingue mayúsculas/minúsculas.
            if (p.getNombre().equalsIgnoreCase(nombre)) {
                return p;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /**
     * MÉTODO: eliminarPaciente
     * ENDPOINT: DELETE /api/pacientes/{id}
     * ROL: Elimina el nodo del paciente de la Lista.
     */
    public void eliminarPaciente(String id) {
        // 1. VALIDACIÓN: Obtiene el objeto para asegurar que existe.
        Paciente pacienteAEliminar = obtenerPacientePorId(id);
        if (pacienteAEliminar != null) {
            // 2. ELIMINACIÓN DE NODO: Llama al método 'eliminar()' de la Lista para desenlazar el nodo.
            pacientes.eliminar(pacienteAEliminar);
        }
    }

    /**
     * MÉTODO: actualizarPaciente
     * ENDPOINT: PUT /api/pacientes
     * ROL: Encuentra el paciente existente y sobrescribe sus campos.
     */
    public Paciente actualizarPaciente(Paciente pacienteActualizado) {
        //Encuentra la referencia del objeto ya existente en la Lista.
        Paciente pacienteExistente = obtenerPacientePorId(pacienteActualizado.getIdPaciente());
        if (pacienteExistente != null) {
            //Sobrescribe los campos del objeto referenciado.
            pacienteExistente.setNombre(pacienteActualizado.getNombre());
            pacienteExistente.setEdad(pacienteActualizado.getEdad());
            pacienteExistente.setTelefono(pacienteActualizado.getTelefono());
            pacienteExistente.setEmail(pacienteActualizado.getEmail());
            pacienteExistente.setDireccion(pacienteActualizado.getDireccion());
            return pacienteExistente;
        }
        return null;
    }
}