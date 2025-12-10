package Group.com.utez.config_hospital.model;

import Group.com.utez.config_hospital.structures.Lista;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Paciente {

    private String idPaciente;
    private String nombre;
    private int edad;
    private String telefono;
    private String email;
    private String direccion;

    // ESTRUCTURA REQUERIDA: Lista para almacenar las citas
    @JsonIgnore
    private Lista citas;
    
    @JsonIgnore
    private Lista historialClinico;

    // Constructor
    public Paciente(String idPaciente, String nombre, int edad, String telefono, String email, String direccion) {
        this.idPaciente = idPaciente;
        this.nombre = nombre;
        this.edad = edad;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.citas = new Lista();
        this.historialClinico = new Lista();
    }

    // Constructor vacío
    public Paciente() {
        this.citas = new Lista();
        this.historialClinico = new Lista();
    }

    // Getters y Setters
    public String getIdPaciente() { return idPaciente; }
    public void setIdPaciente(String idPaciente) { this.idPaciente = idPaciente; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public Lista getCitas() { return citas; }
    public void setCitas(Lista citas) { this.citas = citas; }
    public Lista getHistorialClinico() { return historialClinico; }
    public void setHistorialClinico(Lista historialClinico) { this.historialClinico = historialClinico; }

    // Métodos de lógica
    public void agregarCita(CitaMedica cita) {
        this.citas.agregar(cita);
    }

    public void mostrarCitasLista() {
        System.out.println("\n--- Citas de " + nombre + " (Lista Enlazada) ---");
        this.citas.mostrar();
        System.out.println("-------------------------------------------------");
    }

    public void eliminarCita(CitaMedica cita) {
        this.citas.eliminar(cita);
    }
}
