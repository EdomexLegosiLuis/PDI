package modelo;

/**
 * Funciones de transferencia de la tabla 2.2 del tema 2.4.3 (Ecualización).
 * En todas, D es la distribución de probabilidad acumulada de la imagen de
 * entrada (0..1) y f el nivel de salida.
 *
 * @author sdelaot
 */
public enum TipoEcualizacion {

    UNIFORME("Uniforme",
            "f = (fmax - fmin) D + fmin     (ec. 2.116)"),
    EXPONENCIAL("Exponencial",
            "f = fmin - (1/alfa) ln(1 - D)     (ec. 2.117)"),
    RAYLEIGH("Rayleigh",
            "f = fmin + [2 alfa^2 ln(1/(1 - D))]^(1/2)     (ec. 2.118)"),
    HIPERBOLICA_RAICES("Hiperbólica (raíces)",
            "f = [(fmax^(1/pot) - fmin^(1/pot)) D + fmin^(1/pot)]^pot"
            + "     (ec. 2.119)"),
    HIPERBOLICA_LOG("Hiperbólica (logarítmica)",
            "f = fmin (fmax/fmin)^D     (ec. 2.120)");

    private final String nombre;
    private final String formula;

    TipoEcualizacion(String nombre, String formula) {
        this.nombre = nombre;
        this.formula = formula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getFormula() {
        return formula;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
