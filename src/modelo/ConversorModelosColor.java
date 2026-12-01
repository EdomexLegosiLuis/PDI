package modelo;

import java.awt.image.BufferedImage;

/**
 * Conversiones entre RGB y otros modelos de color (tema 2.3.3):
 * CMY, CMYK, YIQ, HSI, HSV, XYZ, LMS y Lab (l-alfa-beta).
 *
 * Trabaja con RGB normalizado en [0, 1]. Hay dos niveles:
 *   - pixelDirecto / pixelInverso: convierten UN píxel (las fórmulas);
 *   - directa / inversa: recorren una imagen completa.
 *
 * Correcciones respecto al texto de los apuntes (erratas):
 *   - ec. 2.59: el denominador de theta es
 *     sqrt((R-G)^2 + (R-B)(G-B)); el apunte trae (R-G)(G-B).
 *   - ec. 2.84: para 60 <= H < 120 es R = z + m (el apunte dice z + M).
 *   - HSV: el matiz de la ec. 2.77 (acos) y la inversa 2.80-2.98
 *     (hexagonal) no son consistentes entre sí; ver HSV_TONO_HEXAGONAL.
 *   - ec. (4) del artículo: la matriz RGB->LMS trae 0.1288 en la fila 3;
 *     el valor correcto es 0.1228 (así sale de multiplicar (2.99) y
 *     (2.100), y así aparece en la ec. 2.101 de los apuntes). Aquí la
 *     matriz se obtiene multiplicando, sin teclear números.
 *
 * @author sdelaot
 */
public class ConversorModelosColor {

    private static final double EPS = 1e-10;

    /**
     * Fórmula del matiz H en HSV.
     *
     * false (por defecto): la de los apuntes, ec. 2.77, con acos. Es el
     *   ángulo "circular" del matiz.
     * true: el matiz hexagonal clásico de HSV.
     *
     * La conversión inversa de los apuntes (ec. 2.80 a 2.98, con z)
     * está hecha para el matiz HEXAGONAL, así que con la ec. 2.77 la
     * ida y vuelta RGB -> HSV -> RGB no es exacta (error máximo de unos
     * 5 niveles, promedio menor a 1). Con true la ida y vuelta es exacta.
     */
    public static final boolean HSV_TONO_HEXAGONAL = false;
    /** Mínimo de L, M, S antes del logaritmo (log de 0 no existe). */
    private static final double MIN_LMS = 1e-4;

    // ---- YIQ (ec. 2.56 y 2.57) ----
    private static final double[][] RGB_A_YIQ = {
        {0.299, 0.587, 0.114},
        {0.596, -0.274, -0.322},
        {0.211, -0.523, 0.312}
    };
    private static final double[][] YIQ_A_RGB = {
        {1, 0.956, 0.621},
        {1, -0.272, -0.647},
        {1, -1.106, 1.703}
    };

    // ---- XYZ y LMS (ec. 2.99 a 2.101, 2.107) ----
    private static final double[][] RGB_A_XYZ = {
        {0.5141, 0.3239, 0.1604},
        {0.2651, 0.6702, 0.0641},
        {0.0241, 0.1228, 0.8444}
    };
    private static final double[][] XYZ_A_LMS = {
        {0.3897, 0.6890, -0.0787},
        {-0.2298, 1.1834, 0.0464},
        {0.0, 0.0, 1.0}
    };
    private static final double[][] RGB_A_LMS =
            Matriz3.multiplicar(XYZ_A_LMS, RGB_A_XYZ);
    private static final double[][] XYZ_A_RGB = Matriz3.invertir(RGB_A_XYZ);
    private static final double[][] LMS_A_RGB = {
        {4.4679, -3.5873, 0.1193},
        {-1.2186, 2.3809, -0.1624},
        {0.0497, -0.2439, 1.2045}
    };

    // ---- LMS logarítmico <-> l-alfa-beta (ec. 2.103 y 2.105) ----
    private static final double[][] LMS_A_LAB = Matriz3.multiplicar(
            Matriz3.diagonal(1 / Math.sqrt(3), 1 / Math.sqrt(6),
                    1 / Math.sqrt(2)),
            new double[][] {{1, 1, 1}, {1, 1, -2}, {1, -1, 0}});
    private static final double[][] LAB_A_LMS = Matriz3.multiplicar(
            new double[][] {{1, 1, 1}, {1, 1, -1}, {1, -2, 0}},
            Matriz3.diagonal(Math.sqrt(3) / 3, Math.sqrt(6) / 6,
                    Math.sqrt(2) / 2));

