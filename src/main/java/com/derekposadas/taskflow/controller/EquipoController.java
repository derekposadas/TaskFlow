package com.derekposadas.taskflow.controller;

import com.derekposadas.taskflow.dao.EquipoDAO;
import com.derekposadas.taskflow.model.Equipo;
import com.derekposadas.taskflow.model.Usuario;

import java.util.List;

/**
 * EquipoController — Valida los equipos y gestiona sus miembros.
 */
public class EquipoController {

    private final EquipoDAO dao;

    public EquipoController() {
        this(new EquipoDAO());
    }

    public EquipoController(EquipoDAO dao) {
        this.dao = dao;
    }

    public boolean crear(Equipo e) {
        validar(e);
        return dao.insertar(e);
    }

    public boolean actualizar(Equipo e) {
        validar(e);
        return dao.actualizar(e);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public boolean asignarUsuario(int idEquipo, int idUsuario) {
        Validar.id(idEquipo, "un equipo");
        Validar.id(idUsuario, "un usuario");
        return dao.asignarUsuario(idEquipo, idUsuario);
    }

    public boolean quitarUsuario(int idEquipo, int idUsuario) {
        return dao.quitarUsuario(idEquipo, idUsuario);
    }

    public List<Equipo> listarTodos() {
        return dao.listarTodos();
    }

    public Equipo obtenerPorId(int id) {
        return dao.obtenerPorId(id);
    }

    public List<Usuario> obtenerMiembros(int idEquipo) {
        return dao.obtenerMiembros(idEquipo);
    }

    private static void validar(Equipo e) {
        e.setNombre(Validar.obligatorio(e.getNombre(), "Nombre", 100));
        e.setDescripcion(Validar.opcional(e.getDescripcion(), "Descripción", 300));
    }
}
