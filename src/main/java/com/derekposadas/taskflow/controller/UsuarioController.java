package com.derekposadas.taskflow.controller;

import com.derekposadas.taskflow.dao.UsuarioDAO;
import com.derekposadas.taskflow.model.Usuario;

import java.util.List;

/**
 * UsuarioController — Valida los datos de los usuarios y delega en el DAO.
 * Los errores llegan como {@link com.derekposadas.taskflow.TaskFlowException} con un mensaje para el usuario.
 */
public class UsuarioController {

    public static final List<String> ROLES = List.of("Admin", "Desarrollador", "Diseñador", "Tester", "Miembro");

    private final UsuarioDAO dao;

    public UsuarioController() {
        this(new UsuarioDAO());
    }

    public UsuarioController(UsuarioDAO dao) {
        this.dao = dao;
    }

    public boolean crear(Usuario u) {
        validar(u);
        return dao.insertar(u);
    }

    public boolean actualizar(Usuario u) {
        validar(u);
        return dao.actualizar(u);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public List<Usuario> listarTodos() {
        return dao.listarTodos();
    }

    public List<Usuario> buscar(String texto) {
        return dao.buscar(texto.trim());
    }

    public Usuario obtenerPorId(int id) {
        return dao.obtenerPorId(id);
    }

    private static void validar(Usuario u) {
        u.setNombre(Validar.obligatorio(u.getNombre(), "Nombre", 100));
        u.setEmail(Validar.email(u.getEmail()));
        u.setRol(Validar.unoDe(u.getRol(), "Rol", ROLES));
    }
}
