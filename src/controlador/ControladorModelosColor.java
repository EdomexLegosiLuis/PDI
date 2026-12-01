package controlador;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import modelo.CanalesColor;
import modelo.ComparadorImagenes;
import modelo.ConversorEspacioColor;
import modelo.ConversorModelosColor;
import modelo.ModeloColor;
import modelo.ModeloImagen;
import modelo.RenderizadorCanales;
import vista.PanelModelosColor;

/**
 * Controlador de la práctica de modelos de color.
 *
 * Al pulsar "Convertir":
 *   1. conversión DIRECTA: RGB -> modelo elegido, y se muestran la
 *      imagen convertida y sus canales en niveles de gris y en color;
 *   2. conversión INVERSA: modelo -> RGB, y se muestra la imagen
 *      recuperada, sus canales R, G, B (color y gris) y la diferencia
 *      contra la original.
 *
 * Reutiliza ConversorEspacioColor (de la práctica de histogramas) para
 * extraer y mostrar los canales R, G, B de la imagen reconstruida.
 *
 * @author sdelaot
 */
public class ControladorModelosColor implements ActionListener {

    /** La diferencia se amplifica para que se alcance a ver. */
    private static final int FACTOR_DIFERENCIA = 32;

    private final PanelModelosColor vista;
    private final ModeloImagen modelo;

    private final ConversorModelosColor conversor =
            new ConversorModelosColor();
    private final RenderizadorCanales renderizador =
            new RenderizadorCanales(conversor);
    private final ComparadorImagenes comparador = new ComparadorImagenes();
    private final ConversorEspacioColor conversorRgb =
            new ConversorEspacioColor();

    public ControladorModelosColor(PanelModelosColor vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.getBotonConvertir().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBotonConvertir()) {
            convertir();
        }
    }

    private void convertir() {
        if (!modelo.hayImagen()) {
            JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(vista),
                    "Primero abre una imagen (Archivo > Abrir imagen JPEG...)",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BufferedImage original = modelo.getImagenOriginal();
        ModeloColor elegido =
                (ModeloColor) vista.getComboModelo().getSelectedItem();

        // ---- 1. directa ----
        CanalesColor canales = conversor.directa(original, elegido);
        int n = canales.getNumCanales();
        Image[] gris = new Image[n];
        Image[] color = new Image[n];
        for (int i = 0; i < n; i++) {
            gris[i] = renderizador.aGris(canales, i);
            color[i] = renderizador.aColor(canales, i);
        }
        Image convertida = renderizador.aImagenConvertida(canales);
        vista.mostrarDirecta(elegido, original, convertida, gris, color,
                textoModelo(elegido, canales));

        // ---- 2. inversa ----
        BufferedImage reconstruida = conversor.inversa(canales);
        Image[] rgbColor = new Image[3];
        Image[] rgbGris = new Image[3];
        for (int c = 0; c < 3; c++) {
            int[][] canal = conversorRgb.extraerCanal(reconstruida, c + 1);
            rgbColor[c] = conversorRgb.aImagen(canal, c + 1);
            rgbGris[c] = conversorRgb.aImagen(canal, 0);
        }
        BufferedImage diferencia = comparador.diferencia(
                original, reconstruida, FACTOR_DIFERENCIA);
        double[] err = comparador.errores(original, reconstruida);
        String textoError = String.format(Locale.US,
                "Modelo: %s%n%nError máximo : %.0f niveles%n"
                + "Error medio  : %.4f niveles%n%n"
                + "(la diferencia se ve x%d)",
                elegido.getNombre(), err[0], err[1], FACTOR_DIFERENCIA);
        vista.mostrarInversa(elegido, convertida, reconstruida, diferencia,
                rgbColor, rgbGris, textoError);

        vista.setEstado(String.format(Locale.US,
                "%s: error máx. %.0f, medio %.4f",
                elegido.getNombre(), err[0], err[1]));
    }

    private String textoModelo(ModeloColor m, CanalesColor canales) {
        StringBuilder sb = new StringBuilder();
        sb.append(m.getNombre()).append("\n\n");
        sb.append(m.getDescripcion()).append("\n\n");
        sb.append("Rango mostrado en gris:\n");
        for (int i = 0; i < m.getNumCanales(); i++) {
            sb.append(String.format(Locale.US, " %s: %.3f a %.3f%n",
                    m.getCanales()[i],
                    canales.getMinimo(i), canales.getMaximo(i)));
        }
        if (m.tieneRangoDinamico()) {
            sb.append("(rango tomado de la imagen)\n");
        }
        sb.append("\nCanal en color: ").append(m.getDescripcionColor());
        String[] n = m.getCanales();
        sb.append("\n\nImagen convertida: los canales ")
          .append(n[0]).append(", ").append(n[1]).append(" y ").append(n[2])
          .append(" (normalizados a 0..255) se escriben en R, G y B.");
        if (m.getNumCanales() == 4) {
            sb.append(" K se ve solo en su canal.");
        }
        return sb.toString();
    }
}
