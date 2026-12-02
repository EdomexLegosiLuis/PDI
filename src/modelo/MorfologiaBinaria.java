package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Morfología matemática sobre imágenes binarias (int[alto][ancho] con
 * 0 = fondo y 255 = objeto). Todos los métodos devuelven una matriz nueva.
 *
 *   erosión:    A (-) B = { z | B_z contenido en A }                (4.18)
 *   dilatación: A (+) B = { z | reflexión(B)_z intersecta A }       (4.16)
 *   apertura:   (A (-) B) (+) B       elimina ruido de SAL          (4.20)
 *   clausura:   (A (+) B) (-) B       elimina ruido de PIMIENTA     (4.21)
 *   contorno interno:  A - (A (-) B)                                (4.26)
 *   contorno externo:  (A (+) B) - A
 *   gradiente:         (A (+) B) - (A (-) B)
 *
 * Bordes: los píxeles fuera de la imagen simplemente no se consideran
 * (en la erosión no erosionan y en la dilatación no aportan).
 *
 * Esqueletos:
 *   - morfológico (Lantuéjoul, ec. 4.24 y 4.25):
 *       S(A) = U_k { (A (-) kB) - [(A (-) kB) o B] }
 *   - Zhang-Suen (adelgazamiento iterativo, produce esqueleto conexo).
 *
 * @author sdelaot
 */
public class MorfologiaBinaria {

    public static final int NEGRO = 0;
    public static final int BLANCO = 255;

    // =====================================================
    //  Operaciones básicas
    // =====================================================

