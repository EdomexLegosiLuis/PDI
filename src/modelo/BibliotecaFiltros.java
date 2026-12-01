package modelo;

import java.util.ArrayList;
import java.util.List;

import modelo.Filtro.Combinacion;

/**
 * Catálogo de filtros espaciales: pasa bajas y pasa altas.
 *
 * Para agregar un kernel visto en clase solo hay que añadir una línea en
 * pasaBajas() o pasaAltas() (o usar la pestaña de kernel propio).
 *
 * @author sdelaot
 */
public final class BibliotecaFiltros {

    private BibliotecaFiltros() {
    }

    // =====================================================
    //  Pasa bajas (suavizan: la suma de pesos es 1)
    // =====================================================

    public static List<Filtro> pasaBajas() {
        List<Filtro> l = new ArrayList<>();

        l.add(new Filtro("Promedio 3x3", Combinacion.UNICO,
                "Media aritmética de los 9 vecinos. Suaviza parejo, "
                + "reduce ruido y borra detalle fino.",
                Kernel.conDivisor(unos(3, 3), 9)));

        l.add(new Filtro("Promedio 5x5", Combinacion.UNICO,
                "Media de 25 vecinos. Desenfoque más fuerte que el 3x3.",
                Kernel.conDivisor(unos(5, 5), 25)));

        l.add(new Filtro("Promedio 7x7", Combinacion.UNICO,
                "Media de 49 vecinos. Aberración (desenfoque) muy "
                + "marcada; solo quedan las formas grandes.",
                Kernel.conDivisor(unos(7, 7), 49)));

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
                + "una campana gaussiana). Suaviza sin tanto efecto de "
                + "bloques.",
                Kernel.conDivisor(new double[][] {
                    {1, 2, 1}, {2, 4, 2}, {1, 2, 1}}, 16)));

        l.add(new Filtro("Gaussiano 5x5 (binomial)", Combinacion.UNICO,
                "Gaussiano de 5x5 con coeficientes binomiales "
                + "(1 4 6 4 1). Desenfoque suave y fuerte.",
                Kernel.conDivisor(new double[][] {
                    {1, 4, 6, 4, 1},
                    {4, 16, 24, 16, 4},
                    {6, 24, 36, 24, 6},
                    {4, 16, 24, 16, 4},
                    {1, 4, 6, 4, 1}}, 256)));
        return l;
    }

    // =====================================================
    //  Pasa altas (la suma de pesos es 0, o 1 si "realzan")
    // =====================================================

    public static List<Filtro> pasaAltas() {
        List<Filtro> l = new ArrayList<>();

        // ---- Laplacianos (segunda derivada) ----
        l.add(new Filtro("Laplaciano 4 vecinos", Combinacion.UNICO,
                "Segunda derivada con 4 vecinos. Marca bordes en todas "
                + "las direcciones; las zonas planas quedan en 0.",
                new Kernel(new double[][] {
                    {0, -1, 0}, {-1, 4, -1}, {0, -1, 0}})));

        l.add(new Filtro("Laplaciano 8 vecinos", Combinacion.UNICO,
                "Segunda derivada con 8 vecinos (incluye diagonales). "
                + "Más sensible, también al ruido.",
                new Kernel(new double[][] {
                    {-1, -1, -1}, {-1, 8, -1}, {-1, -1, -1}})));

        l.add(new Filtro("Laplaciano de Gauss 5x5 (LoG)", Combinacion.UNICO,
                "Suaviza y deriva a la vez; detecta bordes con menos "
                + "ruido que el Laplaciano simple.",
                new Kernel(new double[][] {
                    {0, 0, -1, 0, 0},
                    {0, -1, -2, -1, 0},
                    {-1, -2, 16, -2, -1},
                    {0, -1, -2, -1, 0},
                    {0, 0, -1, 0, 0}})));

        // ---- Realce (pasa altas que conserva la imagen: suma = 1) ----
        l.add(new Filtro("Realce H1 (centro 5, cruz)", Combinacion.UNICO,
                "Imagen original + Laplaciano de 4 vecinos. Afila "
                + "detalles y bordes conservando la imagen.",
                new Kernel(new double[][] {
                    {0, -1, 0}, {-1, 5, -1}, {0, -1, 0}})));

        l.add(new Filtro("Realce H2 (centro 9)", Combinacion.UNICO,
                "Imagen original + Laplaciano de 8 vecinos. Realce "
                + "más fuerte que H1.",
                new Kernel(new double[][] {
                    {-1, -1, -1}, {-1, 9, -1}, {-1, -1, -1}})));

        l.add(new Filtro("Realce H3 (1 -2 1)", Combinacion.UNICO,
                "Realce con pesos 1 y -2 que enfatiza más las "
                + "diagonales.",
                new Kernel(new double[][] {
                    {1, -2, 1}, {-2, 5, -2}, {1, -2, 1}})));

        l.add(new Filtro("High-boost (A = 2)", Combinacion.UNICO,
                "Alta potencia: A * original - pasa bajas, con A = 2. "
                + "Realza bordes sin perder el brillo general.",
                Kernel.conDivisor(new double[][] {
                    {-1, -1, -1}, {-1, 17, -1}, {-1, -1, -1}}, 9)));

        // ---- Gradientes (primera derivada) ----
        Kernel sobelX = new Kernel(new double[][] {
            {-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}});
        Kernel sobelY = new Kernel(new double[][] {
            {-1, -2, -1}, {0, 0, 0}, {1, 2, 1}});
        l.add(new Filtro("Sobel Gx (bordes verticales)", Combinacion.UNICO,
                "Derivada horizontal: resalta los bordes verticales.",
                sobelX));
        l.add(new Filtro("Sobel Gy (bordes horizontales)", Combinacion.UNICO,
                "Derivada vertical: resalta los bordes horizontales.",
                sobelY));
        l.add(new Filtro("Sobel |G|", Combinacion.MAGNITUD,
                "Magnitud del gradiente con Sobel: bordes en todas "
                + "direcciones, con suavizado integrado (pesos 1 2 1).",
                sobelX, sobelY));

        Kernel prewittX = new Kernel(new double[][] {
            {-1, 0, 1}, {-1, 0, 1}, {-1, 0, 1}});
        Kernel prewittY = new Kernel(new double[][] {
            {-1, -1, -1}, {0, 0, 0}, {1, 1, 1}});
        l.add(new Filtro("Prewitt Gx (bordes verticales)", Combinacion.UNICO,
                "Derivada horizontal con pesos iguales.", prewittX));
        l.add(new Filtro("Prewitt Gy (bordes horizontales)",
                Combinacion.UNICO,
                "Derivada vertical con pesos iguales.", prewittY));
        l.add(new Filtro("Prewitt |G|", Combinacion.MAGNITUD,
                "Magnitud del gradiente con Prewitt. Parecido a Sobel, "
                + "un poco menos suave.", prewittX, prewittY));

        Kernel roberts1 = new Kernel(new double[][] {{1, 0}, {0, -1}});
        Kernel roberts2 = new Kernel(new double[][] {{0, 1}, {-1, 0}});
        l.add(new Filtro("Roberts G1 (diagonal)", Combinacion.UNICO,
                "Kernel 2x2: diferencia en una diagonal.", roberts1));
        l.add(new Filtro("Roberts G2 (diagonal)", Combinacion.UNICO,
                "Kernel 2x2: diferencia en la otra diagonal.", roberts2));
        l.add(new Filtro("Roberts |G|", Combinacion.MAGNITUD,
                "Magnitud con la cruz de Roberts: bordes finos, muy "
                + "sensible al ruido.", roberts1, roberts2));

        // ---- Compás de Kirsch (8 direcciones) ----
        Kernel[] kirsch = new Kernel[8];
        for (int r = 0; r < 8; r++) {
            kirsch[r] = kirsch(r);
        }
        l.add(new Filtro("Kirsch (máximo de 8 direcciones)",
                Combinacion.MAXIMO,
                "Compás de Kirsch: el mismo kernel girado 45 grados "
                + "(N, NE, E, SE, S, SO, O, NO). Se toma la respuesta "
                + "máxima: detecta bordes en cualquier orientación.",
                kirsch));
        return l;
    }

    // ---------- apoyo ----------

    private static double[][] unos(int alto, int ancho) {
        double[][] m = new double[alto][ancho];
        for (double[] fila : m) {
            java.util.Arrays.fill(fila, 1);
        }
        return m;
    }

    /**
     * Kernel de Kirsch girado r * 45 grados (r = 0 es el norte).
     * El anillo exterior, en orden TL, T, TR, R, BR, B, BL, L, lleva
     * 5 5 5 -3 -3 -3 -3 -3 y se desplaza r posiciones; el centro es 0.
     */
    private static Kernel kirsch(int giro) {
        int[] base = {5, 5, 5, -3, -3, -3, -3, -3};
        int[][] posicion = {
            {0, 0}, {0, 1}, {0, 2}, {1, 2}, {2, 2}, {2, 1}, {2, 0}, {1, 0}};
        double[][] m = new double[3][3];
        for (int p = 0; p < 8; p++) {
            m[posicion[p][0]][posicion[p][1]] = base[(p - giro + 8) % 8];
        }
        return new Kernel(m);
    }
}
