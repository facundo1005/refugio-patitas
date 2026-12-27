package ar.edu.refugio.service;

import ar.edu.refugio.dao.AnimalDAO;
import ar.edu.refugio.dao.EspecieDAO;
import ar.edu.refugio.dao.SolicitudDAO;
import ar.edu.refugio.db.Transaccion;
import ar.edu.refugio.exception.NegocioException;
import ar.edu.refugio.model.Animal;
import ar.edu.refugio.model.Especie;
import ar.edu.refugio.model.EstadoAnimal;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;

/**
 * Reglas de negocio de la gestión de animales.
 */
@ApplicationScoped
public class AnimalService {

    private final AnimalDAO animalDAO = new AnimalDAO();
    private final EspecieDAO especieDAO = new EspecieDAO();
    private final SolicitudDAO solicitudDAO = new SolicitudDAO();

    public List<Animal> listar(Integer especieId, EstadoAnimal estado) {
        return animalDAO.listar(especieId, estado);
    }

    public List<Animal> listarDisponibles() {
        return animalDAO.listar(null, EstadoAnimal.DISPONIBLE);
    }

    public List<Especie> listarEspecies() {
        return especieDAO.listar();
    }

    public Map<EstadoAnimal, Integer> contarPorEstado() {
        return animalDAO.contarPorEstado();
    }

    public Animal buscar(int id) {
        return animalDAO.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("El animal solicitado no existe."));
    }

    /** Alta de un animal nuevo: siempre ingresa como DISPONIBLE. */
    public void crear(Animal animal) {
        validarEspecie(animal);
        animal.setEstado(EstadoAnimal.DISPONIBLE);
        animalDAO.insertar(animal);
    }

    public void modificar(Animal animal) {
        validarEspecie(animal);
        if (!animalDAO.actualizar(animal)) {
            throw new NegocioException("El animal que intenta modificar ya no existe.");
        }
    }

    /**
     * Elimina un animal. No se permite si tiene solicitudes de adopción registradas.
     * La verificación y el borrado se hacen en la misma transacción, con la fila bloqueada.
     */
    public String eliminar(int id) {
        return Transaccion.ejecutar(con -> {
            if (animalDAO.bloquearYObtenerEstado(con, id) == null) {
                throw new NegocioException("El animal que intenta eliminar no existe.");
            }
            int solicitudes = solicitudDAO.contarPorAnimal(con, id);
            if (solicitudes > 0) {
                throw new NegocioException("No se puede eliminar el animal porque tiene "
                        + solicitudes + (solicitudes == 1 ? " solicitud" : " solicitudes")
                        + " de adopción registrada" + (solicitudes == 1 ? "." : "s."));
            }
            Animal animal = animalDAO.buscarPorId(id).orElseThrow();
            animalDAO.eliminar(con, id);
            return animal.getNombre();
        }, "Error al eliminar el animal.");
    }

    private void validarEspecie(Animal animal) {
        if (animal.getEspecie() == null || !especieDAO.existe(animal.getEspecie().getId())) {
            throw new NegocioException("La especie seleccionada no es válida.");
        }
    }
}