    public int[][] erosionar(int[][] a, boolean[][] se) {
        int h = a.length;
        int w = a[0].length;
        int ry = se.length / 2;
        int rx = se[0].length / 2;
        int[][] r = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean cabe = true;
                externo:
                for (int m = 0; m < se.length; m++) {
                    for (int n = 0; n < se[m].length; n++) {
                        if (!se[m][n]) {
                            continue;
                        }
                        int yy = y + m - ry;
                        int xx = x + n - rx;
                        if (yy >= 0 && yy < h && xx >= 0 && xx < w
                                && a[yy][xx] == NEGRO) {
                            cabe = false;
                            break externo;
                        }
                    }
                }
                r[y][x] = cabe ? BLANCO : NEGRO;
            }
        }
        return r;
    }

    public int[][] dilatar(int[][] a, boolean[][] se) {
        int h = a.length;
        int w = a[0].length;
        int ry = se.length / 2;
        int rx = se[0].length / 2;
        int[][] r = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean toca = false;
                externo:
                for (int m = 0; m < se.length; m++) {
                    for (int n = 0; n < se[m].length; n++) {
                        if (!se[m][n]) {
                            continue;
                        }
                        // se usa la reflexión del ES (signo contrario)
                        int yy = y - (m - ry);
                        int xx = x - (n - rx);
                        if (yy >= 0 && yy < h && xx >= 0 && xx < w
                                && a[yy][xx] == BLANCO) {
                            toca = true;
                            break externo;
                        }
                    }
                }
                r[y][x] = toca ? BLANCO : NEGRO;
            }
        }
        return r;
    }

    public int[][] abrir(int[][] a, boolean[][] se) {
        return dilatar(erosionar(a, se), se);
    }

    public int[][] cerrar(int[][] a, boolean[][] se) {
        return erosionar(dilatar(a, se), se);
    }

    // =====================================================
    //  Contornos
    // =====================================================

    public int[][] contornoInterno(int[][] a, boolean[][] se) {
        return restar(a, erosionar(a, se));
    }

    public int[][] contornoExterno(int[][] a, boolean[][] se) {
        return restar(dilatar(a, se), a);
    }

    public int[][] gradiente(int[][] a, boolean[][] se) {
        return restar(dilatar(a, se), erosionar(a, se));
    }

    /** A - B: blanco donde A es blanco y B es negro. */
    public int[][] restar(int[][] a, int[][] b) {
        int h = a.length;
        int w = a[0].length;
        int[][] r = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                r[y][x] = (a[y][x] == BLANCO && b[y][x] == NEGRO)
                        ? BLANCO : NEGRO;
            }
        }
        return r;
    }

    // =====================================================
    //  Esqueletizado
    // =====================================================

    /** Esqueleto morfológico (Lantuéjoul): unión de erosiones menos aperturas. */
    public int[][] esqueletoMorfologico(int[][] a, boolean[][] se) {
        int h = a.length;
        int w = a[0].length;
        int[][] esqueleto = new int[h][w];
        int[][] e = copiar(a);
        int maximo = Math.max(h, w);
        for (int k = 0; k < maximo && hayBlancos(e); k++) {
            int[][] apertura = abrir(e, se);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    if (e[y][x] == BLANCO && apertura[y][x] == NEGRO) {
                        esqueleto[y][x] = BLANCO;
                    }
                }
            }
            int[][] siguiente = erosionar(e, se);
            if (iguales(siguiente, e)) {
                break;              // ya no cambia (evita ciclo infinito)
            }
            e = siguiente;
        }
        return esqueleto;
    }

    /** Adelgazamiento de Zhang-Suen: esqueleto de 1 píxel y conexo. */
    public int[][] esqueletoZhangSuen(int[][] a) {
        int h = a.length;
        int w = a[0].length;
        boolean[][] p = new boolean[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                p[y][x] = a[y][x] == BLANCO;
            }
        }
        boolean cambio = true;
        while (cambio) {
            cambio = false;
            for (int paso = 0; paso < 2; paso++) {
                List<int[]> borrar = new ArrayList<>();
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        if (p[y][x] && puedeBorrarse(p, y, x, paso)) {
                            borrar.add(new int[] {y, x});
                        }
                    }
                }
                for (int[] q : borrar) {
                    p[q[0]][q[1]] = false;
                }
                if (!borrar.isEmpty()) {
                    cambio = true;
                }
            }
        }
        int[][] r = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                r[y][x] = p[y][x] ? BLANCO : NEGRO;
            }
        }
        return r;
    }

    private boolean puedeBorrarse(boolean[][] p, int y, int x, int paso) {
        // P2..P9 en sentido horario empezando por el norte
        boolean[] v = {
            get(p, y - 1, x), get(p, y - 1, x + 1), get(p, y, x + 1),
            get(p, y + 1, x + 1), get(p, y + 1, x), get(p, y + 1, x - 1),
            get(p, y, x - 1), get(p, y - 1, x - 1)
        };
        int b = 0;
        int transiciones = 0;
        for (int i = 0; i < 8; i++) {
            if (v[i]) {
                b++;
            }
            if (!v[i] && v[(i + 1) % 8]) {
                transiciones++;
            }
        }
        if (b < 2 || b > 6 || transiciones != 1) {
            return false;
        }
        boolean p2 = v[0];
        boolean p4 = v[2];
        boolean p6 = v[4];
        boolean p8 = v[6];
        if (paso == 0) {
            return !(p2 && p4 && p6) && !(p4 && p6 && p8);
        }
        return !(p2 && p4 && p8) && !(p2 && p6 && p8);
    }

    private boolean get(boolean[][] p, int y, int x) {
        return y >= 0 && y < p.length && x >= 0 && x < p[0].length && p[y][x];
    }

    // =====================================================
    //  Apoyo
    // =====================================================

    /** Fracción de píxeles blancos (0..1). */
    public double fraccionBlanca(int[][] a) {
        long n = 0;
        for (int[] fila : a) {
            for (int v : fila) {
                if (v == BLANCO) {
                    n++;
                }
            }
        }
        return (double) n / ((long) a.length * a[0].length);
    }

    private boolean hayBlancos(int[][] a) {
        for (int[] fila : a) {
            for (int v : fila) {
                if (v == BLANCO) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean iguales(int[][] a, int[][] b) {
        for (int y = 0; y < a.length; y++) {
            for (int x = 0; x < a[0].length; x++) {
                if (a[y][x] != b[y][x]) {
                    return false;
                }
            }
        }
        return true;
    }

    private int[][] copiar(int[][] a) {
        int[][] r = new int[a.length][];
        for (int y = 0; y < a.length; y++) {
            r[y] = a[y].clone();
        }
        return r;
    }
}
