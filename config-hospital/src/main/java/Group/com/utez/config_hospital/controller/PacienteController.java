package Group.com.utez.config_hospital.controller;

import Group.com.utez.config_hospital.model.Paciente;
import Group.com.utez.config_hospital.service.PacienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// ¡IMPORTACIÓN DE LISTA ELIMINADA!

@RestController
@RequestMapping("/api/pacientes")
@CrossOrigin(origins = "*")
public class PacienteController {

    @Autowired
    private PacienteService pacienteService;

    // Crear paciente
    @PostMapping
    public ResponseEntity<Paciente> crearPaciente(@RequestBody Paciente paciente) {
        Paciente nuevoPaciente = pacienteService.crearPaciente(paciente);
        return new ResponseEntity<>(nuevoPaciente, HttpStatus.CREATED);
    }

    // Obtener todos los pacientes
    @GetMapping
    // *** Devuelve un Arreglo (Paciente[]) ***
    public ResponseEntity<Paciente[]> obtenerTodosLosPacientes() {
        Paciente[] pacientes = pacienteService.obtenerTodosLosPacientes();
        return new ResponseEntity<>(pacientes, HttpStatus.OK);
    }

    // Obtener paciente por ID
    @GetMapping("/{id}")
    public ResponseEntity<Paciente> obtenerPacientePorId(@PathVariable String id) {
        Paciente paciente = pacienteService.obtenerPacientePorId(id);
        return paciente != null ? new ResponseEntity<>(paciente, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // Eliminar paciente
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPaciente(@PathVariable String id) {
        pacienteService.eliminarPaciente(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Endpoint para demostrar que la Lista interna de citas funciona.
     */
    @GetMapping("/{id}/citas/lista")
    public ResponseEntity<String> obtenerCitasLista(@PathVariable String id) {
        Paciente paciente = pacienteService.obtenerPacientePorId(id);

        if (paciente != null) {
            paciente.mostrarCitasLista();
            return new ResponseEntity<>("Se imprimieron las citas del paciente " + id + " (usando la Lista enlazada) en la consola del servidor.", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Paciente no encontrado", HttpStatus.NOT_FOUND);
        }
    }
}