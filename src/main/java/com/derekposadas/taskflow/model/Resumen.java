package com.derekposadas.taskflow.model;

/**
 * Cifras del panel de inicio.
 */
public record Resumen(int pendientes, int enProgreso, int completadas, int vencidas,
                      int proyectosActivos, int usuarios, int equipos) {

    public int totalTareas() {
        return pendientes + enProgreso + completadas;
    }

    /** Porcentaje de tareas completadas, de 0 a 100. */
    public int porcentajeCompletado() {
        return totalTareas() == 0 ? 0 : Math.round(completadas * 100f / totalTareas());
    }
}
