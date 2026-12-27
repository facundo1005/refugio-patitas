package ar.edu.refugio.db;

import ar.edu.refugio.exception.DatosException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Provee conexiones JDBC a la base de datos.
 * Los datos de conexión se leen del archivo db.properties (src/main/resources).
 */
public final class ConexionDB {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private static final String URL;
    private static final String USUARIO;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = ConexionDB.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró el archivo db.properties");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties", e);
        }
        URL = props.getProperty("db.url");
        USUARIO = props.getProperty("db.usuario");
        PASSWORD = props.getProperty("db.password", "");

        try {
            // En un servidor de aplicaciones conviene registrar el driver explícitamente.
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el driver JDBC de MySQL", e);
        }
    }

    private ConexionDB() {
    }

    /**
     * Abre una nueva conexión. Quien la pide es responsable de cerrarla
     * (se recomienda usar try-with-resources).
     */
    public static Connection getConexion() {
        try {
            return DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (SQLException e) {
            throw new DatosException("No se pudo conectar con la base de datos. "
                    + "Verifique que el servidor MySQL esté iniciado.", e);
        }
    }
}
