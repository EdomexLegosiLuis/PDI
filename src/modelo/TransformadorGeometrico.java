package modelo;

import java.awt.image.BufferedImage;

/**
 * Transformaciones geométricas de una imagen: traslación, rotación y
 * escalado (agrandar / reducir) con interpolación.
 *
 * Rotación y escalado usan MAPEO INVERSO: para cada pixel del resultado
 * se calcula de qué punto (x, y) de la imagen original viene y se toma
 * su valor (con vecino más cercano o bilineal). Así no quedan huecos.
 *
 * Convención de coordenadas: el pixel i cubre el intervalo [i, i+1), de
 * modo que su centro está en i + 0.5. El eje Y crece hacia abajo.
 *
 * @author sdelaot
 */
public class TransformadorGeometrico {

    /**
     * Traslación: el contenido se mueve dx pixeles a la derecha y dy hacia
     * abajo (negativos: izquierda / arriba). El lienzo conserva el tamaño
     * original; lo que sale se pierde y lo que se descubre queda negro.
     */
    public BufferedImage trasladar(BufferedImage origen, int dx, int dy) {
        int ancho = origen.getWidth();
        int alto = origen.getHeight();
        BufferedImage resultado =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            int ys = y - dy;
            if (ys < 0 || ys >= alto) {
                continue;
            }
            for (int x = 0; x < ancho; x++) {
                int xs = x - dx;
                if (xs < 0 || xs >= ancho) {
                    continue;
                }
                resultado.setRGB(x, y, origen.getRGB(xs, ys));
            }
        }
        return resultado;
    }

    /**
     * Rotación alrededor del centro. Ángulo positivo = sentido antihorario
     * (tal como se ve en pantalla). El lienzo crece lo necesario para que
     * no se corte ninguna esquina; lo que queda fuera de la imagen es negro.
     *
     * Mapeo inverso (destino -> origen), con (xd, yd) relativos al centro:
     *   xs =  xd cos(t) - yd sin(t)
     *   ys =  xd sin(t) + yd cos(t)
     */
    public BufferedImage rotar(BufferedImage origen, double grados,
            Interpolacion metodo) {
        int w = origen.getWidth();
        int h = origen.getHeight();
        double rad = Math.toRadians(grados);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        // tamaño del rectángulo que contiene a la imagen rotada
        int nw = Math.max(1, (int) Math.ceil(
                Math.abs(w * cos) + Math.abs(h * sin) - 1e-9));
        int nh = Math.max(1, (int) Math.ceil(
                Math.abs(w * sin) + Math.abs(h * cos) - 1e-9));

        BufferedImage resultado =
                new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < nh; y++) {
            double yd = y + 0.5 - nh / 2.0;
            for (int x = 0; x < nw; x++) {
                double xd = x + 0.5 - nw / 2.0;
                double xs = xd * cos - yd * sin + w / 2.0;
                double ys = xd * sin + yd * cos + h / 2.0;
                if (xs < 0 || ys < 0 || xs >= w || ys >= h) {
                    continue;                       // fuera: queda negro
                }
                resultado.setRGB(x, y, muestrear(origen, xs, ys, metodo));
            }
        }
        return resultado;
    }

    /** Escalado por un factor (>1 agranda, <1 reduce) en X e Y. */
    public BufferedImage escalar(BufferedImage origen, double factor,
            Interpolacion metodo) {
        int nw = Math.max(1, (int) Math.round(origen.getWidth() * factor));
        int nh = Math.max(1, (int) Math.round(origen.getHeight() * factor));
        return redimensionar(origen, nw, nh, metodo);
    }

    /** Cambia la imagen a un tamaño exacto (ancho x alto). */
    public BufferedImage redimensionar(BufferedImage origen, int nuevoAncho,
            int nuevoAlto, Interpolacion metodo) {
        int w = origen.getWidth();
        int h = origen.getHeight();
        double sx = (double) w / nuevoAncho;
        double sy = (double) h / nuevoAlto;
        BufferedImage resultado = new BufferedImage(nuevoAncho, nuevoAlto,
                BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < nuevoAlto; y++) {
            double ys = (y + 0.5) * sy;
            for (int x = 0; x < nuevoAncho; x++) {
                double xs = (x + 0.5) * sx;
                resultado.setRGB(x, y, muestrear(origen, xs, ys, metodo));
            }
        }
        return resultado;
    }

    /**
     * Valor (0xRRGGBB) de la imagen en el punto continuo (xs, ys).
     */
    private int muestrear(BufferedImage img, double xs, double ys,
            Interpolacion metodo) {
        int w = img.getWidth();
        int h = img.getHeight();

        if (metodo == Interpolacion.VECINO) {
            int ix = limitarIndice((int) Math.floor(xs), w);
            int iy = limitarIndice((int) Math.floor(ys), h);
            return img.getRGB(ix, iy) & 0xffffff;
        }

        // bilineal: los centros de pixel están en i + 0.5
        double fx = xs - 0.5;
        double fy = ys - 0.5;
        int x0 = (int) Math.floor(fx);
        int y0 = (int) Math.floor(fy);
        double ax = fx - x0;      // peso del vecino derecho
        double ay = fy - y0;      // peso del vecino de abajo
        int x1 = limitarIndice(x0 + 1, w);
        int y1 = limitarIndice(y0 + 1, h);
        x0 = limitarIndice(x0, w);
        y0 = limitarIndice(y0, h);

        int p00 = img.getRGB(x0, y0);
        int p10 = img.getRGB(x1, y0);
        int p01 = img.getRGB(x0, y1);
        int p11 = img.getRGB(x1, y1);

        int rgb = 0;
        for (int desp = 16; desp >= 0; desp -= 8) {
            double arriba = (1 - ax) * ((p00 >> desp) & 0xff)
                    + ax * ((p10 >> desp) & 0xff);
            double abajo = (1 - ax) * ((p01 >> desp) & 0xff)
                    + ax * ((p11 >> desp) & 0xff);
            int v = (int) Math.round((1 - ay) * arriba + ay * abajo);
            v = Math.max(0, Math.min(255, v));
            rgb |= v << desp;
        }
        return rgb;
    }

    private int limitarIndice(int i, int tamano) {
        return Math.max(0, Math.min(tamano - 1, i));
    }
}
