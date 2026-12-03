package com.derekposadas.taskflow.database;

import com.derekposadas.taskflow.TaskFlowException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión JDBC compartida por toda la aplicación (Singleton).
 *
 * Si la conexión se cae, se vuelve a abrir en la siguiente petición. Si Oracle
 * no responde, lanza una {@link TaskFlowException} con un mensaje para el usuario.
 */
public final class DatabaseConnection {

    private static DatabaseConnection instancia;

    private final DatabaseConfig config;
    private Connection conexion;

    private DatabaseConnection(DatabaseConfig config) {
        this.config = config;
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instancia == null) {
            instancia = new DatabaseConnection(DatabaseConfig.cargar());
        }
        return instancia;
    }

    /** Cambia la base de datos a la que se conecta la aplicación (se usa en los tests). */
    public static synchronized void configurar(DatabaseConfig config) {
        if (instancia != null) {
            instancia.cerrar();
        }
        instancia = new DatabaseConnection(config);
    }

    public DatabaseConfig getConfig() {
        return config;
    }

    public synchronized Connection getConnection() {
        try {
            if (conexion == null || !conexion.isValid(3)) {
                cerrar();
                conexion = DriverManager.getConnection(config.url(), config.usuario(), config.password());
            }
            return conexion;
        } catch (SQLException e) {
            conexion = null;
            throw new TaskFlowException(mensajeError(e), e);
        }
    }

    private String mensajeError(SQLException e) {
        String detalle = switch (e.getErrorCode()) {
            case 1017 -> "El usuario o la contraseña de la base de datos no son correctos.";
            case 12505, 12514 -> "Oracle está arrancado pero no reconoce el servicio indicado en la URL.";
            default -> "Comprueba que Oracle está arrancado y que la URL es correcta.";
        };
        return "No se puede conectar con la base de datos.\n\n" + detalle
            + "\n\nURL: " + config.url()
            + "\nUsuario: " + config.usuario()
            + "\n\nPuedes cambiar estos datos en el archivo taskflow.properties."
            + "\n\nError de Oracle: " + e.getMessage();
    }

    public synchronized void cerrar() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ignorado) {
                // Ya estaba cerrada o caída
            }
            conexion = null;
        }
    }
}
