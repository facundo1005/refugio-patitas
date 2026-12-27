package ar.edu.refugio.controller.form;

import ar.edu.refugio.model.Animal;
import ar.edu.refugio.model.Solicitud;

import jakarta.mvc.binding.MvcBinding;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.FormParam;

/**
 * Datos del formulario de nueva solicitud de adopción, con sus validaciones.
 */
public class SolicitudForm {

    private static final String REGEX_NOMBRE = "^\\s*\\p{L}[\\p{L}\\s'.-]*$";

    @MvcBinding
    @FormParam("animalId")
    @NotBlank(message = "Debe seleccionar un animal.")
    @Pattern(regexp = "^\\d{1,9}$", message = "El animal seleccionado no es válido.")
    private String animalId;

    @MvcBinding
    @FormParam("nombre")
    @NotBlank(message = "El nombre del adoptante es obligatorio.")
    @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres.")
    @Pattern(regexp = REGEX_NOMBRE, message = "El nombre sólo puede contener letras y espacios.")
    private String nombre;

    @MvcBinding
    @FormParam("apellido")
    @NotBlank(message = "El apellido del adoptante es obligatorio.")
    @Size(min = 2, max = 60, message = "El apellido debe tener entre 2 y 60 caracteres.")
    @Pattern(regexp = REGEX_NOMBRE, message = "El apellido sólo puede contener letras y espacios.")
    private String apellido;

    @MvcBinding
    @FormParam("documento")
    @NotBlank(message = "El documento es obligatorio.")
    @Pattern(regexp = "^\\s*\\d{7,8}\\s*$",
             message = "El documento debe tener 7 u 8 dígitos, sin puntos ni espacios.")
    private String documento;

    @MvcBinding
    @FormParam("telefono")
    @NotBlank(message = "El teléfono es obligatorio.")
    @Pattern(regexp = "^\\s*\\+?[0-9(][0-9 ()-]{5,18}\\s*$",
             message = "El teléfono debe tener entre 6 y 20 caracteres (números, espacios, guiones, paréntesis y +).")
    private String telefono;

    @MvcBinding
    @FormParam("observaciones")
    @Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres.")
    private String observaciones;

    /** Convierte el formulario (ya validado) en un objeto del modelo. */
    public Solicitud aSolicitud() {
        Animal a = new Animal();
        a.setId(Integer.parseInt(animalId.trim()));

        Solicitud s = new Solicitud();
        s.setAnimal(a);
        s.setNombre(normalizar(nombre));
        s.setApellido(normalizar(apellido));
        s.setDocumento(documento.trim());
        s.setTelefono(normalizar(telefono));
        String obs = observaciones == null ? "" : observaciones.trim();
        s.setObservaciones(obs.isEmpty() ? null : obs);
        return s;
    }

    private static String normalizar(String texto) {
        return texto.trim().replaceAll("\\s+", " ");
    }

    public String getAnimalId() {
        return animalId;
    }

    public void setAnimalId(String animalId) {
        this.animalId = animalId;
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

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
