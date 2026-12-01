package modelo;

/**
 * Métodos de interpolación disponibles para rotar y escalar.
 *
 *   VECINO:   toma el pixel más cercano (rápido, bordes "escalonados").
 *   BILINEAL: promedia los 4 pixeles vecinos según la distancia
 *             (más suave, un poco más lento).
 *
 * @author sdelaot
 */
public enum Interpolacion {

    VECINO("Vecino más cercano"),
    BILINEAL("Bilineal");

    private final String nombre;

    Interpolacion(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
