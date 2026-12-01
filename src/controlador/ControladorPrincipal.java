package controlador;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import modelo.ImageBufferedImage;
import modelo.LectorDeImagen;
import modelo.ModeloImagen;
import modelo.ModificadorBrillo;
import modelo.ModificadorContraste;
import vista.VentanaPrincipal;

/**
 * Controlador de la práctica 1 (patrón MVC).
 *
 * Escucha los eventos que produce la vista (clicks de botones,
 * movimientos de slider) y decide qué clases del modelo invocar,
 * para luego mandar el resultado de vuelta a la vista. Ni la vista
 * ni el modelo se conocen entre sí directamente: todo pasa por
 * esta clase.
 *
 * CAMBIO: la imagen original ya no es un atributo propio sino que
 * vive en ModeloImagen, para que ControladorHistogramas (práctica 2)
 * use la misma imagen abierta desde el menú.
 *
 * @author sdelaot
 */
public class ControladorPrincipal implements ActionListener, ChangeListener {

    private final VentanaPrincipal vista;
    private final ModeloImagen modelo;

    // --- clases del modelo que se usan ---
    private final ImageBufferedImage conversorImagen;
    private final ModificadorBrillo modificadorBrillo;
    private final ModificadorContraste modificadorContraste;

    // --- estado propio de la práctica 1 ---
    private BufferedImage imagenGrisBase;   // gris SIN brillo/contraste aplicado

    public ControladorPrincipal(VentanaPrincipal vista, ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;
        this.conversorImagen = new ImageBufferedImage();
        this.modificadorBrillo = new ModificadorBrillo();
        this.modificadorContraste = new ModificadorContraste();

        registrarListeners();
    }

