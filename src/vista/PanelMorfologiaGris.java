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
 * Pestaña de morfología de lattices en niveles de gris (solo vista).
 *
 * Arriba: forma y tamaño del elemento estructurante, plano o no plano
 * (piramidal) y su paso de altura, normalizar y tamaño real. Tres pestañas:
 *   1. Dilatación y erosión.
 *   2. Apertura y cierre.
 *   3. Aplicaciones: suavizado, gradiente, Top-Hat y Bot-Hat.
 *
 * @author sdelaot
 */
public class PanelMorfologiaGris extends JPanel {

    private JComboBox<FormaElemento> comboForma;
    private JSpinner spinnerTamano;
    private JCheckBox checkNoPlano;
    private JSpinner spinnerAltura;
    private JCheckBox checkNormalizar;
    private JCheckBox checkTamanoReal;
    private JLabel etiquetaEstado;

    private JButton botonDilEro;
    private JButton botonAperCierre;
    private JButton botonAplicaciones;

    private final GaleriaImagenes galeria1 = new GaleriaImagenes();
    private final GaleriaImagenes galeria2 = new GaleriaImagenes();
    private final GaleriaImagenes galeria3 = new GaleriaImagenes();

    public PanelMorfologiaGris() {
        super(new BorderLayout(6, 6));
        add(construirOpciones(), BorderLayout.NORTH);

        botonDilEro = new JButton("Dilatación y erosión");
        botonAperCierre = new JButton("Apertura y cierre");
        botonAplicaciones = new JButton(
                "Suavizado, gradiente, Top-Hat y Bot-Hat");

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Dilatación y erosión",
                armar(botonDilEro, galeria1));
        pestanas.addTab("2. Apertura y cierre",
                armar(botonAperCierre, galeria2));
        pestanas.addTab("3. Aplicaciones especiales",
                armar(botonAplicaciones, galeria3));
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel construirOpciones() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createTitledBorder("Opciones"));
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(fila1);
        panel.add(fila2);

        comboForma = new JComboBox<>(FormaElemento.values());
        spinnerTamano = new JSpinner(new SpinnerNumberModel(3, 3, 25, 2));
        checkNoPlano = new JCheckBox("ES no plano (piramidal)");
        spinnerAltura = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
        checkNormalizar = new JCheckBox(
                "Normalizar gradiente / Top-Hat / Bot-Hat", true);
        checkTamanoReal = new JCheckBox("Ver a tamaño real");
        checkTamanoReal.addActionListener(e -> {
            galeria1.setTamanoReal(checkTamanoReal.isSelected());
            galeria2.setTamanoReal(checkTamanoReal.isSelected());
            galeria3.setTamanoReal(checkTamanoReal.isSelected());
        });
        etiquetaEstado = new JLabel(" ");

        fila1.add(new JLabel("Elemento estructurante:"));
        fila1.add(comboForma);
        fila1.add(new JLabel("Tamaño (impar):"));
        fila1.add(spinnerTamano);
        fila1.add(checkNoPlano);
        fila1.add(new JLabel("Paso de altura:"));
        fila1.add(spinnerAltura);
        fila2.add(checkNormalizar);
        fila2.add(checkTamanoReal);
        fila2.add(etiquetaEstado);
        return panel;
    }

    private JPanel armar(JButton boton, GaleriaImagenes galeria) {
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(boton);
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(controles, BorderLayout.NORTH);
        panel.add(galeria, BorderLayout.CENTER);
        return panel;
    }

    // ---------- métodos que usa el controlador para pintar ----------

    public void mostrar1(List<String> t, List<Image> i) {
        galeria1.mostrar(t, i);
    }

    public void mostrar2(List<String> t, List<Image> i) {
        galeria2.mostrar(t, i);
    }

    public void mostrar3(List<String> t, List<Image> i) {
        galeria3.mostrar(t, i);
    }

    public void setEstado(String texto) {
        etiquetaEstado.setText(texto);
    }

    // ---------- getters usados por el controlador ----------

    public FormaElemento getForma() {
        return (FormaElemento) comboForma.getSelectedItem();
    }

    public int getTamano() {
        return ((Number) spinnerTamano.getValue()).intValue();
    }

    public boolean isNoPlano() {
        return checkNoPlano.isSelected();
    }

    public int getPasoAltura() {
        return ((Number) spinnerAltura.getValue()).intValue();
    }

    public boolean isNormalizar() {
        return checkNormalizar.isSelected();
    }

    public JButton getBotonDilEro() { return botonDilEro; }
    public JButton getBotonAperCierre() { return botonAperCierre; }
    public JButton getBotonAplicaciones() { return botonAplicaciones; }
}
