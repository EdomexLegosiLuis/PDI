package modelo;

/**
 * Modificación del histograma con las funciones de transferencia del tema
 * 2.4.3 (tabla 2.2). Sigue el algoritmo del apunte:
 *
 *   1. histograma de la imagen de entrada            (CalculadorHistograma)
 *   2. histograma normalizado P(i)                   (CalculadorProbabilidad)
 *   3. distribución acumulada D(i) = suma de P(m)    (CalculadorDensidadPotencia)
 *   4. aplicar la función de transferencia a cada nivel i y dejar el
 *      resultado en un arreglo de coma flotante (la LUT)    <- tabla()
 *   5. por cada pixel, usar su nivel como índice de la LUT y redondear
 *      al entero más cercano                                <- aEnteros()
 *                                                              + ModificadorHistograma.aplicarTabla()
 *
 * Parámetros:
 *   fmin, fmax : rango de salida (en la práctica 0..255 si se quiere usar
 *                todo el rango dinámico)
 *   alfa       : exponencial (ec. 2.117) y Rayleigh (ec. 2.118)
 *   pot        : hiperbólica de raíces (ec. 2.119); pot = 2 raíz cuadrada,
 *                pot = 3 raíz cúbica...
 *
 * Notas sobre el apunte:
 *   - ec. 2.115 / 2.116: el apunte escribe "- fmin" al final; con D = 0
 *     eso daría -fmin, fuera del rango [fmin, fmax]. Aquí se usa "+ fmin"
 *     (con fmin = 0 las dos versiones coinciden).
 *   - ec. 2.117 y 2.118: cuando D = 1 el logaritmo no existe (ln 0), así
 *     que se limita 1 - D a un mínimo muy pequeño y el resultado se recorta
 *     a fmax.
 *   - ec. 2.120: necesita fmin > 0 (hay un cociente fmax/fmin); si fmin < 1
 *     se toma fmin = 1.
 *
 * @author sdelaot
 */
public class EcualizadorHistograma {

    /** Mínimo de (1 - D) antes del logaritmo. */
    private static final double MIN_COMPLEMENTO = 1e-9;

    /**
     * Paso 4: LUT en coma flotante.
     *
     * @param acumulada D(i) para i = 0..255, valores en 0..1
     * @return f(i) para cada nivel de entrada, ya recortado a [fmin, fmax]
     */
    public double[] tabla(double[] acumulada, TipoEcualizacion tipo,
            double fmin, double fmax, double alfa, double pot) {
        double[] f = new double[acumulada.length];
        // ec. 2.120: fmin no puede ser 0
        double minimo = (tipo == TipoEcualizacion.HIPERBOLICA_LOG)
                ? Math.max(fmin, 1) : fmin;
        double maximo = Math.max(fmax, minimo);

        for (int i = 0; i < acumulada.length; i++) {
            double d = Math.max(0, Math.min(1, acumulada[i]));
            double v;
            switch (tipo) {
                case UNIFORME:
                    v = (maximo - minimo) * d + minimo;
                    break;
                case EXPONENCIAL:
                    v = minimo - Math.log(
                            Math.max(1 - d, MIN_COMPLEMENTO)) / alfa;
                    break;
                case RAYLEIGH:
                    v = minimo + Math.sqrt(2 * alfa * alfa * Math.log(
                            1.0 / Math.max(1 - d, MIN_COMPLEMENTO)));
                    break;
                case HIPERBOLICA_RAICES:
                    double raizMax = Math.pow(maximo, 1.0 / pot);
                    double raizMin = Math.pow(minimo, 1.0 / pot);
                    v = Math.pow((raizMax - raizMin) * d + raizMin, pot);
                    break;
                case HIPERBOLICA_LOG:
                    v = minimo * Math.pow(maximo / minimo, d);
                    break;
                default:
                    throw new IllegalArgumentException("Tipo: " + tipo);
            }
            f[i] = Math.max(minimo, Math.min(maximo, v));
        }
        return f;
    }

    /** Paso 5: redondea la LUT al entero más cercano (0..255). */
    public int[] aEnteros(double[] tabla) {
        int[] entera = new int[tabla.length];
        for (int i = 0; i < tabla.length; i++) {
            entera[i] = (int) Math.max(0, Math.min(255, Math.round(tabla[i])));
        }
        return entera;
    }
}
