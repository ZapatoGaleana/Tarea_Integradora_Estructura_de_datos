package Group.com.utez.config_hospital.controller;

import Group.com.utez.config_hospital.model.CitaMedica;
import Group.com.utez.config_hospital.service.CitaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// ¡IMPORTACIÓN DE LISTA ELIMINADA!
// No hay ningún import de colecciones de Java.

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "*")
public class CitaController {

    @Autowired
    private CitaService citaService;

    // Crear cita (POST /api/citas)
    @PostMapping
    public ResponseEntity<CitaMedica> crearCita(@RequestBody CitaMedica cita) {
        CitaMedica nuevaCita = citaService.crearCita(cita);
        return new ResponseEntity<>(nuevaCita, HttpStatus.CREATED);
    }

    // Obtener todas las citas (GET /api/citas)
    @GetMapping
    // *** CAMBIO CRÍTICO: Devuelve un Arreglo (CitaMedica[]) ***
    public ResponseEntity<CitaMedica[]> obtenerTodasLasCitas() {
        CitaMedica[] citas = citaService.obtenerTodasLasCitas();
        return new ResponseEntity<>(citas, HttpStatus.OK);
    }

    // Eliminar cita por ID (DELETE /api/citas/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCita(@PathVariable String id) {
        citaService.eliminarCita(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    /**
     * Endpoint para obtener la Cita con la máxima prioridad (mayor urgencia).
     */
    @GetMapping("/prioridad")
    public ResponseEntity<CitaMedica> obtenerCitaMasUrgente() {
        CitaMedica citaUrgente = citaService.obtenerCitaMasUrgente();

        return citaUrgente != null
                ? new ResponseEntity<>(citaUrgente, HttpStatus.OK)
                : new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Endpoint para obtener el orden de prioridades (retorna arreglo para frontend)
     */
    @GetMapping("/prioridad/orden")
    public ResponseEntity<CitaMedica[]> mostrarCitasOrdenadas() {
        CitaMedica[] arrayOrdenado = citaService.obtenerOrdenPrioridades();
        return new ResponseEntity<>(arrayOrdenado, HttpStatus.OK);
    }

    @DeleteMapping("/prioridad/atender")
    public ResponseEntity<CitaMedica> atenderCitaMasUrgente() {
        CitaMedica citaAtendida = citaService.atenderCitaUrgente();

        return citaAtendida != null
                ? new ResponseEntity<>(citaAtendida, HttpStatus.OK)
                : new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    
    /**
     * Endpoint para atender una cita específica por ID
     */
    @DeleteMapping("/{id}/atender")
    public ResponseEntity<CitaMedica> atenderCitaPorId(@PathVariable String id) {
        CitaMedica citaAtendida = citaService.atenderCitaPorId(id);

        return citaAtendida != null
                ? new ResponseEntity<>(citaAtendida, HttpStatus.OK)
                : new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}