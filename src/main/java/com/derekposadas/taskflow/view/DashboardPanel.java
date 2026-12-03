package com.derekposadas.taskflow.view;

import com.derekposadas.taskflow.controller.ResumenController;
import com.derekposadas.taskflow.controller.TareaController;
import com.derekposadas.taskflow.model.Resumen;
import com.derekposadas.taskflow.model.Tarea;
import com.derekposadas.taskflow.utils.Fechas;
import com.derekposadas.taskflow.utils.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * DashboardPanel — Resumen del trabajo: tareas por estado, vencidas,
 * progreso global y próximas fechas límite.
 */
public class DashboardPanel extends JPanel implements MainFrame.Refrescable {

    private static final int DIAS_PROXIMAS = 7;
    private static final Color COLOR_VERDE = UIUtils.COLOR_COMPLETADA;
    private static final Color COLOR_ROJO = UIUtils.COLOR_BOTON_PELIGRO;

    private final ResumenController resumenController;
    private final TareaController tareaController;

    private final JLabel lblPendientes = cifra(UIUtils.COLOR_PENDIENTE);
    private final JLabel lblEnProgreso = cifra(UIUtils.COLOR_EN_PROGRESO);
    private final JLabel lblVencidas = cifra(COLOR_ROJO);
    private final JLabel lblProyectos = cifra(UIUtils.COLOR_ACENTO);
    private final JProgressBar barraProgreso = new JProgressBar(0, 100);
    private final JLabel lblProgreso = new JLabel();
    private final JLabel lblPie = new JLabel();
    private final DefaultTableModel modeloProximas = new DefaultTableModel(
        new String[]{"Tarea", "Proyecto", "Asignada a", "Prioridad", "Fecha límite", "Plazo"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DashboardPanel(ResumenController resumenController, TareaController tareaController) {
        this.resumenController = resumenController;
        this.tareaController = tareaController;
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);
        construir();
    }

    private void construir() {
        // ── Título con la fecha de hoy ────────────────────────────────────
        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cabecera.setOpaque(false);
        cabecera.add(UIUtils.crearTitulo("Inicio"));
        String hoy = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", new Locale("es", "ES")));
        JLabel subtitulo = new JLabel("   " + hoy);
        subtitulo.setFont(UIUtils.FUENTE_NORMAL);
        subtitulo.setForeground(Color.GRAY);
        cabecera.add(subtitulo);
        add(cabecera, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 18));
        centro.setOpaque(false);

        // ── Tarjetas con cifras ───────────────────────────────────────────
        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 15, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjeta("Pendientes", lblPendientes, "tareas sin empezar", UIUtils.COLOR_PENDIENTE));
        tarjetas.add(tarjeta("En progreso", lblEnProgreso, "tareas en marcha", UIUtils.COLOR_EN_PROGRESO));
        tarjetas.add(tarjeta("Vencidas", lblVencidas, "fuera de plazo", COLOR_ROJO));
        tarjetas.add(tarjeta("Proyectos activos", lblProyectos, "en curso", UIUtils.COLOR_ACENTO));

        // ── Progreso global ───────────────────────────────────────────────
        JPanel progreso = UIUtils.crearPanelTarjeta();
        progreso.setLayout(new BorderLayout(0, 8));
        JLabel tituloProgreso = new JLabel("Progreso global");
        tituloProgreso.setFont(UIUtils.FUENTE_SUBTITULO);
        lblProgreso.setFont(UIUtils.FUENTE_NORMAL);
        lblProgreso.setForeground(Color.GRAY);
        JPanel filaProgreso = new JPanel(new BorderLayout());
        filaProgreso.setOpaque(false);
        filaProgreso.add(tituloProgreso, BorderLayout.WEST);
        filaProgreso.add(lblProgreso, BorderLayout.EAST);
        barraProgreso.setForeground(COLOR_VERDE);
        barraProgreso.setPreferredSize(new Dimension(0, 12));
        progreso.add(filaProgreso, BorderLayout.NORTH);
        progreso.add(barraProgreso, BorderLayout.CENTER);

        JPanel arriba = new JPanel(new BorderLayout(0, 15));
        arriba.setOpaque(false);
        arriba.add(tarjetas, BorderLayout.NORTH);
        arriba.add(progreso, BorderLayout.CENTER);
        centro.add(arriba, BorderLayout.NORTH);

