package modelo;

import java.util.Locale;

/**
 * Propiedades estadísticas que se obtienen de un histograma.
 * Con p(i) = h(i) / N (probabilidad de cada nivel):
 *
 *   media      = sum( i * p(i) )
 *   varianza   = sum( (i - media)^2 * p(i) )
 *   desv. est. = raiz(varianza)
 *   asimetría  = sum( (i - media)^3 * p(i) ) / sigma^3
 *   curtosis   = sum( (i - media)^4 * p(i) ) / sigma^4   (normal = 3)
 *   energía    = sum( p(i)^2 )
 *   entropía   = - sum( p(i) * log2 p(i) )               (p(i) > 0)
 *
 * Además: moda, mediana, nivel mínimo y nivel máximo presentes.
 *
 * Caso borde: si la imagen es de un solo nivel (sigma = 0) la
 * asimetría y la curtosis no están definidas; se devuelve 0.
 *
 * @author sdelaot
 */
public class PropiedadesHistograma {

    private long total;
    private double media;
    private double varianza;
    private double desviacion;
    private double asimetria;
    private double curtosis;
    private double energia;
    private double entropia;
    private int moda;
    private int mediana;
    private int minimo;
    private int maximo;

    public PropiedadesHistograma(int[] histograma) {
        calcular(histograma);
    }

    private void calcular(int[] h) {
        total = 0;
        for (int v : h) {
            total += v;
        }
        if (total == 0) {
            return;
        }

        minimo = -1;
        int maxConteo = -1;
        for (int i = 0; i < h.length; i++) {
            double p = (double) h[i] / total;
            media += i * p;
            energia += p * p;
            if (p > 0) {
                entropia -= p * (Math.log(p) / Math.log(2));
                if (minimo < 0) {
                    minimo = i;
                }
                maximo = i;
            }
            if (h[i] > maxConteo) {
                maxConteo = h[i];
                moda = i;
            }
        }

        double m3 = 0;
        double m4 = 0;
        double acumulada = 0;
        boolean medianaEncontrada = false;
        for (int i = 0; i < h.length; i++) {
            double p = (double) h[i] / total;
            double d = i - media;
            varianza += d * d * p;
            m3 += d * d * d * p;
            m4 += d * d * d * d * p;
            acumulada += p;
            if (!medianaEncontrada && acumulada >= 0.5) {
                mediana = i;
                medianaEncontrada = true;
            }
        }
        desviacion = Math.sqrt(varianza);
        if (desviacion > 0) {
            asimetria = m3 / Math.pow(desviacion, 3);
            curtosis = m4 / Math.pow(desviacion, 4);
        }
    }

    public long getTotal() { return total; }
    public double getMedia() { return media; }
    public double getVarianza() { return varianza; }
    public double getDesviacion() { return desviacion; }
    public double getAsimetria() { return asimetria; }
    public double getCurtosis() { return curtosis; }
    public double getEnergia() { return energia; }
    public double getEntropia() { return entropia; }
    public int getModa() { return moda; }
    public int getMediana() { return mediana; }
    public int getMinimo() { return minimo; }
    public int getMaximo() { return maximo; }

    /** Texto de varias líneas listo para un JTextArea. */
    public String aTexto() {
        return String.format(Locale.US,
                "Píxeles    : %d%n"
                + "Media      : %.3f%n"
                + "Varianza   : %.3f%n"
                + "Desv. est. : %.3f%n"
                + "Asimetría  : %.4f%n"
                + "Curtosis   : %.4f%n"
                + "Energía    : %.6f%n"
                + "Entropía   : %.4f bits%n"
                + "Moda       : %d%n"
                + "Mediana    : %d%n"
                + "Mín / Máx  : %d / %d",
                total, media, varianza, desviacion, asimetria, curtosis,
                energia, entropia, moda, mediana, minimo, maximo);
    }
}
