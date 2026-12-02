package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.Image;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import modelo.BibliotecaFiltros;
import modelo.Convolucionador.Borde;
import modelo.Filtro;
import modelo.FiltradorImagen.PostProceso;

/**
 * Pestaña de convolución y filtros espaciales (solo vista).
 *
 * Arriba, opciones comunes: color o gris, convolución o correlación,
 * tratamiento de bordes y de valores negativos, y tamaño real.
 * Tres pestañas internas:
 *   1. Convolución con un kernel propio (se escribe como matriz).
 *   2. Filtros pasa bajas (suavizado/aberración y contornos).
 *   3. Filtros pasa altas (detección y realce de bordes).
 *
 * @author sdelaot
 */
public class PanelConvolucion extends JPanel {

    private JComboBox<String> comboCanales;
    private JComboBox<String> comboOperacion;
    private JComboBox<Borde> comboBorde;
    private JComboBox<PostProceso> comboNegativos;
    private JCheckBox checkTamanoReal;
    private JCheckBox checkReducir;
    private JSpinner spinnerMaxLado;
    private JLabel etiquetaEstado;

    // --- pestaña 1: kernel propio ---
    private JTextArea areaKernel;
    private JTextField campoDivisor;
    private JButton botonConvolucionar;
    private final GaleriaImagenes galeriaPropia = new GaleriaImagenes();

    // --- pestaña 2: pasa bajas ---
    private JComboBox<Filtro> comboBajas;
    private JSpinner spinnerGanancia;
    private JButton botonAplicarBajas;
    private JButton botonTodasBajas;
    private final JTextArea textoBajas = crearTexto();
    private final GaleriaImagenes galeriaBajas = new GaleriaImagenes();

    // --- pestaña 3: pasa altas ---
    private JComboBox<Filtro> comboAltas;
    private JButton botonAplicarAltas;
    private JButton botonTodasAltas;
    private final JTextArea textoAltas = crearTexto();
    private final GaleriaImagenes galeriaAltas = new GaleriaImagenes();
    
    // --- pestaña 4: contornos ---
    private JSpinner spinnerSigma;
    private JSpinner spinnerUmbralMH;
    private JSpinner spinnerBajo;
    private JSpinner spinnerAlto;
    private JButton botonMarr;
    private JButton botonCanny;
    private final GaleriaImagenes galeriaContornos = new GaleriaImagenes();

    public PanelConvolucion() {
        super(new BorderLayout(6, 6));
        add(construirOpciones(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Convolución (kernel propio)",
                construirKernelPropio());
        pestanas.addTab("2. Pasa bajas", construirBajas());
        pestanas.addTab("3. Pasa altas", construirAltas());
        pestanas.addTab("4. Contornos (Marr-Hildreth y Canny)", construirContornos());
        add(pestanas, BorderLayout.CENTER);
    }

    // ---------- construcción ----------

    private static JTextArea crearTexto() {
        JTextArea area = new JTextArea(12, 24);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private JPanel construirOpciones() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createTitledBorder("Opciones"));
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(fila1);
        panel.add(fila2);

        comboCanales = new JComboBox<>(new String[] {
            "Color (R, G, B por separado)", "Gris (Y de YIQ)"});
        comboOperacion = new JComboBox<>(new String[] {
            "Convolución (kernel girado 180)", "Correlación (sin girar)"});
        comboBorde = new JComboBox<>(Borde.values());
        comboBorde.setSelectedItem(Borde.REPLICAR);
        comboNegativos = new JComboBox<>(PostProceso.values());
        comboNegativos.setSelectedItem(PostProceso.ABSOLUTO);
        checkTamanoReal = new JCheckBox("Ver a tamaño real");
        checkTamanoReal.addActionListener(
                e -> aplicarTamanoReal(checkTamanoReal.isSelected()));

        checkReducir = new JCheckBox("Reducir imágenes grandes a máx.", true);
        spinnerMaxLado = new JSpinner(
                new SpinnerNumberModel(800, 100, 6000, 100));
        etiquetaEstado = new JLabel(" ");

        fila1.add(new JLabel("Aplicar sobre:"));
        fila1.add(comboCanales);
        fila1.add(new JLabel("Operación:"));
        fila1.add(comboOperacion);
        fila1.add(new JLabel("Bordes:"));
        fila1.add(comboBorde);
        fila1.add(new JLabel("Resultado con negativos:"));
        fila1.add(comboNegativos);

        fila2.add(checkReducir);
        fila2.add(spinnerMaxLado);
        fila2.add(new JLabel("px de lado"));
        fila2.add(checkTamanoReal);
        fila2.add(etiquetaEstado);
        return panel;
    }