    // =====================================================
    //  Nivel imagen
    // =====================================================

    /** Conversión directa de toda la imagen: RGB -> modelo. */
    public CanalesColor directa(BufferedImage imagen, ModeloColor modelo) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        CanalesColor resultado = new CanalesColor(modelo, ancho, alto);
        int n = modelo.getNumCanales();
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = imagen.getRGB(x, y);
                double r = ((pixel >> 16) & 0xff) / 255.0;
                double g = ((pixel >> 8) & 0xff) / 255.0;
                double b = (pixel & 0xff) / 255.0;
                double[] v = pixelDirecto(modelo, r, g, b);
                for (int c = 0; c < n; c++) {
                    resultado.set(c, x, y, (float) v[c]);
                }
            }
        }
        if (modelo.tieneRangoDinamico()) {
            resultado.calcularRangoDinamico();
        }
        return resultado;
    }

    /** Conversión inversa de toda la imagen: modelo -> RGB. */
    public BufferedImage inversa(CanalesColor canales) {
        int ancho = canales.getAncho();
        int alto = canales.getAlto();
        int n = canales.getNumCanales();
        ModeloColor modelo = canales.getModelo();
        BufferedImage imagen =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        double[] c = new double[n];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                for (int k = 0; k < n; k++) {
                    c[k] = canales.get(k, x, y);
                }
                double[] rgb = pixelInverso(modelo, c);
                imagen.setRGB(x, y, empaquetar(rgb[0], rgb[1], rgb[2]));
            }
        }
        return imagen;
    }

    /** Pasa RGB en [0,1] (con recorte) a un entero 0xRRGGBB. */
    public static int empaquetar(double r, double g, double b) {
        int ri = (int) Math.round(limitar(r, 0, 1) * 255);
        int gi = (int) Math.round(limitar(g, 0, 1) * 255);
        int bi = (int) Math.round(limitar(b, 0, 1) * 255);
        return (ri << 16) | (gi << 8) | bi;
    }

    private static double limitar(double v, double min, double max) {
        return v < min ? min : (v > max ? max : v);
    }

    // =====================================================
    //  Nivel píxel: conversión directa
    // =====================================================

    /** RGB (0..1) -> canales del modelo. */
    public double[] pixelDirecto(ModeloColor modelo, double r, double g,
            double b) {
        switch (modelo) {
            case CMY:
                return new double[] {1 - r, 1 - g, 1 - b};
            case CMYK:
                return rgbACmyk(r, g, b);
            case YIQ:
                return Matriz3.aplicar(RGB_A_YIQ, r, g, b);
            case HSI:
                return rgbAHsi(r, g, b);
            case HSV:
                return rgbAHsv(r, g, b);
            case XYZ:
                return Matriz3.aplicar(RGB_A_XYZ, r, g, b);
            case LMS:
                return Matriz3.aplicar(RGB_A_LMS, r, g, b);
            case LAB:
                return rgbALab(r, g, b);
            default:
                throw new IllegalArgumentException("Modelo: " + modelo);
        }
    }

    private double[] rgbACmyk(double r, double g, double b) {
        double c = 1 - r;
        double m = 1 - g;
        double y = 1 - b;
        double k = Math.min(c, Math.min(m, y));
        if (k >= 1) {                       // negro puro (ec. 2.48)
            return new double[] {0, 0, 0, 1};
        }
        return new double[] {
            (c - k) / (1 - k), (m - k) / (1 - k), (y - k) / (1 - k), k
        };
    }

    private double[] rgbAHsi(double r, double g, double b) {
        double numerador = 0.5 * ((r - g) + (r - b));
        double denominador = Math.sqrt((r - g) * (r - g)
                + (r - b) * (g - b)) + EPS;      // EPS evita dividir entre 0
        double theta = Math.toDegrees(Math.acos(
                limitar(numerador / denominador, -1, 1)));
        double h = (b <= g) ? theta : 360 - theta;
        double suma = r + g + b;
        double s = (suma == 0) ? 0
                : 1 - 3 * Math.min(r, Math.min(g, b)) / suma;
        double i = suma / 3;
        return new double[] {h, s, i};
    }

    private double[] rgbAHsv(double r, double g, double b) {
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double v = max;
        double s = (max > 0) ? 1 - min / max : 0;
        double raiz = Math.sqrt(r * r + g * g + b * b
                - r * g - r * b - g * b);
        double h = 0;                        // gris: matiz indefinido -> 0
        if (HSV_TONO_HEXAGONAL) {
            double d = max - min;
            if (d > 0) {
                if (max == r) {
                    h = 60 * (((g - b) / d + 6) % 6);
                } else if (max == g) {
                    h = 60 * ((b - r) / d + 2);
                } else {
                    h = 60 * ((r - g) / d + 4);
                }
            }
        } else if (raiz > 0) {
            double angulo = Math.toDegrees(Math.acos(
                    limitar((r - 0.5 * g - 0.5 * b) / raiz, -1, 1)));
            h = (g >= b) ? angulo : 360 - angulo;
        }
        return new double[] {h, s, v};
    }

    private double[] rgbALab(double r, double g, double b) {
        double[] lms = Matriz3.aplicar(RGB_A_LMS, r, g, b);
        double l = Math.log10(Math.max(lms[0], MIN_LMS));
        double m = Math.log10(Math.max(lms[1], MIN_LMS));
        double s = Math.log10(Math.max(lms[2], MIN_LMS));
        return Matriz3.aplicar(LMS_A_LAB, l, m, s);
    }

    // =====================================================
    //  Nivel píxel: conversión inversa
    // =====================================================

    /** Canales del modelo -> RGB (0..1, sin recortar). */
    public double[] pixelInverso(ModeloColor modelo, double[] c) {
        switch (modelo) {
            case CMY:
                return new double[] {1 - c[0], 1 - c[1], 1 - c[2]};
            case CMYK:
                return cmykARgb(c);
            case YIQ:
                return Matriz3.aplicar(YIQ_A_RGB, c[0], c[1], c[2]);
            case HSI:
                return hsiARgb(c[0], c[1], c[2]);
            case HSV:
                return hsvARgb(c[0], c[1], c[2]);
            case XYZ:
                return Matriz3.aplicar(XYZ_A_RGB, c[0], c[1], c[2]);
            case LMS:
                return Matriz3.aplicar(LMS_A_RGB, c[0], c[1], c[2]);
            case LAB:
                return labARgb(c[0], c[1], c[2]);
            default:
                throw new IllegalArgumentException("Modelo: " + modelo);
        }
    }

    private double[] cmykARgb(double[] c) {
        double k = c[3];
        // CMYK -> CMY (ec. 2.52 a 2.54) y luego CMY -> RGB (ec. 2.55)
        double cc = c[0] * (1 - k) + k;
        double mm = c[1] * (1 - k) + k;
        double yy = c[2] * (1 - k) + k;
        return new double[] {1 - cc, 1 - mm, 1 - yy};
    }

    private double[] hsiARgb(double hGrados, double s, double i) {
        double h = ((hGrados % 360) + 360) % 360;
        double r;
        double g;
        double b;
        if (h < 120) {                                   // sector RG
            b = i * (1 - s);
            r = i * (1 + s * cosG(h) / cosG(60 - h));
            g = 3 * i - (r + b);
        } else if (h < 240) {                            // sector GB
            h -= 120;
            r = i * (1 - s);
            g = i * (1 + s * cosG(h) / cosG(60 - h));
            b = 3 * i - (r + g);
        } else {                                         // sector BR
            h -= 240;
            g = i * (1 - s);
            b = i * (1 + s * cosG(h) / cosG(60 - h));
            r = 3 * i - (g + b);
        }
        return new double[] {r, g, b};
    }

    private static double cosG(double grados) {
        return Math.cos(Math.toRadians(grados));
    }

    private double[] hsvARgb(double hGrados, double s, double v) {
        double h = ((hGrados % 360) + 360) % 360;
        double mayor = v;                      // M (en [0,1])
        double menor = mayor * (1 - s);        // m
        double z = (mayor - menor) * (1 - Math.abs((h / 60) % 2 - 1));
        switch ((int) (h / 60)) {
            case 0:  return new double[] {mayor, z + menor, menor};
            case 1:  return new double[] {z + menor, mayor, menor};
            case 2:  return new double[] {menor, mayor, z + menor};
            case 3:  return new double[] {menor, z + menor, mayor};
            case 4:  return new double[] {z + menor, menor, mayor};
            default: return new double[] {mayor, menor, z + menor};
        }
    }

    private double[] labARgb(double l, double alfa, double beta) {
        double[] lmsLog = Matriz3.aplicar(LAB_A_LMS, l, alfa, beta);
        double L = Math.pow(10, lmsLog[0]);      // ec. 2.106
        double M = Math.pow(10, lmsLog[1]);
        double S = Math.pow(10, lmsLog[2]);
        return Matriz3.aplicar(LMS_A_RGB, L, M, S);
    }
}
