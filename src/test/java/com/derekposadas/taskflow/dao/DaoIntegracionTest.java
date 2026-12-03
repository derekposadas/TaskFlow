package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.TaskFlowException;
import com.derekposadas.taskflow.model.Equipo;
import com.derekposadas.taskflow.model.Proyecto;
import com.derekposadas.taskflow.model.Resumen;
import com.derekposadas.taskflow.model.Tarea;
import com.derekposadas.taskflow.model.Usuario;
import com.derekposadas.taskflow.utils.Fechas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Los DAO contra un Oracle real con el script y los datos de ejemplo del proyecto.
 */
@Testcontainers(disabledWithoutDocker = true)
class DaoIntegracionTest {

    private final UsuarioDAO usuarios = new UsuarioDAO();
    private final EquipoDAO equipos = new EquipoDAO();
    private final ProyectoDAO proyectos = new ProyectoDAO();
    private final TareaDAO tareas = new TareaDAO();
    private final EstadisticasDAO estadisticas = new EstadisticasDAO();

    @BeforeEach
    void baseDeDatosLimpia() {
        OracleDePrueba.preparar();
    }

    private static int contar(List<?> lista) {
        return lista.size();
    }

    @Test
    void elScriptCargaLosDatosDeEjemplo() {
        assertEquals(5, contar(usuarios.listarTodos()));
        assertEquals(3, contar(equipos.listarTodos()));
        assertEquals(3, contar(proyectos.listarTodos()));
        assertEquals(9, contar(tareas.listarTodas()));
        assertEquals("María Martínez", usuarios.obtenerPorId(3).getNombre());
    }

    @Test
    void creaYEditaUnaTareaConFechaLimite() {
        LocalDate limite = LocalDate.now().plusDays(10);
        assertTrue(tareas.insertar(new Tarea("Preparar demo", "Para el cliente", Tarea.ESTADO_PENDIENTE,
            Tarea.PRIORIDAD_ALTA, Fechas.aDate(limite), 2, 0)));

        Tarea creada = tareas.buscar("demo").get(0);
        assertEquals(limite, Fechas.aLocalDate(creada.getFechaLimite()));
        assertEquals("API REST de Ventas", creada.getNombreProyecto());
        assertNull(creada.getNombreUsuario());
        assertEquals(0, creada.getIdUsuario());

        creada.setIdUsuario(2);
        creada.setFechaLimite(null);
        assertTrue(tareas.actualizar(creada));
        Tarea editada = tareas.obtenerPorId(creada.getId());
        assertEquals("Carlos López", editada.getNombreUsuario());
        assertNull(editada.getFechaLimite());
    }

    @Test
    void listaPrimeroLasTareasUrgentes() {
        List<Tarea> lista = tareas.listarTodas();
        assertEquals("Endpoint POST /ventas", lista.get(0).getTitulo(), "La que más tiempo lleva vencida");
        assertEquals(Tarea.ESTADO_COMPLETADA, lista.get(lista.size() - 1).getEstado());
    }

    @Test
    void lasProximasIncluyenVencidasYLasDeLaSemana() {
        List<String> titulos = tareas.listarProximas(7).stream().map(Tarea::getTitulo).toList();
        assertEquals(List.of("Endpoint POST /ventas", "Wireframes app móvil", "Testing módulo login",
            "Implementar menú de navegación", "Conectar BD ventas"), titulos);
    }

    @Test
    void elResumenCuentaLasTareasPorEstado() {
        Resumen r = estadisticas.obtenerResumen();
        assertEquals(new Resumen(4, 3, 2, 2, 2, 5, 3), r);
    }

    @Test
    void unEmailRepetidoDaUnMensajeClaro() {
        var e = assertThrows(TaskFlowException.class,
            () -> usuarios.insertar(new Usuario("Otra Ana", "ana.garcia@taskflow.com", "Miembro")));
        assertEquals("Ya existe un usuario con ese email.", e.getMessage());
    }

    @Test
    void eliminarUnUsuarioDejaSusTareasSinAsignar() {
        assertTrue(usuarios.eliminar(3)); // María: tiene tareas y está en un equipo

        assertNull(usuarios.obtenerPorId(3));
        assertTrue(tareas.listarTodas().stream()
            .filter(t -> t.getTitulo().startsWith("Wireframes"))
            .allMatch(t -> t.getIdUsuario() == 0));
        assertEquals(List.of("Ana García"), equipos.obtenerMiembros(1).stream().map(Usuario::getNombre).toList());
    }

    @Test
    void eliminarUnEquipoConservaSusProyectos() {
        assertTrue(equipos.eliminar(1));

        Proyecto portal = proyectos.obtenerPorId(1);
        assertNotNull(portal);
        assertEquals(0, portal.getIdEquipo());
        assertEquals(2, contar(equipos.listarTodos()));
    }

    @Test
    void eliminarUnProyectoBorraSusTareas() {
        assertTrue(proyectos.eliminar(1));
        assertTrue(tareas.listarTodas().stream().noneMatch(t -> t.getIdProyecto() == 1));
        assertEquals(4, contar(tareas.listarTodas()));
    }

    @Test
    void unMiembroNoSePuedeAnadirDosVeces() {
        var e = assertThrows(TaskFlowException.class, () -> equipos.asignarUsuario(1, 3));
        assertEquals("Ese usuario ya es miembro del equipo.", e.getMessage());

        assertTrue(equipos.asignarUsuario(1, 4));
        assertTrue(equipos.quitarUsuario(1, 4));
        assertFalse(equipos.quitarUsuario(1, 4));
    }

    @Test
    void unaTareaConUnProyectoQueNoExisteSeRechaza() {
        var e = assertThrows(TaskFlowException.class, () -> tareas.insertar(
            new Tarea("Huérfana", null, Tarea.ESTADO_PENDIENTE, Tarea.PRIORIDAD_BAJA, null, 999, 0)));
        assertTrue(e.getMessage().contains("ya no existe"));
    }

    @Test
    void crearYEditarEquiposYProyectos() {
        assertTrue(equipos.insertar(new Equipo("Equipo Datos", "Analítica")));
        Equipo datos = equipos.listarTodos().stream().filter(e -> e.getNombre().equals("Equipo Datos")).findFirst().orElseThrow();

        assertTrue(proyectos.insertar(new Proyecto("Cuadro de mando", "KPIs", "Activo", datos.getId())));
        Proyecto p = proyectos.buscar("cuadro").get(0);
        assertEquals("Equipo Datos", p.getNombreEquipo());

        p.setEstado("Finalizado");
        p.setFechaFin(Fechas.aDate(LocalDate.now()));
        assertTrue(proyectos.actualizar(p));
        assertEquals("Finalizado", proyectos.obtenerPorId(p.getId()).getEstado());
        assertNotNull(proyectos.obtenerPorId(p.getId()).getFechaFin());
    }

    @Test
    void laBusquedaNoDistingueMayusculas() {
        assertEquals(List.of("Carlos López"), usuarios.buscar("CARLOS").stream().map(Usuario::getNombre).toList());
        assertEquals(1, contar(proyectos.buscar("móvil")));
    }
}
