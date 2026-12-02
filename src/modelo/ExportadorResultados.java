package modelo;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.imageio.ImageIO;

/**
 * Guarda en disco todo lo que pide la práctica:
 *
 *   carpeta/original.png
 *   carpeta/ruidos/ruido_<tipo>.png            (punto 1)
 *   carpeta/limpias/<tipo>__<filtro>.png        (punto 2)
 *   carpeta/parametros.txt    parámetros de cada ruido, semilla y filtros
 *   carpeta/resultados.csv    tabla completa ruido x filtro (3.1 a 3.4)
 *   carpeta/matriz.csv        % de pixeles modificados (3.5)
 *
 * Los CSV llevan BOM UTF-8 para que Excel muestre bien los acentos.
 *
 * @author sdelaot
 */
public class ExportadorResultados {

    /** @return texto con un resumen de lo guardado */
    public static String guardar(File carpeta, ExperimentoRuido e)
            throws IOException {
        File dirRuidos = new File(carpeta, "ruidos");
        File dirLimpias = new File(carpeta, "limpias");
        if (!dirRuidos.mkdirs() && !dirRuidos.isDirectory()
                || !dirLimpias.mkdirs() && !dirLimpias.isDirectory()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta);
        }

        int imagenes = 0;
        escribirPng(e.getOriginal(), new File(carpeta, "original.png"));
        imagenes++;
        for (TipoRuido r : TipoRuido.values()) {
            escribirPng(e.getRuidosa(r),
                    new File(dirRuidos, "ruido_" + r.getClave() + ".png"));
            imagenes++;
            for (TipoFiltroNoLineal f : TipoFiltroNoLineal.values()) {
                int[][] limpia = e.getLimpia(r, f);
                if (limpia != null) {
                    escribirPng(limpia, new File(dirLimpias,
                            r.getClave() + "__" + f.getClave() + ".png"));
                    imagenes++;
                }
            }
        }

        escribirTexto(new File(carpeta, "parametros.txt"), parametros(e));
        if (e.hayFiltrados()) {
            escribirTexto(new File(carpeta, "resultados.csv"), "\uFEFF"
                    + csv(e.encabezadosTabla(), e.tabla()));
            escribirTexto(new File(carpeta, "matriz.csv"), "\uFEFF"
                    + csv(e.encabezadosMatriz(), e.matriz()));
        }
        return imagenes + " imágenes y los archivos de datos guardados en:\n"
                + carpeta.getAbsolutePath()
                + (e.hayFiltrados() ? ""
                        : "\n(todavía no se habían aplicado los filtros)");
    }

    private static String parametros(ExperimentoRuido e) {
        StringBuilder sb = new StringBuilder();
        sb.append("Imagen: ").append(e.getAncho()).append(" x ")
          .append(e.getAlto()).append(" = ").append(e.getTotalPixeles())
          .append(" pixeles (niveles de gris)\n\n");
        sb.append("PARÁMETROS DE CADA RUIDO (g = f + n, recortado a 0..255)\n");
        for (TipoRuido r : TipoRuido.values()) {
            sb.append(String.format("%-22s %s%n", r.getNombre(),
                    e.getParametros().describir(r)));
        }
        sb.append("\nFILTROS\n");
        sb.append(e.getConfiguracion().isEmpty() ? "(sin aplicar)"
                : e.getConfiguracion()).append('\n');
        for (TipoFiltroNoLineal f : TipoFiltroNoLineal.values()) {
            sb.append(String.format("%-26s %s%n", f.getNombre(),
                    f.getDescripcion()));
        }
        return sb.toString();
    }

    private static String csv(String[] encabezados, String[][] filas) {
        StringBuilder sb = new StringBuilder();
        agregarFila(sb, encabezados);
        for (String[] fila : filas) {
            agregarFila(sb, fila);
        }
        return sb.toString();
    }

    private static void agregarFila(StringBuilder sb, String[] campos) {
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(campos[i].replace("\"", "\"\"")).append('"');
        }
        sb.append('\n');
    }

    private static void escribirTexto(File archivo, String texto)
            throws IOException {
        Files.write(archivo.toPath(), texto.getBytes(StandardCharsets.UTF_8));
    }

    private static void escribirPng(int[][] gris, File archivo)
            throws IOException {
        int alto = gris.length;
        int ancho = gris[0].length;
        BufferedImage imagen =
                new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int v = gris[y][x];
                imagen.setRGB(x, y, (v << 16) | (v << 8) | v);
            }
        }
        ImageIO.write(imagen, "png", archivo);
    }
}
