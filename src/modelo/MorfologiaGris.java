package modelo;

/**
 * Morfología de lattices sobre imágenes en niveles de gris
 * (int[alto][ancho], valores 0..255). Todos los métodos devuelven una
 * matriz nueva.
 *
 * El elemento estructurante (ES) se da como máscara (boolean[][]) más una
 * matriz de alturas b(y) (int[][]): con alturas en 0 el ES es PLANO.
 *
 *   dilatación: (f (+) b)(x) = max_y { f(x - y) + b(y) }     (4.40, 4.41)
 *   erosión:    (f (-) b)(x) = min_y { f(x + y) - b(y) }     (4.42, 4.43)
 *   apertura:   erosión y luego dilatación                   (4.44)
 *   cierre:     dilatación y luego erosión                   (4.45)
 *   suavizado:  cierre(apertura(f))
 *   gradiente:  dilatación - erosión                         (4.46)
 *   Top-Hat:    f - apertura(f)                              (4.47)
 *   Bot-Hat:    cierre(f) - f
 *
 * Bordes: los píxeles fuera de la imagen no se consideran. Los resultados
 * se recortan a 0..255.
 *
 * @author sdelaot
 */
public class MorfologiaGris {

    public int[][] dilatar(int[][] f, boolean[][] mascara, int[][] alturas) {
        int h = f.length;
        int w = f[0].length;
        int ry = mascara.length / 2;
        int rx = mascara[0].length / 2;
        int[][] r = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int mayor = Integer.MIN_VALUE;
                for (int m = 0; m < mascara.length; m++) {
                    for (int n = 0; n < mascara[m].length; n++) {
                        if (!mascara[m][n]) {
                            continue;
                        }
                        int yy = y - (m - ry);
                        int xx = x - (n - rx);
                        if (yy >= 0 && yy < h && xx >= 0 && xx < w) {
                            mayor = Math.max(mayor,
                                    f[yy][xx] + alturas[m][n]);
                        }
                    }
                }
                r[y][x] = limitar(mayor);
            }
        }
        return r;
    }

    public int[][] erosionar(int[][] f, boolean[][] mascara, int[][] alturas) {
        int h = f.length;
        int w = f[0].length;
        int ry = mascara.length / 2;
        int rx = mascara[0].length / 2;
        int[][] r = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int menor = Integer.MAX_VALUE;
                for (int m = 0; m < mascara.length; m++) {
                    for (int n = 0; n < mascara[m].length; n++) {
                        if (!mascara[m][n]) {
                            continue;
                        }
                        int yy = y + (m - ry);
                        int xx = x + (n - rx);
                        if (yy >= 0 && yy < h && xx >= 0 && xx < w) {
                            menor = Math.min(menor,
                                    f[yy][xx] - alturas[m][n]);
                        }
                    }
                }
                r[y][x] = limitar(menor);
            }
        }
        return r;
    }

    public int[][] abrir(int[][] f, boolean[][] mascara, int[][] alturas) {
        return dilatar(erosionar(f, mascara, alturas), mascara, alturas);
    }

    public int[][] cerrar(int[][] f, boolean[][] mascara, int[][] alturas) {
        return erosionar(dilatar(f, mascara, alturas), mascara, alturas);
    }

    public int[][] suavizado(int[][] f, boolean[][] mascara, int[][] alturas) {
        return cerrar(abrir(f, mascara, alturas), mascara, alturas);
    }

    public int[][] gradiente(int[][] f, boolean[][] mascara, int[][] alturas) {
        return restar(dilatar(f, mascara, alturas),
                erosionar(f, mascara, alturas));
    }

    public int[][] topHat(int[][] f, boolean[][] mascara, int[][] alturas) {
        return restar(f, abrir(f, mascara, alturas));
    }

    public int[][] botHat(int[][] f, boolean[][] mascara, int[][] alturas) {
        return restar(cerrar(f, mascara, alturas), f);
    }

    /** Alturas de un ES plano: todo ceros. */
    public int[][] alturasPlano(boolean[][] mascara) {
        return new int[mascara.length][mascara[0].length];
    }

    /**
     * Alturas de un ES NO plano piramidal: paso * (r - distancia al centro,
     * con distancia de tablero de ajedrez), solo donde la máscara es true.
     * El centro es el punto más alto.
     */
    public int[][] alturasPiramide(boolean[][] mascara, int paso) {
        int ry = mascara.length / 2;
        int rx = mascara[0].length / 2;
        int r = Math.max(ry, rx);
        int[][] a = new int[mascara.length][mascara[0].length];
        for (int m = 0; m < a.length; m++) {
            for (int n = 0; n < a[m].length; n++) {
                if (mascara[m][n]) {
                    int d = Math.max(Math.abs(m - ry), Math.abs(n - rx));
                    a[m][n] = paso * (r - d);
                }
            }
        }
        return a;
    }

    /** Estira el rango real (mín a máx) a 0..255 para poder verlo. */
    public int[][] normalizar(int[][] f) {
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (int[] fila : f) {
            for (int v : fila) {
                min = Math.min(min, v);
                max = Math.max(max, v);
            }
        }
        int[][] r = new int[f.length][f[0].length];
        if (max == min) {
            return r;
        }
        for (int y = 0; y < f.length; y++) {
            for (int x = 0; x < f[0].length; x++) {
                r[y][x] = (int) Math.round(
                        (f[y][x] - min) * 255.0 / (max - min));
            }
        }
        return r;
    }

    /** a - b recortado a 0..255. */
    public int[][] restar(int[][] a, int[][] b) {
        int[][] r = new int[a.length][a[0].length];
        for (int y = 0; y < a.length; y++) {
            for (int x = 0; x < a[0].length; x++) {
                r[y][x] = limitar(a[y][x] - b[y][x]);
            }
        }
        return r;
    }

    private int limitar(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
