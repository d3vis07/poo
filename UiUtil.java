
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

/** Utilidades comunes de la interfaz: mensajes, botones, tablas y exportación CSV. */
public final class UiUtil {

    public static final Color PURPURA = new Color(0x5E2A84);
    public static final Color VERDE = new Color(0x8DC63F);
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private UiUtil() {
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static JButton boton(String texto, ActionListener accion) {
        JButton b = new JButton(texto);
        b.addActionListener(accion);
        return b;
    }

    public static JButton botonMenu(String texto, ActionListener accion) {
        JButton b = boton(texto, accion);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(190, 38));
        b.setBackground(VERDE);
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        return b;
    }

    public static void fila(JPanel panel, String etiqueta, Component campo) {
        panel.add(new JLabel(etiqueta));
        panel.add(campo);
    }

    public static DefaultTableModel modeloNoEditable(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    public static JTable tabla(TableModel modelo) {
        JTable t = new JTable(modelo);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(22);
        t.setFillsViewportHeight(true);
        return t;
    }

    public static String fecha(LocalDateTime fecha) {
        return fecha.format(FMT_FECHA);
    }

    /** Exporta cualquier tabla a CSV (separador ';' y BOM para que Excel lea bien las tildes). */
    public static void exportarCsv(Component padre, TableModel modelo, String nombreSugerido) {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File(nombreSugerido));
        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destino = selector.getSelectedFile().toPath();
        try (BufferedWriter w = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
            for (int c = 0; c < modelo.getColumnCount(); c++) {
                if (c > 0) {
                    w.write(';');
                }
                w.write(csv(modelo.getColumnName(c)));
            }
            w.newLine();
            for (int r = 0; r < modelo.getRowCount(); r++) {
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    if (c > 0) {
                        w.write(';');
                    }
                    w.write(csv(String.valueOf(modelo.getValueAt(r, c))));
                }
                w.newLine();
            }
            info(padre, "Archivo exportado en:\n" + destino);
        } catch (IOException ex) {
            error(padre, "No se pudo exportar el archivo: " + ex.getMessage());
        }
    }

    private static String csv(String valor) {
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
