package modelo;

/**
 * Resultado de convertir una imagen RGB a otro modelo de color:
 * guarda el valor REAL de cada canal para cada píxel (no 0..255).
 *
 * Por ejemplo, en HSV el canal H va de 0 a 360, S y V de 0 a 1. Por
 * eso se guardan como float y aparte se conoce el rango de cada canal,
 * que se usa solo para mostrarlo en niveles de gris.
 *
 * datos[canal][y * ancho + x]
 *
 * @author sdelaot
 */
public class CanalesColor {

    private final ModeloColor modelo;
    private final int ancho;
    private final int alto;
    private final float[][] datos;
    private final double[] minimos;
    private final double[] maximos;

    public CanalesColor(ModeloColor modelo, int ancho, int alto) {
        this.modelo = modelo;
        this.ancho = ancho;
        this.alto = alto;
        int n = modelo.getNumCanales();
        this.datos = new float[n][ancho * alto];
        this.minimos = new double[n];
        this.maximos = new double[n];
        if (!modelo.tieneRangoDinamico()) {
            for (int c = 0; c < n; c++) {
                minimos[c] = modelo.getMinimo(c);
                maximos[c] = modelo.getMaximo(c);
            }
        }
    }

    public ModeloColor getModelo() { return modelo; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
    public int getNumCanales() { return datos.length; }
    public double getMinimo(int canal) { return minimos[canal]; }
    public double getMaximo(int canal) { return maximos[canal]; }

    public float get(int canal, int x, int y) {
        return datos[canal][y * ancho + x];
    }

    public void set(int canal, int x, int y, float valor) {
        datos[canal][y * ancho + x] = valor;
    }

    /** Toma el mínimo y máximo reales de los datos (para Lab). */
    public void calcularRangoDinamico() {
        for (int c = 0; c < datos.length; c++) {
            float min = Float.MAX_VALUE;
            float max = -Float.MAX_VALUE;
            for (float v : datos[c]) {
                if (v < min) {
                    min = v;
                }
                if (v > max) {
                    max = v;
                }
            }
            minimos[c] = min;
            maximos[c] = max;
        }
    }
}
