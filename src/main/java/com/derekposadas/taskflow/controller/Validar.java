package com.derekposadas.taskflow.controller;

import com.derekposadas.taskflow.TaskFlowException;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Comprobaciones de los datos antes de guardarlos. Los límites coinciden con
 * las columnas de la base de datos para dar un mensaje claro en lugar de un error de Oracle.
 */
final class Validar {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Validar() {}

    /** Recorta los espacios y comprueba que no esté vacío ni supere el máximo. */
    static String obligatorio(String valor, String campo, int max) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new TaskFlowException("El campo \"" + campo + "\" es obligatorio.");
        }
        return longitud(limpio, campo, max);
    }

    /** Texto opcional: vacío se guarda como {@code null}. */
    static String opcional(String valor, String campo, int max) {
        String limpio = valor == null ? "" : valor.trim();
        return limpio.isEmpty() ? null : longitud(limpio, campo, max);
    }

    static String email(String valor) {
        String email = obligatorio(valor, "Email", 150).toLowerCase();
        if (!EMAIL.matcher(email).matches()) {
            throw new TaskFlowException("El email \"" + email + "\" no es válido.");
        }
        return email;
    }

    static String unoDe(String valor, String campo, List<String> permitidos) {
        if (!permitidos.contains(valor)) {
            throw new TaskFlowException("El campo \"" + campo + "\" debe ser uno de: " + String.join(", ", permitidos) + ".");
        }
        return valor;
    }

    static void id(int id, String que) {
        if (id <= 0) {
            throw new TaskFlowException("Selecciona " + que + ".");
        }
    }

    private static String longitud(String valor, String campo, int max) {
        if (valor.length() > max) {
            throw new TaskFlowException("El campo \"" + campo + "\" admite como máximo " + max + " caracteres.");
        }
        return valor;
    }
}
