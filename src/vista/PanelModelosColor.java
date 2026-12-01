package vista;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

import modelo.ModeloColor;

/**
 * Pestaña de conversión entre modelos de color (solo vista).
 *
 * Arriba se elige el modelo y se pulsa "Convertir". Dos pestañas:
 *
 *  - Directa (RGB -> modelo): original, la imagen convertida al modelo,
 *    un cuadro con las fórmulas y, debajo, cada canal en niveles de
 *    gris (fila 1) y en color (fila 2).
 *  - Inversa (modelo -> RGB): original, imagen reconstruida, sus
 *    canales R, G, B en color y en gris, la diferencia contra la
 *    original y las estadísticas del error.
 *
 * @author sdelaot
 */
public class PanelModelosColor extends JPanel {

    public static final int MAX_CANALES = 4;   // CMYK tiene 4

    private static final int ANCHO_CELDA = 190;
    private static final int ALTO_CELDA = 125;

    /** Un lienzo con su marco titulado. */
    private static class Celda {
        final JPanel panel = new JPanel(new BorderLayout());
        final LienzoImagen lienzo =
                new LienzoImagen(ANCHO_CELDA, ALTO_CELDA);
        final TitledBorder borde;

        Celda(String titulo) {
            borde = BorderFactory.createTitledBorder(titulo);
            panel.setBorder(borde);
            panel.add(lienzo, BorderLayout.CENTER);
        }

        void mostrar(String titulo, Image imagen) {
            borde.setTitle(titulo);
            lienzo.setImagen(imagen);
            panel.setVisible(true);
            panel.repaint();
        }

        void ocultar() {
            lienzo.setImagen(null);
            panel.setVisible(false);
        }
    }

    private JComboBox<ModeloColor> comboModelo;
    private JButton botonConvertir;
    private JLabel etiquetaEstado;

    // --- pestaña directa ---
    private final Celda celdaOriginalDirecta = new Celda("Original");
    private final Celda celdaConvertida = new Celda("Imagen convertida");
    private final Celda[] celdasGris = new Celda[MAX_CANALES];
    private final Celda[] celdasColor = new Celda[MAX_CANALES];
    private final JTextArea textoModelo = crearTexto();

    // --- pestaña inversa ---
    private final Celda celdaConvertidaInversa = new Celda("Imagen convertida");
    private final Celda celdaReconstruida = new Celda("Reconstruida (RGB)");
    private final Celda celdaDiferencia = new Celda("Diferencia");
    private final Celda[] celdasRgbColor = new Celda[3];
    private final Celda[] celdasRgbGris = new Celda[3];
    private final JTextArea textoError = crearTexto();

    private static final String[] NOMBRES_RGB = {"Rojo", "Verde", "Azul"};

