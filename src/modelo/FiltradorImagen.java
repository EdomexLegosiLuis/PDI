package modelo;

import java.awt.image.BufferedImage;

import modelo.Convolucionador.Borde;

/**
 * Pasa una imagen por un filtro y la devuelve lista para mostrar.
 *
 * Trabaja con canales float: float[canal][alto][ancho], con 3 canales
 * (R, G, B por separado) o 1 canal (gris, Y de YIQ).
 *
 * @author sdelaot
 */
public class FiltradorImagen {

    /** Cómo pasar los valores float (con negativos o > 255) a 0..255. */
    public enum PostProceso {
        RECORTAR("Recortar a 0..255"),
        ABSOLUTO("Valor absoluto"),
        NORMALIZAR("Normalizar (mín a máx -> 0..255)"),
        DESPLAZAR("Sumar 128 (se ven los negativos)");

        private final String nombre;

        PostProceso(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    private final Convolucionador convolucionador = new Convolucionador();

    /**
     * Reduce una imagen grande promediando bloques de k x k pixeles, donde
     * k es el menor entero que deja el lado mayor en maxLado o menos. Así se
     * trabaja con una imagen manejable (menos memoria y tiempo) sin crear
     * dientes de sierra. Si la imagen ya cabe (o maxLado <= 0) se devuelve
     * la misma imagen.
     */
    public BufferedImage reducir(BufferedImage imagen, int maxLado) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        int mayor = Math.max(ancho, alto);
        if (maxLado <= 0 || mayor <= maxLado) {
            return imagen;
        }
        int k = (int) Math.ceil((double) mayor / maxLado);
        int nuevoAncho = Math.max(1, ancho / k);
        int nuevoAlto = Math.max(1, alto / k);
        int bloque = k * k;
        BufferedImage resultado = new BufferedImage(nuevoAncho, nuevoAlto,
                BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < nuevoAlto; y++) {
            for (int x = 0; x < nuevoAncho; x++) {
                long r = 0;
                long g = 0;
                long b = 0;
                for (int j = 0; j < k; j++) {
                    for (int i = 0; i < k; i++) {
                        int pixel = imagen.getRGB(x * k + i, y * k + j);
                        r += (pixel >> 16) & 0xff;
                        g += (pixel >> 8) & 0xff;
                        b += pixel & 0xff;
                    }
                }
                int pr = (int) ((r + bloque / 2) / bloque);
                int pg = (int) ((g + bloque / 2) / bloque);
                int pb = (int) ((b + bloque / 2) / bloque);
                resultado.setRGB(x, y, (pr << 16) | (pg << 8) | pb);
            }
        }
        return resultado;
    }

    /** Canales de la imagen: 1 (gris, Y de YIQ) o 3 (R, G, B). */
    public float[][][] extraerCanales(BufferedImage imagen, boolean gris) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        if (gris) {
            int[][] y = new ConversorEspacioColor().aGris(imagen,
                    ConversorEspacioColor.GRIS_YIQ_Y);
            float[][][] r = new float[1][alto][ancho];
            for (int j = 0; j < alto; j++) {
                for (int i = 0; i < ancho; i++) {
                    r[0][j][i] = y[j][i];
                }
            }
            return r;
        }
        float[][][] r = new float[3][alto][ancho];
        for (int j = 0; j < alto; j++) {
            for (int i = 0; i < ancho; i++) {
                int pixel = imagen.getRGB(i, j);
                r[0][j][i] = (pixel >> 16) & 0xff;
                r[1][j][i] = (pixel >> 8) & 0xff;
                r[2][j][i] = pixel & 0xff;
            }
        }
        return r;
    }

    /** Aplica el filtro a cada canal. */
    public float[][][] filtrar(float[][][] canales, Filtro filtro,
            Borde borde, boolean voltear) {
        float[][][] resultado = new float[canales.length][][];
        for (int c = 0; c < canales.length; c++) {
            resultado[c] = convolucionador.aplicar(canales[c], filtro,
                    borde, voltear);
        }
        return resultado;
    }

    /** Convierte los canales a una imagen RGB según el post-proceso. */
    public BufferedImage aImagen(float[][][] canales, PostProceso modo) {
        int n = canales.length;
        int alto = canales[0].length;
        int ancho = canales[0][0].length;

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        if (modo == PostProceso.NORMALIZAR) {
            for (float[][] canal : canales) {
                for (float[] fila : canal) {
                    for (float v : fila) {
                        if (v < min) {
                            min = v;
                        }
                        if (v > max) {
                            max = v;
                        }
                    }
                }
            }
        }

        BufferedImage imagen =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = 0;
                for (int c = 0; c < 3; c++) {
                    float v = canales[(n == 1) ? 0 : c][y][x];
                    pixel = (pixel << 8) | convertir(v, modo, min, max);
                }
                imagen.setRGB(x, y, pixel);
            }
        }
        return imagen;
    }

    /**
     * Contorno obtenido de un pasa bajas: |original - filtrada| * ganancia.
     * Lo que el pasa bajas quita (los cambios bruscos) es justo el borde.
     */
    public BufferedImage contorno(float[][][] original, float[][][] filtrada,
            double ganancia) {
        float[][][] dif = new float[original.length][][];
        for (int c = 0; c < original.length; c++) {
            int alto = original[c].length;
            int ancho = original[c][0].length;
            dif[c] = new float[alto][ancho];
            for (int y = 0; y < alto; y++) {
                for (int x = 0; x < ancho; x++) {
                    dif[c][y][x] = (float) (Math.abs(
                            original[c][y][x] - filtrada[c][y][x]) * ganancia);
                }
            }
        }
        return aImagen(dif, PostProceso.RECORTAR);
    }

    private int convertir(float v, PostProceso modo, float min, float max) {
        double r;
        switch (modo) {
            case ABSOLUTO:
                r = Math.abs(v);
                break;
            case NORMALIZAR:
                r = (max > min) ? (v - min) * 255.0 / (max - min) : 0;
                break;
            case DESPLAZAR:
                r = v + 128;
                break;
            default:
                r = v;
        }
        return (int) Math.max(0, Math.min(255, Math.round(r)));
    }
}
