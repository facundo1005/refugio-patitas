package ar.edu.refugio.controller.form;

import ar.edu.refugio.model.Animal;
import ar.edu.refugio.model.Especie;

import jakarta.mvc.binding.MvcBinding;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.FormParam;

/**
 * Datos del formulario de alta/edición de animales, con sus validaciones.
 * Los campos numéricos se reciben como texto para poder mostrar un mensaje
 * claro si el usuario escribe algo que no es un número.
 */
public class AnimalForm {

    @MvcBinding
    @FormParam("nombre")
    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 60, message = "El nombre no puede superar los 60 caracteres.")
    @Pattern(regexp = "^\\s*\\p{L}[\\p{L}\\s'.-]*$",
             message = "El nombre sólo puede contener letras, espacios, apóstrofos, puntos o guiones.")
    private String nombre;

    @MvcBinding
    @FormParam("especieId")
    @NotBlank(message = "Debe seleccionar una especie.")
    @Pattern(regexp = "^\\d{1,9}$", message = "La especie seleccionada no es válida.")
    private String especieId;

    @MvcBinding
    @FormParam("edad")
    @NotBlank(message = "La edad es obligatoria.")
    @Pattern(regexp = "^\\s*([0-9]|[12][0-9]|30)\\s*$",
             message = "La edad debe ser un número entero entre 0 y 30.")
    private String edad;

    public AnimalForm() {
    }

    /** Crea el formulario precargado con los datos de un animal (para editar). */
    public static AnimalForm desde(Animal a) {
        AnimalForm f = new AnimalForm();
        f.nombre = a.getNombre();
        f.especieId = String.valueOf(a.getEspecie().getId());
        f.edad = String.valueOf(a.getEdad());
        return f;
    }

    /** Convierte el formulario (ya validado) en un objeto del modelo. */
    public Animal aAnimal() {
        Animal a = new Animal();
        a.setNombre(nombre.trim().replaceAll("\\s+", " "));
        a.setEspecie(new Especie(Integer.parseInt(especieId.trim()), null));
        a.setEdad(Integer.parseInt(edad.trim()));
        return a;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecieId() {
        return especieId;
    }

    public void setEspecieId(String especieId) {
        this.especieId = especieId;
    }

    public String getEdad() {
        return edad;
    }

    public void setEdad(String edad) {
        this.edad = edad;
    }
}