    private JPanel construirKernelPropio() {
        areaKernel = new JTextArea("1 1 1\n1 1 1\n1 1 1", 6, 20);
        areaKernel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        campoDivisor = new JTextField("9", 5);
        botonConvolucionar = new JButton("Convolucionar");

        JPanel datos = new JPanel(new BorderLayout(4, 4));
        datos.setBorder(BorderFactory.createTitledBorder(
                "Kernel (una fila por línea)"));
        datos.add(new JScrollPane(areaKernel), BorderLayout.CENTER);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        abajo.add(new JLabel("Divisor:"));
        abajo.add(campoDivisor);
        abajo.add(botonConvolucionar);
        datos.add(abajo, BorderLayout.SOUTH);
        datos.setPreferredSize(new Dimension(280, 200));

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel oeste = new JPanel(new BorderLayout());
        oeste.add(datos, BorderLayout.NORTH);
        panel.add(oeste, BorderLayout.WEST);
        panel.add(galeriaPropia, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirBajas() {
        comboBajas = new JComboBox<>(
                BibliotecaFiltros.pasaBajas().toArray(new Filtro[0]));
        spinnerGanancia = new JSpinner(
                new SpinnerNumberModel(4.0, 1.0, 50.0, 1.0));
        botonAplicarBajas = new JButton("Aplicar");
        botonTodasBajas = new JButton("Aplicar todos");

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Filtro:"));
        controles.add(comboBajas);
        controles.add(new JLabel("Ganancia del contorno:"));
        controles.add(spinnerGanancia);
        controles.add(botonAplicarBajas);
        controles.add(botonTodasBajas);
        return armarFiltros(controles, textoBajas, galeriaBajas);
    }

    private JPanel construirAltas() {
        comboAltas = new JComboBox<>(
                BibliotecaFiltros.pasaAltas().toArray(new Filtro[0]));
        botonAplicarAltas = new JButton("Aplicar");
        botonTodasAltas = new JButton("Aplicar todos");

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Filtro:"));
        controles.add(comboAltas);
        controles.add(botonAplicarAltas);
        controles.add(botonTodasAltas);
        return armarFiltros(controles, textoAltas, galeriaAltas);
    }

    private JPanel armarFiltros(JPanel controles, JTextArea texto,
            GaleriaImagenes galeria) {
        JScrollPane scrollTexto = new JScrollPane(texto);
        scrollTexto.setBorder(BorderFactory.createTitledBorder("Kernel"));
        scrollTexto.setPreferredSize(new Dimension(280, 200));

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(scrollTexto, BorderLayout.WEST);
        panel.add(galeria, BorderLayout.CENTER);
        return panel;
    }

    private void aplicarTamanoReal(boolean real) {
        galeriaPropia.setTamanoReal(real);
        galeriaBajas.setTamanoReal(real);
        galeriaAltas.setTamanoReal(real);
        galeriaContornos.setTamanoReal(real);
    }

    // ---------- métodos que usa el controlador para pintar ----------

    public void mostrarPropio(List<String> titulos, List<Image> imagenes) {
        galeriaPropia.mostrar(titulos, imagenes);
    }

    public void mostrarBajas(List<String> titulos, List<Image> imagenes) {
        galeriaBajas.mostrar(titulos, imagenes);
    }

    public void mostrarAltas(List<String> titulos, List<Image> imagenes) {
        galeriaAltas.mostrar(titulos, imagenes);
    }

    public void setTextoKernelBajas(String texto) {
        textoBajas.setText(texto);
        textoBajas.setCaretPosition(0);
    }

    public void setTextoKernelAltas(String texto) {
        textoAltas.setText(texto);
        textoAltas.setCaretPosition(0);
    }
    
    private JPanel construirContornos() {
    spinnerSigma = new JSpinner(new SpinnerNumberModel(1.4, 0.5, 6.0, 0.1));
    spinnerUmbralMH = new JSpinner(new SpinnerNumberModel(4.0, 0.0, 100.0, 1.0));
    spinnerBajo = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 100.0, 1.0));
    spinnerAlto = new JSpinner(new SpinnerNumberModel(15.0, 0.0, 100.0, 1.0));
    botonMarr = new JButton("Marr-Hildreth");
    botonCanny = new JButton("Canny");

    JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
    controles.add(new JLabel("Sigma:"));
    controles.add(spinnerSigma);
    controles.add(new JLabel("Umbral M-H (% del máx):"));
    controles.add(spinnerUmbralMH);
    controles.add(botonMarr);
    controles.add(new JLabel("TL (%):"));
    controles.add(spinnerBajo);
    controles.add(new JLabel("TH (%):"));
    controles.add(spinnerAlto);
    controles.add(botonCanny);

    JPanel panel = new JPanel(new BorderLayout(6, 6));
    panel.add(controles, BorderLayout.NORTH);
    panel.add(galeriaContornos, BorderLayout.CENTER);
    return panel;
    }

