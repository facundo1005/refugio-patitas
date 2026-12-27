package ar.edu.refugio.dao;

import ar.edu.refugio.db.ConexionDB;
import ar.edu.refugio.exception.DatosException;
import ar.edu.refugio.model.Animal;
import ar.edu.refugio.model.Especie;
import ar.edu.refugio.model.EstadoAnimal;
import ar.edu.refugio.model.EstadoSolicitud;
import ar.edu.refugio.model.Solicitud;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de la tabla solicitud.
 * Los métodos que reciben una Connection participan de una transacción
 * administrada por la capa de servicio.
 */
public class SolicitudDAO {

    private static final String SELECT_BASE =
            "SELECT s.id, s.nombre, s.apellido, s.documento, s.telefono, s.fecha_solicitud, "
            + "s.fecha_resolucion, s.observaciones, s.estado, "
            + "a.id AS animal_id, a.nombre AS animal_nombre, a.edad AS animal_edad, a.estado AS animal_estado, "
            + "e.id AS especie_id, e.nombre AS especie_nombre "
            + "FROM solicitud s "
            + "JOIN animal a ON a.id = s.animal_id "
            + "JOIN especie e ON e.id = a.especie_id ";

    /**
     * Lista solicitudes con filtros opcionales (null = sin filtro).
     * El documento se busca por coincidencia parcial (empieza con...).
     */
    public List<Solicitud> listar(EstadoSolicitud estado, Integer animalId, String documento) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (estado != null) {
            sql.append("AND s.estado = ? ");
            params.add(estado.name());
        }
        if (animalId != null) {
            sql.append("AND s.animal_id = ? ");
            params.add(animalId);
        }
        if (documento != null) {
            sql.append("AND s.documento LIKE ? ");
            params.add(documento + "%");
        }
        sql.append("ORDER BY s.fecha_solicitud DESC, s.id DESC");
        return consultar(sql.toString(), params, "Error al obtener las solicitudes.");
    }

    /** Historial de adopciones: solicitudes aprobadas, de la más reciente a la más antigua. */
    public List<Solicitud> historialAdopciones() {
        String sql = SELECT_BASE + "WHERE s.estado = ? ORDER BY s.fecha_resolucion DESC, s.id DESC";
        return consultar(sql, List.of(EstadoSolicitud.APROBADA.name()),
                "Error al obtener el historial de adopciones.");
    }

    public Optional<Solicitud> buscarPorId(int id) {
        List<Solicitud> r = consultar(SELECT_BASE + "WHERE s.id = ?", List.of(id),
                "Error al buscar la solicitud.");
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    public int contarPendientes() {
        String sql = "SELECT COUNT(*) FROM solicitud WHERE estado = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, EstadoSolicitud.PENDIENTE.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatosException("Error al contar las solicitudes.", e);
        }
    }

    /** Cantidad de solicitudes (de cualquier estado) que tiene un animal. */
    public int contarPorAnimal(Connection con, int animalId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM solicitud WHERE animal_id = ?")) {
            ps.setInt(1, animalId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void insertar(Connection con, Solicitud s) throws SQLException {
        String sql = "INSERT INTO solicitud (animal_id, nombre, apellido, documento, telefono, "
                + "observaciones, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getAnimal().getId());
            ps.setString(2, s.getNombre());
            ps.setString(3, s.getApellido());
            ps.setString(4, s.getDocumento());
            ps.setString(5, s.getTelefono());
            ps.setString(6, s.getObservaciones());
            ps.setString(7, s.getEstado().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    s.setId(keys.getInt(1));
                }
            }
        }
    }

    /**
     * Obtiene animal y estado de la solicitud bloqueando la fila hasta el fin
     * de la transacción. Devuelve vacío si no existe.
     */
    public Optional<Solicitud> bloquear(Connection con, int id) throws SQLException {
        String sql = "SELECT id, animal_id, estado FROM solicitud WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Solicitud s = new Solicitud();
                s.setId(rs.getInt("id"));
                Animal a = new Animal();
                a.setId(rs.getInt("animal_id"));
                s.setAnimal(a);
                s.setEstado(EstadoSolicitud.valueOf(rs.getString("estado")));
                return Optional.of(s);
            }
        }
    }

    /** Cambia el estado y registra la fecha de resolución. */
    public void resolver(Connection con, int id, EstadoSolicitud nuevoEstado) throws SQLException {
        String sql = "UPDATE solicitud SET estado = ?, fecha_resolucion = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM solicitud WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ----- privados -----

    private List<Solicitud> consultar(String sql, List<?> params, String mensajeError) {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Solicitud> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DatosException(mensajeError, e);
        }
    }

    private Solicitud mapear(ResultSet rs) throws SQLException {
        Animal a = new Animal();
        a.setId(rs.getInt("animal_id"));
        a.setNombre(rs.getString("animal_nombre"));
        a.setEdad(rs.getInt("animal_edad"));
        a.setEstado(EstadoAnimal.valueOf(rs.getString("animal_estado")));
        a.setEspecie(new Especie(rs.getInt("especie_id"), rs.getString("especie_nombre")));

        Solicitud s = new Solicitud();
        s.setId(rs.getInt("id"));
        s.setAnimal(a);
        s.setNombre(rs.getString("nombre"));
        s.setApellido(rs.getString("apellido"));
        s.setDocumento(rs.getString("documento"));
        s.setTelefono(rs.getString("telefono"));
        s.setFechaSolicitud(rs.getObject("fecha_solicitud", LocalDateTime.class));
        s.setFechaResolucion(rs.getObject("fecha_resolucion", LocalDateTime.class));
        s.setObservaciones(rs.getString("observaciones"));
        s.setEstado(EstadoSolicitud.valueOf(rs.getString("estado")));
        return s;
    }
}
