package modelo;

import java.awt.image.BufferedImage;

/**
 * Extrae canales RGB y calcula la componente de "intensidad" de
 * tres espacios de color, para obtener una imagen en niveles de gris:
 *
 *   YIQ -> Y = 0.299 R + 0.587 G + 0.114 B   (luminancia)
 *   HSV -> V = max(R, G, B)                  (valor)
 *   HSI -> I = (R + G + B) / 3               (intensidad)
 *
 * Solo se necesita la componente de intensidad de cada espacio, no
 * hace falta calcular las demás (I, Q / H, S).
 *
 * Todos los métodos devuelven matrices int[alto][ancho] con valores
 * 0..255, que es lo que consume CalculadorHistograma.
 *
 * @author sdelaot
 */
public class ConversorEspacioColor {

    public static final int ROJO = 1;
    public static final int VERDE = 2;
    public static final int AZUL = 3;

    public static final int GRIS_HSI_I = 0;
    public static final int GRIS_YIQ_Y = 1;
    public static final int GRIS_HSV_V = 2;

    /**
     * Extrae un canal de la imagen tomando los bits con desplazamiento
     * y máscara sobre el entero ARGB de cada píxel.
     *
     * @param imagen imagen de origen
     * @param canal  ROJO, VERDE o AZUL
     * @return matriz [alto][ancho] con el valor 0..255 del canal
     */
    public int[][] extraerCanal(BufferedImage imagen, int canal) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        int[][] resultado = new int[alto][ancho];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = imagen.getRGB(x, y);
                switch (canal) {
                    case ROJO:
                        resultado[y][x] = (pixel >> 16) & 0xff;
                        break;
                    case VERDE:
                        resultado[y][x] = (pixel >> 8) & 0xff;
                        break;
                    case AZUL:
                        resultado[y][x] = pixel & 0xff;
                        break;
                    default:
                        throw new IllegalArgumentException(
                                "Canal no válido: " + canal);
                }
            }
        }
        return resultado;
    }

    /**
     * Devuelve la imagen en niveles de gris según el espacio elegido.
     *
     * @param imagen imagen de origen a color
     * @param metodo GRIS_HSI_I, GRIS_YIQ_Y o GRIS_HSV_V
     */
    public int[][] aGris(BufferedImage imagen, int metodo) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        int[][] resultado = new int[alto][ancho];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = imagen.getRGB(x, y);
                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;
                switch (metodo) {
                    case GRIS_YIQ_Y:
                        resultado[y][x] = (int) Math.round(
                                0.299 * r + 0.587 * g + 0.114 * b);
                        break;
                    case GRIS_HSV_V:
                        resultado[y][x] = Math.max(r, Math.max(g, b));
                        break;
                    case GRIS_HSI_I:
                        // misma fórmula que el caso 5 de ImageBufferedImage
                        resultado[y][x] = (r + g + b) / 3;
                        break;
                    default:
                        throw new IllegalArgumentException(
                                "Método no válido: " + metodo);
                }
            }
        }
        return resultado;
    }

    /**
     * Convierte una matriz de un canal en una imagen para mostrarla.
     *
     * @param datos matriz [alto][ancho] con valores 0..255
     * @param tinte 0 = gris; ROJO/VERDE/AZUL = se pinta solo en ese
     *              canal (el resto en cero)
     */
    public BufferedImage aImagen(int[][] datos, int tinte) {
        int alto = datos.length;
        int ancho = datos[0].length;
        BufferedImage imagen =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int v = datos[y][x];
                int pixel;
                switch (tinte) {
                    case ROJO:
                        pixel = v << 16;
                        break;
                    case VERDE:
                        pixel = v << 8;
                        break;
                    case AZUL:
                        pixel = v;
                        break;
                    default:
                        pixel = (v << 16) | (v << 8) | v;
                }
                imagen.setRGB(x, y, pixel);
            }
        }
        return imagen;
    }
}
