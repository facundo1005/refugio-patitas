package ar.edu.refugio.dao;

import ar.edu.refugio.db.ConexionDB;
import ar.edu.refugio.exception.DatosException;
import ar.edu.refugio.model.Animal;
import ar.edu.refugio.model.Especie;
import ar.edu.refugio.model.EstadoAnimal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Acceso a datos de la tabla animal.
 * Todas las consultas usan PreparedStatement para evitar inyección SQL.
 */
public class AnimalDAO {

    private static final String SELECT_BASE =
            "SELECT a.id, a.nombre, a.edad, a.estado, e.id AS especie_id, e.nombre AS especie_nombre "
            + "FROM animal a JOIN especie e ON e.id = a.especie_id ";

    /**
     * Lista animales aplicando filtros opcionales (null = sin filtro).
     */
    public List<Animal> listar(Integer especieId, EstadoAnimal estado) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (especieId != null) {
            sql.append("AND a.especie_id = ? ");
            params.add(especieId);
        }
        if (estado != null) {
            sql.append("AND a.estado = ? ");
            params.add(estado.name());
        }
        sql.append("ORDER BY a.nombre");

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Animal> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DatosException("Error al obtener el listado de animales.", e);
        }
    }

    public Optional<Animal> buscarPorId(int id) {
        String sql = SELECT_BASE + "WHERE a.id = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatosException("Error al buscar el animal.", e);
        }
    }

    public void insertar(Animal animal) {
        String sql = "INSERT INTO animal (nombre, especie_id, edad, estado) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, animal.getNombre());
            ps.setInt(2, animal.getEspecie().getId());
            ps.setInt(3, animal.getEdad());
            ps.setString(4, animal.getEstado().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    animal.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("Error al guardar el animal.", e);
        }
    }

    /**
     * Actualiza los datos editables (nombre, especie y edad).
     * El estado no se edita a mano: lo maneja el circuito de solicitudes.
     */
    public boolean actualizar(Animal animal) {
        String sql = "UPDATE animal SET nombre = ?, especie_id = ?, edad = ? WHERE id = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, animal.getNombre());
            ps.setInt(2, animal.getEspecie().getId());
            ps.setInt(3, animal.getEdad());
            ps.setInt(4, animal.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatosException("Error al actualizar el animal.", e);
        }
    }

    /**
     * Elimina el animal dentro de la transacción recibida.
     */
    public boolean eliminar(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM animal WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lee el estado del animal bloqueando la fila (SELECT ... FOR UPDATE) hasta que
     * termine la transacción. Así dos solicitudes simultáneas no pueden tomar el
     * mismo animal. Devuelve null si el animal no existe.
     */
    public EstadoAnimal bloquearYObtenerEstado(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT estado FROM animal WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? EstadoAnimal.valueOf(rs.getString("estado")) : null;
            }
        }
    }

    public void actualizarEstado(Connection con, int id, EstadoAnimal estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE animal SET estado = ? WHERE id = ?")) {
            ps.setString(1, estado.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Cantidad de animales en cada estado (para la pantalla de inicio). */
    public Map<EstadoAnimal, Integer> contarPorEstado() {
        Map<EstadoAnimal, Integer> resultado = new EnumMap<>(EstadoAnimal.class);
        for (EstadoAnimal e : EstadoAnimal.values()) {
            resultado.put(e, 0);
        }
        String sql = "SELECT estado, COUNT(*) AS cantidad FROM animal GROUP BY estado";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(EstadoAnimal.valueOf(rs.getString("estado")), rs.getInt("cantidad"));
            }
            return resultado;
        } catch (SQLException e) {
            throw new DatosException("Error al contar los animales.", e);
        }
    }

    private Animal mapear(ResultSet rs) throws SQLException {
        Animal a = new Animal();
        a.setId(rs.getInt("id"));
        a.setNombre(rs.getString("nombre"));
        a.setEdad(rs.getInt("edad"));
        a.setEstado(EstadoAnimal.valueOf(rs.getString("estado")));
        a.setEspecie(new Especie(rs.getInt("especie_id"), rs.getString("especie_nombre")));
        return a;
    }
}
