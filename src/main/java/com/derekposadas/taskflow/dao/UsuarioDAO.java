package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.model.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * UsuarioDAO — Acceso a datos para la tabla USUARIOS.
 */
public class UsuarioDAO extends BaseDAO {

    private static final String SELECT = "SELECT id, nombre, email, rol, fecha_alta FROM usuarios ";
    private static final String EMAIL_DUPLICADO = "Ya existe un usuario con ese email.";

    public boolean insertar(Usuario u) {
        return actualizar("crear el usuario", EMAIL_DUPLICADO,
            "INSERT INTO usuarios (nombre, email, rol) VALUES (?, ?, ?)",
            u.getNombre(), u.getEmail(), u.getRol()) > 0;
    }

    public List<Usuario> listarTodos() {
        return consultar("cargar los usuarios", SELECT + "ORDER BY nombre", UsuarioDAO::mapear);
    }

    /** Busca usuarios cuyo nombre o email contenga el texto, sin distinguir mayúsculas. */
    public List<Usuario> buscar(String texto) {
        String patron = "%" + texto.toUpperCase() + "%";
        return consultar("buscar usuarios",
            SELECT + "WHERE UPPER(nombre) LIKE ? OR UPPER(email) LIKE ? ORDER BY nombre",
            UsuarioDAO::mapear, patron, patron);
    }

    public Usuario obtenerPorId(int id) {
        return consultarUno("cargar el usuario", SELECT + "WHERE id = ?", UsuarioDAO::mapear, id);
    }

    public boolean actualizar(Usuario u) {
        return actualizar("guardar el usuario", EMAIL_DUPLICADO,
            "UPDATE usuarios SET nombre = ?, email = ?, rol = ? WHERE id = ?",
            u.getNombre(), u.getEmail(), u.getRol(), u.getId()) > 0;
    }

    /**
     * Elimina el usuario. Sus tareas quedan sin asignar y deja de ser miembro de
     * sus equipos; todo en una transacción.
     */
    public boolean eliminar(int id) {
        return enTransaccion("eliminar el usuario", c -> {
            ejecutar(c, "UPDATE tareas SET id_usuario = NULL WHERE id_usuario = ?", id);
            ejecutar(c, "DELETE FROM equipo_usuarios WHERE id_usuario = ?", id);
            return ejecutar(c, "DELETE FROM usuarios WHERE id = ?", id) > 0;
        });
    }

    static Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("email"),
            rs.getString("rol"),
            rs.getDate("fecha_alta")
        );
    }
}