    private void registrarListeners() {
        vista.getMenuItemAbrir().addActionListener(this);
        vista.getBotonExtraerCanales().addActionListener(this);
        vista.getBotonGenerarGris().addActionListener(this);
        vista.getSliderBrillo().addChangeListener(this);
        vista.getSliderContraste().addChangeListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.getMenuItemAbrir()) {
            abrirImagen();
        } else if (origen == vista.getBotonExtraerCanales()) {
            extraerCanales();
        } else if (origen == vista.getBotonGenerarGris()) {
            generarGris();
        }
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        Object origen = e.getSource();
        if (origen == vista.getSliderBrillo()) {
            aplicarBrillo();
        } else if (origen == vista.getSliderContraste()) {
            aplicarContraste();
        }
    }

    /**
     * Paso 1: abre un JFileChooser, carga la imagen JPEG elegida
     * con LectorDeImagen y la muestra en el lienzo principal.
     */
    private void abrirImagen() {
        JFileChooser selector = vista.getSelectorArchivo();
        int opcion = selector.showOpenDialog(vista);
        if (opcion != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();

        // LectorDeImagen espera una carpeta (path) y un nombre de
        // archivo por separado, así que separamos la ruta elegida.
        String carpeta = archivo.getParent() + File.separator;
        String nombreArchivo = archivo.getName();

        LectorDeImagen lector = new LectorDeImagen(carpeta, nombreArchivo);
        lector.leerBufferedImagen();
        BufferedImage leida = lector.getBufferedImagen();

        if (leida == null) {
            JOptionPane.showMessageDialog(vista,
                    "No se pudo leer la imagen seleccionada.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return; // se conserva la imagen anterior, si la había
        }
        modelo.setImagenOriginal(leida);

        // se limpia cualquier resultado anterior
        imagenGrisBase = null;
        vista.getLienzoOriginal().setImagen(leida);
        vista.getLienzoCanalRojo().setImagen(null);
        vista.getLienzoCanalVerde().setImagen(null);
        vista.getLienzoCanalAzul().setImagen(null);
        vista.getLienzoGris().setImagen(null);
        vista.getLienzoBrillo().setImagen(null);
        vista.getLienzoContraste().setImagen(null);
        vista.getLienzoBrilloColor().setImagen(null);
        vista.getLienzoContrasteColor().setImagen(null);
        vista.getSliderBrillo().setValue(0);
        vista.getSliderContraste().setValue(0);
    }

    /**
     * Paso 2: extrae los canales R, G y B de la imagen original
     * y los muestra cada uno en su propio lienzo.
     */
    private void extraerCanales() {
        if (!validarImagenCargada()) {
            return;
        }
        BufferedImage original = modelo.getImagenOriginal();
        Image canalRojo  = conversorImagen.getImage(original, 1);
        Image canalVerde = conversorImagen.getImage(original, 2);
        Image canalAzul  = conversorImagen.getImage(original, 3);

        vista.getLienzoCanalRojo().setImagen(canalRojo);
        vista.getLienzoCanalVerde().setImagen(canalVerde);
        vista.getLienzoCanalAzul().setImagen(canalAzul);
    }

    /**
     * Paso 3: genera la imagen en niveles de gris usando la media
     * de los tres canales (queCanal = 5 en ImageBufferedImage) y
     * la muestra. Además la convierte de vuelta a BufferedImage y
     * la guarda como base para los pasos de brillo y contraste.
     */
    private void generarGris() {
        if (!validarImagenCargada()) {
            return;
        }
        Image imagenGris =
                conversorImagen.getImage(modelo.getImagenOriginal(), 5);
        vista.getLienzoGris().setImagen(imagenGris);

        // Se necesita como BufferedImage para poder recorrer sus
        // pixeles con getRGB()/setRGB() en los pasos 4 y 5.
        imagenGrisBase = conversorImagen.getBufferedImage(imagenGris);

        vista.getSliderBrillo().setValue(0);
        vista.getSliderContraste().setValue(0);
        vista.getLienzoBrillo().setImagen(imagenGrisBase);
        vista.getLienzoContraste().setImagen(imagenGrisBase);
    }

    /**
     * Paso 4 (y 6 opcional): aplica el valor actual del slider de
     * brillo sobre la imagen gris base y, si ya hay imagen original
     * cargada, también sobre la versión en color.
     */
    private void aplicarBrillo() {
        int valor = vista.getSliderBrillo().getValue();
        vista.getEtiquetaValorBrillo().setText("Brillo: " + valor);

        if (imagenGrisBase != null) {
            BufferedImage resultado =
                    modificadorBrillo.aplicarBrillo(imagenGrisBase, valor);
            vista.getLienzoBrillo().setImagen(resultado);
        }
        if (modelo.hayImagen()) {
            BufferedImage resultadoColor = modificadorBrillo
                    .aplicarBrillo(modelo.getImagenOriginal(), valor);
            vista.getLienzoBrilloColor().setImagen(resultadoColor);
        }
    }

    /**
     * Paso 5 (y 6 opcional): aplica el valor actual del slider de
     * contraste sobre la imagen gris base y sobre la versión en
     * color, de forma análoga a aplicarBrillo().
     */
    private void aplicarContraste() {
        int valor = vista.getSliderContraste().getValue();
        vista.getEtiquetaValorContraste().setText("Contraste: " + valor);

        if (imagenGrisBase != null) {
            BufferedImage resultado = modificadorContraste
                    .aplicarContraste(imagenGrisBase, valor);
            vista.getLienzoContraste().setImagen(resultado);
        }
        if (modelo.hayImagen()) {
            BufferedImage resultadoColor = modificadorContraste
                    .aplicarContraste(modelo.getImagenOriginal(), valor);
            vista.getLienzoContrasteColor().setImagen(resultadoColor);
        }
    }

    private boolean validarImagenCargada() {
        if (!modelo.hayImagen()) {
            JOptionPane.showMessageDialog(vista,
                    "Primero abre una imagen (Archivo > Abrir imagen JPEG...)",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
}
