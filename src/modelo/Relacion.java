package modelo;

/**
 * Operadores relacionales entre dos niveles de gris.
 *
 * @author sdelaot
 */
public enum Relacion {

    MENOR("<"),
    MENOR_IGUAL("<="),
    MAYOR(">"),
    MAYOR_IGUAL(">="),
    IGUAL("=="),
    DIFERENTE("!=");

    private final String simbolo;

    Relacion(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }

    /** Evalúa "a (operador) b". */
    public boolean evaluar(int a, int b) {
        switch (this) {
            case MENOR:       return a < b;
            case MENOR_IGUAL: return a <= b;
            case MAYOR:       return a > b;
            case MAYOR_IGUAL: return a >= b;
            case IGUAL:       return a == b;
            default:          return a != b;
        }
    }
}
