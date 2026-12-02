package modelo;

/**
 * Formas del elemento estructurante (ES) binario (tema 4.1.3).
 * El origen siempre es el centro; el tamaño siempre es impar.
 *
 * @author sdelaot
 */
public enum FormaElemento {

    CUADRADO("Cuadrado"),
    CRUZ("Cruz"),
    DIAMANTE("Diamante"),
    DISCO("Disco"),
    LINEA_H("Línea horizontal"),
    LINEA_V("Línea vertical");

    private final String nombre;

    FormaElemento(String nombre) {
        this.nombre = nombre;
    }

    /** @return matriz tam x tam (tam se vuelve impar) con true = pertenece al ES */
    public boolean[][] crear(int tam) {
        if (tam % 2 == 0) {
            tam++;
        }
        int r = tam / 2;
        boolean[][] e = new boolean[tam][tam];
        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {
                int dy = y - r;
                int dx = x - r;
                switch (this) {
                    case CUADRADO:
                        e[y][x] = true;
                        break;
                    case CRUZ:
                        e[y][x] = (dx == 0 || dy == 0);
                        break;
                    case DIAMANTE:
                        e[y][x] = Math.abs(dx) + Math.abs(dy) <= r;
                        break;
                    case DISCO:
                        e[y][x] = dx * dx + dy * dy <= r * r + r;
                        break;
                    case LINEA_H:
                        e[y][x] = (dy == 0);
                        break;
                    default:
                        e[y][x] = (dx == 0);
                }
            }
        }
        return e;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
