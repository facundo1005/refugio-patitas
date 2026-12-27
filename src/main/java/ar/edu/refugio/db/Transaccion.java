package ar.edu.refugio.db;

import ar.edu.refugio.exception.DatosException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Ejecuta un bloque de código JDBC dentro de una transacción:
 * hace commit si todo sale bien y rollback ante cualquier error.
 */
public final class Transaccion {

    @FunctionalInterface
    public interface Tarea<T> {
        T ejecutar(Connection con) throws SQLException;
    }

    private Transaccion() {
    }

    public static <T> T ejecutar(Tarea<T> tarea, String mensajeError) {
        try (Connection con = ConexionDB.getConexion()) {
            con.setAutoCommit(false);
            try {
                T resultado = tarea.ejecutar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatosException(mensajeError, e);
        }
    }
}
