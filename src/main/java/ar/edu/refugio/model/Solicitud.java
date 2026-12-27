package ar.edu.refugio.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Solicitud de adopción de un animal realizada por un adoptante.
 */
public class Solicitud {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private Animal animal;
    private String nombre;
    private String apellido;
    private String documento;
    private String telefono;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaResolucion;
    private String observaciones;
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public LocalDateTime getFechaResolucion() {
        return fechaResolucion;
    }

    public void setFechaResolucion(LocalDateTime fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    // ----- Métodos de ayuda para las vistas -----

    public String getNombreCompleto() {
        return apellido + ", " + nombre;
    }

    public boolean isPendiente() {
        return estado == EstadoSolicitud.PENDIENTE;
    }

    public String getFechaSolicitudTexto() {
        return fechaSolicitud == null ? "" : fechaSolicitud.format(FORMATO);
    }

    public String getFechaResolucionTexto() {
        return fechaResolucion == null ? "-" : fechaResolucion.format(FORMATO);
    }
}
