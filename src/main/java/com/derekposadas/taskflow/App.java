package com.derekposadas.taskflow;

import com.derekposadas.taskflow.database.DatabaseConnection;
import com.derekposadas.taskflow.view.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;

/**
 * App — Punto de entrada de TaskFlow.
 */
public class App {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);

        // Cualquier error de datos que no se haya tratado en la vista se
        // muestra en un diálogo en lugar de perderse en la consola.
        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> {
            error.printStackTrace();
            String mensaje = error instanceof TaskFlowException
                ? error.getMessage()
                : "Ha ocurrido un error inesperado:\n" + error;
            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(null, mensaje, "TaskFlow", JOptionPane.ERROR_MESSAGE));
        });

        SwingUtilities.invokeLater(() -> {
            if (!conectar()) {
                System.exit(1);
            }
            MainFrame ventana = new MainFrame();
            ventana.setVisible(true);
            Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConnection.getInstance()::cerrar));
        });
    }

    /** Intenta conectar con Oracle; si falla, explica el motivo y permite reintentar. */
    private static boolean conectar() {
        while (true) {
            try {
                DatabaseConnection.getInstance().getConnection();
                return true;
            } catch (TaskFlowException e) {
                Object[] opciones = {"Reintentar", "Salir"};
                int eleccion = JOptionPane.showOptionDialog(null, e.getMessage(),
                    "TaskFlow — Error de conexión", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.ERROR_MESSAGE, null, opciones, opciones[0]);
                if (eleccion != 0) {
                    return false;
                }
            }
        }
    }
}
