package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import modelo.CalculadorDensidadPotencia;
import modelo.CalculadorHistograma;
import modelo.CalculadorProbabilidad;
import modelo.ConversorEspacioColor;
import modelo.ModeloImagen;
import modelo.PropiedadesHistograma;
import vista.PanelHistogramas;

/**
 * Controlador de la práctica 2 (histogramas).
 *
 * Al pulsar "Calcular histogramas":
 *   1. toma la imagen de ModeloImagen,
 *   2. obtiene 4 canales: R, G, B y gris (según el combo: HSI/YIQ/HSV),
 *   3. por cada canal calcula histograma, propiedades, probabilidad
 *      y densidad de potencia,
 *   4. se lo manda a la vista.
 *
 * Los canales se extraen directamente de la imagen original con
 * ConversorEspacioColor (no de las imágenes ya coloreadas de la
 * práctica 1), así los conteos no se alteran.
 *
 * @author sdelaot
 */
public class ControladorHistogramas implements ActionListener {

    private static final String[] NOMBRES_GRIS = {
        "Gris - I de HSI", "Gris - Y de YIQ", "Gris - V de HSV"
    };

    private final PanelHistogramas vista;
    private final ModeloImagen modelo;

    private final ConversorEspacioColor conversor =
            new ConversorEspacioColor();
    private final CalculadorHistograma calcHistograma =
            new CalculadorHistograma();
    private final CalculadorProbabilidad calcProbabilidad =
            new CalculadorProbabilidad();
    private final CalculadorDensidadPotencia calcDensidad =
            new CalculadorDensidadPotencia();

    public ControladorHistogramas(PanelHistogramas vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.getBotonCalcular().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBotonCalcular()) {
            calcularTodo();
        }
    }

    private void calcularTodo() {
        if (!modelo.hayImagen()) {
            JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(vista),
                    "Primero abre una imagen (Archivo > Abrir imagen JPEG...)",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BufferedImage imagen = modelo.getImagenOriginal();
        int metodoGris = vista.getComboGris().getSelectedIndex();

        int[][][] canales = new int[PanelHistogramas.COLUMNAS][][];
        canales[0] = conversor.extraerCanal(imagen, ConversorEspacioColor.ROJO);
        canales[1] = conversor.extraerCanal(imagen, ConversorEspacioColor.VERDE);
        canales[2] = conversor.extraerCanal(imagen, ConversorEspacioColor.AZUL);
        canales[PanelHistogramas.INDICE_GRIS] =
                conversor.aGris(imagen, metodoGris);

        vista.setTituloGris(NOMBRES_GRIS[metodoGris]);

        for (int i = 0; i < canales.length; i++) {
            procesarCanal(i, canales[i]);
        }
    }

    private void procesarCanal(int columna, int[][] canal) {
        // 1 = rojo, 2 = verde, 3 = azul, 0 = gris (tinte para mostrar)
        int tinte = (columna == PanelHistogramas.INDICE_GRIS) ? 0 : columna + 1;
        vista.getLienzo(columna).setImagen(conversor.aImagen(canal, tinte));

        // punto 3: histograma y propiedades
        int[] histograma = calcHistograma.calcular(canal);
        PropiedadesHistograma prop = new PropiedadesHistograma(histograma);
        vista.getTexto(columna).setText(prop.aTexto());
        vista.getGraficaHistograma(columna).setDatos(aDouble(histograma));
        vista.getGraficaHistograma(columna)
                .setMarcas(prop.getMedia(), prop.getDesviacion());

        // punto 4: probabilidad
        double[] p = calcProbabilidad.calcular(histograma);
        vista.getGraficaProbabilidad(columna).setDatos(p);

        // punto 5: densidad de potencia
        double[] d = calcDensidad.densidadPotencia(p);
        vista.getGraficaDensidad(columna).setDatos(d);
    }

    private double[] aDouble(int[] origen) {
        double[] destino = new double[origen.length];
        for (int i = 0; i < origen.length; i++) {
            destino[i] = origen[i];
        }
        return destino;
    }
}
