package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;

/**
 * Pestaña de la práctica 4: binarización de la componente Y de YIQ
 * (solo vista, sin lógica).
 *
 * Controles:
 *   - combo con el número de umbrales (1 a 4) y un slider por umbral,
 *   - botón "Binarizar"                  (incisos a, b, c y d de umbrales),
 *   - botón "Invertir binarización"      (inciso d),
 *   - botón "Regresar a RGB (Yb)"        (inciso e).
 *
 * Imágenes: original, gris (Y de YIQ), binarizada (la actual, normal o
 * invertida) y RGB recuperado.
 *
 * @author sdelaot
 */
public class PanelBinarizacion extends JPanel {

    public static final int MAX_UMBRALES = 4;
    private static final int[] VALOR_INICIAL = {64, 128, 192, 224};

    private static final int ANCHO_CELDA = 300;
    private static final int ALTO_CELDA = 220;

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
            panel.repaint();
        }
    }

    private JComboBox<Integer> comboUmbrales;
    private JButton botonBinarizar;
    private JButton botonInvertir;
    private JButton botonRegresarRgb;
    private JLabel etiquetaEstado;
    private final JSlider[] sliders = new JSlider[MAX_UMBRALES];
    private final JLabel[] etiquetasUmbral = new JLabel[MAX_UMBRALES];

    private final Celda celdaOriginal = new Celda("Original");
    private final Celda celdaGris = new Celda("Gris (Y de YIQ)");
    private final Celda celdaBinaria = new Celda("Binarizada");
    private final Celda celdaRgb = new Celda("RGB con Yb");

    public PanelBinarizacion() {
        super(new BorderLayout(6, 6));
        add(construirControles(), BorderLayout.NORTH);

        JPanel grilla = new JPanel(new GridLayout(2, 2, 8, 8));
        grilla.add(celdaOriginal.panel);
        grilla.add(celdaGris.panel);
        grilla.add(celdaBinaria.panel);
        grilla.add(celdaRgb.panel);
        add(grilla, BorderLayout.CENTER);

        setBotonesPosteriores(false);
    }

    private JPanel construirControles() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Controles"));

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        comboUmbrales = new JComboBox<>(new Integer[] {1, 2, 3, 4});
        botonBinarizar = new JButton("1. Binarizar");
        botonInvertir = new JButton("2. Invertir binarización");
        botonRegresarRgb = new JButton("3. Regresar a RGB (Yb)");
        etiquetaEstado = new JLabel(" ");
        fila1.add(new JLabel("Número de umbrales:"));
        fila1.add(comboUmbrales);
        fila1.add(botonBinarizar);
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new java.awt.Dimension(2, 24));
        fila1.add(sep);
        fila1.add(botonInvertir);
        fila1.add(botonRegresarRgb);
        fila1.add(etiquetaEstado);

        JPanel fila2 = new JPanel(new GridLayout(1, MAX_UMBRALES, 10, 0));
        for (int i = 0; i < MAX_UMBRALES; i++) {
            sliders[i] = new JSlider(0, 255, VALOR_INICIAL[i]);
            etiquetasUmbral[i] = new JLabel(
                    "T" + (i + 1) + ": " + VALOR_INICIAL[i]);
            JPanel celda = new JPanel(new BorderLayout());
            celda.add(etiquetasUmbral[i], BorderLayout.NORTH);
            celda.add(sliders[i], BorderLayout.CENTER);
            fila2.add(celda);
        }

        panel.add(fila1, BorderLayout.NORTH);
        panel.add(fila2, BorderLayout.CENTER);
        return panel;
    }

    // ---------- métodos que usa el controlador para pintar ----------

    /** Resultado de "Binarizar": limpia el RGB recuperado. */
    public void mostrarBinarizacion(Image original, Image gris,
            Image binaria, String tituloBinaria) {
        celdaOriginal.mostrar("Original", original);
        celdaGris.mostrar("Gris (Y de YIQ)", gris);
        celdaBinaria.mostrar(tituloBinaria, binaria);
        celdaRgb.mostrar("RGB con Yb", null);
    }

    /** Resultado de "Invertir": cambia solo la imagen binaria. */
    public void mostrarBinaria(Image binaria, String titulo) {
        celdaBinaria.mostrar(titulo, binaria);
    }

    /** Resultado de "Regresar a RGB". */
    public void mostrarRgb(Image rgb, String titulo) {
        celdaRgb.mostrar(titulo, rgb);
    }

    /** Habilita "Invertir" y "Regresar a RGB" (tras binarizar). */
    public void setBotonesPosteriores(boolean habilitados) {
        botonInvertir.setEnabled(habilitados);
        botonRegresarRgb.setEnabled(habilitados);
    }

    public void setEstado(String texto) {
        etiquetaEstado.setText(texto);
    }

    public void setTextoUmbral(int indice, String texto) {
        etiquetasUmbral[indice].setText(texto);
    }

    public void setUmbralActivo(int indice, boolean activo) {
        sliders[indice].setEnabled(activo);
        etiquetasUmbral[indice].setEnabled(activo);
    }

    // ---------- getters usados por el controlador ----------

    public JComboBox<Integer> getComboUmbrales() {
        return comboUmbrales;
    }

    public JButton getBotonBinarizar() {
        return botonBinarizar;
    }

    public JButton getBotonInvertir() {
        return botonInvertir;
    }

    public JButton getBotonRegresarRgb() {
        return botonRegresarRgb;
    }

    public JSlider getSlider(int indice) {
        return sliders[indice];
    }
}