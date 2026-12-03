package com.derekposadas.taskflow.utils;

import com.derekposadas.taskflow.TaskFlowException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FechasTest {

    @Test
    void conviertePrimeroYDespuesVuelveAlMismoTexto() {
        var fecha = Fechas.parsear(" 05/03/2027 ");
        assertEquals(LocalDate.of(2027, 3, 5), Fechas.aLocalDate(fecha));
        assertEquals("05/03/2027", Fechas.formatear(fecha));
    }

    @Test
    void unTextoVacioEsSinFecha() {
        assertNull(Fechas.parsear("  "));
        assertNull(Fechas.parsear(null));
        assertEquals("", Fechas.formatear(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"31/02/2027", "2027-03-05", "5/3/27", "mañana", "32/01/2027"})
    void rechazaFechasQueNoExistenOMalEscritas(String texto) {
        var e = assertThrows(TaskFlowException.class, () -> Fechas.parsear(texto));
        assertTrue(e.getMessage().contains("dd/mm/aaaa"));
    }
}
