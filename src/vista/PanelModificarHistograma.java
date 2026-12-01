package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Pestaña de la práctica 6: modificación del histograma (solo vista).
 *
 * Arriba se elige el método de gris (el mismo de la práctica 2). Cuatro
 * pestañas internas:
 *   1. Desplazamiento (izquierda / derecha).
 *   2. Expansión / contracción (contraste).
 *   3. Igualación con la densidad de probabilidad acumulativa
 *      (pasos 3.1 a 3.4).
 *   4. Correspondencia entre dos imágenes (A con el histograma de B y
 *      B con el histograma de A).
 *
 * @author sdelaot
 */
public class PanelModificarHistograma extends JPanel {

    private static final Color COLOR_H = new Color(200, 200, 200);
    private static final Color COLOR_P = new Color(80, 130, 240);
    private static final Color COLOR_D = new Color(220, 150, 60);

    private static final int ANCHO_G = 240;
    private static final int ALTO_G = 170;

    private JComboBox<String> comboGris;

    // --- pestaña 1 y 2 ---
    private JSpinner spinnerCantidad;
    private JButton botonIzquierda;
    private JButton botonDerecha;
    private JSpinner spinnerFactor;
    private JButton botonExpandir;
    private JButton botonContraer;
    private final PanelAntesDespues panelDesplazamiento =
            new PanelAntesDespues();
    private final PanelAntesDespues panelContraste =
            new PanelAntesDespues();

    // --- pestaña 3: igualación ---
    private JButton botonIgualar;
    private final LienzoImagen lienzoGris = new LienzoImagen(220, 160);
    private final LienzoImagen lienzoIgualada = new LienzoImagen(220, 160);
    private final GraficaHistograma graficaH = crearGrafica(
            "3.1 Histograma h(i)", COLOR_H);
    private final GraficaHistograma graficaP = crearGrafica(
            "3.2 Probabilidad p(i) = h(i)/N", COLOR_P);
    private final GraficaHistograma graficaD = crearGrafica(
            "3.3 Acumulada D(i)", COLOR_D);
    private final GraficaHistograma graficaHIgualado = crearGrafica(
            "Histograma igualado", COLOR_H);
    private final GraficaHistograma graficaDIgualada = crearGrafica(
            "Acumulada de la igualada", COLOR_D);
    private final JTextArea textoIgualacion = crearTexto();

    // --- pestaña 4: correspondencia ---
    private JButton botonAbrirB;
    private JLabel etiquetaB;
    private JButton botonCorrespondencia;
    private final LienzoImagen lienzoA = new LienzoImagen(220, 160);
    private final LienzoImagen lienzoAPrima = new LienzoImagen(220, 160);
    private final LienzoImagen lienzoB = new LienzoImagen(220, 160);
    private final LienzoImagen lienzoBPrima = new LienzoImagen(220, 160);
    private final GraficaHistograma graficaA = crearGrafica(
            "Histograma de A", COLOR_H);
    private final GraficaHistograma graficaAPrima = crearGrafica(
            "Histograma de A'", COLOR_H);
    private final GraficaHistograma graficaB = crearGrafica(
            "Histograma de B", COLOR_P);
    private final GraficaHistograma graficaBPrima = crearGrafica(
            "Histograma de B'", COLOR_P);
    private final JFileChooser selectorB = new JFileChooser();

