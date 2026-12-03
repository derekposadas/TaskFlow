package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.TaskFlowException;

import java.sql.SQLException;

/**
 * Traduce los errores de Oracle a mensajes que entiende el usuario.
 */
public final class ErroresOracle {

    public static final int CLAVE_DUPLICADA = 1;          // ORA-00001
    public static final int RESTRICCION_CHECK = 2290;     // ORA-02290
    public static final int PADRE_NO_EXISTE = 2291;       // ORA-02291
    public static final int TIENE_HIJOS = 2292;           // ORA-02292
    public static final int VALOR_DEMASIADO_LARGO = 12899; // ORA-12899

    private ErroresOracle() {}

    /**
     * @param accion lo que se intentaba hacer, en infinitivo ("guardar la tarea")
     * @param siDuplicado mensaje para una clave duplicada, o {@code null} para el genérico
     */
    public static TaskFlowException traducir(SQLException e, String accion, String siDuplicado) {
        String mensaje = switch (e.getErrorCode()) {
            case CLAVE_DUPLICADA -> siDuplicado != null ? siDuplicado : "Ya existe un registro con esos datos.";
            case RESTRICCION_CHECK -> "No se pudo " + accion + ": algún valor no es válido.";
            case PADRE_NO_EXISTE -> "No se pudo " + accion + ": el proyecto, equipo o usuario elegido ya no existe.";
            case TIENE_HIJOS -> "No se pudo " + accion + " porque tiene otros datos que dependen de él.";
            case VALOR_DEMASIADO_LARGO -> "No se pudo " + accion + ": algún texto es demasiado largo.";
            default -> "No se pudo " + accion + ".\n\nError de Oracle: " + e.getMessage();
        };
        return new TaskFlowException(mensaje, e);
    }

    public static TaskFlowException traducir(SQLException e, String accion) {
        return traducir(e, accion, null);
    }
}
