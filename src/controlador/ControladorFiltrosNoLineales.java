package controlador;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import modelo.ConversorEspacioColor;
import modelo.ExperimentoRuido;
import modelo.ExperimentoRuido.FilaResultado;
import modelo.ExportadorResultados;
import modelo.FiltradorImagen;
import modelo.FiltradorNoLineal;
import modelo.ModeloImagen;
import modelo.TipoFiltroNoLineal;
import modelo.TipoRuido;
import vista.PanelFiltrosNoLineales;

/**
 * Controlador de la práctica de filtros no lineales.
 *
 *   1. "Generar ruidos": toma la imagen abierta, la pasa a gris, y crea
 *      una imagen ruidosa por cada tipo de ruido con los parámetros de
 *      pantalla.
 *   2. "Aplicar todos los filtros": pasa cada imagen ruidosa por cada
 *      filtro (en un hilo aparte para no congelar la ventana) y calcula
 *      las métricas de los puntos 3.1 a 3.4.
 *   3. "Guardar resultados": imágenes, parámetros y tablas a disco.
 *
 * @author sdelaot
 */
public class ControladorFiltrosNoLineales implements ActionListener {

    private final PanelFiltrosNoLineales vista;
    private final ModeloImagen modelo;

    private final ConversorEspacioColor conversor =
            new ConversorEspacioColor();
    private final FiltradorImagen reductor = new FiltradorImagen();

    private ExperimentoRuido experimento;

