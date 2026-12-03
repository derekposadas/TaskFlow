package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.model.Proyecto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * ProyectoDAO — Acceso a datos para la tabla PROYECTOS.
 */
public class ProyectoDAO extends BaseDAO {

    private static final String SELECT =
        "SELECT p.id, p.nombre, p.descripcion, p.estado, p.fecha_inicio, p.fecha_fin, "
        + "       p.id_equipo, e.nombre AS nombre_equipo "
        + "FROM proyectos p LEFT JOIN equipos e ON p.id_equipo = e.id ";

    public boolean insertar(Proyecto p) {
        return actualizar("crear el proyecto", null,
            "INSERT INTO proyectos (nombre, descripcion, estado, fecha_fin, id_equipo) VALUES (?, ?, ?, ?, ?)",
            p.getNombre(), p.getDescripcion(), p.getEstado(), p.getFechaFin(), idONulo(p.getIdEquipo())) > 0;
    }

    public List<Proyecto> listarTodos() {
        return consultar("cargar los proyectos", SELECT + "ORDER BY p.nombre", ProyectoDAO::mapear);
    }

    /** Busca proyectos por nombre o descripción. */
    public List<Proyecto> buscar(String texto) {
        String patron = "%" + texto.toUpperCase() + "%";
        return consultar("buscar proyectos",
            SELECT + "WHERE UPPER(p.nombre) LIKE ? OR UPPER(p.descripcion) LIKE ? ORDER BY p.nombre",
            ProyectoDAO::mapear, patron, patron);
    }

    public Proyecto obtenerPorId(int id) {
        return consultarUno("cargar el proyecto", SELECT + "WHERE p.id = ?", ProyectoDAO::mapear, id);
    }

    public boolean actualizar(Proyecto p) {
        return actualizar("guardar el proyecto", null,
            "UPDATE proyectos SET nombre = ?, descripcion = ?, estado = ?, fecha_fin = ?, id_equipo = ? WHERE id = ?",
            p.getNombre(), p.getDescripcion(), p.getEstado(), p.getFechaFin(), idONulo(p.getIdEquipo()), p.getId()) > 0;
    }

    /** Elimina el proyecto junto con sus tareas, en una transacción. */
    public boolean eliminar(int id) {
        return enTransaccion("eliminar el proyecto", c -> {
            ejecutar(c, "DELETE FROM tareas WHERE id_proyecto = ?", id);
            return ejecutar(c, "DELETE FROM proyectos WHERE id = ?", id) > 0;
        });
    }

    private static Proyecto mapear(ResultSet rs) throws SQLException {
        return new Proyecto(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getString("estado"),
            rs.getDate("fecha_inicio"),
            rs.getDate("fecha_fin"),
            rs.getInt("id_equipo"),
            rs.getString("nombre_equipo")
        );
    }
}
