package controlador;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import modelo.BibliotecaFiltros;
import modelo.DetectorContornos;
import modelo.FiltradorImagen;
import modelo.FiltradorImagen.PostProceso;
import modelo.Filtro;
import modelo.Kernel;
import modelo.ModeloImagen;
import vista.PanelConvolucion;

/**
 * Controlador de convolución y filtros espaciales.
 *
 * - "Convolucionar": lee el kernel escrito por el usuario y lo aplica. - Pasa
 * bajas: muestra la imagen suavizada (aberración) y el contorno |original -
 * filtrada| * ganancia, para uno o todos los filtros. - Pasa altas: muestra la
 * respuesta de uno o todos los filtros.
 *
 * Todo parte de la imagen abierta en ModeloImagen.
 *
 * @author sdelaot
 */
public class ControladorConvolucion implements ActionListener {

    private final PanelConvolucion vista;
    private final ModeloImagen modelo;
    private final FiltradorImagen filtrador = new FiltradorImagen();
    private final DetectorContornos detector = new DetectorContornos();

    public ControladorConvolucion(PanelConvolucion vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;

        vista.getBotonConvolucionar().addActionListener(this);
        vista.getComboBajas().addActionListener(this);
        vista.getBotonAplicarBajas().addActionListener(this);
        vista.getBotonTodasBajas().addActionListener(this);
        vista.getComboAltas().addActionListener(this);
        vista.getBotonAplicarAltas().addActionListener(this);
        vista.getBotonTodasAltas().addActionListener(this);
        vista.getBotonMarr().addActionListener(this);
        vista.getBotonCanny().addActionListener(this);

        mostrarKernelBajas();
        mostrarKernelAltas();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.getBotonConvolucionar()) {
            ejecutarSeguro(() -> convolucionarPropio());
        } else if (origen == vista.getComboBajas()) {
            mostrarKernelBajas();
        } else if (origen == vista.getBotonAplicarBajas()) {
            ejecutarSeguro(() -> aplicarBajas(false));
        } else if (origen == vista.getBotonTodasBajas()) {
            ejecutarSeguro(() -> aplicarBajas(true));
        } else if (origen == vista.getComboAltas()) {
            mostrarKernelAltas();
        } else if (origen == vista.getBotonAplicarAltas()) {
            ejecutarSeguro(() -> aplicarAltas(false));
        } else if (origen == vista.getBotonTodasAltas()) {
            ejecutarSeguro(() -> aplicarAltas(true));
        } else if (origen == vista.getBotonMarr()) {
            ejecutarSeguro(() -> marrHildreth());
        } else if (origen == vista.getBotonCanny()) {
            ejecutarSeguro(() -> canny());
        }
    }

    /**
     * Ejecuta una operación y avisa si falla. Sin esto, un error (por ejemplo
     * falta de memoria con una foto muy grande) solo aparecería en la consola y
     * en pantalla no saldría ninguna imagen.
     */
    private void ejecutarSeguro(Runnable tarea) {
        try {
            tarea.run();
        } catch (OutOfMemoryError e) {
            aviso("No hay memoria suficiente para procesar esta imagen.\n"
                    + "Activa \"Reducir imágenes grandes\" o baja el "
                    + "tamaño máximo de trabajo.");
        } catch (RuntimeException e) {
            e.printStackTrace();
            aviso("Ocurrió un error al filtrar la imagen: " + e);
        }
    }

    private void mostrarKernelBajas() {
        Filtro f = vista.getFiltroBajas();
        if (f != null) {
            vista.setTextoKernelBajas(f.aTexto());
        }
    }

    private void mostrarKernelAltas() {
        Filtro f = vista.getFiltroAltas();
        if (f != null) {
            vista.setTextoKernelAltas(f.aTexto());
        }
    }

    // ------------------------------------------------------------
    //  1. Kernel propio
    // ------------------------------------------------------------
    private void convolucionarPropio() {
        if (!validarImagen()) {
            return;
        }
        Kernel kernel;
        try {
            double divisor = Double.parseDouble(
                    vista.getDivisor().trim().replace(',', '.'));
            kernel = Kernel.desdeTexto(vista.getTextoKernel(), divisor);
        } catch (NumberFormatException e) {
            aviso("El divisor debe ser un número.");
            return;
        } catch (IllegalArgumentException e) {
            aviso(e.getMessage());
            return;
        }
        Filtro filtro = new Filtro("Kernel propio", Filtro.Combinacion.UNICO,
                "Kernel escrito por el usuario.", kernel);

        float[][][] entrada = canales();
        float[][][] salida = filtrador.filtrar(entrada, filtro,
                vista.getBorde(), vista.isConvolucion());

        List<String> titulos = new ArrayList<>();
        List<Image> imagenes = new ArrayList<>();
        titulos.add("Entrada");
        imagenes.add(filtrador.aImagen(entrada, PostProceso.RECORTAR));
        titulos.add("Resultado (kernel " + kernel.getAncho() + "x"
                + kernel.getAlto() + ")");
        imagenes.add(filtrador.aImagen(salida, vista.getPostProceso()));
        vista.mostrarPropio(titulos, imagenes);
    }

    // ------------------------------------------------------------
    //  2. Pasa bajas
    // ------------------------------------------------------------
    private void aplicarBajas(boolean todos) {
        if (!validarImagen()) {
            return;
        }
        List<Filtro> filtros = todos ? BibliotecaFiltros.pasaBajas()
                : Collections.singletonList(vista.getFiltroBajas());
        double ganancia = vista.getGanancia();

        float[][][] entrada = canales();
        List<String> titulos = new ArrayList<>();
        List<Image> imagenes = new ArrayList<>();
        titulos.add("Original (entrada)");
        imagenes.add(filtrador.aImagen(entrada, PostProceso.RECORTAR));

        for (Filtro f : filtros) {
            float[][][] salida = filtrador.filtrar(entrada, f,
                    vista.getBorde(), vista.isConvolucion());
            // los pasa bajas no dan negativos: siempre se recorta
            titulos.add(f.getNombre() + " - suavizada");
            imagenes.add(filtrador.aImagen(salida, PostProceso.RECORTAR));
            titulos.add(String.format(Locale.US,
                    "%s - contorno |A - filtrada| x%.0f",
                    f.getNombre(), ganancia));
            imagenes.add(filtrador.contorno(entrada, salida, ganancia));
        }
        vista.mostrarBajas(titulos, imagenes);
    }

    // ------------------------------------------------------------
    //  3. Pasa altas
    // ------------------------------------------------------------
    private void aplicarAltas(boolean todos) {
        if (!validarImagen()) {
            return;
        }
        List<Filtro> filtros = todos ? BibliotecaFiltros.pasaAltas()
                : Collections.singletonList(vista.getFiltroAltas());

        float[][][] entrada = canales();
        List<String> titulos = new ArrayList<>();
        List<Image> imagenes = new ArrayList<>();
        titulos.add("Original (entrada)");
        imagenes.add(filtrador.aImagen(entrada, PostProceso.RECORTAR));

        for (Filtro f : filtros) {
            float[][][] salida = filtrador.filtrar(entrada, f,
                    vista.getBorde(), vista.isConvolucion());
            titulos.add(f.getNombre());
            imagenes.add(filtrador.aImagen(salida, vista.getPostProceso()));
        }
        vista.mostrarAltas(titulos, imagenes);
    }

    // ------------------------------------------------------------
    /**
     * Canales de la imagen de trabajo: la original, o una versión reducida si
     * es muy grande (así el filtrado es rápido y no falta memoria).
     */
    private float[][][] canales() {
        return canales(vista.isGris());
    }

    private float[][][] canales(boolean gris) {
        BufferedImage original = modelo.getImagenOriginal();
        BufferedImage trabajo = filtrador.reducir(original, vista.getMaxLado());
        String texto = "Imagen de trabajo: " + trabajo.getWidth() + "x"
                + trabajo.getHeight() + " px";
        if (trabajo != original) {
            texto += " (reducida desde " + original.getWidth() + "x"
                    + original.getHeight() + ")";
        }
        vista.setEstado(texto);
        return filtrador.extraerCanales(trabajo, gris);
    }

    private boolean validarImagen() {
        if (!modelo.hayImagen()) {
            aviso("Primero abre una imagen (Archivo > Abrir imagen JPEG...)");
            return false;
        }
        return true;
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(
                SwingUtilities.getWindowAncestor(vista), mensaje,
                "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void marrHildreth() {
        if (!validarImagen()) {
            return;
        }
        float[][] f = canales(true)[0];
        double sigma = vista.getSigma();
        float[][] suave = detector.suavizar(f, sigma, vista.getBorde());
        float[][] lap = detector.laplaciano(suave, vista.getBorde());
        float[][] ceros0 = detector.crucesPorCero(lap, 0);
        float[][] cerosU = detector.crucesPorCero(lap, vista.getUmbralMH() / 100.0);

        List<String> t = new ArrayList<>();
        List<Image> im = new ArrayList<>();
        t.add("Entrada (gris)");
        im.add(filtrador.aImagen(new float[][][]{f}, PostProceso.RECORTAR));
        t.add(String.format(Locale.US, "1. Suavizada (Gauss, sigma %.1f)", sigma));
        im.add(filtrador.aImagen(new float[][][]{suave}, PostProceso.RECORTAR));
        t.add("2. Laplaciano (normalizado)");
        im.add(filtrador.aImagen(new float[][][]{lap}, PostProceso.NORMALIZAR));
        t.add("3. Cruces por cero, umbral 0");
        im.add(filtrador.aImagen(new float[][][]{ceros0}, PostProceso.RECORTAR));
        t.add(String.format(Locale.US, "3. Cruces por cero, umbral %.0f%%",
                vista.getUmbralMH()));
        im.add(filtrador.aImagen(new float[][][]{cerosU}, PostProceso.RECORTAR));
        vista.mostrarContornos(t, im);
    }

    private void canny() {
        if (!validarImagen()) {
            return;
        }
        float[][] f = canales(true)[0];
        float[][][] r = detector.canny(f, vista.getSigma(),
                vista.getBajo() / 100.0, vista.getAlto() / 100.0, vista.getBorde());

        List<String> t = new ArrayList<>();
        List<Image> im = new ArrayList<>();
        t.add("Entrada (gris)");
        im.add(filtrador.aImagen(new float[][][]{f}, PostProceso.RECORTAR));
        t.add("2. Magnitud del gradiente (normalizada)");
        im.add(filtrador.aImagen(new float[][][]{r[0]}, PostProceso.NORMALIZAR));
        t.add("3. Supresión no máxima (normalizada)");
        im.add(filtrador.aImagen(new float[][][]{r[1]}, PostProceso.NORMALIZAR));
        t.add("4. Canny final (histéresis)");
        im.add(filtrador.aImagen(new float[][][]{r[2]}, PostProceso.RECORTAR));
        vista.mostrarContornos(t, im);
    }
}
