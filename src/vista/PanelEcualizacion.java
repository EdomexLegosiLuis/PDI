package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;

import modelo.TipoEcualizacion;

/**
 * Pestaña de la práctica 7: modificación del histograma con las funciones
 * de transferencia del tema 2.4.3 (solo vista).
 *
 * Arriba: método de gris y parámetros (fmin, fmax, alfa exponencial,
 * alfa Rayleigh, pot). Dos pestañas internas:
 *   1. Una transformación: se elige el tipo y se ve el histograma, la
 *      acumulada D, la función de transferencia f(i) y el resultado.
 *   2. Comparar las cinco: imagen e histograma de cada una, como la
 *      figura 2.68 del apunte.
 *
 * @author sdelaot
 */
public class PanelEcualizacion extends JPanel {

    private static final Color COLOR_H = new Color(200, 200, 200);
    private static final Color COLOR_D = new Color(220, 150, 60);
    private static final Color COLOR_F = new Color(90, 200, 120);
    private static final Color COLOR_R = new Color(80, 130, 240);

    private static final int ANCHO_G = 230;
    private static final int ALTO_G = 160;

    private JComboBox<String> comboGris;
    private JSpinner spinnerFmin;
    private JSpinner spinnerFmax;
    private JSpinner spinnerAlfaExp;
    private JSpinner spinnerAlfaRay;
    private JSpinner spinnerPotencia;

    // --- pestaña 1 ---
    private JComboBox<TipoEcualizacion> comboTipo;
    private JButton botonAplicar;
    private JLabel etiquetaFormula;
    private JLabel etiquetaEstado;
    private final LienzoImagen lienzoOriginal = new LienzoImagen(220, 160);
    private final LienzoImagen lienzoResultado = new LienzoImagen(220, 160);
    private final GraficaHistograma graficaHOriginal = crearGrafica(
            "Histograma original", COLOR_H);
    private final GraficaHistograma graficaD = crearGrafica(
            "Acumulada D(i)", COLOR_D);
    private final GraficaHistograma graficaHResultado = crearGrafica(
            "Histograma resultante", COLOR_R);
    private final GraficaHistograma graficaF = crearGrafica(
            "Función de transferencia f(i)", COLOR_F);

    // --- pestaña 2 ---
    private JButton botonComparar;
    private static final int N_COMP = TipoEcualizacion.values().length + 1;
    private final LienzoImagen[] lienzosComp = new LienzoImagen[N_COMP];
    private final GraficaHistograma[] graficasComp =
            new GraficaHistograma[N_COMP];

