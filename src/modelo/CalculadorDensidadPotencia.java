package modelo;

/**
 * Densidad de potencia de la probabilidad (punto 5 de la práctica).
 *
 * INTERPRETACIÓN USADA: la potencia de cada nivel es p(i)^2, y la
 * densidad es esa potencia normalizada entre la potencia total
 * (la "energía" = sum p(i)^2), de modo que la densidad suma 1:
 *
 *      d(i) = p(i)^2 / sum( p(k)^2 )
 *
 * Si tu profesor define este punto de otra forma, SOLO hay que
 * cambiar esta clase (por ejemplo, abajo también se incluye la
 * distribución acumulada, por si es lo que se pide).
 *
 * @author sdelaot
 */
public class CalculadorDensidadPotencia {

    /** d(i) = p(i)^2 / sum(p^2). */
    public double[] densidadPotencia(double[] p) {
        double[] d = new double[p.length];
        double energia = 0;
        for (double v : p) {
            energia += v * v;
        }
        if (energia == 0) {
            return d;
        }
        for (int i = 0; i < p.length; i++) {
            d[i] = (p[i] * p[i]) / energia;
        }
        return d;
    }

    /** Alternativa: F(i) = sum de p(k) para k = 0..i. */
    public double[] distribucionAcumulada(double[] p) {
        double[] f = new double[p.length];
        double suma = 0;
        for (int i = 0; i < p.length; i++) {
            suma += p[i];
            f[i] = suma;
        }
        return f;
    }
}