    public ControladorFiltrosNoLineales(PanelFiltrosNoLineales vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.getBotonGenerar().addActionListener(this);
        vista.getBotonFiltrar().addActionListener(this);
        vista.getBotonGuardar().addActionListener(this);
        vista.getComboRuido().addActionListener(this);
        vista.getComboFiltro().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.getBotonGenerar()) {
            generarRuidos();
        } else if (origen == vista.getBotonFiltrar()) {
            aplicarFiltros();
        } else if (origen == vista.getBotonGuardar()) {
            guardar();
        } else if (origen == vista.getComboRuido()
                || origen == vista.getComboFiltro()) {
            refrescarSeleccion();
        }
    }

    // ------------------------------------------------------------
    //  1. Generar ruidos
    // ------------------------------------------------------------

    private void generarRuidos() {
        if (!modelo.hayImagen()) {
            aviso("Primero abre una imagen (Archivo > Abrir imagen JPEG...)");
            return;
        }
        BufferedImage trabajo = reductor.reducir(modelo.getImagenOriginal(),
                vista.getMaxLado());
        int[][] gris = conversor.aGris(trabajo, vista.getMetodoGris());

        experimento = new ExperimentoRuido(gris, vista.leerParametros());
        experimento.generarRuidos();

        List<String> titulos = new ArrayList<>();
        List<Image> imagenes = new ArrayList<>();
        titulos.add("Original (gris)");
        imagenes.add(conversor.aImagen(gris, 0));
        for (TipoRuido r : TipoRuido.values()) {
            titulos.add(String.format(Locale.US, "%s: %d px modificados "
                    + "(%.2f %%)", r.getNombre(),
                    experimento.getModificadosRuido(r),
                    experimento.porcentaje(
                            experimento.getModificadosRuido(r))));
            imagenes.add(conversor.aImagen(experimento.getRuidosa(r), 0));
        }
        vista.mostrarGaleria(titulos, imagenes);
        refrescarTablas();
        refrescarSeleccion();
        vista.setEstado("Imagen de trabajo " + experimento.getAncho() + "x"
                + experimento.getAlto() + " px. Ruidos generados.");
    }

    // ------------------------------------------------------------
    //  2. Aplicar filtros (hilo de fondo)
    // ------------------------------------------------------------

    private void aplicarFiltros() {
        if (experimento == null) {
            aviso("Primero genera los ruidos (botón \"1. Generar ruidos\").");
            return;
        }
        final ExperimentoRuido exp = experimento;
        final int tamano = vista.getTamano();
        final FiltradorNoLineal.Forma forma = vista.getForma();
        final int alfaP = vista.getAlfaP();
        final double contraP = vista.getContraP();
        final int total = TipoRuido.values().length
                * TipoFiltroNoLineal.values().length;

        vista.setBotonesActivos(false);
        SwingWorker<Void, Integer> tarea = new SwingWorker<Void, Integer>() {
            @Override
            protected Void doInBackground() {
                exp.aplicarFiltros(tamano, forma, alfaP, contraP,
                        (hecho, t) -> publish(hecho));
                return null;
            }

            @Override
            protected void process(List<Integer> trozos) {
                vista.setEstado("Filtrando " + trozos.get(trozos.size() - 1)
                        + " de " + total + "...");
            }

            @Override
            protected void done() {
                vista.setBotonesActivos(true);
                try {
                    get();
                    refrescarTablas();
                    refrescarSeleccion();
                    vista.setEstado("Listo: " + exp.getConfiguracion());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    if (ex.getCause() instanceof OutOfMemoryError) {
                        aviso("No hay memoria suficiente. Baja el lado "
                                + "máximo de la imagen de trabajo.");
                    } else {
                        ex.printStackTrace();
                        aviso("Ocurrió un error al filtrar: " + ex.getCause());
                    }
                    vista.setEstado(" ");
                }
            }
        };
        tarea.execute();
    }

    // ------------------------------------------------------------
    //  3. Guardar
    // ------------------------------------------------------------

    private void guardar() {
        if (experimento == null) {
            aviso("Primero genera los ruidos (botón \"1. Generar ruidos\").");
            return;
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Elige dónde crear la carpeta de resultados");
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (selector.showSaveDialog(SwingUtilities.getWindowAncestor(vista))
                != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File carpeta = new File(selector.getSelectedFile(),
                "practica_filtros_no_lineales");
        try {
            String resumen = ExportadorResultados.guardar(carpeta, experimento);
            JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(vista), resumen,
                    "Resultados guardados", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            aviso("No se pudo guardar: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------
    //  Pantalla
    // ------------------------------------------------------------

    private void refrescarTablas() {
        if (experimento == null) {
            return;
        }
        vista.mostrarTablas(experimento.encabezadosTabla(),
                experimento.tabla(), experimento.encabezadosMatriz(),
                experimento.matriz());
    }

    /** Muestra el par (ruido, filtro) elegido con sus métricas. */
    private void refrescarSeleccion() {
        if (experimento == null) {
            return;
        }
        TipoRuido ruido = vista.getRuido();
        TipoFiltroNoLineal filtro = vista.getFiltro();
        int[][] limpia = experimento.getLimpia(ruido, filtro);
        FilaResultado fila = experimento.buscar(ruido, filtro);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US,
                "Imagen: %d x %d = %d píxeles%n", experimento.getAncho(),
                experimento.getAlto(), experimento.getTotalPixeles()));
        sb.append("Ruido: ").append(ruido.getNombre()).append("  (")
          .append(experimento.getParametros().describir(ruido))
          .append(")\n");
        long mr = experimento.getModificadosRuido(ruido);
        sb.append(String.format(Locale.US,
                "3.1 Píxeles modificados con ruido : %d%n", mr));
        sb.append(String.format(Locale.US,
                "3.2 Porcentaje modificado         : %.2f %%%n",
                experimento.porcentaje(mr)));
        String tituloLimpia = "Filtrada (aún no se aplican los filtros)";
        if (fila != null) {
            tituloLimpia = "Filtrada: " + filtro.getNombre();
            sb.append("\nFiltro: ").append(filtro.getNombre()).append(" - ")
              .append(filtro.getDescripcion()).append('\n');
            sb.append(experimento.getConfiguracion()).append('\n');
            sb.append(String.format(Locale.US,
                    "3.3 Píxeles modificados tras filtrar: %d (%.2f %%)%n",
                    fila.modFiltrada, fila.pctFiltrada));
            sb.append(String.format(Locale.US,
                    "3.4 Reducción: %.2f puntos porcentuales "
                    + "(%.2f %% del porcentaje inicial)%n",
                    fila.getReduccionPuntos(), fila.getReduccionRelativa()));
            if (fila.getReduccionPuntos() < 0) {
                sb.append("    (negativo: el filtro dejó más píxeles "
                        + "distintos de la original que el ruido)\n");
            }
        }
        vista.mostrarSeleccion("Original (gris)",
                conversor.aImagen(experimento.getOriginal(), 0),
                "Con ruido: " + ruido.getNombre(),
                conversor.aImagen(experimento.getRuidosa(ruido), 0),
                tituloLimpia,
                limpia == null ? null : conversor.aImagen(limpia, 0),
                sb.toString());
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(
                SwingUtilities.getWindowAncestor(vista), mensaje,
                "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