    public PanelEcualizacion() {
        super(new BorderLayout(6, 6));
        add(construirParametros(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Una transformación", construirUna());
        pestanas.addTab("2. Comparar las cinco", construirComparacion());
        add(pestanas, BorderLayout.CENTER);
    }

    private static GraficaHistograma crearGrafica(String titulo,
            Color color) {
        return new GraficaHistograma(titulo, color, ANCHO_G, ALTO_G);
    }

    private static JPanel envolver(Component componente, String titulo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        panel.add(componente, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirParametros() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Parámetros (ec. 2.116 a 2.120)"));
        // el orden debe coincidir con GRIS_HSI_I = 0, GRIS_YIQ_Y = 1,
        // GRIS_HSV_V = 2 de ConversorEspacioColor
        comboGris = new JComboBox<>(new String[] {
            "I de HSI: (R+G+B)/3",
            "Y de YIQ: 0.299R + 0.587G + 0.114B",
            "V de HSV: max(R,G,B)"
        });
        comboGris.setSelectedIndex(1);

        spinnerFmin = new JSpinner(new SpinnerNumberModel(0, 0, 254, 1));
        spinnerFmax = new JSpinner(new SpinnerNumberModel(255, 1, 255, 1));
        spinnerAlfaExp = new JSpinner(
                new SpinnerNumberModel(0.02, 0.001, 1.0, 0.005));
        spinnerAlfaRay = new JSpinner(
                new SpinnerNumberModel(50.0, 1.0, 255.0, 5.0));
        spinnerPotencia = new JSpinner(
                new SpinnerNumberModel(2.0, 1.0, 10.0, 0.5));

        panel.add(new JLabel("Método de gris:"));
        panel.add(comboGris);
        panel.add(new JLabel("fmin:"));
        panel.add(spinnerFmin);
        panel.add(new JLabel("fmax:"));
        panel.add(spinnerFmax);
        panel.add(new JLabel("alfa (exponencial):"));
        panel.add(spinnerAlfaExp);
        panel.add(new JLabel("alfa (Rayleigh):"));
        panel.add(spinnerAlfaRay);
        panel.add(new JLabel("pot (raíces):"));
        panel.add(spinnerPotencia);
        return panel;
    }

    private JPanel construirUna() {
        comboTipo = new JComboBox<>(TipoEcualizacion.values());
        botonAplicar = new JButton("Aplicar");
        etiquetaFormula = new JLabel(" ");
        etiquetaEstado = new JLabel(" ");

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Transformación:"));
        fila1.add(comboTipo);
        fila1.add(botonAplicar);
        fila1.add(etiquetaFormula);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila2.add(etiquetaEstado);

        JPanel controles = new JPanel(new GridLayout(2, 1));
        controles.add(fila1);
        controles.add(fila2);

        JPanel grilla = new JPanel(new GridLayout(2, 3, 8, 8));
        grilla.add(envolver(lienzoOriginal, "Original (gris)"));
        grilla.add(graficaHOriginal);
        grilla.add(graficaD);
        grilla.add(envolver(lienzoResultado, "Resultado"));
        grilla.add(graficaHResultado);
        grilla.add(graficaF);

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(grilla, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirComparacion() {
        botonComparar = new JButton("Aplicar las cinco transformaciones");
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(botonComparar);

        TipoEcualizacion[] tipos = TipoEcualizacion.values();
        String[] titulos = new String[N_COMP];
        titulos[0] = "Original (gris)";
        for (int i = 0; i < tipos.length; i++) {
            titulos[i + 1] = tipos[i].getNombre();
        }
        for (int k = 0; k < N_COMP; k++) {
            lienzosComp[k] = new LienzoImagen(200, 140);
            graficasComp[k] = new GraficaHistograma(
                    "Histograma - " + titulos[k],
                    k == 0 ? COLOR_H : COLOR_R, 200, 140);
        }

        // 3 filas x 4 columnas: (imagen, histograma) (imagen, histograma)
        JPanel grilla = new JPanel(new GridLayout(3, 4, 6, 6));
        for (int fila = 0; fila < 3; fila++) {
            for (int k = fila * 2; k < fila * 2 + 2; k++) {
                grilla.add(envolver(lienzosComp[k], titulos[k]));
                grilla.add(graficasComp[k]);
            }
        }

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(grilla, BorderLayout.CENTER);
        return panel;
    }

    // ---------- métodos que usa el controlador para pintar ----------

    public void mostrarUna(Image original, double[] histogramaOriginal,
            double[] acumulada, Image resultado,
            double[] histogramaResultado, double[] transferencia) {
        lienzoOriginal.setImagen(original);
        graficaHOriginal.setDatos(histogramaOriginal);
        graficaD.setDatos(acumulada);
        lienzoResultado.setImagen(resultado);
        graficaHResultado.setDatos(histogramaResultado);
        graficaF.setDatos(transferencia);
    }

    /** Posición 0 = original, 1..5 = las cinco transformaciones. */
    public void mostrarComparacion(Image[] imagenes,
            double[][] histogramas) {
        for (int k = 0; k < N_COMP; k++) {
            lienzosComp[k].setImagen(imagenes[k]);
            graficasComp[k].setDatos(histogramas[k]);
        }
    }

    public void setFormula(String texto) {
        etiquetaFormula.setText(texto);
    }

    public void setEstado(String texto) {
        etiquetaEstado.setText(texto);
    }

    /** Habilita solo los parámetros que usa la transformación elegida. */
    public void setParametrosActivos(boolean alfaExponencial,
            boolean alfaRayleigh, boolean potencia) {
        spinnerAlfaExp.setEnabled(alfaExponencial);
        spinnerAlfaRay.setEnabled(alfaRayleigh);
        spinnerPotencia.setEnabled(potencia);
    }

    // ---------- getters usados por el controlador ----------

    public int getMetodoGris() {
        return comboGris.getSelectedIndex();
    }

    public int getFmin() {
        return ((Number) spinnerFmin.getValue()).intValue();
    }

    public int getFmax() {
        return ((Number) spinnerFmax.getValue()).intValue();
    }

    public double getAlfaExponencial() {
        return ((Number) spinnerAlfaExp.getValue()).doubleValue();
    }

    public double getAlfaRayleigh() {
        return ((Number) spinnerAlfaRay.getValue()).doubleValue();
    }

    public double getPotencia() {
        return ((Number) spinnerPotencia.getValue()).doubleValue();
    }

    public TipoEcualizacion getTipo() {
        return (TipoEcualizacion) comboTipo.getSelectedItem();
    }

    public JComboBox<TipoEcualizacion> getComboTipo() {
        return comboTipo;
    }

    public JButton getBotonAplicar() {
        return botonAplicar;
    }

    public JButton getBotonComparar() {
        return botonComparar;
    }
}
