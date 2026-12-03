package com.derekposadas.taskflow.utils;

import com.derekposadas.taskflow.TaskFlowException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Date;

/**
 * Conversión de fechas entre el formato que escribe el usuario (dd/MM/aaaa)
 * y las fechas del modelo.
 */
public final class Fechas {

    public static final String PATRON = "dd/MM/uuuu";
    private static final DateTimeFormatter FORMATO =
        DateTimeFormatter.ofPattern(PATRON).withResolverStyle(ResolverStyle.STRICT);

    private Fechas() {}

    /** Convierte "25/12/2026" en fecha. Un texto vacío es "sin fecha" ({@code null}). */
    public static Date parsear(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return aDate(LocalDate.parse(texto.trim(), FORMATO));
        } catch (DateTimeParseException e) {
            throw new TaskFlowException("La fecha \"" + texto.trim() + "\" no es válida. Usa el formato dd/mm/aaaa, por ejemplo 25/12/2026.");
        }
    }

    public static String formatear(Date fecha) {
        return fecha == null ? "" : aLocalDate(fecha).format(FORMATO);
    }

    public static LocalDate aLocalDate(Date fecha) {
        if (fecha instanceof java.sql.Date sql) {
            return sql.toLocalDate();
        }
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static Date aDate(LocalDate fecha) {
        return java.sql.Date.valueOf(fecha);
    }
}
