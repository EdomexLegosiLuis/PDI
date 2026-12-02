package modelo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;

/**
 * Guarda y calcula todo el experimento de la práctica:
 *
 *   1. una imagen ruidosa por cada TipoRuido (con sus parámetros);
 *   2. la imagen limpia por cada par (ruido, filtro);
 *   3. las métricas pedidas:
 *      3.1 pixeles modificados con ruido respecto de la original,
 *      3.2 su porcentaje,
 *      3.3 lo mismo después de filtrar,
 *      3.4 cuánto bajó el porcentaje (en puntos porcentuales y en % del
 *          porcentaje inicial);
 *   4. las tablas (3.5).
 *
 * Un pixel "modificado" es el que difiere de la imagen original.
 *
 * @author sdelaot
 */
public class ExperimentoRuido {

    /** Una fila de la tabla: un ruido pasado por un filtro. */
    public static class FilaResultado {
        public final TipoRuido ruido;
        public final TipoFiltroNoLineal filtro;
        public final long modRuido;
        public final double pctRuido;
        public final long modFiltrada;
        public final double pctFiltrada;

        FilaResultado(TipoRuido ruido, TipoFiltroNoLineal filtro,
                long modRuido, double pctRuido, long modFiltrada,
                double pctFiltrada) {
            this.ruido = ruido;
            this.filtro = filtro;
            this.modRuido = modRuido;
            this.pctRuido = pctRuido;
            this.modFiltrada = modFiltrada;
            this.pctFiltrada = pctFiltrada;
        }

        /** Puntos porcentuales que bajó (negativo = empeoró). */
        public double getReduccionPuntos() {
            return pctRuido - pctFiltrada;
        }

        /** Reducción como % del porcentaje con ruido. */
        public double getReduccionRelativa() {
            return pctRuido > 0 ? (pctRuido - pctFiltrada) / pctRuido * 100
                    : 0;
        }
    }

    private final int[][] original;
    private final ParametrosRuido parametros;
    private final GeneradorRuido generador = new GeneradorRuido();
    private final FiltradorNoLineal filtrador = new FiltradorNoLineal();

    private final EnumMap<TipoRuido, int[][]> ruidosas =
            new EnumMap<>(TipoRuido.class);
    private final EnumMap<TipoRuido, Long> modRuido =
            new EnumMap<>(TipoRuido.class);

    // se reemplazan completos al terminar de filtrar (hilo de fondo)
    private volatile EnumMap<TipoRuido, EnumMap<TipoFiltroNoLineal, int[][]>>
            limpias = new EnumMap<>(TipoRuido.class);
    private volatile List<FilaResultado> filas = new ArrayList<>();
    private volatile String configuracion = "";

    public ExperimentoRuido(int[][] original, ParametrosRuido parametros) {
        this.original = original;
        this.parametros = parametros;
    }

    // =====================================================
    //  Cálculo
    // =====================================================

    /** Punto 1: crea una imagen ruidosa por cada tipo de ruido. */
    public void generarRuidos() {
        ruidosas.clear();
        modRuido.clear();
        for (TipoRuido tipo : TipoRuido.values()) {
            int[][] g = generador.aplicar(original, tipo, parametros);
            ruidosas.put(tipo, g);
            modRuido.put(tipo, contarModificados(original, g));
        }
        limpias = new EnumMap<>(TipoRuido.class);
        filas = new ArrayList<>();
        configuracion = "";
    }

    /** Punto 2: cada filtro sobre cada imagen ruidosa. */
    public void aplicarFiltros(int tamano, FiltradorNoLineal.Forma forma,
            int alfaP, double contraP, BiConsumer<Integer, Integer> avance) {
        EnumMap<TipoRuido, EnumMap<TipoFiltroNoLineal, int[][]>> nuevas =
                new EnumMap<>(TipoRuido.class);
        List<FilaResultado> nuevasFilas = new ArrayList<>();
        int total = TipoRuido.values().length
                * TipoFiltroNoLineal.values().length;
        int hecho = 0;
        for (TipoRuido ruido : TipoRuido.values()) {
            EnumMap<TipoFiltroNoLineal, int[][]> porFiltro =
                    new EnumMap<>(TipoFiltroNoLineal.class);
            nuevas.put(ruido, porFiltro);
            int[][] g = ruidosas.get(ruido);
            long mr = modRuido.get(ruido);
            for (TipoFiltroNoLineal filtro : TipoFiltroNoLineal.values()) {
                int[][] limpia = filtrador.filtrar(g, filtro, tamano, forma,
                        alfaP, contraP);
                porFiltro.put(filtro, limpia);
                long mf = contarModificados(original, limpia);
                nuevasFilas.add(new FilaResultado(ruido, filtro, mr,
                        porcentaje(mr), mf, porcentaje(mf)));
                hecho++;
                if (avance != null) {
                    avance.accept(hecho, total);
                }
            }
        }
        String cfg = String.format(Locale.US,
                "Ventana %dx%d %s; alfa-trimmed P=%d; contra armónico P=%.3f",
                tamano | 1, tamano | 1,
                forma == FiltradorNoLineal.Forma.CRUZ ? "en cruz"
                        : "cuadrada", alfaP, contraP);
        limpias = nuevas;
        filas = nuevasFilas;
        configuracion = cfg;
    }

