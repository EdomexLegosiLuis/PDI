package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import modelo.FiltradorNoLineal;
import modelo.ParametrosRuido;
import modelo.TipoFiltroNoLineal;
import modelo.TipoRuido;

/**
 * Pestaña de la práctica de filtros no lineales (solo vista).
 *
 * Izquierda: parámetros de cada tipo de ruido.
 * Arriba: método de gris, tamaño de imagen de trabajo, ventana del filtro
 * y los botones (1. generar ruidos, 2. aplicar filtros, guardar).
 * Centro, cuatro pestañas:
 *   1. Imágenes: original, con ruido y filtrada (se elige ruido y filtro)
 *      con el resumen de los puntos 3.1 a 3.4.
 *   2. Galería con las siete imágenes ruidosas.
 *   3. Tabla completa ruido x filtro (3.5).
 *   4. Matriz de % de pixeles modificados (3.5).
 *
 * @author sdelaot
 */
public class PanelFiltrosNoLineales extends JPanel {

    /** Un visor con su marco titulado. */
    private static class Celda {
        final JPanel panel = new JPanel(new BorderLayout());
        final VisorImagen visor = new VisorImagen();
        final TitledBorder borde;

        Celda(String titulo) {
            borde = BorderFactory.createTitledBorder(titulo);
            panel.setBorder(borde);
            JScrollPane scroll = new JScrollPane(visor);
            scroll.setPreferredSize(new Dimension(300, 230));
            panel.add(scroll, BorderLayout.CENTER);
        }

        void mostrar(String titulo, Image imagen) {
            borde.setTitle(titulo);
            visor.setImagen(imagen);
            panel.repaint();
        }
    }

    // --- parámetros de los ruidos ---
    private JSpinner sSemilla;
    private JSpinner sAmplitud;
    private JSpinner sU0;
    private JSpinner sV0;
    private JSpinner sGammaForma;
    private JSpinner sGammaEscala;
    private JSpinner sGaussMedia;
    private JSpinner sGaussSigma;
    private JSpinner sExpEscala;
    private JSpinner sRayEscala;
    private JSpinner sSpP;
    private JSpinner sSpPimienta;
    private JSpinner sSpSal;
    private JSpinner sUnifA;
    private JSpinner sUnifB;

    // --- filtros e imagen de trabajo ---
    private JComboBox<String> comboGris;
    private JSpinner sMaxLado;
    private JSpinner sTamano;
    private JComboBox<FiltradorNoLineal.Forma> comboForma;
    private JSpinner sAlfaP;
    private JSpinner sContraP;

    private JButton botonGenerar;
    private JButton botonFiltrar;
    private JButton botonGuardar;
    private JLabel etiquetaEstado;

    // --- pestaña 1 ---
    private JComboBox<TipoRuido> comboRuido;
    private JComboBox<TipoFiltroNoLineal> comboFiltro;
    private final Celda celdaOriginal = new Celda("Original (gris)");
    private final Celda celdaRuidosa = new Celda("Con ruido");
    private final Celda celdaLimpia = new Celda("Filtrada");
    private final JTextArea textoResumen = new JTextArea(9, 40);

    // --- pestañas 2 a 4 ---
    private final GaleriaImagenes galeriaRuidos = new GaleriaImagenes();
    private final JTable tablaCompleta = new JTable();
    private final JTable tablaMatriz = new JTable();

    public PanelFiltrosNoLineales() {
        super(new BorderLayout(6, 6));
        add(construirControles(), BorderLayout.NORTH);

        JScrollPane parametros = new JScrollPane(construirParametros());
        parametros.setPreferredSize(new Dimension(420, 300));
        add(parametros, BorderLayout.WEST);

        tablaMatriz.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tablaCompleta.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Imágenes", construirImagenes());
        pestanas.addTab("2. Galería de ruidos", galeriaRuidos);
        pestanas.addTab("3. Tabla completa (ruido x filtro)",
                new JScrollPane(tablaCompleta));
        pestanas.addTab("4. Matriz de % modificados",
                new JScrollPane(tablaMatriz));
        add(pestanas, BorderLayout.CENTER);
    }

    // ---------- construcción ----------

    private static JSpinner spinner(double valor, double min, double max,
            double paso, String formato) {
        JSpinner s = new JSpinner(
                new SpinnerNumberModel(valor, min, max, paso));
        s.setEditor(new JSpinner.NumberEditor(s, formato));
        return s;
    }

    private static JSpinner spinnerEntero(int valor, int min, int max,
            int paso) {
        return new JSpinner(new SpinnerNumberModel(valor, min, max, paso));
    }

