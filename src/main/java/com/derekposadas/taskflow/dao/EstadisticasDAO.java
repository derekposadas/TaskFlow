package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.model.Resumen;

/**
 * Cifras para el panel de inicio, en una sola consulta.
 */
public class EstadisticasDAO extends BaseDAO {

    public Resumen obtenerResumen() {
        return consultarUno("cargar el resumen",
            "SELECT "
            + " (SELECT COUNT(*) FROM tareas WHERE estado = 'Pendiente') AS pendientes,"
            + " (SELECT COUNT(*) FROM tareas WHERE estado = 'En Progreso') AS en_progreso,"
            + " (SELECT COUNT(*) FROM tareas WHERE estado = 'Completada') AS completadas,"
            + " (SELECT COUNT(*) FROM tareas WHERE estado <> 'Completada' AND fecha_limite < TRUNC(SYSDATE)) AS vencidas,"
            + " (SELECT COUNT(*) FROM proyectos WHERE estado = 'Activo') AS proyectos_activos,"
            + " (SELECT COUNT(*) FROM usuarios) AS usuarios,"
            + " (SELECT COUNT(*) FROM equipos) AS equipos "
            + "FROM dual",
            rs -> new Resumen(
                rs.getInt("pendientes"),
                rs.getInt("en_progreso"),
                rs.getInt("completadas"),
                rs.getInt("vencidas"),
                rs.getInt("proyectos_activos"),
                rs.getInt("usuarios"),
                rs.getInt("equipos")
            ));
    }
}