    public PanelModelosColor() {
        super(new BorderLayout(6, 6));
        add(construirControles(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Directa: RGB \u2192 modelo", construirDirecta());
        pestanas.addTab("Inversa: modelo \u2192 RGB", construirInversa());
        add(pestanas, BorderLayout.CENTER);
    }

    private static JTextArea crearTexto() {
        JTextArea area = new JTextArea(6, 20);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        return area;
    }

    private JPanel construirControles() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Controles"));
        comboModelo = new JComboBox<>(ModeloColor.values());
        botonConvertir = new JButton("Convertir");
        etiquetaEstado = new JLabel(" ");
        panel.add(new JLabel("Modelo de color:"));
        panel.add(comboModelo);
        panel.add(botonConvertir);
        panel.add(etiquetaEstado);
        return panel;
    }

    private JPanel construirDirecta() {
        // franja superior: original, imagen convertida y cuadro de texto
        JPanel imagenes = new JPanel(new GridLayout(1, 2, 8, 8));
        imagenes.add(celdaOriginalDirecta.panel);
        imagenes.add(celdaConvertida.panel);
        JPanel superior = new JPanel(new BorderLayout(8, 8));
        superior.add(imagenes, BorderLayout.WEST);
        superior.add(envolverTexto(textoModelo, "Conversión"),
                BorderLayout.CENTER);

        // canales: fila 1 en niveles de gris, fila 2 en color
        JPanel canales = new JPanel(new GridLayout(2, MAX_CANALES, 8, 8));
        for (int i = 0; i < MAX_CANALES; i++) {
            celdasGris[i] = new Celda("Canal (gris)");
            canales.add(celdasGris[i].panel);
        }
        for (int i = 0; i < MAX_CANALES; i++) {
            celdasColor[i] = new Celda("Canal (color)");
            canales.add(celdasColor[i].panel);
        }

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(superior, BorderLayout.NORTH);
        panel.add(canales, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirInversa() {
        JPanel grilla = new JPanel(new GridLayout(2, 5, 8, 8));
        // fila 1: original, reconstruida, R/G/B en color
        grilla.add(celdaConvertidaInversa.panel);
        grilla.add(celdaReconstruida.panel);
        for (int i = 0; i < 3; i++) {
            celdasRgbColor[i] = new Celda(NOMBRES_RGB[i] + " (color)");
            grilla.add(celdasRgbColor[i].panel);
        }
        // fila 2: error, diferencia, R/G/B en gris
        grilla.add(envolverTexto(textoError, "Error de la ida y vuelta"));
        grilla.add(celdaDiferencia.panel);
        for (int i = 0; i < 3; i++) {
            celdasRgbGris[i] = new Celda(NOMBRES_RGB[i] + " (gris)");
            grilla.add(celdasRgbGris[i].panel);
        }
        return grilla;
    }

    private JPanel envolverTexto(JTextArea area, String titulo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    // ---------- métodos que usa el controlador para pintar ----------

    /**
     * Muestra el resultado de la conversión directa.
     *
     * @param modelo modelo al que se convirtió
     * @param original imagen original
     * @param convertida la imagen ya convertida al modelo (canales en R,G,B)
     * @param gris un Image por canal, en niveles de gris
     * @param color un Image por canal, en color
     * @param texto fórmulas y rangos del modelo
     */
    public void mostrarDirecta(ModeloColor modelo, Image original,
            Image convertida, Image[] gris, Image[] color, String texto) {
        celdaOriginalDirecta.mostrar("Original", original);
        celdaConvertida.mostrar("Imagen en " + modelo.getNombre(),
                convertida);
        String[] nombres = modelo.getCanales();
        for (int i = 0; i < MAX_CANALES; i++) {
            if (i < nombres.length) {
                celdasGris[i].mostrar(nombres[i] + " (gris)", gris[i]);
                celdasColor[i].mostrar(nombres[i] + " (color)", color[i]);
            } else {
                celdasGris[i].ocultar();
                celdasColor[i].ocultar();
            }
        }
        textoModelo.setText(texto);
        textoModelo.setCaretPosition(0);
    }

    /**
     * Muestra el resultado de la conversión inversa.
     */
    public void mostrarInversa(ModeloColor modelo, Image convertida,
            Image reconstruida, Image diferencia, Image[] rgbColor,
            Image[] rgbGris, String textoErrores) {
        celdaConvertidaInversa.mostrar("Imagen en " + modelo.getNombre(),
                convertida);
        celdaReconstruida.mostrar("Reconstruida en RGB", reconstruida);
        celdaDiferencia.mostrar("Diferencia", diferencia);
        for (int i = 0; i < 3; i++) {
            celdasRgbColor[i].mostrar(NOMBRES_RGB[i] + " (color)",
                    rgbColor[i]);
            celdasRgbGris[i].mostrar(NOMBRES_RGB[i] + " (gris)",
                    rgbGris[i]);
        }
        textoError.setText(textoErrores);
        textoError.setCaretPosition(0);
    }

    public void setEstado(String texto) {
        etiquetaEstado.setText(texto);
    }

    public JComboBox<ModeloColor> getComboModelo() {
        return comboModelo;
    }

    public JButton getBotonConvertir() {
        return botonConvertir;
    }
}
