package vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;

import modelo.FormaElemento;

/**
 * Pestaña de morfología binaria (solo vista).
 *
 * Arriba: umbral de binarización (Y de YIQ), invertir, forma y tamaño del
 * elemento estructurante, y tamaño real. Cuatro pestañas:
 *   A1. Erosión, dilatación, apertura y clausura.
 *   A2. Ruido de sal / pimienta y su eliminación.
 *   B.  Esqueletizado.
 *   C.  Extracción de contornos.
 *
 * @author sdelaot
 */
public class PanelMorfologia extends JPanel {

    private JSpinner spinnerUmbral;
    private JCheckBox checkInvertir;
    private JComboBox<FormaElemento> comboForma;
    private JSpinner spinnerTamano;
    private JCheckBox checkTamanoReal;
    private JLabel etiquetaEstado;

    private JButton botonBasicas;
    private JSpinner spinnerRuido;
    private JButton botonSal;
    private JButton botonPimienta;
    private JComboBox<String> comboEsqueleto;
    private JButton botonEsqueleto;
    private JButton botonContornos;

    private final GaleriaImagenes galeriaBasicas = new GaleriaImagenes();
    private final GaleriaImagenes galeriaRuido = new GaleriaImagenes();
    private final GaleriaImagenes galeriaEsqueleto = new GaleriaImagenes();
    private final GaleriaImagenes galeriaContornos = new GaleriaImagenes();

    public PanelMorfologia() {
        super(new BorderLayout(6, 6));
        add(construirOpciones(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("A1. Erosión, dilatación, apertura, clausura",
                construirBasicas());
        pestanas.addTab("A2. Ruido sal / pimienta", construirRuido());
        pestanas.addTab("B. Esqueletizado", construirEsqueleto());
        pestanas.addTab("C. Contornos", construirContornos());
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel construirOpciones() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createTitledBorder("Opciones"));
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(fila1);
        panel.add(fila2);

        spinnerUmbral = new JSpinner(new SpinnerNumberModel(128, 0, 255, 1));
        checkInvertir = new JCheckBox("Invertir binaria (objeto blanco / "
                + "fondo negro <-> al revés)");
        comboForma = new JComboBox<>(FormaElemento.values());
        spinnerTamano = new JSpinner(new SpinnerNumberModel(3, 3, 25, 2));
        checkTamanoReal = new JCheckBox("Ver a tamaño real");
        checkTamanoReal.addActionListener(
                e -> aplicarTamanoReal(checkTamanoReal.isSelected()));
        etiquetaEstado = new JLabel(" ");

        fila1.add(new JLabel("Umbral (Y de YIQ):"));
        fila1.add(spinnerUmbral);
        fila1.add(checkInvertir);
        fila2.add(new JLabel("Elemento estructurante:"));
        fila2.add(comboForma);
        fila2.add(new JLabel("Tamaño (impar):"));
        fila2.add(spinnerTamano);
        fila2.add(checkTamanoReal);
        fila2.add(etiquetaEstado);
        return panel;
    }

    private JPanel construirBasicas() {
        botonBasicas = new JButton("Aplicar las 4 operaciones");
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(botonBasicas);
        return armar(controles, galeriaBasicas);
    }

    private JPanel construirRuido() {
        spinnerRuido = new JSpinner(
                new SpinnerNumberModel(5.0, 0.1, 50.0, 0.5));
        botonSal = new JButton("Ruido de SAL y eliminar");
        botonPimienta = new JButton("Ruido de PIMIENTA y eliminar");
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Probabilidad del ruido (%):"));
        controles.add(spinnerRuido);
        controles.add(botonSal);
        controles.add(botonPimienta);
        return armar(controles, galeriaRuido);
    }

    private JPanel construirEsqueleto() {
        comboEsqueleto = new JComboBox<>(new String[] {
            "Morfológico (erosiones y aperturas, ec. 4.24)",
            "Adelgazamiento Zhang-Suen"});
        botonEsqueleto = new JButton("Esqueletizar");
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Método:"));
        controles.add(comboEsqueleto);
        controles.add(botonEsqueleto);
        return armar(controles, galeriaEsqueleto);
    }

    private JPanel construirContornos() {
        botonContornos = new JButton("Extraer contornos");
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(botonContornos);
        return armar(controles, galeriaContornos);
    }

    private JPanel armar(JPanel controles, GaleriaImagenes galeria) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(galeria, BorderLayout.CENTER);
        return panel;
    }

    private void aplicarTamanoReal(boolean real) {
        galeriaBasicas.setTamanoReal(real);
        galeriaRuido.setTamanoReal(real);
        galeriaEsqueleto.setTamanoReal(real);
        galeriaContornos.setTamanoReal(real);
    }

    // ---------- métodos que usa el controlador para pintar ----------

    public void mostrarBasicas(List<String> t, List<Image> i) {
        galeriaBasicas.mostrar(t, i);
    }

    public void mostrarRuido(List<String> t, List<Image> i) {
        galeriaRuido.mostrar(t, i);
    }

    public void mostrarEsqueleto(List<String> t, List<Image> i) {
        galeriaEsqueleto.mostrar(t, i);
    }

    public void mostrarContornos(List<String> t, List<Image> i) {
        galeriaContornos.mostrar(t, i);
    }

    public void setEstado(String texto) {
        etiquetaEstado.setText(texto);
    }

    // ---------- getters usados por el controlador ----------

    public int getUmbral() {
        return ((Number) spinnerUmbral.getValue()).intValue();
    }

    public boolean isInvertir() {
        return checkInvertir.isSelected();
    }

    public FormaElemento getForma() {
        return (FormaElemento) comboForma.getSelectedItem();
    }

    public int getTamano() {
        return ((Number) spinnerTamano.getValue()).intValue();
    }

    /** Probabilidad del ruido como fracción 0..1. */
    public double getProbabilidadRuido() {
        return ((Number) spinnerRuido.getValue()).doubleValue() / 100.0;
    }

    public int getMetodoEsqueleto() {
        return comboEsqueleto.getSelectedIndex();
    }

    public JButton getBotonBasicas() { return botonBasicas; }
    public JButton getBotonSal() { return botonSal; }
    public JButton getBotonPimienta() { return botonPimienta; }
    public JButton getBotonEsqueleto() { return botonEsqueleto; }
    public JButton getBotonContornos() { return botonContornos; }
}