    private JPanel construirControles() {
        ParametrosRuido p = new ParametrosRuido();   // valores iniciales

        comboGris = new JComboBox<>(new String[] {
            "I de HSI: (R+G+B)/3",
            "Y de YIQ: 0.299R + 0.587G + 0.114B",
            "V de HSV: max(R,G,B)"
        });
        comboGris.setSelectedIndex(1);
        sMaxLado = spinnerEntero(512, 64, 4000, 64);
        sTamano = spinnerEntero(3, 3, 21, 2);
        comboForma = new JComboBox<>(FiltradorNoLineal.Forma.values());
        sAlfaP = spinnerEntero(2, 0, 100, 2);
        sContraP = spinner(1.5, -5, 5, 0.5, "0.###");

        botonGenerar = new JButton("1. Generar ruidos");
        botonFiltrar = new JButton("2. Aplicar todos los filtros");
        botonGuardar = new JButton("Guardar resultados...");
        etiquetaEstado = new JLabel(" ");

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Método de gris:"));
        fila1.add(comboGris);
        fila1.add(new JLabel("Lado máx. (px):"));
        fila1.add(sMaxLado);
        fila1.add(new JLabel("Ventana:"));
        fila1.add(sTamano);
        fila1.add(comboForma);
        fila1.add(new JLabel("P alfa-trimmed:"));
        fila1.add(sAlfaP);
        fila1.add(new JLabel("P contra armónico:"));
        fila1.add(sContraP);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila2.add(botonGenerar);
        fila2.add(botonFiltrar);
        fila2.add(botonGuardar);
        fila2.add(etiquetaEstado);

        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createTitledBorder("Controles"));
        panel.add(fila1);
        panel.add(fila2);
        return panel;
    }

    private JPanel construirParametros() {
        ParametrosRuido p = new ParametrosRuido();
        sSemilla = spinnerEntero((int) p.semilla, 0, Integer.MAX_VALUE, 1);
        sAmplitud = spinner(p.amplitud, 0, 255, 5, "0.###");
        sU0 = spinner(p.u0, 0, 3.2, 0.001, "0.######");
        sV0 = spinner(p.v0, 0, 3.2, 0.001, "0.######");
        sGammaForma = spinnerEntero(p.gammaForma, 1, 50, 1);
        sGammaEscala = spinner(p.gammaEscala, 0.1, 255, 1, "0.###");
        sGaussMedia = spinner(p.gaussMedia, -255, 255, 5, "0.###");
        sGaussSigma = spinner(p.gaussSigma, 0.1, 255, 5, "0.###");
        sExpEscala = spinner(p.expEscala, 0.1, 255, 5, "0.###");
        sRayEscala = spinner(p.rayEscala, 0.1, 255, 5, "0.###");
        sSpP = spinner(p.spProbabilidad, 0, 0.5, 0.01, "0.####");
        sSpPimienta = spinnerEntero(p.spPimienta, 0, 255, 1);
        sSpSal = spinnerEntero(p.spSal, 0, 255, 1);
        sUnifA = spinner(p.unifA, -255, 255, 5, "0.###");
        sUnifB = spinner(p.unifB, -255, 255, 5, "0.###");

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Parámetros de cada ruido (se guardan con los resultados)"));
        panel.add(fila("Semilla aleatoria:", sSemilla));
        panel.add(fila("Coherente  A:", sAmplitud, "u0:", sU0, "v0:", sV0));
        panel.add(fila("Gamma  forma:", sGammaForma, "escala:", sGammaEscala));
        panel.add(fila("Gaussiano  media:", sGaussMedia,
                "sigma:", sGaussSigma));
        panel.add(fila("Exponencial  a:", sExpEscala));
        panel.add(fila("Rayleigh  a:", sRayEscala));
        panel.add(fila("Sal y pimienta  p (cada uno):", sSpP));
        panel.add(fila("   pimienta =", sSpPimienta, "sal =", sSpSal));
        panel.add(fila("Uniforme  a:", sUnifA, "b:", sUnifB));
        return panel;
    }

    /** Fila de pares texto / spinner. */
    private static JPanel fila(Object... partes) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        for (Object o : partes) {
            if (o instanceof String) {
                fila.add(new JLabel((String) o));
            } else {
                fila.add((JSpinner) o);
            }
        }
        return fila;
    }

    private JPanel construirImagenes() {
        comboRuido = new JComboBox<>(TipoRuido.values());
        comboFiltro = new JComboBox<>(TipoFiltroNoLineal.values());
        JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selector.add(new JLabel("Ruido:"));
        selector.add(comboRuido);
        selector.add(new JLabel("Filtro:"));
        selector.add(comboFiltro);

        JPanel visores = new JPanel(new GridLayout(1, 3, 8, 8));
        visores.add(celdaOriginal.panel);
        visores.add(celdaRuidosa.panel);
        visores.add(celdaLimpia.panel);

        textoResumen.setEditable(false);
        textoResumen.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollTexto = new JScrollPane(textoResumen);
        scrollTexto.setBorder(BorderFactory.createTitledBorder(
                "Resumen (puntos 3.1 a 3.4)"));

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(selector, BorderLayout.NORTH);
        panel.add(visores, BorderLayout.CENTER);
        panel.add(scrollTexto, BorderLayout.SOUTH);
        return panel;
    }

    // ---------- métodos que usa el controlador para pintar ----------

    public void mostrarSeleccion(String tOriginal, Image original,
            String tRuidosa, Image ruidosa, String tLimpia, Image limpia,
            String resumen) {
        celdaOriginal.mostrar(tOriginal, original);
        celdaRuidosa.mostrar(tRuidosa, ruidosa);
        celdaLimpia.mostrar(tLimpia, limpia);
        textoResumen.setText(resumen);
        textoResumen.setCaretPosition(0);
    }

    public void mostrarGaleria(List<String> titulos, List<Image> imagenes) {
        galeriaRuidos.mostrar(titulos, imagenes);
    }

    public void mostrarTablas(String[] encabezadosTabla, String[][] tabla,
            String[] encabezadosMatriz, String[][] matriz) {
        tablaCompleta.setModel(modeloSoloLectura(tabla, encabezadosTabla));
        anchoColumnas(tablaCompleta, 170);
        tablaMatriz.setModel(modeloSoloLectura(matriz, encabezadosMatriz));
        anchoColumnas(tablaMatriz, 130);
    }

    private static DefaultTableModel modeloSoloLectura(String[][] datos,
            String[] encabezados) {
        return new DefaultTableModel(datos, encabezados) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private static void anchoColumnas(JTable tabla, int ancho) {
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(ancho);
        }
    }

    public void setEstado(String texto) {
        etiquetaEstado.setText(texto);
    }

    /** Deshabilita los botones mientras se filtra. */
    public void setBotonesActivos(boolean activos) {
        botonGenerar.setEnabled(activos);
        botonFiltrar.setEnabled(activos);
        botonGuardar.setEnabled(activos);
    }

    // ---------- getters usados por el controlador ----------

    /** Lee los parámetros de ruido que hay en pantalla. */
    public ParametrosRuido leerParametros() {
        ParametrosRuido p = new ParametrosRuido();
        p.semilla = ((Number) sSemilla.getValue()).longValue();
        p.amplitud = d(sAmplitud);
        p.u0 = d(sU0);
        p.v0 = d(sV0);
        p.gammaForma = i(sGammaForma);
        p.gammaEscala = d(sGammaEscala);
        p.gaussMedia = d(sGaussMedia);
        p.gaussSigma = d(sGaussSigma);
        p.expEscala = d(sExpEscala);
        p.rayEscala = d(sRayEscala);
        p.spProbabilidad = d(sSpP);
        p.spPimienta = i(sSpPimienta);
        p.spSal = i(sSpSal);
        p.unifA = d(sUnifA);
        p.unifB = d(sUnifB);
        return p;
    }

    private static double d(JSpinner s) {
        return ((Number) s.getValue()).doubleValue();
    }

    private static int i(JSpinner s) {
        return ((Number) s.getValue()).intValue();
    }

    public int getMetodoGris() {
        return comboGris.getSelectedIndex();
    }

    public int getMaxLado() {
        return i(sMaxLado);
    }

    public int getTamano() {
        return i(sTamano);
    }

    public FiltradorNoLineal.Forma getForma() {
        return (FiltradorNoLineal.Forma) comboForma.getSelectedItem();
    }

    public int getAlfaP() {
        return i(sAlfaP);
    }

    public double getContraP() {
        return d(sContraP);
    }

    public TipoRuido getRuido() {
        return (TipoRuido) comboRuido.getSelectedItem();
    }

    public TipoFiltroNoLineal getFiltro() {
        return (TipoFiltroNoLineal) comboFiltro.getSelectedItem();
    }

    public JComboBox<TipoRuido> getComboRuido() {
        return comboRuido;
    }

    public JComboBox<TipoFiltroNoLineal> getComboFiltro() {
        return comboFiltro;
    }

    public JButton getBotonGenerar() {
        return botonGenerar;
    }

    public JButton getBotonFiltrar() {
        return botonFiltrar;
    }

    public JButton getBotonGuardar() {
        return botonGuardar;
    }
}
