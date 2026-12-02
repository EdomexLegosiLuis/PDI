package modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import modelo.Filtro.Combinacion;

/**
 * Catálogo de filtros espaciales: pasa bajas y pasa altas (tema 3.3).
 *
 * @author sdelaot
 */
public final class BibliotecaFiltros {

    private static final double RAIZ2 = Math.sqrt(2);

    /** Posiciones del anillo exterior 3x3: TL, T, TR, R, BR, B, BL, L. */
    private static final int[][] ANILLO = {
        {0, 0}, {0, 1}, {0, 2}, {1, 2}, {2, 2}, {2, 1}, {2, 0}, {1, 0}};

    private BibliotecaFiltros() {
    }

    // =====================================================
    //  Pasa bajas (suavizan: la suma de pesos es 1)
    // =====================================================

    public static List<Filtro> pasaBajas() {
        List<Filtro> l = new ArrayList<>();

        // promediadores 3x3 a 11x11 (fig. 3.20 usa 7x7, 9x9 y 11x11)
        for (int n : new int[] {3, 5, 7, 9, 11}) {
            l.add(new Filtro("Promedio " + n + "x" + n, Combinacion.UNICO,
                    "Media aritmética de los " + (n * n) + " vecinos. "
                    + "Mientras más grande la máscara, más desenfoque y "
                    + "más detalle de contornos se pierde.",
                    Kernel.conDivisor(unos(n, n), n * n)));
        }

        l.add(new Filtro("Pasa bajas 1/10 (centro x2)", Combinacion.UNICO,
                "Promedio donde el pixel central pesa el doble. "
                + "Suaviza un poco menos que el promedio.",
                Kernel.conDivisor(new double[][] {
                    {1, 1, 1}, {1, 2, 1}, {1, 1, 1}}, 10)));

        l.add(new Filtro("Promedio en cruz 3x3", Combinacion.UNICO,
                "Solo el centro y los 4 vecinos directos (sin diagonales).",
                Kernel.conDivisor(new double[][] {
                    {0, 1, 0}, {1, 1, 1}, {0, 1, 0}}, 5)));

        l.add(new Filtro("Gaussiano 3x3 (1 2 1)", Combinacion.UNICO,
                "Promedio ponderado: pesos mayores al centro (aproxima "
                + "una campana gaussiana).",
                Kernel.conDivisor(new double[][] {
                    {1, 2, 1}, {2, 4, 2}, {1, 2, 1}}, 16)));

        l.add(new Filtro("Gaussiano 5x5 (binomial)", Combinacion.UNICO,
                "Gaussiano de 5x5 con coeficientes binomiales (1 4 6 4 1).",
                Kernel.conDivisor(new double[][] {
                    {1, 4, 6, 4, 1},
                    {4, 16, 24, 16, 4},
                    {6, 24, 36, 24, 6},
                    {4, 16, 24, 16, 4},
                    {1, 4, 6, 4, 1}}, 256)));

        for (int n : new int[] {7, 9, 11}) {
            double sigma = n / 6.0;
            l.add(new Filtro("Gaussiano " + n + "x" + n, Combinacion.UNICO,
                    String.format(Locale.US, "Gaussiano de %dx%d con "
                            + "sigma = %.2f, normalizado para sumar 1. "
                            + "Desenfoca sin el efecto de bloques del "
                            + "promedio.", n, n, sigma),
                    gaussiano(n, sigma)));
        }
        return l;
    }

    // =====================================================
    //  Pasa altas
    // =====================================================

