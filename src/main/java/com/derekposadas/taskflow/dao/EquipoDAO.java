package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.model.Equipo;
import com.derekposadas.taskflow.model.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * EquipoDAO — Acceso a datos para las tablas EQUIPOS y EQUIPO_USUARIOS.
 */
public class EquipoDAO extends BaseDAO {

    private static final String SELECT = "SELECT id, nombre, descripcion, fecha_alta FROM equipos ";

    public boolean insertar(Equipo e) {
        return actualizar("crear el equipo", null,
            "INSERT INTO equipos (nombre, descripcion) VALUES (?, ?)",
            e.getNombre(), e.getDescripcion()) > 0;
    }

    /** Añade un usuario al equipo (tabla equipo_usuarios). */
    public boolean asignarUsuario(int idEquipo, int idUsuario) {
        return actualizar("añadir el miembro", "Ese usuario ya es miembro del equipo.",
            "INSERT INTO equipo_usuarios (id_equipo, id_usuario) VALUES (?, ?)",
            idEquipo, idUsuario) > 0;
    }

    public List<Equipo> listarTodos() {
        return consultar("cargar los equipos", SELECT + "ORDER BY nombre", EquipoDAO::mapear);
    }

    public Equipo obtenerPorId(int id) {
        return consultarUno("cargar el equipo", SELECT + "WHERE id = ?", EquipoDAO::mapear, id);
    }

    /** Usuarios que pertenecen a un equipo. */
    public List<Usuario> obtenerMiembros(int idEquipo) {
        return consultar("cargar los miembros del equipo",
            "SELECT u.id, u.nombre, u.email, u.rol, u.fecha_alta FROM usuarios u "
            + "JOIN equipo_usuarios eu ON u.id = eu.id_usuario WHERE eu.id_equipo = ? ORDER BY u.nombre",
            UsuarioDAO::mapear, idEquipo);
    }

    public boolean actualizar(Equipo e) {
        return actualizar("guardar el equipo", null,
            "UPDATE equipos SET nombre = ?, descripcion = ? WHERE id = ?",
            e.getNombre(), e.getDescripcion(), e.getId()) > 0;
    }

    /**
     * Elimina el equipo y sus membresías. Sus proyectos se conservan, sin
     * equipo asignado. Todo en una transacción: si algo falla no se borra nada.
     */
    public boolean eliminar(int id) {
        return enTransaccion("eliminar el equipo", c -> {
            ejecutar(c, "UPDATE proyectos SET id_equipo = NULL WHERE id_equipo = ?", id);
            ejecutar(c, "DELETE FROM equipo_usuarios WHERE id_equipo = ?", id);
            return ejecutar(c, "DELETE FROM equipos WHERE id = ?", id) > 0;
        });
    }

    public boolean quitarUsuario(int idEquipo, int idUsuario) {
        return actualizar("quitar el miembro", null,
            "DELETE FROM equipo_usuarios WHERE id_equipo = ? AND id_usuario = ?",
            idEquipo, idUsuario) > 0;
    }

    private static Equipo mapear(ResultSet rs) throws SQLException {
        return new Equipo(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getDate("fecha_alta")
        );
    }
}
