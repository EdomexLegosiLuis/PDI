package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import modelo.Binarizador;
import modelo.ConversorEspacioColor;
import modelo.ModeloImagen;
import vista.PanelBinarizacion;

/**
 * Controlador de la práctica 4 (binarización con YIQ).
 *
 * Tres botones, pensados para usarse en orden:
 *   1. "Binarizar": obtiene Y de YIQ y la binariza con 1 a 4 umbrales.
 *   2. "Invertir binarización": invierte la binaria que se ve en
 *      pantalla (se puede pulsar varias veces: invierte y desinvierte).
 *   3. "Regresar a RGB (Yb)": toma la binaria que se ve en pantalla
 *      (normal o invertida) como Yb y la regresa a RGB con la I y la Q
 *      de la imagen original.
 *
 * @author sdelaot
 */
public class ControladorBinarizacion
        implements ActionListener, ChangeListener {

    private final PanelBinarizacion vista;
    private final ModeloImagen modelo;

    private final ConversorEspacioColor conversor =
            new ConversorEspacioColor();
    private final Binarizador binarizador = new Binarizador();

    // --- estado de la práctica 4 ---
    private BufferedImage imagenBase;   // imagen con la que se binarizó
    private int[][] binariaActual;      // la que se ve en pantalla
    private boolean invertida;          // true si ya se invirtió
    private int[] umbralesUsados = new int[0];

    public ControladorBinarizacion(PanelBinarizacion vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;

        vista.getBotonBinarizar().addActionListener(this);
        vista.getBotonInvertir().addActionListener(this);
        vista.getBotonRegresarRgb().addActionListener(this);
        vista.getComboUmbrales().addActionListener(this);
        for (int i = 0; i < PanelBinarizacion.MAX_UMBRALES; i++) {
            vista.getSlider(i).addChangeListener(this);
        }
        actualizarUmbralesActivos();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.getBotonBinarizar()) {
            binarizar();
        } else if (origen == vista.getBotonInvertir()) {
            invertir();
        } else if (origen == vista.getBotonRegresarRgb()) {
            regresarARgb();
        } else if (origen == vista.getComboUmbrales()) {
            actualizarUmbralesActivos();
        }
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        for (int i = 0; i < PanelBinarizacion.MAX_UMBRALES; i++) {
            JSlider s = vista.getSlider(i);
            if (e.getSource() == s) {
                vista.setTextoUmbral(i, "T" + (i + 1) + ": " + s.getValue());
            }
        }
    }

    /** Solo los primeros n sliders quedan habilitados. */
    private void actualizarUmbralesActivos() {
        int n = (Integer) vista.getComboUmbrales().getSelectedItem();
        for (int i = 0; i < PanelBinarizacion.MAX_UMBRALES; i++) {
            vista.setUmbralActivo(i, i < n);
        }
    }

    /** Gris con Y de YIQ y binarización con los umbrales elegidos. */
    private void binarizar() {
        if (!modelo.hayImagen()) {
            JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(vista),
                    "Primero abre una imagen (Archivo > Abrir imagen JPEG...)",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BufferedImage original = modelo.getImagenOriginal();

        int n = (Integer) vista.getComboUmbrales().getSelectedItem();
        int[] umbrales = new int[n];
        for (int i = 0; i < n; i++) {
            umbrales[i] = vista.getSlider(i).getValue();
        }
        Arrays.sort(umbrales);

        int[][] y = conversor.aGris(original,
                ConversorEspacioColor.GRIS_YIQ_Y);

        imagenBase = original;
        binariaActual = binarizador.binarizar(y, umbrales);
        invertida = false;
        umbralesUsados = umbrales;

        vista.mostrarBinarizacion(original,
                conversor.aImagen(y, 0),
                conversor.aImagen(binariaActual, 0),
                tituloBinaria());
        vista.setBotonesPosteriores(true);
        vista.setEstado(n + (n == 1 ? " umbral: " : " umbrales: ")
                + Arrays.toString(umbrales));
    }

    /** Inciso d): invierte la binaria que se está viendo. */
    private void invertir() {
        if (!hayBinariaVigente()) {
            return;
        }
        binariaActual = binarizador.invertir(binariaActual);
        invertida = !invertida;
        vista.mostrarBinaria(conversor.aImagen(binariaActual, 0),
                tituloBinaria());
    }

    /** Inciso e): la binaria actual se usa como Yb y se regresa a RGB. */
    private void regresarARgb() {
        if (!hayBinariaVigente()) {
            return;
        }
        BufferedImage rgb = binarizador.aRgb(imagenBase, binariaActual);
        vista.mostrarRgb(rgb, invertida
                ? "RGB con Yb (invertida)" : "RGB con Yb");
    }

    private String tituloBinaria() {
        return invertida ? "Binarizada (invertida)" : "Binarizada";
    }

    /**
     * Revisa que exista una binarización hecha con la imagen que sigue
     * abierta (si el usuario abrió otra imagen, hay que binarizar de
     * nuevo).
     */
    private boolean hayBinariaVigente() {
        if (binariaActual == null || imagenBase == null
                || imagenBase != modelo.getImagenOriginal()) {
            JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(vista),
                    "Primero pulsa \"Binarizar\" con la imagen abierta.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
}