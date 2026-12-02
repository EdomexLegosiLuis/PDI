package modelo;

/**
 * Tipos de ruido vistos en clase (tema 1.5.5).
 *
 * @author sdelaot
 */
public enum TipoRuido {

    COHERENTE("Coherente (senoidal)", "coherente"),
    GAMMA("Gamma", "gamma"),
    GAUSSIANO("Gaussiano", "gaussiano"),
    EXPONENCIAL("Exponencial negativo", "exponencial"),
    RAYLEIGH("Rayleigh", "rayleigh"),
    SAL_PIMIENTA("Sal y pimienta", "sal_pimienta"),
    UNIFORME("Uniforme", "uniforme");

    private final String nombre;
    private final String clave;

    TipoRuido(String nombre, String clave) {
        this.nombre = nombre;
        this.clave = clave;
    }

    public String getNombre() {
        return nombre;
    }

    /** Texto sin acentos ni espacios, para nombres de archivo. */
    public String getClave() {
        return clave;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
