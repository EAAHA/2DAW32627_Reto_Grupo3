package com.grupo3.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utilidad para gestionar la conexión JDBC a MySQL 8.4 leyendo
 * la configuración desde src/main/resources/db.properties.
 */
public final class ConexionBD {

    private static final String PROPERTIES_PATH = "/db.properties";
    private static String url;
    private static String user;
    private static String password;

    static {
        cargarConfiguracion();
    }

    private ConexionBD() {
    }

    private static void cargarConfiguracion() {
        Properties props = new Properties();
        try (InputStream is = ConexionBD.class.getResourceAsStream(PROPERTIES_PATH)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Error al leer " + PROPERTIES_PATH + ": " + e.getMessage());
        }

        url = obtenerValor(props, "db.url", "DB_URL");
        user = obtenerValor(props, "db.user", "DB_USER");
        password = obtenerValor(props, "db.password", "DB_PASSWORD");

        if (url == null || user == null || password == null) {
            throw new ExceptionInInitializerError(
                    "Falta configuración de base de datos. Copia db.properties.example a db.properties.");
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("No se encontró el driver JDBC de MySQL: " + e.getMessage());
        }
    }

    private static String obtenerValor(Properties props, String propKey, String envKey) {
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String val = props.getProperty(propKey);
        return (val != null && !val.isBlank()) ? val.trim() : null;
    }

    /**
     * Abre una nueva conexión JDBC a la base de datos.
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
