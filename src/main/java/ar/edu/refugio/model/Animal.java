package ar.edu.refugio.model;

/**
 * Animal alojado en el refugio.
 */
public class Animal {

    private int id;
    private String nombre;
    private Especie especie;
    private int edad;
    private EstadoAnimal estado = EstadoAnimal.DISPONIBLE;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public EstadoAnimal getEstado() {
        return estado;
    }

    public void setEstado(EstadoAnimal estado) {
        this.estado = estado;
    }

    /** Edad lista para mostrar: "Menos de 1 año", "1 año", "3 años". */
    public String getEdadTexto() {
        if (edad == 0) {
            return "Menos de 1 año";
        }
        return edad == 1 ? "1 año" : edad + " años";
    }

    public boolean isDisponible() {
        return estado == EstadoAnimal.DISPONIBLE;
    }
}
