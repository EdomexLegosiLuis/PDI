package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import modelo.Interpolacion;
import modelo.LectorDeImagen;
import modelo.ModeloImagen;
import modelo.OperacionesEntreImagenes;
import modelo.Relacion;
import modelo.TransformadorGeometrico;
import vista.PanelOperaciones;

/**
 * Controlador de la práctica 5 (operaciones entre imágenes).
 *
 * La imagen A es la de ModeloImagen (la que se abre desde el menú
 * Archivo). La imagen B se abre desde esta pestaña y la guarda este
 * controlador. Si B no tiene el tamaño de A, antes de operar se
 * redimensiona a A (bilineal).
 *
 * Las operaciones geométricas parten siempre de la imagen A original
 * (no se encadenan unas sobre otras).
 *
 * @author sdelaot
 */
public class ControladorOperaciones implements ActionListener {

    private final PanelOperaciones vista;
    private final ModeloImagen modelo;

    private final TransformadorGeometrico geometria =
            new TransformadorGeometrico();
    private final OperacionesEntreImagenes operaciones =
            new OperacionesEntreImagenes();

    private BufferedImage imagenB;

    public ControladorOperaciones(PanelOperaciones vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;

        vista.getBotonAbrirB().addActionListener(this);
        for (JButton boton : vista.getBotones()) {
            boton.addActionListener(this);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBotonAbrirB()) {
            abrirImagenB();
        } else {
            ejecutar(e.getActionCommand());
        }
    }

    // ------------------------------------------------------------

    private void abrirImagenB() {
        JFileChooser selector = vista.getSelectorArchivo();
        int opcion = selector.showOpenDialog(
                SwingUtilities.getWindowAncestor(vista));
        if (opcion != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        LectorDeImagen lector = new LectorDeImagen(
                archivo.getParent() + File.separator, archivo.getName());
        lector.leerBufferedImagen();
        BufferedImage leida = lector.getBufferedImagen();
        if (leida == null) {
            aviso("No se pudo leer la imagen seleccionada.");
            return;
        }
        imagenB = leida;
        vista.setTextoImagenB("Imagen B: " + archivo.getName());
        vista.mostrarB(imagenB, "Imagen B (" + tamano(imagenB) + ")");
    }

    private void ejecutar(String comando) {
        if (!modelo.hayImagen()) {
            aviso("Primero abre una imagen (Archivo > Abrir imagen JPEG...)");
            return;
        }
        BufferedImage a = modelo.getImagenOriginal();
        BufferedImage r;
        String titulo;
        String estado = " ";

        if (PanelOperaciones.CMD_TRASLADAR.equals(comando)) {
            int dx = vista.getDx();
            int dy = vista.getDy();
            r = geometria.trasladar(a, dx, dy);
            titulo = "Traslación dx=" + dx + ", dy=" + dy;
            vista.setTamanoReal(true);

        } else if (PanelOperaciones.CMD_ROTAR.equals(comando)) {
            double grados = vista.getAngulo();
            Interpolacion metodo = vista.getInterpolacion();
            r = geometria.rotar(a, grados, metodo);
            titulo = String.format(Locale.US, "Rotación %.1f° (%s)",
                    grados, metodo.getNombre());
            estado = tamano(a) + " -> " + tamano(r);
            vista.setTamanoReal(true);

        } else if (PanelOperaciones.CMD_ESCALAR.equals(comando)) {
            double factor = vista.getFactor();
            Interpolacion metodo = vista.getInterpolacion();
            r = geometria.escalar(a, factor, metodo);
            titulo = String.format(Locale.US, "Escala x%.2f (%s)",
                    factor, metodo.getNombre());
            estado = tamano(a) + " -> " + tamano(r);
            vista.setTamanoReal(true);

        } else if (PanelOperaciones.CMD_NOT.equals(comando)) {
            r = operaciones.not(a);
            titulo = "NOT A";

        } else {
            // las demás operaciones necesitan A y B
            BufferedImage b = prepararB(a);
            if (b == null) {
                return;
            }
            if (b != imagenB) {
                estado = "B se ajustó al tamaño de A (" + tamano(a) + ")";
            }
            if (PanelOperaciones.CMD_SUMA.equals(comando)) {
                r = operaciones.suma(a, b);
                titulo = "A + B";
            } else if (PanelOperaciones.CMD_RESTA.equals(comando)) {
                r = operaciones.resta(a, b);
                titulo = "A - B";
            } else if (PanelOperaciones.CMD_MULTIPLICACION.equals(comando)) {
                r = operaciones.multiplicacion(a, b);
                titulo = "A x B";
            } else if (PanelOperaciones.CMD_DIVISION.equals(comando)) {
                r = operaciones.division(a, b);
                titulo = "A / B";
            } else if (PanelOperaciones.CMD_AND.equals(comando)) {
                r = operaciones.and(a, b);
                titulo = "A AND B";
            } else if (PanelOperaciones.CMD_OR.equals(comando)) {
                r = operaciones.or(a, b);
                titulo = "A OR B";
            } else if (PanelOperaciones.CMD_XOR.equals(comando)) {
                r = operaciones.xor(a, b);
                titulo = "A XOR B";
            } else {
                Relacion relacion = buscarRelacion(comando);
                if (relacion == null) {
                    return;
                }
                r = operaciones.relacional(a, b, relacion);
                titulo = "A " + relacion.getSimbolo() + " B (binaria)";
            }
        }

        vista.mostrarOriginal(a, "Imagen A (" + tamano(a) + ")");
        vista.mostrarResultado(r, titulo + " - " + tamano(r));
        vista.setEstado(estado);
    }

    /**
     * Devuelve B con el tamaño de A (la misma B si ya coincide), o null
     * si todavía no se abrió B.
     */
    private BufferedImage prepararB(BufferedImage a) {
        if (imagenB == null) {
            aviso("Primero abre la imagen B (botón \"Abrir imagen B...\").");
            return null;
        }
        if (imagenB.getWidth() == a.getWidth()
                && imagenB.getHeight() == a.getHeight()) {
            return imagenB;
        }
        return geometria.redimensionar(imagenB, a.getWidth(), a.getHeight(),
                Interpolacion.BILINEAL);
    }

    private Relacion buscarRelacion(String comando) {
        for (Relacion r : Relacion.values()) {
            if (r.name().equals(comando)) {
                return r;
            }
        }
        return null;
    }

    private String tamano(BufferedImage imagen) {
        return imagen.getWidth() + "x" + imagen.getHeight() + " px";
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(
                SwingUtilities.getWindowAncestor(vista), mensaje,
                "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
