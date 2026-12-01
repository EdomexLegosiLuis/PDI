package vista;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Cuadrícula desplazable de imágenes con título (solo vista). Sirve para
 * mostrar un número variable de resultados: un filtro o todos a la vez.
 *
 * @author sdelaot
 */
public class GaleriaImagenes extends JScrollPane {

    private static final int COLUMNAS = 3;

    private final JPanel contenido =
            new JPanel(new GridLayout(0, COLUMNAS, 6, 6));
    private final List<VisorImagen> visores = new ArrayList<>();
    private boolean tamanoReal;

    public GaleriaImagenes() {
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.add(contenido, BorderLayout.NORTH);
        setViewportView(envoltura);
        getVerticalScrollBar().setUnitIncrement(20);
        getHorizontalScrollBar().setUnitIncrement(20);
    }

    /** Reemplaza el contenido: títulos[i] va con imagenes[i]. */
    public void mostrar(List<String> titulos, List<Image> imagenes) {
        contenido.removeAll();
        visores.clear();
        for (int i = 0; i < imagenes.size(); i++) {
            VisorImagen visor = new VisorImagen();
            visor.setAjustar(!tamanoReal);
            visor.setImagen(imagenes.get(i));
            visores.add(visor);

            JPanel celda = new JPanel(new BorderLayout());
            celda.setBorder(BorderFactory.createTitledBorder(
                    titulos.get(i)));
            celda.add(visor, BorderLayout.CENTER);
            contenido.add(celda);
        }
        contenido.revalidate();
        contenido.repaint();
    }

    /** true = cada imagen a tamaño real; false = ajustada a una caja. */
    public void setTamanoReal(boolean real) {
        tamanoReal = real;
        for (VisorImagen visor : visores) {
            visor.setAjustar(!real);
        }
    }
}
