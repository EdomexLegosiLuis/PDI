package controlador;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import modelo.Binarizador;
import modelo.ConversorEspacioColor;
import modelo.FiltradorImagen;
import modelo.MorfologiaBinaria;
import modelo.ModeloImagen;
import modelo.RuidoBinario;
import vista.PanelMorfologia;

/**
 * Controlador de la práctica de morfología binaria.
 *
 * La imagen binaria se obtiene de la imagen abierta en el menú Archivo:
 * Y de YIQ -> umbral (Binarizador) -> opcionalmente invertida.
 *
 *   A1. erosión, dilatación, apertura y clausura.
 *   A2. sal -> apertura; pimienta -> clausura (se muestran ambas para
 *       comparar, y se marca la correcta).
 *   B.  esqueleto (Lantuéjoul o Zhang-Suen) y binaria - esqueleto.
 *   C.  contorno interno, externo y gradiente morfológico.
 *
 * @author sdelaot
 */
public class ControladorMorfologia implements ActionListener {

    /** Lado mayor máximo de trabajo (las operaciones son lentas en fotos grandes). */
    private static final int MAX_LADO = 800;

    private final PanelMorfologia vista;
    private final ModeloImagen modelo;

    private final ConversorEspacioColor conversor =
            new ConversorEspacioColor();
    private final Binarizador binarizador = new Binarizador();
    private final FiltradorImagen filtrador = new FiltradorImagen();
    private final MorfologiaBinaria morfologia = new MorfologiaBinaria();
    private final RuidoBinario ruido = new RuidoBinario();
    private final Random azar = new Random();

    public ControladorMorfologia(PanelMorfologia vista, ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.getBotonBasicas().addActionListener(this);
        vista.getBotonSal().addActionListener(this);
        vista.getBotonPimienta().addActionListener(this);
        vista.getBotonEsqueleto().addActionListener(this);
        vista.getBotonContornos().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (!validarImagen()) {
            return;
        }
        try {
            if (o == vista.getBotonBasicas()) {
                basicas();
            } else if (o == vista.getBotonSal()) {
                ruido(true);
            } else if (o == vista.getBotonPimienta()) {
                ruido(false);
            } else if (o == vista.getBotonEsqueleto()) {
                esqueleto();
            } else if (o == vista.getBotonContornos()) {
                contornos();
            }
        } catch (OutOfMemoryError ex) {
            aviso("No hay memoria suficiente para esta imagen.");
        }
    }

    // ------------------------------------------------------------
    //  A1. Operaciones básicas
    // ------------------------------------------------------------

    private void basicas() {
        int[][] a = binaria();
        boolean[][] se = elemento();
        Lista l = new Lista();
        l.add("Binaria (A)", a);
        l.add("1. Erosión", morfologia.erosionar(a, se));
        l.add("2. Dilatación", morfologia.dilatar(a, se));
        l.add("3. Apertura", morfologia.abrir(a, se));
        l.add("4. Clausura", morfologia.cerrar(a, se));
        vista.mostrarBasicas(l.titulos, l.imagenes);
        estadoElemento();
    }

    // ------------------------------------------------------------
    //  A2. Ruido y su eliminación
    // ------------------------------------------------------------

    private void ruido(boolean sal) {
        int[][] a = binaria();
        boolean[][] se = elemento();
        double p = vista.getProbabilidadRuido();
        double blancos = morfologia.fraccionBlanca(a);

        int[][] ruidosa = sal ? ruido.agregarSal(a, p, azar)
                : ruido.agregarPimienta(a, p, azar);
        int[][] apertura = morfologia.abrir(ruidosa, se);
        int[][] clausura = morfologia.cerrar(ruidosa, se);

        Lista l = new Lista();
        l.add("Binaria limpia", a);
        l.add(sal ? "Con ruido de SAL (puntos blancos)"
                : "Con ruido de PIMIENTA (puntos negros)", ruidosa);
        l.add(sal ? "Apertura  <- filtro correcto para sal"
                : "Apertura (no sirve para pimienta)", apertura);
        l.add(sal ? "Clausura (no sirve para sal)"
                : "Clausura  <- filtro correcto para pimienta", clausura);
        vista.mostrarRuido(l.titulos, l.imagenes);

        String aviso = "";
        if (sal && blancos > 0.5) {
            aviso = "  | Para sal el fondo debe ser OSCURO: marca \"Invertir\"";
        } else if (!sal && blancos < 0.5) {
            aviso = "  | Para pimienta el fondo debe ser CLARO: marca "
                    + "\"Invertir\"";
        }
        vista.setEstado(String.format(Locale.US,
                "Blanco: %.0f%%%s", blancos * 100, aviso));
    }

    // ------------------------------------------------------------
    //  B. Esqueletizado
    // ------------------------------------------------------------

    private void esqueleto() {
        int[][] a = binaria();
        int[][] esq;
        String nombre;
        if (vista.getMetodoEsqueleto() == 0) {
            esq = morfologia.esqueletoMorfologico(a, elemento());
            nombre = "Esqueleto morfológico";
        } else {
            esq = morfologia.esqueletoZhangSuen(a);
            nombre = "Esqueleto Zhang-Suen";
        }
        Lista l = new Lista();
        l.add("Binaria (A)", a);
        l.add(nombre, esq);
        l.add("A - esqueleto", morfologia.restar(a, esq));
        vista.mostrarEsqueleto(l.titulos, l.imagenes);
        estadoElemento();
    }

    // ------------------------------------------------------------
    //  C. Contornos
    // ------------------------------------------------------------

    private void contornos() {
        int[][] a = binaria();
        boolean[][] se = elemento();
        Lista l = new Lista();
        l.add("Binaria (A)", a);
        l.add("Contorno interno: A - (A erosión B)",
                morfologia.contornoInterno(a, se));
        l.add("Contorno externo: (A dilatación B) - A",
                morfologia.contornoExterno(a, se));
        l.add("Gradiente: dilatación - erosión",
                morfologia.gradiente(a, se));
        vista.mostrarContornos(l.titulos, l.imagenes);
        estadoElemento();
    }

    // ------------------------------------------------------------
    //  apoyo
    // ------------------------------------------------------------

    /** Binaria de la imagen abierta: Y de YIQ, umbral y, si se pide, invertida. */
    private int[][] binaria() {
        BufferedImage trabajo = filtrador.reducir(
                modelo.getImagenOriginal(), MAX_LADO);
        int[][] y = conversor.aGris(trabajo,
                ConversorEspacioColor.GRIS_YIQ_Y);
        int[][] b = binarizador.binarizar(y, new int[] {vista.getUmbral()});
        return vista.isInvertir() ? binarizador.invertir(b) : b;
    }

    private boolean[][] elemento() {
        return vista.getForma().crear(vista.getTamano());
    }

    private void estadoElemento() {
        int t = vista.getTamano();
        if (t % 2 == 0) {
            t++;
        }
        vista.setEstado("ES: " + vista.getForma() + " " + t + "x" + t);
    }

    private boolean validarImagen() {
        if (!modelo.hayImagen()) {
            aviso("Primero abre una imagen (Archivo > Abrir imagen JPEG...)");
            return false;
        }
        return true;
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(
                SwingUtilities.getWindowAncestor(vista), mensaje,
                "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    /** Pares título / imagen para la galería. */
    private class Lista {
        final List<String> titulos = new ArrayList<>();
        final List<Image> imagenes = new ArrayList<>();

        void add(String titulo, int[][] datos) {
            titulos.add(titulo);
            imagenes.add(conversor.aImagen(datos, 0));
        }
    }
}
