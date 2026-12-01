package modelo;

/**
 * Calcula la probabilidad de aparición de cada nivel:
 *
 *      p(i) = h(i) / N      con N = ancho * alto
 *
 * Es el histograma normalizado: todos los p(i) suman 1.
 *
 * @author sdelaot
 */
public class CalculadorProbabilidad {

    public double[] calcular(int[] histograma) {
        long total = 0;
        for (int h : histograma) {
            total += h;
        }
        double[] p = new double[histograma.length];
        if (total == 0) {
            return p; // evita división entre cero
        }
        for (int i = 0; i < histograma.length; i++) {
            p[i] = (double) histograma[i] / total;
        }
        return p;
    }
}
