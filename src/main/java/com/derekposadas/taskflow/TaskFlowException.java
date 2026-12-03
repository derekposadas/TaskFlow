package com.derekposadas.taskflow;

/**
 * Error que se puede mostrar tal cual al usuario: su mensaje explica qué ha
 * pasado (datos no válidos, registro duplicado, base de datos caída...).
 */
public class TaskFlowException extends RuntimeException {

    public TaskFlowException(String mensaje) {
        super(mensaje);
    }

    public TaskFlowException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
