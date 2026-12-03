package com.derekposadas.taskflow.controller;

import com.derekposadas.taskflow.TaskFlowException;
import com.derekposadas.taskflow.dao.ProyectoDAO;
import com.derekposadas.taskflow.model.Proyecto;
import com.derekposadas.taskflow.utils.Fechas;

import java.util.List;

/**
 * ProyectoController — Valida los proyectos y delega en el DAO.
 */
public class ProyectoController {

    public static final List<String> ESTADOS = List.of("Activo", "Pausado", "Finalizado");

    private final ProyectoDAO dao;

    public ProyectoController() {
        this(new ProyectoDAO());
    }

    public ProyectoController(ProyectoDAO dao) {
        this.dao = dao;
    }

    public boolean crear(Proyecto p) {
        validar(p);
        return dao.insertar(p);
    }

    public boolean actualizar(Proyecto p) {
        validar(p);
        return dao.actualizar(p);
    }

    /** Elimina el proyecto y todas sus tareas. */
    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public List<Proyecto> listarTodos() {
        return dao.listarTodos();
    }

    public List<Proyecto> buscar(String texto) {
        return dao.buscar(texto.trim());
    }

    public Proyecto obtenerPorId(int id) {
        return dao.obtenerPorId(id);
    }

    private static void validar(Proyecto p) {
        p.setNombre(Validar.obligatorio(p.getNombre(), "Nombre", 150));
        p.setDescripcion(Validar.opcional(p.getDescripcion(), "Descripción", 500));
        p.setEstado(Validar.unoDe(p.getEstado(), "Estado", ESTADOS));
        if (p.getFechaFin() != null && p.getFechaInicio() != null
                && Fechas.aLocalDate(p.getFechaFin()).isBefore(Fechas.aLocalDate(p.getFechaInicio()))) {
            throw new TaskFlowException("La fecha de fin no puede ser anterior a la de inicio ("
                + Fechas.formatear(p.getFechaInicio()) + ").");
        }
    }
}
