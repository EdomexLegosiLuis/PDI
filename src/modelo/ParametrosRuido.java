package modelo;

import java.util.Locale;

/**
 * Parámetros con los que se genera cada tipo de ruido. Se guardan junto
 * con los resultados (punto 1 de la práctica) y, con la semilla, permiten
 * reproducir exactamente la misma imagen ruidosa.
 *
 * Modelos (apuntes 1.5.5), con n(x, y) el ruido y g = f + n recortado a
 * 0..255:
 *   Coherente:   n = A sin(u0 x + v0 y)
 *   Gamma:       suma de "forma" exponenciales de media "escala"
 *   Gaussiano:   media + sigma * N(0,1)
 *   Exponencial: n = -a ln(1 - U),            a = escala
 *   Rayleigh:    n = a sqrt(-2 ln(1 - U)),    a = escala
 *   Uniforme:    n uniforme en [a, b]
 *   Sal/pimienta: cada pixel pasa a "a" (pimienta) con probabilidad p y a
 *                "b" (sal) con probabilidad p; el resto no cambia
 *
 * @author sdelaot
 */
public class ParametrosRuido {

    public long semilla = 12345;

    // coherente
    public double amplitud = 50;
    public double u0 = 0.178125;
    public double v0 = 0.153125;

    // gamma
    public int gammaForma = 3;
    public double gammaEscala = 10;

    // gaussiano
    public double gaussMedia = 0;
    public double gaussSigma = 20;

    // exponencial negativo y rayleigh
    public double expEscala = 30;
    public double rayEscala = 25;

    // sal y pimienta
    public double spProbabilidad = 0.05;
    public int spPimienta = 0;
    public int spSal = 255;

    // uniforme
    public double unifA = -30;
    public double unifB = 30;

    /** Texto con los parámetros que usa un tipo de ruido. */
    public String describir(TipoRuido tipo) {
        switch (tipo) {
            case COHERENTE:
                return String.format(Locale.US,
                        "A=%.3f; u0=%.6f; v0=%.6f; semilla=%d",
                        amplitud, u0, v0, semilla);
            case GAMMA:
                return String.format(Locale.US,
                        "forma=%d; escala=%.3f; semilla=%d",
                        gammaForma, gammaEscala, semilla);
            case GAUSSIANO:
                return String.format(Locale.US,
                        "media=%.3f; sigma=%.3f; semilla=%d",
                        gaussMedia, gaussSigma, semilla);
            case EXPONENCIAL:
                return String.format(Locale.US, "a=%.3f; semilla=%d",
                        expEscala, semilla);
            case RAYLEIGH:
                return String.format(Locale.US, "a=%.3f; semilla=%d",
                        rayEscala, semilla);
            case SAL_PIMIENTA:
                return String.format(Locale.US,
                        "p=%.4f (cada uno); pimienta=%d; sal=%d; semilla=%d",
                        spProbabilidad, spPimienta, spSal, semilla);
            default:
                return String.format(Locale.US,
                        "a=%.3f; b=%.3f; semilla=%d",
                        unifA, unifB, semilla);
        }
    }
}
