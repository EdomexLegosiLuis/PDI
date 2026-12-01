package modelo;

/**
 * Calcula el histograma de un canal de 8 bits.
 *
 * El histograma h[i] es cuántos píxeles de la imagen tienen el
 * nivel i, con i entre 0 y 255. La suma de todos los h[i] debe
 * ser ancho * alto.
 *
 * @author sdelaot
 */
public class CalculadorHistograma {

    public static final int NIVELES = 256;

    /**
     * @param canal matriz [alto][ancho] con valores 0..255
     * @return vector de 256 posiciones con el conteo de cada nivel
     */
    public int[] calcular(int[][] canal) {
        int[] histograma = new int[NIVELES];
        for (int y = 0; y < canal.length; y++) {
            for (int x = 0; x < canal[y].length; x++) {
                histograma[canal[y][x]]++;
            }
        }
        return histograma;
    }

    /** Suma de todos los conteos (debe ser ancho * alto). */
    public long total(int[] histograma) {
        long suma = 0;
        for (int h : histograma) {
            suma += h;
        }
        return suma;
    }
}