        // ── Próximas fechas límite ────────────────────────────────────────
        JPanel proximas = new JPanel(new BorderLayout(0, 8));
        proximas.setOpaque(false);
        JLabel tituloProximas = new JLabel("Vencidas y con fecha límite en los próximos " + DIAS_PROXIMAS + " días");
        tituloProximas.setFont(UIUtils.FUENTE_SUBTITULO);
        tituloProximas.setForeground(UIUtils.COLOR_TEXTO);
        proximas.add(tituloProximas, BorderLayout.NORTH);
        JTable tabla = new JTable(modeloProximas);
        UIUtils.estilizarTabla(tabla);
        int[] anchos = {240, 150, 130, 70, 95, 150};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        tabla.getColumnModel().getColumn(5).setCellRenderer(new PlazoRenderer());
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(UIUtils.COLOR_BORDE));
        proximas.add(scroll, BorderLayout.CENTER);
        centro.add(proximas, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        lblPie.setFont(UIUtils.FUENTE_PEQUEÑA);
        lblPie.setForeground(Color.GRAY);
        add(lblPie, BorderLayout.SOUTH);
    }

    @Override
    public void refrescar() {
        Resumen r = resumenController.obtener();
        lblPendientes.setText(String.valueOf(r.pendientes()));
        lblEnProgreso.setText(String.valueOf(r.enProgreso()));
        lblVencidas.setText(String.valueOf(r.vencidas()));
        lblProyectos.setText(String.valueOf(r.proyectosActivos()));
        barraProgreso.setValue(r.porcentajeCompletado());
        lblProgreso.setText(r.completadas() + " de " + r.totalTareas() + " tareas completadas · " + r.porcentajeCompletado() + " %");
        lblPie.setText(r.usuarios() + " usuarios · " + r.equipos() + " equipos");

        LocalDate hoy = tareaController.hoy();
        modeloProximas.setRowCount(0);
        for (Tarea t : tareaController.listarProximas(DIAS_PROXIMAS)) {
            long dias = ChronoUnit.DAYS.between(hoy, Fechas.aLocalDate(t.getFechaLimite()));
            modeloProximas.addRow(new Object[]{
                t.getTitulo(), t.getNombreProyecto(),
                t.getNombreUsuario() != null ? t.getNombreUsuario() : "Sin asignar",
                t.getPrioridad(), Fechas.formatear(t.getFechaLimite()), plazo(dias)
            });
        }
        if (modeloProximas.getRowCount() == 0) {
            modeloProximas.addRow(new Object[]{"Nada urgente: no hay tareas vencidas ni próximas", "", "", "", "", ""});
        }
    }

    static String plazo(long dias) {
        if (dias < 0) return "Vencida hace " + (-dias) + (dias == -1 ? " día" : " días");
        if (dias == 0) return "Vence hoy";
        if (dias == 1) return "Vence mañana";
        return "En " + dias + " días";
    }

    private static JLabel cifra(Color color) {
        JLabel lbl = new JLabel("—");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lbl.setForeground(color);
        return lbl;
    }

    private static JPanel tarjeta(String titulo, JLabel cifra, String detalle, Color color) {
        JPanel tarjeta = new JPanel(new BorderLayout(12, 0));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIUtils.COLOR_BORDE, 1),
            BorderFactory.createEmptyBorder(14, 0, 14, 16)));

        JPanel barra = new JPanel();
        barra.setPreferredSize(new Dimension(5, 0));
        barra.setBackground(color);
        tarjeta.add(barra, BorderLayout.WEST);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);
        JLabel lblTitulo = new JLabel(titulo.toUpperCase());
        lblTitulo.setFont(UIUtils.FUENTE_PEQUEÑA.deriveFont(Font.BOLD));
        lblTitulo.setForeground(Color.GRAY);
        JLabel lblDetalle = new JLabel(detalle);
        lblDetalle.setFont(UIUtils.FUENTE_PEQUEÑA);
        lblDetalle.setForeground(Color.GRAY);
        contenido.add(lblTitulo);
        contenido.add(cifra);
        contenido.add(lblDetalle);
        tarjeta.add(contenido, BorderLayout.CENTER);
        return tarjeta;
    }

    /** Colorea el plazo: rojo si está vencida, naranja si vence hoy o mañana. */
    private static class PlazoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!isSelected) {
                setBackground(row % 2 == 0 ? UIUtils.COLOR_FILA_PAR : UIUtils.COLOR_FILA_IMPAR);
                String texto = value == null ? "" : value.toString();
                setForeground(texto.startsWith("Vencida") ? COLOR_ROJO
                    : texto.startsWith("Vence") ? UIUtils.COLOR_PENDIENTE : UIUtils.COLOR_TEXTO);
                setFont(texto.startsWith("Ven") ? getFont().deriveFont(Font.BOLD) : getFont());
            }
            return this;
        }
    }
}