    public static List<Filtro> pasaAltas() {
        List<Filtro> l = new ArrayList<>();

        // ---- Operadores simples (apuntes: homogeneidad y diferencia) ----
        Kernel[] homogeneidad = new Kernel[8];
        for (int p = 0; p < 8; p++) {
            double[][] m = new double[3][3];
            m[1][1] = 1;
            m[ANILLO[p][0]][ANILLO[p][1]] = -1;
            homogeneidad[p] = new Kernel(m);
        }
        l.add(new Filtro("Operador de homogeneidad", Combinacion.MAXIMO,
                "Resta del pixel central a cada uno de los 8 vecinos; "
                + "el máximo absoluto es el contorno (fig. 3.5).",
                homogeneidad));

        // izquierda, esquina inferior izquierda, inferior, inferior derecha
        int[] vecinos = {7, 6, 5, 4};
        Kernel[] diferencia = new Kernel[4];
        for (int k = 0; k < 4; k++) {
            double[][] m = new double[3][3];
            m[1][1] = 1;
            m[ANILLO[vecinos[k]][0]][ANILLO[vecinos[k]][1]] = -1;
            diferencia[k] = new Kernel(m);
        }
        l.add(new Filtro("Operador de diferencia", Combinacion.MAXIMO,
                "Solo 4 restas por pixel (izquierdo, inferior izquierdo, "
                + "inferior e inferior derecho). Más rápido que la "
                + "homogeneidad (fig. 3.7).", diferencia));

        // ---- Gradientes de primer orden ----
        agregarGradiente(l, "Prewitt",
                new Kernel(new double[][] {
                    {-1, 0, 1}, {-1, 0, 1}, {-1, 0, 1}}),
                new Kernel(new double[][] {
                    {-1, -1, -1}, {0, 0, 0}, {1, 1, 1}}),
                "pesos iguales");
        agregarGradiente(l, "Sobel",
                new Kernel(new double[][] {
                    {-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}}),
                new Kernel(new double[][] {
                    {-1, -2, -1}, {0, 0, 0}, {1, 2, 1}}),
                "pesos 1 2 1, con suavizado integrado");
        agregarGradiente(l, "Frei-Chen",
                new Kernel(new double[][] {
                    {-1, 0, 1}, {-RAIZ2, 0, RAIZ2}, {-1, 0, 1}},
                        1 / (2 + RAIZ2)),
                new Kernel(new double[][] {
                    {-1, -RAIZ2, -1}, {0, 0, 0}, {1, RAIZ2, 1}},
                        1 / (2 + RAIZ2)),
                "pesos 1, raíz de 2, 1 (gradiente isotrópico)");

        Kernel roberts1 = new Kernel(new double[][] {{1, 0}, {0, -1}});
        Kernel roberts2 = new Kernel(new double[][] {{0, 1}, {-1, 0}});
        l.add(new Filtro("Roberts G1 (diagonal)", Combinacion.UNICO,
                "Kernel 2x2: diferencia en una diagonal.", roberts1));
        l.add(new Filtro("Roberts G2 (diagonal)", Combinacion.UNICO,
                "Kernel 2x2: diferencia en la otra diagonal.", roberts2));
        l.add(new Filtro("Roberts |G|", Combinacion.MAGNITUD,
                "Magnitud con la cruz de Roberts: bordes finos, muy "
                + "sensible al ruido.", roberts1, roberts2));

        // ---- Compás (8 direcciones): se toma el máximo ----
        l.add(new Filtro("Compás Prewitt (máx. de 8)", Combinacion.MAXIMO,
                "Prewitt de segundo orden: la máscara 1 1 1 / 1 -2 1 / "
                + "-1 -1 -1 girada 45 grados (fig. 3.15).",
                brujula(new int[] {1, 1, 1, 1, -1, -1, -1, 1}, -2)));
        l.add(new Filtro("Compás Kirsch (máx. de 8)", Combinacion.MAXIMO,
                "Kirsch: anillo 5 5 5 -3 -3 -3 -3 -3 girado 45 grados "
                + "(fig. 3.16).",
                brujula(new int[] {5, 5, 5, -3, -3, -3, -3, -3}, 0)));
        l.add(new Filtro("Compás Robinson 3 niveles (máx. de 8)",
                Combinacion.MAXIMO,
                "Robinson con coeficientes 0, 1 y -1 girados 45 grados "
                + "(fig. 3.17).",
                brujula(new int[] {1, 0, -1, -1, -1, 0, 1, 1}, 0)));
        l.add(new Filtro("Compás Robinson 5 niveles (máx. de 8)",
                Combinacion.MAXIMO,
                "Robinson con coeficientes 0, 1, 2, -1 y -2 girados 45 "
                + "grados (fig. 3.18).",
                brujula(new int[] {1, 0, -1, -2, -1, 0, 1, 2}, 0)));

        // ---- Laplacianos (segunda derivada) ----
        l.add(new Filtro("Laplaciano 4 vecinos", Combinacion.UNICO,
                "Segunda derivada con 4 vecinos. Marca bordes en todas "
                + "las direcciones; las zonas planas quedan en 0.",
                new Kernel(new double[][] {
                    {0, -1, 0}, {-1, 4, -1}, {0, -1, 0}})));
        l.add(new Filtro("Laplaciano 8 vecinos", Combinacion.UNICO,
                "Segunda derivada con 8 vecinos (incluye diagonales).",
                new Kernel(new double[][] {
                    {-1, -1, -1}, {-1, 8, -1}, {-1, -1, -1}})));
        l.add(new Filtro("Laplaciano de Gauss 5x5 (LoG)", Combinacion.UNICO,
                "Suaviza y deriva a la vez; menos ruido que el "
                + "Laplaciano simple.",
                new Kernel(new double[][] {
                    {0, 0, -1, 0, 0},
                    {0, -1, -2, -1, 0},
                    {-1, -2, 16, -2, -1},
                    {0, -1, -2, -1, 0},
                    {0, 0, -1, 0, 0}})));
        l.add(new Filtro("Laplaciano de Gauss 7x7 (sigma 1.0)",
                Combinacion.UNICO,
                "Máscara de 7x7 calculada con la ec. 3.9 (centro "
                + "positivo, extremos negativos, suma 0) (fig. 3.13).",
                laplacianoGauss(7, 1.0)));
        l.add(new Filtro("Laplaciano de Gauss 9x9 (sigma 1.4)",
                Combinacion.UNICO,
                "Máscara de 9x9 calculada con la ec. 3.9 (fig. 3.14).",
                laplacianoGauss(9, 1.4)));

        // ---- Realce / definición (fig. 3.21): A + k (A - promedio 3x3) ----
        l.add(new Filtro("Realce H1 (centro 5, cruz)", Combinacion.UNICO,
                "Imagen original + Laplaciano de 4 vecinos.",
                new Kernel(new double[][] {
                    {0, -1, 0}, {-1, 5, -1}, {0, -1, 0}})));
        l.add(new Filtro("Realce H2 (centro 9)", Combinacion.UNICO,
                "Imagen original + Laplaciano de 8 vecinos.",
                new Kernel(new double[][] {
                    {-1, -1, -1}, {-1, 9, -1}, {-1, -1, -1}})));
        l.add(new Filtro("Realce H3 (1 -2 1)", Combinacion.UNICO,
                "Realce con pesos 1 y -2 que enfatiza las diagonales.",
                new Kernel(new double[][] {
                    {1, -2, 1}, {-2, 5, -2}, {1, -2, 1}})));
        l.add(new Filtro("Definición suave (k = 0.5)", Combinacion.UNICO,
                "Encrespamiento: A + 0.5 (A - promedio 3x3).",
                definicion(0.5)));
        l.add(new Filtro("Definición media (k = 1)", Combinacion.UNICO,
                "Encrespamiento: A + 1 (A - promedio 3x3). Es el "
                + "high-boost con A = 2.", definicion(1)));
        l.add(new Filtro("Definición fuerte (k = 2)", Combinacion.UNICO,
                "Encrespamiento: A + 2 (A - promedio 3x3).",
                definicion(2)));
        return l;
    }

