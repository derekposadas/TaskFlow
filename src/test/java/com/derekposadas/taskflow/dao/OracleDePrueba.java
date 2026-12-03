package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.database.DatabaseConfig;
import com.derekposadas.taskflow.database.DatabaseConnection;
import org.testcontainers.oracle.OracleContainer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Oracle real en Docker para los tests de los DAO. Se arranca una vez para
 * todos los tests y, antes de cada uno, se carga de nuevo sql/taskflow_oracle.sql.
 */
final class OracleDePrueba {

    private static final OracleContainer ORACLE =
        new OracleContainer("gvenzl/oracle-free:23-slim-faststart")
            .withUsername("TASKFLOW")
            .withPassword("taskflow");

    private static final List<String> SENTENCIAS = leerScript(Path.of("sql/taskflow_oracle.sql"));

    private OracleDePrueba() {}

    /** Deja la base de datos como recién instalada, con los datos de ejemplo. */
    static synchronized void preparar() {
        if (!ORACLE.isRunning()) {
            ORACLE.start();
            DatabaseConnection.configurar(new DatabaseConfig(ORACLE.getJdbcUrl(), "TASKFLOW", "taskflow"));
        }
        Connection c = DatabaseConnection.getInstance().getConnection();
        try (Statement st = c.createStatement()) {
            for (String objeto : List.of("TABLE equipo_usuarios", "TABLE tareas", "TABLE proyectos",
                    "TABLE equipos", "TABLE usuarios", "SEQUENCE seq_usuarios", "SEQUENCE seq_proyectos",
                    "SEQUENCE seq_tareas", "SEQUENCE seq_equipos")) {
                try {
                    st.execute("DROP " + objeto);
                } catch (SQLException noExistia) {
                    // La primera vez todavía no hay nada que borrar
                }
            }
            for (String sql : SENTENCIAS) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cargar el script SQL", e);
        }
    }

    /**
     * Divide el script como lo haría SQL*Plus: las sentencias acaban en ';' y
     * los bloques PL/SQL (triggers) en una línea con '/'.
     */
    static List<String> leerScript(Path ruta) {
        List<String> sentencias = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enBloque = false;
        try {
            for (String original : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
                // Quita los comentarios al final de una sentencia: "...;  -- comentario"
                String linea = enBloque ? original : original.replaceFirst(";\\s*--.*$", ";");
                String limpia = linea.strip();
                if (!enBloque && (limpia.isEmpty() || limpia.startsWith("--"))) {
                    continue;
                }
                if (enBloque && limpia.equals("/")) {
                    sentencias.add(actual.toString().strip());
                    actual.setLength(0);
                    enBloque = false;
                    continue;
                }
                if (actual.isEmpty() && limpia.toUpperCase().startsWith("CREATE OR REPLACE TRIGGER")) {
                    enBloque = true;
                }
                actual.append(linea).append('\n');
                if (!enBloque && limpia.endsWith(";")) {
                    String sentencia = actual.toString().strip();
                    sentencias.add(sentencia.substring(0, sentencia.length() - 1));
                    actual.setLength(0);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return sentencias;
    }
}
