package com.derekposadas.taskflow.controller;

import com.derekposadas.taskflow.TaskFlowException;
import com.derekposadas.taskflow.dao.ProyectoDAO;
import com.derekposadas.taskflow.dao.TareaDAO;
import com.derekposadas.taskflow.dao.UsuarioDAO;
import com.derekposadas.taskflow.model.Proyecto;
import com.derekposadas.taskflow.model.Tarea;
import com.derekposadas.taskflow.model.Usuario;
import com.derekposadas.taskflow.utils.Fechas;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Las reglas de los controladores, con DAO falsos: no hace falta base de datos.
 */
class ValidacionTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 3);
    private static final Clock RELOJ = Clock.fixed(HOY.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());

    /** DAO que guarda en memoria lo que recibe. */
    static class TareaDAOFalso extends TareaDAO {
        final List<Tarea> guardadas = new ArrayList<>();
        @Override public boolean insertar(Tarea t) { guardadas.add(t); return true; }
        @Override public boolean actualizar(Tarea t) { guardadas.add(t); return true; }
        @Override public boolean cambiarEstado(int id, String estado) { return true; }
    }

    static class UsuarioDAOFalso extends UsuarioDAO {
        final List<Usuario> guardados = new ArrayList<>();
        @Override public boolean insertar(Usuario u) { guardados.add(u); return true; }
    }

    private final TareaDAOFalso tareas = new TareaDAOFalso();
    private final TareaController tareaController = new TareaController(tareas, RELOJ);

    private static Tarea tarea(String titulo, LocalDate limite) {
        return new Tarea(titulo, "  ", Tarea.ESTADO_PENDIENTE, Tarea.PRIORIDAD_ALTA,
            limite == null ? null : Fechas.aDate(limite), 1, 0);
    }

    @Test
    void guardaLaTareaConLosTextosLimpios() {
        tareaController.crear(tarea("  Preparar demo  ", HOY));

        Tarea guardada = tareas.guardadas.get(0);
        assertEquals("Preparar demo", guardada.getTitulo());
        assertNull(guardada.getDescripcion(), "Una descripción en blanco se guarda vacía");
    }

    @Test
    void elTituloEsObligatorioYTieneUnMaximo() {
        var e = assertThrows(TaskFlowException.class, () -> tareaController.crear(tarea("   ", null)));
        assertEquals("El campo \"Título\" es obligatorio.", e.getMessage());

        assertThrows(TaskFlowException.class, () -> tareaController.crear(tarea("x".repeat(201), null)));
        assertTrue(tareas.guardadas.isEmpty());
    }

    @Test
    void unaTareaNuevaNoPuedeVencerEnElPasado() {
        var e = assertThrows(TaskFlowException.class, () -> tareaController.crear(tarea("Informe", HOY.minusDays(1))));
        assertEquals("La fecha límite no puede ser anterior a hoy.", e.getMessage());
    }

    @Test
    void unaTareaExistenteVencidaSePuedeEditar() {
        Tarea vencida = tarea("Informe", HOY.minusDays(10));
        vencida.setId(7);
        assertTrue(tareaController.actualizar(vencida));
    }

    @Test
    void exigeProyectoYValoresConocidos() {
        Tarea sinProyecto = tarea("Informe", null);
        sinProyecto.setIdProyecto(0);
        assertEquals("Selecciona un proyecto.",
            assertThrows(TaskFlowException.class, () -> tareaController.crear(sinProyecto)).getMessage());

        Tarea rara = tarea("Informe", null);
        rara.setPrioridad("Urgentísima");
        assertThrows(TaskFlowException.class, () -> tareaController.crear(rara));

        assertThrows(TaskFlowException.class, () -> tareaController.cambiarEstado(1, "Archivada"));
        assertTrue(tareaController.cambiarEstado(1, Tarea.ESTADO_COMPLETADA));
    }

    @Test
    void validaYNormalizaElEmail() {
        UsuarioDAOFalso usuarios = new UsuarioDAOFalso();
        UsuarioController controller = new UsuarioController(usuarios);

        controller.crear(new Usuario("Ana", " Ana.Garcia@TaskFlow.com ", "Admin"));
        assertEquals("ana.garcia@taskflow.com", usuarios.guardados.get(0).getEmail());

        assertThrows(TaskFlowException.class, () -> controller.crear(new Usuario("Ana", "ana@", "Admin")));
        assertThrows(TaskFlowException.class, () -> controller.crear(new Usuario("Ana", "ana@taskflow.com", "Jefa")));
    }

    @Test
    void elFinDeUnProyectoNoPuedeSerAnteriorAlInicio() {
        ProyectoController controller = new ProyectoController(new ProyectoDAO() {
            @Override public boolean actualizar(Proyecto p) { return true; }
        });
        Proyecto p = new Proyecto(1, "Portal", null, "Activo",
            Fechas.aDate(HOY), Fechas.aDate(HOY.minusDays(1)), 0, null);

        var e = assertThrows(TaskFlowException.class, () -> controller.actualizar(p));
        assertTrue(e.getMessage().startsWith("La fecha de fin no puede ser anterior"));
    }
}
