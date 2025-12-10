package Group.com.utez.config_hospital.controller;

import Group.com.utez.config_hospital.model.HistorialMedico;
import Group.com.utez.config_hospital.service.HistorialMedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// ¡IMPORTACIÓN DE LISTA ELIMINADA!

@RestController
@RequestMapping("/api/historiales")
@CrossOrigin(origins = "*")
public class HistorialMedicoController {

    @Autowired
    private HistorialMedicoService historialMedicoService;

    // POST: Para registrar un nuevo historial - DESHABILITADO
    // Los historiales se crean automáticamente al atender una cita
    /*
    @PostMapping
    public ResponseEntity<HistorialMedico> registrarHistorial(@RequestBody HistorialMedico historial) {
        HistorialMedico nuevoHistorial = historialMedicoService.crearHistorial(historial);
        return new ResponseEntity<>(nuevoHistorial, HttpStatus.CREATED);
    }
    */
    
    @PostMapping
    public ResponseEntity<String> registrarHistorial(@RequestBody HistorialMedico historial) {
        return new ResponseEntity<>("El registro manual de historiales está deshabilitado. Los historiales se crean automáticamente al atender una cita.", HttpStatus.METHOD_NOT_ALLOWED);
    }

    // GET: Para obtener la lista completa de historiales
    @GetMapping
    // *** CAMBIO CRÍTICO: Devuelve un Arreglo (HistorialMedico[]) ***
    public ResponseEntity<HistorialMedico[]> listarHistoriales() {
        HistorialMedico[] historiales = historialMedicoService.obtenerTodosLosHistoriales();
        return new ResponseEntity<>(historiales, HttpStatus.OK);
    }

    // DELETE: Para eliminar un historial por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarHistorial(@PathVariable String id) {
        if (historialMedicoService.eliminarHistorial(id)) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistorialMedico> obtenerHistorialPorId(@PathVariable String id) {
        HistorialMedico historial = historialMedicoService.obtenerHistorialPorId(id);
        if (historial != null) {
            return new ResponseEntity<>(historial, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // PUT: Para actualizar un historial existente
    @PutMapping("/{id}")
    public ResponseEntity<HistorialMedico> actualizarHistorial(@PathVariable String id, @RequestBody HistorialMedico historialDetalles) {
        historialDetalles.setIdHistorial(id);

        HistorialMedico historialActualizado = historialMedicoService.actualizarHistorial(historialDetalles);

        if (historialActualizado != null) {
            return new ResponseEntity<>(historialActualizado, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Demuestra la operación 'ultimo' (peek) de la Pila.
     */
    @GetMapping("/acciones/ultima")
    public ResponseEntity<String> verUltimaAccion() {
        String ultimaAccion = historialMedicoService.verUltimaAccion();
        return new ResponseEntity<>(ultimaAccion, HttpStatus.OK);
    }

    /**
     * Demuestra la operación 'eliminar' (pop) de la Pila.
     */
    @DeleteMapping("/acciones/deshacer")
    public ResponseEntity<String> deshacerUltimaAccion() {
        String accionDeshecha = historialMedicoService.deshacerUltimaAccion();
        return new ResponseEntity<>(accionDeshecha, HttpStatus.OK);
    }
}