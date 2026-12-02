package controlador;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import modelo.ConversorEspacioColor;
import modelo.FiltradorImagen;
import modelo.ModeloImagen;
import modelo.MorfologiaGris;
import vista.PanelMorfologiaGris;

/**
 * Controlador de la práctica 11 (morfología de lattices en gris).
 *
 * La imagen en gris es la Y de YIQ de la imagen abierta en el menú Archivo
 * (como en las figuras del apunte), reducida si es muy grande.
 *
 *   1. dilatación y erosión
 *   2. apertura y cierre
 *   3. suavizado = cierre(apertura), gradiente = dilatación - erosión,
 *      Top-Hat = f - apertura, Bot-Hat = cierre - f
 *
 * @author sdelaot
 */
public class ControladorMorfologiaGris implements ActionListener {

    private static final int MAX_LADO = 800;

    private final PanelMorfologiaGris vista;
    private final ModeloImagen modelo;

    private final ConversorEspacioColor conversor =
            new ConversorEspacioColor();
    private final FiltradorImagen filtrador = new FiltradorImagen();
    private final MorfologiaGris morfologia = new MorfologiaGris();

    public ControladorMorfologiaGris(PanelMorfologiaGris vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.getBotonDilEro().addActionListener(this);
        vista.getBotonAperCierre().addActionListener(this);
        vista.getBotonAplicaciones().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!modelo.hayImagen()) {
            aviso("Primero abre una imagen (Archivo > Abrir imagen JPEG...)");
            return;
        }
        Object o = e.getSource();
        try {
            if (o == vista.getBotonDilEro()) {
                dilatacionErosion();
            } else if (o == vista.getBotonAperCierre()) {
                aperturaCierre();
            } else if (o == vista.getBotonAplicaciones()) {
                aplicaciones();
            }
        } catch (OutOfMemoryError ex) {
            aviso("No hay memoria suficiente para esta imagen.");
        }
    }

    private void dilatacionErosion() {
        int[][] f = gris();
        boolean[][] m = mascara();
        int[][] b = alturas(m);
        Lista l = new Lista();
        l.add("Gris (Y de YIQ)", f);
        l.add("1. Dilatación", morfologia.dilatar(f, m, b));
        l.add("2. Erosión", morfologia.erosionar(f, m, b));
        vista.mostrar1(l.titulos, l.imagenes);
        estado(m);
    }

    private void aperturaCierre() {
        int[][] f = gris();
        boolean[][] m = mascara();
        int[][] b = alturas(m);
        Lista l = new Lista();
        l.add("Gris (Y de YIQ)", f);
        l.add("3. Apertura (elimina picos claros)", morfologia.abrir(f, m, b));
        l.add("4. Cierre (elimina valles oscuros)", morfologia.cerrar(f, m, b));
        vista.mostrar2(l.titulos, l.imagenes);
        estado(m);
    }

    private void aplicaciones() {
        int[][] f = gris();
        boolean[][] m = mascara();
        int[][] b = alturas(m);
        boolean norm = vista.isNormalizar();
        String sufijo = norm ? " (normalizado)" : "";
        Lista l = new Lista();
        l.add("Gris (Y de YIQ)", f);
        l.add("3.1 Suavizado: cierre(apertura(f))",
                morfologia.suavizado(f, m, b));
        l.add("3.2 Gradiente: dilatación - erosión" + sufijo,
                ver(morfologia.gradiente(f, m, b), norm));
        l.add("3.3 Top-Hat: f - apertura" + sufijo,
                ver(morfologia.topHat(f, m, b), norm));
        l.add("3.4 Bot-Hat: cierre - f" + sufijo,
                ver(morfologia.botHat(f, m, b), norm));
        vista.mostrar3(l.titulos, l.imagenes);
        estado(m);
    }

    // ------------------------------------------------------------

    private int[][] ver(int[][] r, boolean normalizar) {
        return normalizar ? morfologia.normalizar(r) : r;
    }

    private int[][] gris() {
        BufferedImage trabajo = filtrador.reducir(
                modelo.getImagenOriginal(), MAX_LADO);
        return conversor.aGris(trabajo, ConversorEspacioColor.GRIS_YIQ_Y);
    }

    private boolean[][] mascara() {
        return vista.getForma().crear(vista.getTamano());
    }

    private int[][] alturas(boolean[][] m) {
        return vista.isNoPlano()
                ? morfologia.alturasPiramide(m, vista.getPasoAltura())
                : morfologia.alturasPlano(m);
    }

    private void estado(boolean[][] m) {
        vista.setEstado("ES " + (vista.isNoPlano() ? "no plano" : "plano")
                + ": " + vista.getForma() + " " + m.length + "x" + m.length);
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(
                SwingUtilities.getWindowAncestor(vista), mensaje,
                "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private class Lista {
        final List<String> titulos = new ArrayList<>();
        final List<Image> imagenes = new ArrayList<>();

        void add(String titulo, int[][] datos) {
            titulos.add(titulo);
            imagenes.add(conversor.aImagen(datos, 0));
        }
    }
}
