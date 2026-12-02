package modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Filtros no lineales del tema 3.4 sobre una imagen en niveles de gris
 * (int[alto][ancho], 0..255).
 *
 * Ventana: cuadrada de tamano x tamano, o en cruz (solo la fila y la
 * columna del centro). Fuera de la imagen se toma la imagen como
 * periódica, tal como indica el apunte 3.4.
 *
 * @author sdelaot
 */
public class FiltradorNoLineal {

    /** Forma de la ventana (ver fig. 3.22 de los apuntes). */
    public enum Forma {
        CUADRADA("Cuadrada"),
        CRUZ("Cruz");

        private final String nombre;

        Forma(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    /** Valor mínimo que se usa en lugar de 0 en los filtros con potencias. */
    private static final double EPS = 1e-6;

    /**
     * @param tamano lado de la ventana (se vuelve impar si no lo es)
     * @param alfaP  P del alfa-trimmed: se descartan P/2 por cada extremo
     * @param contraP P del contra armónico
     */
    public int[][] filtrar(int[][] f, TipoFiltroNoLineal tipo, int tamano,
            Forma forma, int alfaP, double contraP) {
        int alto = f.length;
        int ancho = f[0].length;
        if (tamano % 2 == 0) {
            tamano++;
        }
        int radio = tamano / 2;

        List<int[]> lista = new ArrayList<>();
        for (int j = -radio; j <= radio; j++) {
            for (int i = -radio; i <= radio; i++) {
                if (forma == Forma.CUADRADA || i == 0 || j == 0) {
                    lista.add(new int[] {i, j});
                }
            }
        }
        int n = lista.size();
        int[] dx = new int[n];
        int[] dy = new int[n];
        for (int k = 0; k < n; k++) {
            dx[k] = lista.get(k)[0];
            dy[k] = lista.get(k)[1];
        }

        double[] w = new double[n];
        int[][] g = new int[alto][ancho];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                for (int k = 0; k < n; k++) {
                    w[k] = f[Math.floorMod(y + dy[k], alto)]
                            [Math.floorMod(x + dx[k], ancho)];
                }
                double v = valor(tipo, w, n, f[y][x], alfaP, contraP);
                g[y][x] = (int) Math.max(0, Math.min(255, Math.round(v)));
            }
        }
        return g;
    }

    private double valor(TipoFiltroNoLineal tipo, double[] w, int n,
            double centro, int alfaP, double contraP) {
        switch (tipo) {
            case ALFA_TRIMMED: {
                Arrays.sort(w, 0, n);
                int d = Math.min(alfaP / 2, (n - 1) / 2);
                double suma = 0;
                for (int i = d; i < n - d; i++) {
                    suma += w[i];
                }
                return suma / (n - 2 * d);
            }
            case MAXIMO:
                return maximo(w, n);
            case MINIMO:
                return minimo(w, n);
            case PUNTO_MEDIO:
                return (minimo(w, n) + maximo(w, n)) / 2.0;
            case ARMONICO: {
                double suma = 0;
                for (int i = 0; i < n; i++) {
                    if (w[i] == 0) {
                        return 0;
                    }
                    suma += 1.0 / w[i];
                }
                return n / suma;
            }
            case CONTRAARMONICO: {
                double num = 0;
                double den = 0;
                for (int i = 0; i < n; i++) {
                    double v = Math.max(w[i], EPS);
                    den += Math.pow(v, contraP);
                    num += Math.pow(v, contraP + 1);
                }
                return num / den;
            }
            case GEOMETRICO: {
                double suma = 0;
                for (int i = 0; i < n; i++) {
                    if (w[i] == 0) {
                        return 0;
                    }
                    suma += Math.log(w[i]);
                }
                return Math.exp(suma / n);
            }
            case MEDIA: {
                double suma = 0;
                for (int i = 0; i < n; i++) {
                    suma += w[i];
                }
                return suma / n;
            }
            case MEDIANA:
                Arrays.sort(w, 0, n);
                return w[n / 2];
            case MAXIMO_MINIMO: {
                double mx = maximo(w, n);
                double mn = minimo(w, n);
                return (mx - centro < centro - mn) ? mx : mn;
            }
            default:
                throw new IllegalArgumentException("Filtro: " + tipo);
        }
    }

    private double maximo(double[] w, int n) {
        double m = w[0];
        for (int i = 1; i < n; i++) {
            m = Math.max(m, w[i]);
        }
        return m;
    }

    private double minimo(double[] w, int n) {
        double m = w[0];
        for (int i = 1; i < n; i++) {
            m = Math.min(m, w[i]);
        }
        return m;
    }
}
