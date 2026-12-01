package modelo;

import java.awt.image.BufferedImage;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;

/**
 * Operaciones pixel a pixel entre dos imágenes A y B DEL MISMO TAMAÑO
 * (el controlador ajusta B al tamaño de A antes de llamar aquí).
 *
 * Aritméticas y lógicas se aplican por separado a cada canal R, G, B
 * (valores 0..255). El resultado siempre se recorta a 0..255.
 *
 *   suma:           A + B
 *   resta:          A - B               (lo negativo queda en 0)
 *   multiplicación: A * B / 255         (normalizada, para no saturar)
 *   división:       A * 255 / B         (B = 0 -> 255, salvo A = 0 -> 0)
 *
 *   and / or / xor: operación bit a bit entre los 8 bits de cada canal
 *   not:            complemento a 1 de A (255 - A); solo usa la imagen A
 *
 * Relacionales: se comparan los niveles de gris (Y de YIQ) de A y B; el
 * resultado es una imagen binaria: 255 donde la relación se cumple y 0
 * donde no.
 *
 * @author sdelaot
 */
public class OperacionesEntreImagenes {

    // =====================================================
    //  Aritméticas
    // =====================================================

    public BufferedImage suma(BufferedImage a, BufferedImage b) {
        return porCanal(a, b, (p, q) -> p + q);
    }

    public BufferedImage resta(BufferedImage a, BufferedImage b) {
        return porCanal(a, b, (p, q) -> p - q);
    }

    public BufferedImage multiplicacion(BufferedImage a, BufferedImage b) {
        return porCanal(a, b, (p, q) -> p * q / 255);
    }

    public BufferedImage division(BufferedImage a, BufferedImage b) {
        return porCanal(a, b, (p, q) -> {
            if (q == 0) {
                return (p == 0) ? 0 : 255;
            }
            return p * 255 / q;
        });
    }

    // =====================================================
    //  Lógicas
    // =====================================================

    public BufferedImage and(BufferedImage a, BufferedImage b) {
        return porCanal(a, b, (p, q) -> p & q);
    }

    public BufferedImage or(BufferedImage a, BufferedImage b) {
        return porCanal(a, b, (p, q) -> p | q);
    }

    public BufferedImage xor(BufferedImage a, BufferedImage b) {
        return porCanal(a, b, (p, q) -> p ^ q);
    }

    public BufferedImage not(BufferedImage a) {
        return porCanalUnario(a, p -> ~p & 0xff);
    }

    // =====================================================
    //  Relacionales
    // =====================================================

    /**
     * @return imagen binaria: 255 donde grisA (relación) grisB se cumple,
     *         0 donde no
     */
    public BufferedImage relacional(BufferedImage a, BufferedImage b,
            Relacion relacion) {
        verificarTamano(a, b);
        int ancho = a.getWidth();
        int alto = a.getHeight();
        BufferedImage resultado =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int ga = gris(a.getRGB(x, y));
                int gb = gris(b.getRGB(x, y));
                int v = relacion.evaluar(ga, gb) ? 255 : 0;
                resultado.setRGB(x, y, (v << 16) | (v << 8) | v);
            }
        }
        return resultado;
    }

    /** Nivel de gris con la Y de YIQ. */
    private int gris(int pixel) {
        int r = (pixel >> 16) & 0xff;
        int g = (pixel >> 8) & 0xff;
        int b = pixel & 0xff;
        return (int) Math.round(0.299 * r + 0.587 * g + 0.114 * b);
    }

    // =====================================================
    //  Apoyo
    // =====================================================

    private BufferedImage porCanal(BufferedImage a, BufferedImage b,
            IntBinaryOperator operacion) {
        verificarTamano(a, b);
        int ancho = a.getWidth();
        int alto = a.getHeight();
        BufferedImage resultado =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pa = a.getRGB(x, y);
                int pb = b.getRGB(x, y);
                int pixel = 0;
                for (int desp = 16; desp >= 0; desp -= 8) {
                    int v = operacion.applyAsInt((pa >> desp) & 0xff,
                            (pb >> desp) & 0xff);
                    pixel |= limitar(v) << desp;
                }
                resultado.setRGB(x, y, pixel);
            }
        }
        return resultado;
    }

    private BufferedImage porCanalUnario(BufferedImage a,
            IntUnaryOperator operacion) {
        int ancho = a.getWidth();
        int alto = a.getHeight();
        BufferedImage resultado =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pa = a.getRGB(x, y);
                int pixel = 0;
                for (int desp = 16; desp >= 0; desp -= 8) {
                    int v = operacion.applyAsInt((pa >> desp) & 0xff);
                    pixel |= limitar(v) << desp;
                }
                resultado.setRGB(x, y, pixel);
            }
        }
        return resultado;
    }

    private void verificarTamano(BufferedImage a, BufferedImage b) {
        if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
            throw new IllegalArgumentException(
                    "Las dos imágenes deben tener el mismo tamaño");
        }
    }

    private int limitar(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
