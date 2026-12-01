package modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Máscara (kernel) de convolución: una matriz de pesos y un factor que
 * multiplica a todos (por ejemplo 1/9 en el promedio 3x3).
 *
 * El peso real de la posición (i, j) es pesos[i][j] * factor.
 *
 * @author sdelaot
 */
public class Kernel {

    private final double[][] pesos;
    private final double factor;

    public Kernel(double[][] pesos, double factor) {
        this.pesos = new double[pesos.length][];
        for (int i = 0; i < pesos.length; i++) {
            this.pesos[i] = pesos[i].clone();
        }
        this.factor = factor;
    }

    public Kernel(double[][] pesos) {
        this(pesos, 1.0);
    }

    /** Kernel cuyo factor es 1/divisor (como "1/9 de unos"). */
    public static Kernel conDivisor(double[][] pesos, double divisor) {
        return new Kernel(pesos, 1.0 / divisor);
    }

    /**
     * Lee un kernel escrito como texto: una fila por línea y los valores
     * separados por espacios, comas o punto y coma.
     *
     * @throws IllegalArgumentException si el texto no es una matriz
     *         rectangular de números o el divisor es 0
     */
    public static Kernel desdeTexto(String texto, double divisor) {
        if (divisor == 0 || Double.isNaN(divisor)
                || Double.isInfinite(divisor)) {
            throw new IllegalArgumentException(
                    "El divisor debe ser un número distinto de 0.");
        }
        List<double[]> filas = new ArrayList<>();
        for (String linea : texto.split("\\R")) {
            String t = linea.trim();
            if (t.isEmpty()) {
                continue;
            }
            String[] partes = t.split("[\\s,;]+");
            double[] fila = new double[partes.length];
            for (int i = 0; i < partes.length; i++) {
                try {
                    fila[i] = Double.parseDouble(partes[i]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Valor no válido en el kernel: \""
                            + partes[i] + "\"");
                }
            }
            filas.add(fila);
        }
        if (filas.isEmpty()) {
            throw new IllegalArgumentException(
                    "Escribe al menos una fila del kernel.");
        }
        int ancho = filas.get(0).length;
        for (double[] fila : filas) {
            if (fila.length != ancho) {
                throw new IllegalArgumentException("Todas las filas del "
                        + "kernel deben tener el mismo número de columnas.");
            }
        }
        return conDivisor(filas.toArray(new double[0][]), divisor);
    }

    public int getAlto() {
        return pesos.length;
    }

    public int getAncho() {
        return pesos[0].length;
    }

    /** Peso real (ya multiplicado por el factor). */
    public double getPeso(int fila, int columna) {
        return pesos[fila][columna] * factor;
    }

    /** Suma de todos los pesos reales (1 en pasa bajas, 0 en detectores). */
    public double getSuma() {
        double suma = 0;
        for (double[] fila : pesos) {
            for (double v : fila) {
                suma += v;
            }
        }
        return suma * factor;
    }

    /** Texto para mostrar el kernel en un JTextArea (fuente monoespaciada). */
    public String aTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("Factor: ").append(textoFactor()).append('\n');
        for (double[] fila : pesos) {
            for (double v : fila) {
                sb.append(String.format("%7s", formatear(v)));
            }
            sb.append('\n');
        }
        sb.append(String.format(Locale.US, "Suma de pesos: %.3f%n",
                getSuma()));
        return sb.toString();
    }

    private String textoFactor() {
        if (Math.abs(factor - 1) < 1e-12) {
            return "1";
        }
        double inverso = 1 / factor;
        if (Math.abs(inverso - Math.rint(inverso)) < 1e-9) {
            return "1/" + (long) Math.rint(inverso);
        }
        return String.format(Locale.US, "%.4f", factor);
    }

    private String formatear(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-9) {
            return Long.toString((long) Math.rint(v));
        }
        return String.format(Locale.US, "%.2f", v);
    }
}