    public PanelModificarHistograma() {
        super(new BorderLayout(6, 6));
        selectorB.setFileFilter(new FileNameExtensionFilter(
                "Imágenes (jpg, jpeg, png, bmp)",
                "jpg", "jpeg", "png", "bmp"));

        add(construirControlesGenerales(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Desplazamiento", construirDesplazamiento());
        pestanas.addTab("2. Expansión / contracción", construirContraste());
        pestanas.addTab("3. Igualación", construirIgualacion());
        pestanas.addTab("4. Correspondencia entre imágenes",
                construirCorrespondencia());
        add(pestanas, BorderLayout.CENTER);
    }

    // ---------- construcción ----------

    private static GraficaHistograma crearGrafica(String titulo,
            Color color) {
        return new GraficaHistograma(titulo, color, ANCHO_G, ALTO_G);
    }

    private static JTextArea crearTexto() {
        JTextArea area = new JTextArea(8, 22);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        return area;
    }

    private static JPanel envolver(Component componente, String titulo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        panel.add(componente, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirControlesGenerales() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Controles"));
        // el orden debe coincidir con GRIS_HSI_I = 0, GRIS_YIQ_Y = 1,
        // GRIS_HSV_V = 2 de ConversorEspacioColor
        comboGris = new JComboBox<>(new String[] {
            "I de HSI: (R+G+B)/3",
            "Y de YIQ: 0.299R + 0.587G + 0.114B",
            "V de HSV: max(R,G,B)"
        });
        comboGris.setSelectedIndex(1);
        panel.add(new JLabel("Método de gris:"));
        panel.add(comboGris);
        return panel;
    }

    private JPanel construirDesplazamiento() {
        spinnerCantidad = new JSpinner(new SpinnerNumberModel(40, 0, 255, 5));
        botonIzquierda = new JButton("< Desplazar a la izquierda");
        botonDerecha = new JButton("Desplazar a la derecha >");

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Cantidad (niveles):"));
        controles.add(spinnerCantidad);
        controles.add(botonIzquierda);
        controles.add(botonDerecha);

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(panelDesplazamiento, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirContraste() {
        spinnerFactor = new JSpinner(
                new SpinnerNumberModel(1.5, 1.0, 5.0, 0.1));
        botonExpandir = new JButton("Expandir (más contraste)");
        botonContraer = new JButton("Contraer (menos contraste)");

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Factor k (>= 1):"));
        controles.add(spinnerFactor);
        controles.add(botonExpandir);
        controles.add(botonContraer);

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(panelContraste, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirIgualacion() {
        botonIgualar = new JButton("Igualar histograma (pasos 3.1 a 3.4)");
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(botonIgualar);

        JPanel grilla = new JPanel(new GridLayout(2, 4, 8, 8));
        grilla.add(envolver(lienzoGris, "Original (gris)"));
        grilla.add(graficaH);
        grilla.add(graficaP);
        grilla.add(graficaD);
        grilla.add(envolver(lienzoIgualada, "3.4 Imagen igualada"));
        grilla.add(graficaHIgualado);
        grilla.add(graficaDIgualada);
        grilla.add(envolver(new JScrollPane(textoIgualacion),
                "Propiedades"));

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(grilla, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirCorrespondencia() {
        botonAbrirB = new JButton("Abrir imagen B...");
        etiquetaB = new JLabel("Imagen B: (ninguna)");
        botonCorrespondencia = new JButton(
                "Igualar A con el histograma de B y B con el de A");

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(botonAbrirB);
        controles.add(etiquetaB);
        controles.add(botonCorrespondencia);

        JPanel grilla = new JPanel(new GridLayout(2, 4, 8, 8));
        grilla.add(envolver(lienzoA, "A (gris) - la del menú Archivo"));
        grilla.add(graficaA);
        grilla.add(envolver(lienzoAPrima, "A' = A con el histograma de B"));
        grilla.add(graficaAPrima);
        grilla.add(envolver(lienzoB, "B (gris)"));
        grilla.add(graficaB);
        grilla.add(envolver(lienzoBPrima, "B' = B con el histograma de A"));
        grilla.add(graficaBPrima);

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(grilla, BorderLayout.CENTER);
        return panel;
    }

    // ---------- métodos que usa el controlador para pintar ----------

    public void mostrarIgualacion(Image original, double[] h, double[] p,
            double[] d, Image igualada, double[] hIgualado,
            double[] dIgualada, String texto) {
        lienzoGris.setImagen(original);
        graficaH.setDatos(h);
        graficaP.setDatos(p);
        graficaD.setDatos(d);
        lienzoIgualada.setImagen(igualada);
        graficaHIgualado.setDatos(hIgualado);
        graficaDIgualada.setDatos(dIgualada);
        textoIgualacion.setText(texto);
        textoIgualacion.setCaretPosition(0);
    }

    public void mostrarCorrespondencia(Image a, double[] hA, Image aPrima,
            double[] hAPrima, Image b, double[] hB, Image bPrima,
            double[] hBPrima) {
        lienzoA.setImagen(a);
        graficaA.setDatos(hA);
        lienzoAPrima.setImagen(aPrima);
        graficaAPrima.setDatos(hAPrima);
        lienzoB.setImagen(b);
        graficaB.setDatos(hB);
        lienzoBPrima.setImagen(bPrima);
        graficaBPrima.setDatos(hBPrima);
    }

    public void setTextoImagenB(String texto) {
        etiquetaB.setText(texto);
    }

    // ---------- getters usados por el controlador ----------

    public int getMetodoGris() {
        return comboGris.getSelectedIndex();
    }

    public int getCantidad() {
        return ((Number) spinnerCantidad.getValue()).intValue();
    }

    public double getFactor() {
        return ((Number) spinnerFactor.getValue()).doubleValue();
    }

    public JButton getBotonIzquierda() {
        return botonIzquierda;
    }

    public JButton getBotonDerecha() {
        return botonDerecha;
    }

    public JButton getBotonExpandir() {
        return botonExpandir;
    }

    public JButton getBotonContraer() {
        return botonContraer;
    }

    public JButton getBotonIgualar() {
        return botonIgualar;
    }

    public JButton getBotonAbrirB() {
        return botonAbrirB;
    }

    public JButton getBotonCorrespondencia() {
        return botonCorrespondencia;
    }

    public JFileChooser getSelectorArchivo() {
        return selectorB;
    }

    public PanelAntesDespues getPanelDesplazamiento() {
        return panelDesplazamiento;
    }

    public PanelAntesDespues getPanelContraste() {
        return panelContraste;
    }
}
