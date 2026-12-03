package com.derekposadas.taskflow.controller;

import com.derekposadas.taskflow.dao.EstadisticasDAO;
import com.derekposadas.taskflow.model.Resumen;

/**
 * ResumenController — Cifras del panel de inicio.
 */
public class ResumenController {

    private final EstadisticasDAO dao;

    public ResumenController() {
        this(new EstadisticasDAO());
    }

    public ResumenController(EstadisticasDAO dao) {
        this.dao = dao;
    }

    public Resumen obtener() {
        return dao.obtenerResumen();
    }
}
