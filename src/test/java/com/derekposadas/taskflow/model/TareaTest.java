package com.derekposadas.taskflow.model;

import com.derekposadas.taskflow.utils.Fechas;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TareaTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 3);

    private static Tarea tarea(String estado, LocalDate limite) {
        return new Tarea("Tarea", null, estado, Tarea.PRIORIDAD_MEDIA,
            limite == null ? null : Fechas.aDate(limite), 1, 0);
    }

    @Test
    void estaVencidaSiLaFechaYaPasoYNoEstaCompletada() {
        assertTrue(tarea(Tarea.ESTADO_PENDIENTE, HOY.minusDays(1)).isVencida(HOY));
        assertTrue(tarea(Tarea.ESTADO_EN_PROGRESO, HOY.minusDays(30)).isVencida(HOY));
    }

    @Test
    void noEstaVencidaSiVenceHoyOMasTardeOSiYaSeCompleto() {
        assertFalse(tarea(Tarea.ESTADO_PENDIENTE, HOY).isVencida(HOY));
        assertFalse(tarea(Tarea.ESTADO_PENDIENTE, HOY.plusDays(2)).isVencida(HOY));
        assertFalse(tarea(Tarea.ESTADO_COMPLETADA, HOY.minusDays(5)).isVencida(HOY));
        assertFalse(tarea(Tarea.ESTADO_PENDIENTE, null).isVencida(HOY));
    }

    @Test
    void elResumenCalculaElPorcentajeCompletado() {
        assertEquals(33, new Resumen(1, 1, 1, 0, 0, 0, 0).porcentajeCompletado());
        assertEquals(0, new Resumen(0, 0, 0, 0, 0, 0, 0).porcentajeCompletado());
        assertEquals(3, new Resumen(1, 1, 1, 0, 0, 0, 0).totalTareas());
    }
}
