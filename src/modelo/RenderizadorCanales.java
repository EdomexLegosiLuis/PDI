package modelo;

import java.awt.image.BufferedImage;

/**
 * Convierte un canal de CanalesColor en una imagen que se pueda
 * mostrar, de dos formas:
 *
 *   aGris:  el canal normalizado a 0..255 según su rango (0 = mínimo
 *           del canal, 255 = máximo). Es lo que muestran las figuras
 *           "Componente Y / I / Q" de los apuntes.
 *
 *   aColor: el canal "en color": se reconstruye una imagen RGB usando
 *           el valor real de ese canal y valores NEUTROS en los demás
 *           (ver ModeloColor.getDescripcionColor()). Así, por ejemplo,
 *           el canal C de CMY se ve en cian y el H de HSV como matiz.
 *
 * @author sdelaot
 */
public class RenderizadorCanales {

    /** Valor l de un gris medio (0.5) en Lab: sqrt(3) * log10(0.5). */
    private static final double L_GRIS_MEDIO =
            Math.sqrt(3) * Math.log10(0.5);

    private final ConversorModelosColor conversor;

    public RenderizadorCanales(ConversorModelosColor conversor) {
        this.conversor = conversor;
    }

    /**
     * "Imagen convertida": la imagen completa en el nuevo modelo.
     *
     * Una imagen en otro modelo de color no tiene un aspecto propio en
     * pantalla (la pantalla solo sabe mostrar R, G, B), así que se hace
     * lo habitual: los tres primeros canales del modelo se normalizan a
     * 0..255 con su rango y se escriben en los planos R, G y B.
     * Ejemplos: en CMY, C va al plano R, M al G e Y al B (es la figura
     * 2.54 de los apuntes: el "negativo" de la foto); en YIQ, Y, I y Q
     * van a R, G y B; en HSV, H, S y V.
     *
     * En CMYK (4 canales) se usan C, M y Y; K se ve en su propio canal.
     */
    public BufferedImage aImagenConvertida(CanalesColor canales) {
        int ancho = canales.getAncho();
        int alto = canales.getAlto();
        double[] minimo = new double[3];
        double[] rango = new double[3];
        for (int k = 0; k < 3; k++) {
            minimo[k] = canales.getMinimo(k);
            rango[k] = canales.getMaximo(k) - minimo[k];
            if (rango[k] <= 0) {
                rango[k] = 1;      // canal constante: evita dividir entre 0
            }
        }
        BufferedImage imagen =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = 0;
                for (int k = 0; k < 3; k++) {
                    double normalizado =
                            (canales.get(k, x, y) - minimo[k]) / rango[k];
                    int v = (int) Math.round(normalizado * 255);
                    v = Math.max(0, Math.min(255, v));
                    pixel = (pixel << 8) | v;     // k=0 -> R, 1 -> G, 2 -> B
                }
                imagen.setRGB(x, y, pixel);
            }
        }
        return imagen;
    }

    /** Canal en niveles de gris, normalizado con su rango. */
    public BufferedImage aGris(CanalesColor canales, int canal) {
        int ancho = canales.getAncho();
        int alto = canales.getAlto();
        double min = canales.getMinimo(canal);
        double rango = canales.getMaximo(canal) - min;
        if (rango <= 0) {
            rango = 1;        // canal constante: evita dividir entre 0
        }
        BufferedImage imagen =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                double normalizado = (canales.get(canal, x, y) - min) / rango;
                int v = (int) Math.round(normalizado * 255);
                v = Math.max(0, Math.min(255, v));
                imagen.setRGB(x, y, (v << 16) | (v << 8) | v);
            }
        }
        return imagen;
    }

    /** Canal en color (los demás canales en un valor neutro). */
    public BufferedImage aColor(CanalesColor canales, int canal) {
        int ancho = canales.getAncho();
        int alto = canales.getAlto();
        int n = canales.getNumCanales();
        ModeloColor modelo = canales.getModelo();
        BufferedImage imagen =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        double[] pixel = new double[n];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                for (int k = 0; k < n; k++) {
                    pixel[k] = canales.get(k, x, y);
                }
                double[] vecNeutro = vectorNeutro(modelo, canal, pixel);
                double[] rgb = conversor.pixelInverso(modelo, vecNeutro);
                imagen.setRGB(x, y,
                        ConversorModelosColor.empaquetar(rgb[0], rgb[1], rgb[2]));
            }
        }
        return imagen;
    }

    /**
     * Arma el vector de canales que se convertirá a RGB: el canal pedido
     * con su valor real y el resto en un valor neutro.
     */
    private double[] vectorNeutro(ModeloColor modelo, int canal,
            double[] p) {
        switch (modelo) {
            case YIQ:
                if (canal == 0) return new double[] {p[0], 0, 0};
                if (canal == 1) return new double[] {0.5, p[1], 0};
                return new double[] {0.5, 0, p[2]};
            case HSI:
                if (canal == 0) return new double[] {p[0], 1, 1.0 / 3};
                if (canal == 1) return new double[] {p[0], p[1], 1.0 / 3};
                return new double[] {0, 0, p[2]};
            case HSV:
                if (canal == 0) return new double[] {p[0], 1, 1};
                if (canal == 1) return new double[] {p[0], p[1], 1};
                return new double[] {0, 0, p[2]};
            case LAB:
                if (canal == 0) return new double[] {p[0], 0, 0};
                if (canal == 1) return new double[] {L_GRIS_MEDIO, p[1], 0};
                return new double[] {L_GRIS_MEDIO, 0, p[2]};
            default:
                // CMY, CMYK, XYZ, LMS: solo ese canal, los demás en 0
                double[] v = new double[p.length];
                v[canal] = p[canal];
                return v;
        }
    }
}
