package vista;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;

/**
 * Componente de bajo nivel (AWT) para dibujar una imagen.
 * Se usa un Canvas, tal como pide el punto 7 de la práctica,
 * en lugar de un JLabel con ImageIcon, para trabajar directamente
 * con el método paint(Graphics) y drawImage().
 *
 * Cada instancia de esta clase se usa como "ventana" para mostrar
 * una sola imagen: la original, un canal, la version en gris,
 * el resultado de brillo, o el resultado de contraste.
 *
 * @author sdelaot
 */
public class LienzoImagen extends Canvas {

    private Image imagen;
    private final int anchoLienzo;
    private final int altoLienzo;

    public LienzoImagen(int anchoLienzo, int altoLienzo) {
        this.anchoLienzo = anchoLienzo;
        this.altoLienzo = altoLienzo;
        setSize(anchoLienzo, altoLienzo);
        setPreferredSize(new Dimension(anchoLienzo, altoLienzo));
        setBackground(Color.DARK_GRAY);
    }

    /**
     * Cambia la imagen que se está mostrando y solicita que
     * se vuelva a pintar el componente.
     *
     * @param imagen la nueva imagen a mostrar, puede ser null
     *        para limpiar el lienzo
     */
    public void setImagen(Image imagen) {
        this.imagen = imagen;
        repaint();
    }

    @Override
    public void paint(Graphics g) {
        if (imagen != null) {
            g.drawImage(imagen, 0, 0, anchoLienzo, altoLienzo, this);
        } else {
            g.setColor(Color.WHITE);
            g.drawString("Sin imagen", 10, altoLienzo / 2);
        }
    }

    /**
     * Se sobreescribe update para evitar el parpadeo típico de
     * AWT: por defecto update() limpia todo el fondo antes de
     * llamar a paint(), lo que provoca "flicker" al refrescar
     * seguido (por ejemplo al mover un slider de brillo).
     *
     * @param g el contexto gráfico
     */
    @Override
    public void update(Graphics g) {
        paint(g);
    }
}