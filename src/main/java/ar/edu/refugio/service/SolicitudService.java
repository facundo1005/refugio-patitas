package ar.edu.refugio.service;

import ar.edu.refugio.dao.AnimalDAO;
import ar.edu.refugio.dao.SolicitudDAO;
import ar.edu.refugio.db.Transaccion;
import ar.edu.refugio.exception.NegocioException;
import ar.edu.refugio.model.EstadoAnimal;
import ar.edu.refugio.model.EstadoSolicitud;
import ar.edu.refugio.model.Solicitud;

import jakarta.enterprise.context.ApplicationScoped;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Reglas de negocio de las solicitudes de adopción.
 *
 * Cada operación que cambia el estado de una solicitud también actualiza el
 * estado del animal, y ambas cosas se hacen en una única transacción JDBC.
 */
@ApplicationScoped
public class SolicitudService {

    private final SolicitudDAO solicitudDAO = new SolicitudDAO();
    private final AnimalDAO animalDAO = new AnimalDAO();

    public List<Solicitud> listar(EstadoSolicitud estado, Integer animalId, String documento) {
        return solicitudDAO.listar(estado, animalId, documento);
    }

    public List<Solicitud> historialAdopciones() {
        return solicitudDAO.historialAdopciones();
    }

    public int contarPendientes() {
        return solicitudDAO.contarPendientes();
    }

    /**
     * Registra una nueva solicitud. Sólo se aceptan animales DISPONIBLES;
     * al registrarla, el animal pasa a EN_PROCESO.
     */
    public void registrar(Solicitud solicitud) {
        int animalId = solicitud.getAnimal().getId();
        Transaccion.ejecutar(con -> {
            EstadoAnimal estado = animalDAO.bloquearYObtenerEstado(con, animalId);
            if (estado == null) {
                throw new NegocioException("El animal seleccionado no existe.");
            }
            if (estado == EstadoAnimal.EN_PROCESO) {
                throw new NegocioException("El animal seleccionado ya tiene una solicitud pendiente "
                        + "(está en proceso de adopción).");
            }
            if (estado == EstadoAnimal.ADOPTADO) {
                throw new NegocioException("El animal seleccionado ya fue adoptado.");
            }
            solicitud.setEstado(EstadoSolicitud.PENDIENTE);
            solicitudDAO.insertar(con, solicitud);
            animalDAO.actualizarEstado(con, animalId, EstadoAnimal.EN_PROCESO);
            return null;
        }, "Error al registrar la solicitud.");
    }

    /** Aprueba una solicitud pendiente: el animal queda ADOPTADO. */
    public void aprobar(int id) {
        Transaccion.ejecutar(con -> {
            Solicitud s = obtenerPendiente(con, id);
            solicitudDAO.resolver(con, id, EstadoSolicitud.APROBADA);
            animalDAO.actualizarEstado(con, s.getAnimal().getId(), EstadoAnimal.ADOPTADO);
            return null;
        }, "Error al aprobar la solicitud.");
    }

    /** Rechaza una solicitud pendiente: el animal vuelve a estar DISPONIBLE. */
    public void rechazar(int id) {
        Transaccion.ejecutar(con -> {
            Solicitud s = obtenerPendiente(con, id);
            solicitudDAO.resolver(con, id, EstadoSolicitud.RECHAZADA);
            animalDAO.actualizarEstado(con, s.getAnimal().getId(), EstadoAnimal.DISPONIBLE);
            return null;
        }, "Error al rechazar la solicitud.");
    }

    /** Elimina una solicitud pendiente: el animal vuelve a estar DISPONIBLE. */
    public void eliminar(int id) {
        Transaccion.ejecutar(con -> {
            Solicitud s = obtenerPendiente(con, id);
            solicitudDAO.eliminar(con, id);
            animalDAO.actualizarEstado(con, s.getAnimal().getId(), EstadoAnimal.DISPONIBLE);
            return null;
        }, "Error al eliminar la solicitud.");
    }

    private Solicitud obtenerPendiente(Connection con, int id) throws SQLException {
        Solicitud s = solicitudDAO.bloquear(con, id)
                .orElseThrow(() -> new NegocioException("La solicitud indicada no existe."));
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new NegocioException("Sólo se pueden modificar solicitudes pendientes. "
                    + "Esta solicitud ya está " + s.getEstado().getDescripcion().toLowerCase() + ".");
        }
        // Bloqueamos también la fila del animal para mantener la consistencia.
        animalDAO.bloquearYObtenerEstado(con, s.getAnimal().getId());
        return s;
    }
}
