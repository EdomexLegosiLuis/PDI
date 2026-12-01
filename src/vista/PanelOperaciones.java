package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import modelo.Interpolacion;
import modelo.Relacion;

/**
 * Pestaña de la práctica 5: operaciones entre imágenes (solo vista).
 *
 * Arriba: botón para abrir la imagen B (la imagen A es la que se abre
 * desde el menú Archivo) y una casilla "Tamaño real".
 * En medio, cuatro pestañas de controles:
 *   1. Geométricas: traslación, rotación y escalado con interpolación.
 *   2. Aritméticas: A+B, A-B, A*B, A/B.
 *   3. Lógicas: A AND B, A OR B, A XOR B, NOT A.
 *   4. Relacionales: <, <=, >, >=, ==, !=.
 * Abajo: tres visores: imagen A, imagen B y resultado.
 *
 * Todos los botones de operación se identifican con su "action command"
 * (constantes CMD_*; para las relacionales es el nombre de Relacion).
 *
 * @author sdelaot
 */
public class PanelOperaciones extends JPanel {

    public static final String CMD_TRASLADAR = "TRASLADAR";
    public static final String CMD_ROTAR = "ROTAR";
    public static final String CMD_ESCALAR = "ESCALAR";
    public static final String CMD_SUMA = "SUMA";
    public static final String CMD_RESTA = "RESTA";
    public static final String CMD_MULTIPLICACION = "MULTIPLICACION";
    public static final String CMD_DIVISION = "DIVISION";
    public static final String CMD_AND = "AND";
    public static final String CMD_OR = "OR";
    public static final String CMD_XOR = "XOR";
    public static final String CMD_NOT = "NOT";

    /** Un visor con su marco titulado y barras de desplazamiento. */
    private static class Celda {
        final JPanel panel = new JPanel(new BorderLayout());
        final VisorImagen visor = new VisorImagen();
        final TitledBorder borde;

        Celda(String titulo) {
            borde = BorderFactory.createTitledBorder(titulo);
            panel.setBorder(borde);
            JScrollPane scroll = new JScrollPane(visor);
            scroll.setPreferredSize(new Dimension(330, 260));
            panel.add(scroll, BorderLayout.CENTER);
        }

        void mostrar(String titulo, Image imagen) {
            borde.setTitle(titulo);
            visor.setImagen(imagen);
            panel.repaint();
        }
    }

    private JButton botonAbrirB;
    private JLabel etiquetaB;
    private JLabel etiquetaEstado;
    private JCheckBox checkTamanoReal;

    private JSpinner spinnerDx;
    private JSpinner spinnerDy;
    private JSpinner spinnerAngulo;
    private JSpinner spinnerFactor;
    private JComboBox<Interpolacion> comboInterpolacion;

    private final List<JButton> botones = new ArrayList<>();
    private final JFileChooser selectorB = new JFileChooser();

    private final Celda celdaA = new Celda("Imagen A (la del menú Archivo)");
    private final Celda celdaB = new Celda("Imagen B");
    private final Celda celdaResultado = new Celda("Resultado");

    public PanelOperaciones() {
        super(new BorderLayout(6, 6));
        selectorB.setFileFilter(new FileNameExtensionFilter(
                "Imágenes (jpg, jpeg, png, bmp)",
                "jpg", "jpeg", "png", "bmp"));

        add(construirControles(), BorderLayout.NORTH);

        JPanel visores = new JPanel(new GridLayout(1, 3, 8, 8));
        visores.add(celdaA.panel);
        visores.add(celdaB.panel);
        visores.add(celdaResultado.panel);
        add(visores, BorderLayout.CENTER);
    }

    private JPanel construirControles() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Controles"));

        // fila superior: imagen B, tamaño real y estado
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botonAbrirB = new JButton("Abrir imagen B...");
        etiquetaB = new JLabel("Imagen B: (ninguna)");
        checkTamanoReal = new JCheckBox("Ver a tamaño real");
        checkTamanoReal.addActionListener(
                e -> aplicarTamanoReal(checkTamanoReal.isSelected()));
        etiquetaEstado = new JLabel(" ");
        fila.add(botonAbrirB);
        fila.add(etiquetaB);
        fila.add(checkTamanoReal);
        fila.add(etiquetaEstado);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Geométricas", construirGeometricas());
        pestanas.addTab("2. Aritméticas", construirAritmeticas());
        pestanas.addTab("3. Lógicas", construirLogicas());
        pestanas.addTab("4. Relacionales", construirRelacionales());