    /** Puntos 3.1 y 3.3: pixeles que difieren de la imagen original. */
    public static long contarModificados(int[][] a, int[][] b) {
        long cuenta = 0;
        for (int y = 0; y < a.length; y++) {
            for (int x = 0; x < a[y].length; x++) {
                if (a[y][x] != b[y][x]) {
                    cuenta++;
                }
            }
        }
        return cuenta;
    }

    /** Puntos 3.2: porcentaje respecto del total de pixeles. */
    public double porcentaje(long modificados) {
        return 100.0 * modificados / getTotalPixeles();
    }

    // =====================================================
    //  Consulta
    // =====================================================

    public int[][] getOriginal() {
        return original;
    }

    public ParametrosRuido getParametros() {
        return parametros;
    }

    public int getAncho() {
        return original[0].length;
    }

    public int getAlto() {
        return original.length;
    }

    public long getTotalPixeles() {
        return (long) getAncho() * getAlto();
    }

    public int[][] getRuidosa(TipoRuido tipo) {
        return ruidosas.get(tipo);
    }

    public long getModificadosRuido(TipoRuido tipo) {
        return modRuido.get(tipo);
    }

    /** null si todavía no se aplicaron los filtros. */
    public int[][] getLimpia(TipoRuido ruido, TipoFiltroNoLineal filtro) {
        EnumMap<TipoFiltroNoLineal, int[][]> m = limpias.get(ruido);
        return m == null ? null : m.get(filtro);
    }

    public FilaResultado buscar(TipoRuido ruido, TipoFiltroNoLineal filtro) {
        for (FilaResultado f : filas) {
            if (f.ruido == ruido && f.filtro == filtro) {
                return f;
            }
        }
        return null;
    }

    public boolean hayFiltrados() {
        return !filas.isEmpty();
    }

    public String getConfiguracion() {
        return configuracion;
    }

    // =====================================================
    //  Tablas (punto 3.5)
    // =====================================================

    public String[] encabezadosTabla() {
        return new String[] {
            "Ruido", "Filtro",
            "Píxeles modificados con ruido", "% modificado con ruido",
            "Píxeles modificados tras filtrar", "% modificado tras filtrar",
            "Reducción (puntos porcentuales)", "Reducción relativa (%)"
        };
    }

    /** Una fila por cada par (ruido, filtro). */
    public String[][] tabla() {
        List<FilaResultado> copia = filas;
        String[][] t = new String[copia.size()][];
        for (int i = 0; i < t.length; i++) {
            FilaResultado f = copia.get(i);
            t[i] = new String[] {
                f.ruido.getNombre(), f.filtro.getNombre(),
                Long.toString(f.modRuido), fmt(f.pctRuido),
                Long.toString(f.modFiltrada), fmt(f.pctFiltrada),
                fmt(f.getReduccionPuntos()), fmt(f.getReduccionRelativa())
            };
        }
        return t;
    }

    public String[] encabezadosMatriz() {
        TipoFiltroNoLineal[] filtros = TipoFiltroNoLineal.values();
        String[] e = new String[filtros.length + 3];
        e[0] = "Ruido";
        e[1] = "Con ruido (%)";
        for (int i = 0; i < filtros.length; i++) {
            e[i + 2] = filtros[i].getNombre() + " (%)";
        }
        e[e.length - 1] = "Mejor filtro";
        return e;
    }

    /** % de pixeles modificados: una fila por ruido, una columna por filtro. */
    public String[][] matriz() {
        TipoRuido[] ruidos = TipoRuido.values();
        TipoFiltroNoLineal[] filtros = TipoFiltroNoLineal.values();
        String[][] m = new String[ruidos.length][filtros.length + 3];
        for (int r = 0; r < ruidos.length; r++) {
            m[r][0] = ruidos[r].getNombre();
            Long mr = modRuido.get(ruidos[r]);
            m[r][1] = mr == null ? "-" : fmt(porcentaje(mr));
            double mejor = Double.MAX_VALUE;
            String nombreMejor = "-";
            for (int k = 0; k < filtros.length; k++) {
                FilaResultado f = buscar(ruidos[r], filtros[k]);
                m[r][k + 2] = f == null ? "-" : fmt(f.pctFiltrada);
                if (f != null && f.pctFiltrada < mejor) {
                    mejor = f.pctFiltrada;
                    nombreMejor = filtros[k].getNombre();
                }
            }
            m[r][m[r].length - 1] = nombreMejor;
        }
        return m;
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.2f", v);
    }
}
