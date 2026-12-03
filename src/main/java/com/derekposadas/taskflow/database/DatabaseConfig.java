package com.derekposadas.taskflow.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Datos de conexión a Oracle.
 *
 * Se leen, por orden de prioridad, de:
 * <ol>
 *   <li>Variables de entorno {@code TASKFLOW_DB_URL}, {@code TASKFLOW_DB_USER} y {@code TASKFLOW_DB_PASSWORD}.</li>
 *   <li>El archivo {@code taskflow.properties} de la carpeta desde la que se lanza la aplicación
 *       o de {@code ~/.taskflow/} (claves {@code db.url}, {@code db.user} y {@code db.password}).</li>
 *   <li>Los valores por defecto de una instalación local de Oracle XE.</li>
 * </ol>
 */
public record DatabaseConfig(String url, String usuario, String password) {

    public static final String URL_POR_DEFECTO = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";
    public static final String USUARIO_POR_DEFECTO = "TASKFLOW";
    public static final String PASSWORD_POR_DEFECTO = "1234";

    static final String ARCHIVO = "taskflow.properties";

    public static DatabaseConfig cargar() {
        Properties archivo = leerArchivo(Path.of(ARCHIVO), Path.of(System.getProperty("user.home"), ".taskflow", ARCHIVO));
        return new DatabaseConfig(
            valor("TASKFLOW_DB_URL", archivo, "db.url", URL_POR_DEFECTO),
            valor("TASKFLOW_DB_USER", archivo, "db.user", USUARIO_POR_DEFECTO),
            valor("TASKFLOW_DB_PASSWORD", archivo, "db.password", PASSWORD_POR_DEFECTO)
        );
    }

    /** Lee el primer archivo de propiedades que exista. */
    static Properties leerArchivo(Path... rutas) {
        Properties props = new Properties();
        for (Path ruta : rutas) {
            if (Files.isRegularFile(ruta)) {
                try (InputStream in = Files.newInputStream(ruta)) {
                    props.load(in);
                    return props;
                } catch (IOException e) {
                    System.err.println("[TaskFlow] No se pudo leer " + ruta + ": " + e.getMessage());
                }
            }
        }
        return props;
    }

    private static String valor(String variable, Properties archivo, String clave, String porDefecto) {
        String env = System.getenv(variable);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String prop = archivo.getProperty(clave);
        return (prop != null && !prop.isBlank()) ? prop.trim() : porDefecto;
    }

    @Override
    public String toString() {
        return "DatabaseConfig[url=" + url + ", usuario=" + usuario + "]"; // nunca la contraseña
    }
}