        panel.add(fila, BorderLayout.NORTH);
        panel.add(pestanas, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirGeometricas() {
        spinnerDx = new JSpinner(new SpinnerNumberModel(50, -5000, 5000, 10));
        spinnerDy = new JSpinner(new SpinnerNumberModel(30, -5000, 5000, 10));
        spinnerAngulo = new JSpinner(
                new SpinnerNumberModel(30.0, -360.0, 360.0, 5.0));
        spinnerFactor = new JSpinner(
                new SpinnerNumberModel(2.0, 0.1, 10.0, 0.1));
        comboInterpolacion = new JComboBox<>(Interpolacion.values());
        comboInterpolacion.setSelectedItem(Interpolacion.BILINEAL);

        JPanel traslacion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        traslacion.add(new JLabel("Traslación  dx:"));
        traslacion.add(spinnerDx);
        traslacion.add(new JLabel("dy:"));
        traslacion.add(spinnerDy);
        traslacion.add(crearBoton("Trasladar", CMD_TRASLADAR));

        JPanel rotacion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rotacion.add(new JLabel("Rotación (grados, + = antihorario):"));
        rotacion.add(spinnerAngulo);
        rotacion.add(crearBoton("Rotar", CMD_ROTAR));

        JPanel escala = new JPanel(new FlowLayout(FlowLayout.LEFT));
        escala.add(new JLabel("Factor de escala (>1 agranda, <1 reduce):"));
        escala.add(spinnerFactor);
        escala.add(crearBoton("Escalar", CMD_ESCALAR));

        JPanel interpolacion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        interpolacion.add(new JLabel("Interpolación (rotar y escalar):"));
        interpolacion.add(comboInterpolacion);

        JPanel panel = new JPanel(new GridLayout(2, 2));
        panel.add(traslacion);
        panel.add(rotacion);
        panel.add(escala);
        panel.add(interpolacion);
        return panel;
    }

    private JPanel construirAritmeticas() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(crearBoton("A + B  (suma)", CMD_SUMA));
        panel.add(crearBoton("A - B  (resta)", CMD_RESTA));
        panel.add(crearBoton("A x B  (multiplicación)",
                CMD_MULTIPLICACION));
        panel.add(crearBoton("A / B  (división)", CMD_DIVISION));
        return panel;
    }

    private JPanel construirLogicas() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(crearBoton("A AND B", CMD_AND));
        panel.add(crearBoton("A OR B", CMD_OR));
        panel.add(crearBoton("A XOR B", CMD_XOR));
        panel.add(crearBoton("NOT A", CMD_NOT));
        return panel;
    }

    private JPanel construirRelacionales() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Relacion r : Relacion.values()) {
            panel.add(crearBoton("A " + r.getSimbolo() + " B", r.name()));
        }
        return panel;
    }

    private JButton crearBoton(String texto, String comando) {
        JButton boton = new JButton(texto);
        boton.setActionCommand(comando);
        botones.add(boton);
        return boton;
    }

    private void aplicarTamanoReal(boolean real) {
        celdaA.visor.setAjustar(!real);
        celdaB.visor.setAjustar(!real);
        celdaResultado.visor.setAjustar(!real);
    }

    // ---------- métodos que usa el controlador para pintar ----------

    public void mostrarOriginal(Image imagen, String titulo) {
        celdaA.mostrar(titulo, imagen);
    }

    public void mostrarB(Image imagen, String titulo) {
        celdaB.mostrar(titulo, imagen);
    }

    public void mostrarResultado(Image imagen, String titulo) {
        celdaResultado.mostrar(titulo, imagen);
    }

    public void setTextoImagenB(String texto) {
        etiquetaB.setText(texto);
    }

    public void setEstado(String texto) {
        etiquetaEstado.setText(texto);
    }

    /** Cambia entre "tamaño real" y "ajustar a la caja". */
    public void setTamanoReal(boolean real) {
        checkTamanoReal.setSelected(real);
        aplicarTamanoReal(real);
    }

    // ---------- getters usados por el controlador ----------

    public JButton getBotonAbrirB() {
        return botonAbrirB;
    }

    /** Todos los botones de operación (cada uno con su action command). */
    public List<JButton> getBotones() {
        return botones;
    }

    public JFileChooser getSelectorArchivo() {
        return selectorB;
    }

    public int getDx() {
        return ((Number) spinnerDx.getValue()).intValue();
    }

    public int getDy() {
        return ((Number) spinnerDy.getValue()).intValue();
    }

    public double getAngulo() {
        return ((Number) spinnerAngulo.getValue()).doubleValue();
    }

    public double getFactor() {
        return ((Number) spinnerFactor.getValue()).doubleValue();
    }

    public Interpolacion getInterpolacion() {
        return (Interpolacion) comboInterpolacion.getSelectedItem();
    }
}