    // =====================================================
    //  Kernels generados (también los usa DetectorContornos)
    // =====================================================

    /** Gaussiano n x n normalizado para que sume 1. */
    public static Kernel gaussiano(int n, double sigma) {
        double[][] m = new double[n][n];
        int c = n / 2;
        double suma = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double r2 = (i - c) * (i - c) + (j - c) * (j - c);
                m[i][j] = Math.exp(-r2 / (2 * sigma * sigma));
                suma += m[i][j];
            }
        }
        return Kernel.conDivisor(m, suma);
    }

    /**
     * LoG n x n (ec. 3.9): (2 s^2 - r^2) / s^4 * exp(-r^2 / 2 s^2).
     * Se le resta la media para que sume 0 y se escala para que el centro
     * valga 16 (como el de 5x5).
     */
    public static Kernel laplacianoGauss(int n, double sigma) {
        double[][] m = new double[n][n];
        int c = n / 2;
        double s2 = sigma * sigma;
        double suma = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double r2 = (i - c) * (i - c) + (j - c) * (j - c);
                m[i][j] = (2 * s2 - r2) / (s2 * s2)
                        * Math.exp(-r2 / (2 * s2));
                suma += m[i][j];
            }
        }
        double media = suma / (n * n);
        for (double[] fila : m) {
            for (int j = 0; j < n; j++) {
                fila[j] -= media;
            }
        }
        double escala = 16 / m[c][c];
        for (double[] fila : m) {
            for (int j = 0; j < n; j++) {
                fila[j] *= escala;
            }
        }
        return new Kernel(m);
    }

    // =====================================================
    //  Apoyo
    // =====================================================

    private static void agregarGradiente(List<Filtro> l, String nombre,
            Kernel gx, Kernel gy, String detalle) {
        l.add(new Filtro(nombre + " Gx (bordes verticales)",
                Combinacion.UNICO,
                "Derivada horizontal (" + detalle + ").", gx));
        l.add(new Filtro(nombre + " Gy (bordes horizontales)",
                Combinacion.UNICO,
                "Derivada vertical (" + detalle + ").", gy));
        l.add(new Filtro(nombre + " |G| (raíz)", Combinacion.MAGNITUD,
                "Magnitud sqrt(Gx^2 + Gy^2) (ec. 3.3).", gx, gy));
        l.add(new Filtro(nombre + " Gx + Gy (suma)", Combinacion.SUMA,
                "Magnitud simplificada |Gx| + |Gy| (ec. 3.4).", gx, gy));
        l.add(new Filtro(nombre + " Gx | Gy (OR)", Combinacion.OR,
                "OR bit a bit de |Gx| y |Gy|.", gx, gy));
    }

    private static double[][] unos(int alto, int ancho) {
        double[][] m = new double[alto][ancho];
        for (double[] fila : m) {
            java.util.Arrays.fill(fila, 1);
        }
        return m;
    }

    /** A + k (A - promedio 3x3) como un solo kernel. */
    private static Kernel definicion(double k) {
        double[][] m = new double[3][3];
        for (double[] fila : m) {
            java.util.Arrays.fill(fila, -k);
        }
        m[1][1] = 9 + 8 * k;
        return Kernel.conDivisor(m, 9);
    }

    /** Kernel del compás girado giro * 45 grados (giro 0 = el base). */
    private static Kernel compas(int[] anillo, double centro, int giro) {
        double[][] m = new double[3][3];
        m[1][1] = centro;
        for (int p = 0; p < 8; p++) {
            m[ANILLO[p][0]][ANILLO[p][1]] = anillo[(p - giro + 8) % 8];
        }
        return new Kernel(m);
    }

    private static Kernel[] brujula(int[] anillo, double centro) {
        Kernel[] k = new Kernel[8];
        for (int r = 0; r < 8; r++) {
            k[r] = compas(anillo, centro, r);
        }
        return k;
    }
}