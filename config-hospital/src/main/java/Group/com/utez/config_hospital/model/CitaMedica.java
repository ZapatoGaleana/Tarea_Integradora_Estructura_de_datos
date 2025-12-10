package Group.com.utez.config_hospital.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

public class CitaMedica {

    private String idCita;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date fecha;
    private String estado;
    private int urgencia;
    private Paciente paciente;
    
    // Campos transitorios para recibir datos del HTML
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String nombrePaciente;
    private String email;
    private String telefono;
    private String motivo;

    public CitaMedica() {}

    public CitaMedica(String idCita, Date fecha, String estado, int urgencia, String nombrePaciente, String email, String telefono, String motivo) {
        this.idCita = idCita;
        this.fecha = fecha;
        this.estado = estado;
        this.urgencia = urgencia;
        this.nombrePaciente = nombrePaciente;
        this.email = email;
        this.telefono = telefono;
        this.motivo = motivo;
    }

    public String getIdCita() { return idCita; }
    public void setIdCita(String idCita) { this.idCita = idCita; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getUrgencia() { return urgencia; }
    public void setUrgencia(int urgencia) { this.urgencia = urgencia; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { 
        this.paciente = paciente;
        if (paciente != null) {
            this.nombrePaciente = paciente.getNombre();
            this.email = paciente.getEmail();
            this.telefono = paciente.getTelefono();
        }
    }

    // Este método siempre devuelve el nombre del paciente si existe, o el campo nombrePaciente como fallback
    // Jackson usa este método cuando serializa a JSON gracias a @JsonGetter
    @com.fasterxml.jackson.annotation.JsonGetter("nombrePaciente")
    public String getNombrePaciente() {
        // Si tenemos el objeto paciente completo, devolvemos su nombre
        if (paciente != null && paciente.getNombre() != null) {
            return paciente.getNombre();
        }
        // Si no, devolvemos el campo nombrePaciente (que debería tener el nombre después de setPaciente)
        return nombrePaciente != null ? nombrePaciente : "";
    }
    public void setNombrePaciente(String nombrePaciente) {
        this.nombrePaciente = nombrePaciente;
    }

    @Override
    public String toString() {
        return "Cita ID: " + idCita + ", Paciente: " + nombrePaciente + ", Estado: " + estado;
    }
}
