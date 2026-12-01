package modelo;

import java.util.function.IntUnaryOperator;

/**
 * Modificación del histograma de un canal de 8 bits (matriz [alto][ancho]
 * con valores 0..255). Todas las operaciones devuelven una matriz nueva.
 *
 *   desplazar:           g' = g + d                      (recorta a 0..255)
 *   ajustarContraste:    g' = media + k (g - media)      (recorta a 0..255)
 *   tablaIgualacion:     g' = round(255 * D(g))
 *   tablaCorrespondencia: g' = menor j con D_ref(j) >= D_origen(g)
 *
 * donde D es la densidad de probabilidad acumulativa:
 *   D(i) = p(0) + p(1) + ... + p(i),   p(i) = h(i) / N
 *
 * Las dos últimas no transforman pixel por pixel con una fórmula directa,
 * sino que construyen una TABLA de 256 entradas (nivel viejo -> nivel
 * nuevo) que luego se aplica con aplicarTabla().
 *
 * @author sdelaot
 */
public class ModificadorHistograma {

    /** Suma d a todos los niveles (d > 0 derecha, d < 0 izquierda). */
    public int[][] desplazar(int[][] canal, int desplazamiento) {
        return aplicar(canal, v -> limitar(v + desplazamiento));
    }

    /**
     * Expansión (factor > 1) o contracción (factor < 1) alrededor de la
     * media: la media se conserva y la varianza se multiplica por factor^2
     * (si no hay recorte en 0 o 255).
     */
    public int[][] ajustarContraste(int[][] canal, double factor) {
        final double media = media(canal);
        return aplicar(canal, v -> limitar(
                (int) Math.round(media + factor * (v - media))));
    }

    /**
     * Tabla de igualación: nivel i -> round((L-1) * D(i)), con L = 256.
     *
     * @param acumulada D(i), vector de 256 valores en 0..1
     */
    public int[] tablaIgualacion(double[] acumulada) {
        int n = acumulada.length;
        int[] tabla = new int[n];
        for (int i = 0; i < n; i++) {
            tabla[i] = limitar((int) Math.round((n - 1) * acumulada[i]));
        }
        return tabla;
    }

    /**
     * Tabla de correspondencia (especificación del histograma): cada nivel
     * i de la imagen de origen se manda al menor nivel j de la imagen de
     * referencia cuya acumulada alcanza a la de i:
     *
     *      j = min { j : D_ref(j) >= D_origen(i) }
     *
     * Así la imagen resultante toma (aproximadamente) el histograma de la
     * referencia.
     */
    public int[] tablaCorrespondencia(double[] dOrigen, double[] dReferencia) {
        int n = dOrigen.length;
        int[] tabla = new int[n];
        int j = 0;
        for (int i = 0; i < n; i++) {
            // dOrigen no decrece, así que j tampoco: un solo recorrido
            while (j < n - 1 && dReferencia[j] < dOrigen[i] - 1e-9) {
                j++;
            }
            tabla[i] = j;
        }
        return tabla;
    }

    /** Cambia cada nivel v por tabla[v]. */
    public int[][] aplicarTabla(int[][] canal, int[] tabla) {
        return aplicar(canal, v -> tabla[v]);
    }

    // ---------- apoyo ----------

    private int[][] aplicar(int[][] canal, IntUnaryOperator operacion) {
        int alto = canal.length;
        int ancho = canal[0].length;
        int[][] resultado = new int[alto][ancho];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                resultado[y][x] = operacion.applyAsInt(canal[y][x]);
            }
        }
        return resultado;
    }

    private double media(int[][] canal) {
        long suma = 0;
        long cuenta = 0;
        for (int[] fila : canal) {
            for (int v : fila) {
                suma += v;
                cuenta++;
            }
        }
        return cuenta == 0 ? 0 : (double) suma / cuenta;
    }

    private int limitar(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
