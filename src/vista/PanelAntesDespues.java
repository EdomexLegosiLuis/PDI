package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

/**
 * Rejilla de 2 x 3 para comparar una imagen en gris ANTES y DESPUÉS de
 * modificarle el histograma (solo vista):
 *
 *   fila 1:  imagen original | histograma original | propiedades
 *   fila 2:  imagen modificada | histograma modificado | propiedades
 *
 * En los histogramas se marca la media (línea amarilla) y la banda de
 * media +/- desviación, para ver el desplazamiento y el cambio de
 * dispersión.
 *
 * @author sdelaot
 */
public class PanelAntesDespues extends JPanel {

    private static final Color COLOR_BARRAS = new Color(200, 200, 200);

    private final LienzoImagen lienzoAntes = new LienzoImagen(220, 160);
    private final LienzoImagen lienzoDespues = new LienzoImagen(220, 160);
    private final GraficaHistograma graficaAntes = new GraficaHistograma(
            "Histograma (antes)", COLOR_BARRAS, 260, 170);
    private final GraficaHistograma graficaDespues = new GraficaHistograma(
            "Histograma (después)", COLOR_BARRAS, 260, 170);
    private final JTextArea textoAntes = crearTexto();
    private final JTextArea textoDespues = crearTexto();
    private final TitledBorder bordeDespues;

    public PanelAntesDespues() {
        super(new GridLayout(2, 3, 8, 8));

        add(envolver(lienzoAntes, "Original (gris)"));
        add(graficaAntes);
        add(envolver(new JScrollPane(textoAntes), "Propiedades (antes)"));

        JPanel celdaDespues = envolver(lienzoDespues, "Modificada");
        bordeDespues = (TitledBorder) celdaDespues.getBorder();
        add(celdaDespues);
        add(graficaDespues);
        add(envolver(new JScrollPane(textoDespues),
                "Propiedades (después)"));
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

    public void mostrarAntes(Image imagen, double[] histograma,
            double media, double desviacion, String texto) {
        lienzoAntes.setImagen(imagen);
        graficaAntes.setDatos(histograma);
        graficaAntes.setMarcas(media, desviacion);
        textoAntes.setText(texto);
        textoAntes.setCaretPosition(0);
    }

    public void mostrarDespues(String titulo, Image imagen,
            double[] histograma, double media, double desviacion,
            String texto) {
        bordeDespues.setTitle(titulo);
        lienzoDespues.setImagen(imagen);
        graficaDespues.setDatos(histograma);
        graficaDespues.setMarcas(media, desviacion);
        textoDespues.setText(texto);
        textoDespues.setCaretPosition(0);
        repaint();
    }
}
