package com.derekposadas.taskflow.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardPanelTest {

    @Test
    void describeElPlazoDeUnaTarea() {
        assertEquals("Vencida hace 1 día", DashboardPanel.plazo(-1));
        assertEquals("Vencida hace 3 días", DashboardPanel.plazo(-3));
        assertEquals("Vence hoy", DashboardPanel.plazo(0));
        assertEquals("Vence mañana", DashboardPanel.plazo(1));
        assertEquals("En 5 días", DashboardPanel.plazo(5));
    }
}
