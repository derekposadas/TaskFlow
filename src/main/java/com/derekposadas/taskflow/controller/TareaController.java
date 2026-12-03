package com.derekposadas.taskflow.controller;

import com.derekposadas.taskflow.TaskFlowException;
import com.derekposadas.taskflow.dao.TareaDAO;
import com.derekposadas.taskflow.model.Tarea;
import com.derekposadas.taskflow.utils.Fechas;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * TareaController — Reglas de negocio de las tareas.
 */
public class TareaController {

    public static final List<String> ESTADOS =
        List.of(Tarea.ESTADO_PENDIENTE, Tarea.ESTADO_EN_PROGRESO, Tarea.ESTADO_COMPLETADA);
    public static final List<String> PRIORIDADES =
        List.of(Tarea.PRIORIDAD_BAJA, Tarea.PRIORIDAD_MEDIA, Tarea.PRIORIDAD_ALTA);

    private final TareaDAO dao;
    private final Clock reloj;

    public TareaController() {
        this(new TareaDAO(), Clock.systemDefaultZone());
    }

    public TareaController(TareaDAO dao, Clock reloj) {
        this.dao = dao;
        this.reloj = reloj;
    }

    /** Las tareas nuevas no pueden tener una fecha límite que ya ha pasado. */
    public boolean crear(Tarea t) {
        validar(t);
        if (t.getFechaLimite() != null && Fechas.aLocalDate(t.getFechaLimite()).isBefore(hoy())) {
            throw new TaskFlowException("La fecha límite no puede ser anterior a hoy.");
        }
        return dao.insertar(t);
    }

    public boolean actualizar(Tarea t) {
        validar(t);
        return dao.actualizar(t);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public boolean cambiarEstado(int id, String estado) {
        return dao.cambiarEstado(id, Validar.unoDe(estado, "Estado", ESTADOS));
    }

    public List<Tarea> listarTodas() {
        return dao.listarTodas();
    }

    public List<Tarea> listarPorEstado(String estado) {
        return dao.listarPorEstado(estado);
    }

    public List<Tarea> buscar(String texto) {
        return dao.buscar(texto.trim());
    }

    /** Tareas sin completar vencidas o que vencen en los próximos {@code dias} días. */
    public List<Tarea> listarProximas(int dias) {
        return dao.listarProximas(dias);
    }

    public Tarea obtenerPorId(int id) {
        return dao.obtenerPorId(id);
    }

    public LocalDate hoy() {
        return LocalDate.now(reloj);
    }

    private static void validar(Tarea t) {
        t.setTitulo(Validar.obligatorio(t.getTitulo(), "Título", 200));
        t.setDescripcion(Validar.opcional(t.getDescripcion(), "Descripción", 500));
        t.setEstado(Validar.unoDe(t.getEstado(), "Estado", ESTADOS));
        t.setPrioridad(Validar.unoDe(t.getPrioridad(), "Prioridad", PRIORIDADES));
        Validar.id(t.getIdProyecto(), "un proyecto");
    }
}
