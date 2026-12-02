package modelo;

import java.util.Random;

/**
 * Agrega ruido a una imagen en niveles de gris (int[alto][ancho], 0..255).
 * Cada tipo usa su propio generador aleatorio sembrado con
 * (semilla, tipo), así el resultado es reproducible.
 *
 * @author sdelaot
 */
public class GeneradorRuido {

    public int[][] aplicar(int[][] f, TipoRuido tipo, ParametrosRuido p) {
        int alto = f.length;
        int ancho = f[0].length;
        Random r = new Random(p.semilla * 31 + tipo.ordinal());
        int[][] g = new int[alto][ancho];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int base = f[y][x];
                if (tipo == TipoRuido.SAL_PIMIENTA) {
                    double u = r.nextDouble();
                    if (u < p.spProbabilidad) {
                        g[y][x] = limitar(p.spPimienta);
                    } else if (u < 2 * p.spProbabilidad) {
                        g[y][x] = limitar(p.spSal);
                    } else {
                        g[y][x] = base;
                    }
                } else {
                    g[y][x] = limitar(
                            (int) Math.round(base + muestra(tipo, p, r, x, y)));
                }
            }
        }
        return g;
    }

    /** Valor del ruido aditivo n(x, y). */
    private double muestra(TipoRuido tipo, ParametrosRuido p, Random r,
            int x, int y) {
        switch (tipo) {
            case COHERENTE:
                return p.amplitud * Math.sin(p.u0 * x + p.v0 * y);
            case GAMMA:
                double suma = 0;
                for (int k = 0; k < p.gammaForma; k++) {
                    suma += -p.gammaEscala * Math.log(1 - r.nextDouble());
                }
                return suma;
            case GAUSSIANO:
                return p.gaussMedia + p.gaussSigma * r.nextGaussian();
            case EXPONENCIAL:
                return -p.expEscala * Math.log(1 - r.nextDouble());
            case RAYLEIGH:
                return p.rayEscala
                        * Math.sqrt(-2 * Math.log(1 - r.nextDouble()));
            case UNIFORME:
                return p.unifA + (p.unifB - p.unifA) * r.nextDouble();
            default:
                throw new IllegalArgumentException("Ruido: " + tipo);
        }
    }

    private int limitar(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
