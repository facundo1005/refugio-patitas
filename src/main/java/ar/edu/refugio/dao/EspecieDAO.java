package ar.edu.refugio.dao;

import ar.edu.refugio.db.ConexionDB;
import ar.edu.refugio.exception.DatosException;
import ar.edu.refugio.model.Especie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla especie.
 */
public class EspecieDAO {

    public List<Especie> listar() {
        String sql = "SELECT id, nombre FROM especie ORDER BY nombre";
        List<Especie> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Especie(rs.getInt("id"), rs.getString("nombre")));
            }
            return lista;
        } catch (SQLException e) {
            throw new DatosException("Error al obtener las especies.", e);
        }
    }

    public boolean existe(int id) {
        String sql = "SELECT 1 FROM especie WHERE id = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatosException("Error al verificar la especie.", e);
        }
    }
}
