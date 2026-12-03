package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.model.Tarea;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * TareaDAO — Acceso a datos para la tabla TAREAS.
 */
public class TareaDAO extends BaseDAO {

    private static final String SELECT =
        "SELECT t.id, t.titulo, t.descripcion, t.estado, t.prioridad, "
        + "       t.fecha_inicio, t.fecha_limite, t.id_proyecto, t.id_usuario, "
        + "       p.nombre AS nombre_proyecto, u.nombre AS nombre_usuario "
        + "FROM tareas t "
        + "JOIN proyectos p ON t.id_proyecto = p.id "
        + "LEFT JOIN usuarios u ON t.id_usuario = u.id ";

    // Primero lo urgente: sin completar, por fecha límite y prioridad
    private static final String ORDEN =
        "ORDER BY CASE t.estado WHEN 'Completada' THEN 1 ELSE 0 END, "
        + "t.fecha_limite NULLS LAST, "
        + "CASE t.prioridad WHEN 'Alta' THEN 0 WHEN 'Media' THEN 1 ELSE 2 END, t.id";

    public boolean insertar(Tarea t) {
        return actualizar("crear la tarea", null,
            "INSERT INTO tareas (titulo, descripcion, estado, prioridad, fecha_limite, id_proyecto, id_usuario) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
            t.getTitulo(), t.getDescripcion(), t.getEstado(), t.getPrioridad(),
            t.getFechaLimite(), t.getIdProyecto(), idONulo(t.getIdUsuario())) > 0;
    }

    public List<Tarea> listarTodas() {
        return consultar("cargar las tareas", SELECT + ORDEN, TareaDAO::mapear);
    }

    /** Filtra por estado: Pendiente | En Progreso | Completada. */
    public List<Tarea> listarPorEstado(String estado) {
        return consultar("filtrar las tareas", SELECT + "WHERE t.estado = ? " + ORDEN, TareaDAO::mapear, estado);
    }

    /** Busca tareas por título o descripción. */
    public List<Tarea> buscar(String texto) {
        String patron = "%" + texto.toUpperCase() + "%";
        return consultar("buscar tareas",
            SELECT + "WHERE UPPER(t.titulo) LIKE ? OR UPPER(t.descripcion) LIKE ? " + ORDEN,
            TareaDAO::mapear, patron, patron);
    }

    /** Tareas sin completar cuya fecha límite ya ha pasado o llega en los próximos días. */
    public List<Tarea> listarProximas(int dias) {
        return consultar("cargar las próximas tareas",
            SELECT + "WHERE t.estado <> 'Completada' AND t.fecha_limite < TRUNC(SYSDATE) + ? + 1 " + ORDEN,
            TareaDAO::mapear, dias);
    }

    public Tarea obtenerPorId(int id) {
        return consultarUno("cargar la tarea", SELECT + "WHERE t.id = ?", TareaDAO::mapear, id);
    }

    public boolean actualizar(Tarea t) {
        return actualizar("guardar la tarea", null,
            "UPDATE tareas SET titulo = ?, descripcion = ?, estado = ?, prioridad = ?, "
            + "fecha_limite = ?, id_proyecto = ?, id_usuario = ? WHERE id = ?",
            t.getTitulo(), t.getDescripcion(), t.getEstado(), t.getPrioridad(),
            t.getFechaLimite(), t.getIdProyecto(), idONulo(t.getIdUsuario()), t.getId()) > 0;
    }

    /** Cambia solo el estado de una tarea. */
    public boolean cambiarEstado(int idTarea, String nuevoEstado) {
        return actualizar("cambiar el estado", null,
            "UPDATE tareas SET estado = ? WHERE id = ?", nuevoEstado, idTarea) > 0;
    }

    public boolean eliminar(int id) {
        return actualizar("eliminar la tarea", null, "DELETE FROM tareas WHERE id = ?", id) > 0;
    }

    private static Tarea mapear(ResultSet rs) throws SQLException {
        return new Tarea(
            rs.getInt("id"),
            rs.getString("titulo"),
            rs.getString("descripcion"),
            rs.getString("estado"),
            rs.getString("prioridad"),
            rs.getDate("fecha_inicio"),
            rs.getDate("fecha_limite"),
            rs.getInt("id_proyecto"),
            rs.getInt("id_usuario"),
            rs.getString("nombre_proyecto"),
            rs.getString("nombre_usuario")
        );
    }
}
