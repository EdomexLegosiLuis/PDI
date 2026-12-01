package modelo;

import java.awt.image.BufferedImage;
import java.util.Arrays;

/**
 * Binarización de un canal de 8 bits (normalmente la Y de YIQ) con
 * uno, dos, tres o cuatro umbrales, su inversión y el regreso a RGB.
 *
 * REGLA DE BINARIZACIÓN con n umbrales T1 <= T2 <= ... <= Tn:
 * el rango 0..255 queda dividido en n+1 intervalos que alternan
 * negro (0) y blanco (255), empezando en negro:
 *
 *   n = 1:  [0,T1) -> 0      [T1,255]  -> 255
 *   n = 2:  [0,T1) -> 0      [T1,T2)   -> 255    [T2,255] -> 0
 *   n = 3:  0 | 255 | 0 | 255
 *   n = 4:  0 | 255 | 0 | 255 | 0
 *
 * Con un umbral es la binarización clásica; con dos es una "banda"
 * (blanco entre T1 y T2). El resultado SIEMPRE es de solo dos
 * valores (0 y 255).
 *
 * Si tu profesor define los intervalos de otra forma, solo hay que
 * cambiar el método binarizar().
 *
 * @author sdelaot
 */
public class Binarizador {

    public static final int NEGRO = 0;
    public static final int BLANCO = 255;

    private final ConversorModelosColor conversor =
            new ConversorModelosColor();

    /**
     * @param y matriz [alto][ancho] con valores 0..255 (canal Y)
     * @param umbrales de 1 a 4 umbrales (no hace falta que vengan
     *        ordenados; se ordenan aquí)
     * @return matriz [alto][ancho] con solo 0 o 255
     */
    public int[][] binarizar(int[][] y, int[] umbrales) {
        int[] u = umbrales.clone();
        Arrays.sort(u);
        int alto = y.length;
        int ancho = y[0].length;
        int[][] resultado = new int[alto][ancho];
        for (int j = 0; j < alto; j++) {
            for (int i = 0; i < ancho; i++) {
                // cuántos umbrales ya "cruzó" el pixel: par -> negro,
                // impar -> blanco
                int cruzados = 0;
                for (int t : u) {
                    if (y[j][i] >= t) {
                        cruzados++;
                    }
                }
                resultado[j][i] = (cruzados % 2 == 0) ? NEGRO : BLANCO;
            }
        }
        return resultado;
    }

    /** Invierte la binarización: 0 -> 255 y 255 -> 0. */
    public int[][] invertir(int[][] binaria) {
        int alto = binaria.length;
        int ancho = binaria[0].length;
        int[][] resultado = new int[alto][ancho];
        for (int j = 0; j < alto; j++) {
            for (int i = 0; i < ancho; i++) {
                resultado[j][i] = 255 - binaria[j][i];
            }
        }
        return resultado;
    }

    /**
     * Regresa a RGB usando la imagen binaria como Yb:
     *   1. de cada pixel original se calculan Y, I, Q (ec. 2.56);
     *   2. se descarta la Y y se sustituye por Yb = binaria / 255;
     *   3. se convierte (Yb, I, Q) a RGB (ec. 2.57) con recorte a 0..255.
     *
     * @param original imagen a color de la que se toman I y Q
     * @param yb matriz [alto][ancho] con 0 o 255 (binaria o invertida)
     */
    public BufferedImage aRgb(BufferedImage original, int[][] yb) {
        int ancho = original.getWidth();
        int alto = original.getHeight();
        BufferedImage resultado =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = original.getRGB(x, y);
                double r = ((pixel >> 16) & 0xff) / 255.0;
                double g = ((pixel >> 8) & 0xff) / 255.0;
                double b = (pixel & 0xff) / 255.0;
                double[] yiq = conversor.pixelDirecto(ModeloColor.YIQ, r, g, b);
                double[] rgb = conversor.pixelInverso(ModeloColor.YIQ,
                        new double[] {yb[y][x] / 255.0, yiq[1], yiq[2]});
                resultado.setRGB(x, y,
                        ConversorModelosColor.empaquetar(rgb[0], rgb[1], rgb[2]));
            }
        }
        return resultado;
    }
}
