package modelo;

import java.awt.image.BufferedImage;

/**
 * Compara dos imágenes del mismo tamaño (la original y la que se
 * obtiene al ir a otro modelo y volver) para saber cuánto se perdió
 * en la conversión directa + inversa.
 *
 * @author sdelaot
 */
public class ComparadorImagenes {

    /**
     * @return {errorMaximo, errorPromedio} en niveles 0..255, tomando
     *         los tres canales R, G y B de cada píxel
     */
    public double[] errores(BufferedImage a, BufferedImage b) {
        int ancho = a.getWidth();
        int alto = a.getHeight();
        int maximo = 0;
        double suma = 0;
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pa = a.getRGB(x, y);
                int pb = b.getRGB(x, y);
                for (int desp = 0; desp <= 16; desp += 8) {
                    int d = Math.abs(((pa >> desp) & 0xff)
                            - ((pb >> desp) & 0xff));
                    suma += d;
                    if (d > maximo) {
                        maximo = d;
                    }
                }
            }
        }
        return new double[] {maximo, suma / (3.0 * ancho * alto)};
    }

    /** Imagen |a - b| multiplicada por un factor (para verla). */
    public BufferedImage diferencia(BufferedImage a, BufferedImage b,
            int factor) {
        int ancho = a.getWidth();
        int alto = a.getHeight();
        BufferedImage resultado =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pa = a.getRGB(x, y);
                int pb = b.getRGB(x, y);
                int pixel = 0;
                for (int desp = 0; desp <= 16; desp += 8) {
                    int d = Math.abs(((pa >> desp) & 0xff)
                            - ((pb >> desp) & 0xff));
                    pixel |= Math.min(255, d * factor) << desp;
                }
                resultado.setRGB(x, y, pixel);
            }
        }
        return resultado;
    }
}
