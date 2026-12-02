package modelo;

import java.util.ArrayDeque;

import modelo.Convolucionador.Borde;

/**
 * Detectores de contornos de la sección 3.5 de los apuntes.
 * Trabajan sobre UN canal (gris) float[alto][ancho].
 *
 * MARR-HILDRETH
 *   1. suavizar con gaussiano
 *   2. Laplaciano (máscara 8 vecinos)
 *   3. cruces por cero: pixel cuyos vecinos opuestos (4 pares en 3x3)
 *      tienen signo distinto y diferencia mayor que un umbral
 *
 * CANNY
 *   1. suavizar con gaussiano
 *   2. gradiente con Sobel: magnitud y ángulo
 *   3. supresión no máxima (4 direcciones)
 *   4. doble umbral (TL, TH) e histéresis con conectividad 8
 *
 * @author sdelaot
 */
public class DetectorContornos {

    private static final Kernel LAPLACIANO8 = new Kernel(new double[][] {
        {-1, -1, -1}, {-1, 8, -1}, {-1, -1, -1}});
    private static final Kernel SOBEL_X = new Kernel(new double[][] {
        {-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}});
    private static final Kernel SOBEL_Y = new Kernel(new double[][] {
        {-1, -2, -1}, {0, 0, 0}, {1, 2, 1}});

    private final Convolucionador conv = new Convolucionador();

    /** Paso 1 (ambos): gaussiano de tamaño impar según sigma. */
    public float[][] suavizar(float[][] f, double sigma, Borde borde) {
        int n = Math.max(3, 2 * (int) Math.ceil(3 * sigma) + 1);
        return conv.convolucionar(f, BibliotecaFiltros.gaussiano(n, sigma),
                borde, false);
    }

    /** Paso 2 de Marr-Hildreth. */
    public float[][] laplaciano(float[][] suave, Borde borde) {
        return conv.convolucionar(suave, LAPLACIANO8, borde, false);
    }

    /**
     * Paso 3 de Marr-Hildreth.
     *
     * @param fraccionUmbral umbral como fracción del máximo |Laplaciano|
     *        (0 = solo cambio de signo)
     * @return imagen con 255 en los cruces por cero y 0 en el resto
     */
    public float[][] crucesPorCero(float[][] lap, double fraccionUmbral) {
        int alto = lap.length;
        int ancho = lap[0].length;
        float max = 0;
        for (float[] fila : lap) {
            for (float v : fila) {
                max = Math.max(max, Math.abs(v));
            }
        }
        double umbral = fraccionUmbral * max;
        int[][] pares = {
            {-1, 0, 1, 0}, {0, -1, 0, 1}, {-1, -1, 1, 1}, {-1, 1, 1, -1}};
        float[][] salida = new float[alto][ancho];
        for (int y = 1; y < alto - 1; y++) {
            for (int x = 1; x < ancho - 1; x++) {
                for (int[] p : pares) {
                    float a = lap[y + p[1]][x + p[0]];
                    float b = lap[y + p[3]][x + p[2]];
                    if (a * b < 0 && Math.abs(a - b) > umbral) {
                        salida[y][x] = 255;
                        break;
                    }
                }
            }
        }
        return salida;
    }

    /**
     * Algoritmo de Canny.
     *
     * @param fracBajo TL como fracción del gradiente máximo
     * @param fracAlto TH como fracción del gradiente máximo (el apunte
     *        sugiere TH:TL entre 2:1 y 3:1)
     * @return {magnitud del gradiente, tras supresión no máxima,
     *         contornos finales (0 o 255)}
     */
    public float[][][] canny(float[][] f, double sigma, double fracBajo,
            double fracAlto, Borde borde) {
        if (fracBajo > fracAlto) {
            double t = fracBajo;
            fracBajo = fracAlto;
            fracAlto = t;
        }
        float[][] suave = suavizar(f, sigma, borde);
        float[][] gx = conv.convolucionar(suave, SOBEL_X, borde, false);
        float[][] gy = conv.convolucionar(suave, SOBEL_Y, borde, false);
        int alto = f.length;
        int ancho = f[0].length;

        float[][] mag = new float[alto][ancho];
        float max = 0;
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                mag[y][x] = (float) Math.hypot(gx[y][x], gy[y][x]);
                max = Math.max(max, mag[y][x]);
            }
        }

        // supresión no máxima
        float[][] nms = new float[alto][ancho];
        for (int y = 1; y < alto - 1; y++) {
            for (int x = 1; x < ancho - 1; x++) {
                double a = Math.toDegrees(Math.atan2(gy[y][x], gx[y][x]));
                if (a < 0) {
                    a += 180;
                }
                int dx;
                int dy;
                if (a < 22.5 || a >= 157.5) {
                    dx = 1; dy = 0;
                } else if (a < 67.5) {
                    dx = 1; dy = 1;
                } else if (a < 112.5) {
                    dx = 0; dy = 1;
                } else {
                    dx = -1; dy = 1;
                }
                float m = mag[y][x];
                if (m >= mag[y + dy][x + dx] && m >= mag[y - dy][x - dx]) {
                    nms[y][x] = m;
                }
            }
        }

        // doble umbral + histéresis (conectividad 8)
        double th = fracAlto * max;
        double tl = fracBajo * max;
        float[][] bordes = new float[alto][ancho];
        ArrayDeque<int[]> pila = new ArrayDeque<>();
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                if (nms[y][x] > 0 && nms[y][x] >= th) {
                    bordes[y][x] = 255;
                    pila.push(new int[] {x, y});
                }
            }
        }
        while (!pila.isEmpty()) {
            int[] p = pila.pop();
            for (int j = -1; j <= 1; j++) {
                for (int i = -1; i <= 1; i++) {
                    int nx = p[0] + i;
                    int ny = p[1] + j;
                    if (nx < 0 || ny < 0 || nx >= ancho || ny >= alto) {
                        continue;
                    }
                    if (bordes[ny][nx] == 0 && nms[ny][nx] > 0
                            && nms[ny][nx] >= tl) {
                        bordes[ny][nx] = 255;
                        pila.push(new int[] {nx, ny});
                    }
                }
            }
        }
        return new float[][][] {mag, nms, bordes};
    }
}
