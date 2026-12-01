package modelo;

/**
 * Convolución discreta 2D sobre una matriz de valores (un canal).
 *
 * DEFINICIÓN:
 *
 *      g(x, y) = SUMA_i SUMA_j  h(i, j) * f(x - i, y - j)
 *
 * f = imagen, h = kernel, g = resultado. En el cálculo práctico esto
 * equivale a girar el kernel 180 grados y deslizarlo sobre la imagen,
 * multiplicando y sumando (correlación con el kernel girado). Si se pide
 * "correlación" simplemente no se gira el kernel.
 *
 * ANCLA: el centro del kernel es la posición (alto/2, ancho/2) con
 * división entera. En kernels de tamaño par (Roberts 2x2) queda abajo y a
 * la derecha del centro geométrico.
 *
 * BORDES: para calcular los pixeles de la orilla se rellena la imagen
 * (una sola vez) con:
 *   CEROS:    valor 0 (la orilla se oscurece)
 *   REPLICAR: se repite el pixel de la orilla
 *   ESPEJO:   se refleja la imagen hacia afuera
 *
 * El resultado es float y NO se recorta: puede tener negativos o pasar de
 * 255 (por ejemplo en los pasa altas). El recorte lo decide quien lo
 * muestre (ver FiltradorImagen).
 *
 * @author sdelaot
 */
public class Convolucionador {

    /** Qué hacer con los pixeles que quedan fuera de la imagen. */
    public enum Borde {
        CEROS("Ceros (relleno con 0)"),
        REPLICAR("Replicar el borde"),
        ESPEJO("Reflejar (espejo)");

        private final String nombre;

        Borde(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    /**
     * Convoluciona un canal con un kernel.
     *
     * @param f canal [alto][ancho]
     * @param voltear true = convolución (kernel girado 180), false =
     *        correlación
     * @return matriz [alto][ancho] sin recortar
     */
    public float[][] convolucionar(float[][] f, Kernel kernel, Borde borde,
            boolean voltear) {
        int alto = f.length;
        int ancho = f[0].length;
        int kh = kernel.getAlto();
        int kw = kernel.getAncho();
        int ay = kh / 2;
        int ax = kw / 2;

        // pesos en el orden en que se multiplican
        double[][] w = new double[kh][kw];
        for (int m = 0; m < kh; m++) {
            for (int n = 0; n < kw; n++) {
                w[m][n] = voltear
                        ? kernel.getPeso(kh - 1 - m, kw - 1 - n)
                        : kernel.getPeso(m, n);
            }
        }

        // imagen con el borde añadido: p[y + ay][x + ax] = f[y][x]
        float[][] p = rellenar(f, borde, ay, ax, kh - 1 - ay, kw - 1 - ax);

        float[][] g = new float[alto][ancho];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                double suma = 0;
                for (int m = 0; m < kh; m++) {
                    float[] fila = p[y + m];
                    double[] wm = w[m];
                    for (int n = 0; n < kw; n++) {
                        suma += wm[n] * fila[x + n];
                    }
                }
                g[y][x] = (float) suma;
            }
        }
        return g;
    }

    /**
     * Aplica un filtro (uno o varios kernels) a un canal.
     */
    public float[][] aplicar(float[][] f, Filtro filtro, Borde borde,
            boolean voltear) {
        java.util.List<Kernel> kernels = filtro.getKernels();
        float[][] resultado = convolucionar(f, kernels.get(0), borde, voltear);
        if (filtro.getCombinacion() == Filtro.Combinacion.UNICO) {
            return resultado;
        }

        int alto = f.length;
        int ancho = f[0].length;
        boolean magnitud =
                filtro.getCombinacion() == Filtro.Combinacion.MAGNITUD;
        // acumulador: suma de cuadrados (magnitud) o máximo de |Gk|
        float[][] acumulado = new float[alto][ancho];
        for (int k = 0; k < kernels.size(); k++) {
            float[][] gk = (k == 0) ? resultado
                    : convolucionar(f, kernels.get(k), borde, voltear);
            for (int y = 0; y < alto; y++) {
                for (int x = 0; x < ancho; x++) {
                    float v = gk[y][x];
                    if (magnitud) {
                        acumulado[y][x] += v * v;
                    } else {
                        acumulado[y][x] = Math.max(acumulado[y][x],
                                Math.abs(v));
                    }
                }
            }
        }
        if (magnitud) {
            for (int y = 0; y < alto; y++) {
                for (int x = 0; x < ancho; x++) {
                    acumulado[y][x] = (float) Math.sqrt(acumulado[y][x]);
                }
            }
        }
        return acumulado;
    }

    // ---------- bordes ----------

    private float[][] rellenar(float[][] f, Borde borde, int arriba,
            int izquierda, int abajo, int derecha) {
        int alto = f.length;
        int ancho = f[0].length;
        float[][] p = new float[alto + arriba + abajo]
                [ancho + izquierda + derecha];
        for (int y = 0; y < p.length; y++) {
            int ys = y - arriba;
            for (int x = 0; x < p[y].length; x++) {
                p[y][x] = muestra(f, ys, x - izquierda, borde);
            }
        }
        return p;
    }

    private float muestra(float[][] f, int y, int x, Borde borde) {
        int alto = f.length;
        int ancho = f[0].length;
        if (y >= 0 && y < alto && x >= 0 && x < ancho) {
            return f[y][x];
        }
        switch (borde) {
            case CEROS:
                return 0f;
            case REPLICAR:
                return f[limitar(y, alto)][limitar(x, ancho)];
            default:
                return f[reflejar(y, alto)][reflejar(x, ancho)];
        }
    }

    private int limitar(int i, int n) {
        return Math.max(0, Math.min(n - 1, i));
    }

    private int reflejar(int i, int n) {
        if (n == 1) {
            return 0;
        }
        while (i < 0 || i >= n) {
            if (i < 0) {
                i = -i - 1;
            }
            if (i >= n) {
                i = 2 * n - i - 1;
            }
        }
        return i;
    }
}
