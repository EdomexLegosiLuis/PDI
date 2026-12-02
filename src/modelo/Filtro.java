package modelo;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Un filtro espacial: uno o varios kernels y la forma de combinar sus
 * resultados.
 *
 *   UNICO:    un solo kernel; el resultado es la convolución directa.
 *   MAGNITUD: sqrt(G1^2 + G2^2 + ...).
 *   SUMA:     |G1| + |G2| + ...      (H = Hr + Hc de los apuntes, ec. 3.4)
 *   OR:       OR bit a bit de |Gk| redondeados a 0..255   (H = Hr | Hc)
 *   MAXIMO:   max |Gk|  (compás, homogeneidad, diferencia)
 *
 * @author sdelaot
 */
public class Filtro {

    public enum Combinacion { UNICO, MAGNITUD, SUMA, OR, MAXIMO }

    private final String nombre;
    private final Combinacion combinacion;
    private final String descripcion;
    private final List<Kernel> kernels;

    public Filtro(String nombre, Combinacion combinacion,
            String descripcion, Kernel... kernels) {
        this.nombre = nombre;
        this.combinacion = combinacion;
        this.descripcion = descripcion;
        this.kernels = Collections.unmodifiableList(Arrays.asList(kernels));
    }

    public String getNombre() {
        return nombre;
    }

    public Combinacion getCombinacion() {
        return combinacion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<Kernel> getKernels() {
        return kernels;
    }

    /** Descripción y kernels, listo para un JTextArea. */
    public String aTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append(descripcion).append("\n\n");
        switch (combinacion) {
            case MAGNITUD:
                sb.append("Resultado = sqrt(G1^2 + G2^2)\n\n");
                break;
            case SUMA:
                sb.append("Resultado = |G1| + |G2|\n\n");
                break;
            case OR:
                sb.append("Resultado = |G1| OR |G2| (bit a bit)\n\n");
                break;
            case MAXIMO:
                sb.append("Resultado = máximo de |Gk|, k = 1..")
                  .append(kernels.size()).append("\n\n");
                break;
            default:
                break;
        }
        for (int i = 0; i < kernels.size(); i++) {
            if (kernels.size() > 1) {
                sb.append("Kernel ").append(i + 1).append(":\n");
            }
            sb.append(kernels.get(i).aTexto()).append('\n');
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return nombre;
    }
}