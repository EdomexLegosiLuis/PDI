package modelo;

/**
 * Filtros no lineales (estadísticos) del tema 3.4.
 *
 * @author sdelaot
 */
public enum TipoFiltroNoLineal {

    ALFA_TRIMMED("Alfa-trimmed", "alfa_trimmed",
            "Ordena la ventana, descarta P/2 valores de cada extremo y "
            + "promedia el resto (ec. 3.11)."),
    MAXIMO("Máximo", "maximo",
            "Toma el valor más alto de la ventana (ec. 3.13)."),
    MINIMO("Mínimo", "minimo",
            "Toma el valor más bajo de la ventana (ec. 3.15)."),
    PUNTO_MEDIO("Punto medio", "punto_medio",
            "(mínimo + máximo) / 2 (ec. 3.17)."),
    ARMONICO("Inferior armónico", "armonico",
            "N / suma(1 / w) (ec. 3.19)."),
    CONTRAARMONICO("Inferior contra armónico", "contraarmonico",
            "suma(w^(P+1)) / suma(w^P) (ec. 3.22)."),
    GEOMETRICO("Inferior geométrico", "geometrico",
            "Producto de la ventana elevado a 1/N (ec. 3.23)."),
    MEDIA("Media aritmética", "media",
            "Promedio de la ventana (ec. 3.27)."),
    MEDIANA("Mediana", "mediana",
            "Valor central de la ventana ordenada (ec. 3.29)."),
    MAXIMO_MINIMO("Máximo-mínimo", "maximo_minimo",
            "Reemplaza el pixel por el máximo o el mínimo de la ventana, "
            + "el que quede más cerca del pixel (ec. 3.25 y 3.26).");

    private final String nombre;
    private final String clave;
    private final String descripcion;

    TipoFiltroNoLineal(String nombre, String clave, String descripcion) {
        this.nombre = nombre;
        this.clave = clave;
        this.descripcion = descripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getClave() {
        return clave;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
