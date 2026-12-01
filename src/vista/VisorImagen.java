package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Muestra una imagen en uno de dos modos:
 *
 *   - ajustar = true:  la imagen se reduce/agranda para caber en una caja
 *     de 300 x 220 manteniendo su proporción;
 *   - ajustar = false: se dibuja a tamaño real (1 pixel de imagen = 1 pixel
 *     de pantalla). Se mete dentro de un JScrollPane para poder desplazarla.
 *
 * Se necesita porque LienzoImagen siempre estira la imagen a un tamaño
 * fijo, y así no se notaría el resultado de agrandar o reducir.
 *
 * @author sdelaot
 */
public class VisorImagen extends JPanel {

    private static final int CAJA_ANCHO = 300;
    private static final int CAJA_ALTO = 220;

    private Image imagen;
    private int anchoImagen;
    private int altoImagen;
    private boolean ajustar = true;

    public VisorImagen() {
        setBackground(Color.DARK_GRAY);
    }

    /** null limpia el visor. */
    public void setImagen(Image imagen) {
        this.imagen = imagen;
        if (imagen != null) {
            anchoImagen = imagen.getWidth(null);
            altoImagen = imagen.getHeight(null);
        } else {
            anchoImagen = 0;
            altoImagen = 0;
        }
        actualizar();
    }

    public void setAjustar(boolean ajustar) {
        this.ajustar = ajustar;
        actualizar();
    }

    private void actualizar() {
        revalidate();
        repaint();
    }

    /** Tamaño con el que se dibuja la imagen. */
    private Dimension tamanoDibujo() {
        if (imagen == null || anchoImagen <= 0 || altoImagen <= 0) {
            return new Dimension(CAJA_ANCHO, CAJA_ALTO);
        }
        if (!ajustar) {
            return new Dimension(anchoImagen, altoImagen);
        }
        double escala = Math.min((double) CAJA_ANCHO / anchoImagen,
                (double) CAJA_ALTO / altoImagen);
        return new Dimension(
                Math.max(1, (int) Math.round(anchoImagen * escala)),
                Math.max(1, (int) Math.round(altoImagen * escala)));
    }

    @Override
    public Dimension getPreferredSize() {
        return tamanoDibujo();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imagen == null) {
            g.setColor(Color.WHITE);
            g.drawString("Sin imagen", 10, CAJA_ALTO / 2);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        Dimension d = tamanoDibujo();
        g2.drawImage(imagen, 0, 0, d.width, d.height, this);
        g2.dispose();
    }
}