    // ---------- getters usados por el controlador ----------

    /** Lado mayor máximo de trabajo en pixeles; 0 = no reducir. */
    public int getMaxLado() {
        return checkReducir.isSelected()
                ? ((Number) spinnerMaxLado.getValue()).intValue() : 0;
    }

    public void setEstado(String texto) {
        etiquetaEstado.setText(texto);
    }

    /** true si se eligió trabajar en gris. */
    public boolean isGris() {
        return comboCanales.getSelectedIndex() == 1;
    }

    /** true = convolución (gira el kernel); false = correlación. */
    public boolean isConvolucion() {
        return comboOperacion.getSelectedIndex() == 0;
    }

    public Borde getBorde() {
        return (Borde) comboBorde.getSelectedItem();
    }

    public PostProceso getPostProceso() {
        return (PostProceso) comboNegativos.getSelectedItem();
    }

    public String getTextoKernel() {
        return areaKernel.getText();
    }

    public String getDivisor() {
        return campoDivisor.getText();
    }

    public double getGanancia() {
        return ((Number) spinnerGanancia.getValue()).doubleValue();
    }

    public Filtro getFiltroBajas() {
        return (Filtro) comboBajas.getSelectedItem();
    }

    public Filtro getFiltroAltas() {
        return (Filtro) comboAltas.getSelectedItem();
    }

    public JButton getBotonConvolucionar() {
        return botonConvolucionar;
    }

    public JComboBox<Filtro> getComboBajas() {
        return comboBajas;
    }

    public JButton getBotonAplicarBajas() {
        return botonAplicarBajas;
    }

    public JButton getBotonTodasBajas() {
        return botonTodasBajas;
    }

    public JComboBox<Filtro> getComboAltas() {
        return comboAltas;
    }

    public JButton getBotonAplicarAltas() {
        return botonAplicarAltas;
    }

    public JButton getBotonTodasAltas() {
        return botonTodasAltas;
    }
    
    public void mostrarContornos(List<String> t, List<Image> i) { galeriaContornos.mostrar(t, i); }
    public double getSigma() { return ((Number) spinnerSigma.getValue()).doubleValue(); }
    public double getUmbralMH() { return ((Number) spinnerUmbralMH.getValue()).doubleValue(); }
    public double getBajo() { return ((Number) spinnerBajo.getValue()).doubleValue(); }
    public double getAlto() { return ((Number) spinnerAlto.getValue()).doubleValue(); }
    public JButton getBotonMarr() { return botonMarr; }
    public JButton getBotonCanny() { return botonCanny; }
}
