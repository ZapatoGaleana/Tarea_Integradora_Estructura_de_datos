package Group.com.utez.config_hospital.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HistorialMedico {

    private String idHistorial;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date fecha;
    private String diagnostico;
    private String tratamiento;
    private String notas;
    private Paciente paciente;
    private String pacienteId; // Para compatibilidad con el frontend

    public HistorialMedico() {}

    public HistorialMedico(String idHistorial, Date fecha, String diagnostico, String tratamiento, String notas, Paciente paciente) {
        this.idHistorial = idHistorial;
        this.fecha = fecha;
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.notas = notas;
        this.paciente = paciente;
    }

    public String getIdHistorial() { return idHistorial; }
    public void setIdHistorial(String idHistorial) { this.idHistorial = idHistorial; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }
    public String getTratamiento() { return tratamiento; }
    public void setTratamiento(String tratamiento) { this.tratamiento = tratamiento; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
    
    @com.fasterxml.jackson.annotation.JsonGetter("paciente")
    public String getPacienteNombre() {
        if (paciente != null) {
            return paciente.getNombre();
        }
        return pacienteId;
    }
    
    @com.fasterxml.jackson.annotation.JsonSetter("paciente")
    public void setPacienteNombre(String pacienteId) {
        this.pacienteId = pacienteId;
    }
    
    public String getPacienteId() {
        if (paciente != null) {
            return paciente.getIdPaciente();
        }
        return pacienteId;
    }
    
    public void setPacienteId(String pacienteId) {
        this.pacienteId = pacienteId;
    }

    @Override
    public String toString() {
        return "ID: " + idHistorial + ", Diagnóstico: " + diagnostico + ", Paciente: " + paciente;
    }
}
