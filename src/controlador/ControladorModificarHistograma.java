package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import modelo.CalculadorDensidadPotencia;
import modelo.CalculadorHistograma;
import modelo.CalculadorProbabilidad;
import modelo.ConversorEspacioColor;
import modelo.LectorDeImagen;
import modelo.ModeloImagen;
import modelo.ModificadorHistograma;
import modelo.PropiedadesHistograma;
import vista.PanelAntesDespues;
import vista.PanelModificarHistograma;

/**
 * Controlador de la práctica 6 (modificación del histograma).
 *
 * Todas las operaciones parten de la imagen A en niveles de gris (la del
 * menú Archivo, con el método de gris elegido en el combo), y cada una se
 * calcula desde la original, sin encadenarse con la anterior.
 *
 *   1. Desplazamiento: g' = g + d.
 *   2. Expansión / contracción: g' = media + k (g - media).
 *   3. Igualación: hi -> p(hi) -> D(p(hi)) -> g' = round(255 D(g)).
 *   4. Correspondencia entre A y B con sus acumuladas.
 *
 * @author sdelaot
 */
public class ControladorModificarHistograma implements ActionListener {

    private final PanelModificarHistograma vista;
    private final ModeloImagen modelo;

    private final ConversorEspacioColor conversor =
            new ConversorEspacioColor();
    private final CalculadorHistograma calcHistograma =
            new CalculadorHistograma();
    private final CalculadorProbabilidad calcProbabilidad =
            new CalculadorProbabilidad();
    private final CalculadorDensidadPotencia calcAcumulada =
            new CalculadorDensidadPotencia();
    private final ModificadorHistograma modificador =
            new ModificadorHistograma();

    private BufferedImage imagenB;

    public ControladorModificarHistograma(PanelModificarHistograma vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.getBotonIzquierda().addActionListener(this);
        vista.getBotonDerecha().addActionListener(this);
        vista.getBotonExpandir().addActionListener(this);
        vista.getBotonContraer().addActionListener(this);
        vista.getBotonIgualar().addActionListener(this);
        vista.getBotonAbrirB().addActionListener(this);
        vista.getBotonCorrespondencia().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.getBotonIzquierda()) {
            desplazar(-1);
        } else if (origen == vista.getBotonDerecha()) {
            desplazar(1);
        } else if (origen == vista.getBotonExpandir()) {
            ajustarContraste(true);
        } else if (origen == vista.getBotonContraer()) {
            ajustarContraste(false);
        } else if (origen == vista.getBotonIgualar()) {
            igualar();
        } else if (origen == vista.getBotonAbrirB()) {
            abrirImagenB();
        } else if (origen == vista.getBotonCorrespondencia()) {
            corresponder();
        }
    }

    // ------------------------------------------------------------
    //  1. Desplazamiento
    // ------------------------------------------------------------

    private void desplazar(int signo) {
        if (!validarImagenA()) {
            return;
        }
        int[][] gris = grisA();
        int d = signo * vista.getCantidad();
        int[][] resultado = modificador.desplazar(gris, d);

        PropiedadesHistograma antes = propiedades(gris);
        PropiedadesHistograma despues = propiedades(resultado);
        String extra = String.format(Locale.US,
                "%n%nDesplazamiento: %+d%nMedia esperada: %.3f%n"
                + "(la asimetría solo cambia si hay recorte en 0 o 255)",
                d, antes.getMedia() + d);

        PanelAntesDespues panel = vista.getPanelDesplazamiento();
        mostrarAntes(panel, gris, antes,
                "%n%n" + interpretarAsimetria(antes.getAsimetria()));
        mostrarDespues(panel, resultado, despues,
                (d < 0 ? "Desplazada a la izquierda " : "Desplazada a la derecha ")
                + Math.abs(d), extra);
    }

    /** Lectura de la asimetría para decidir hacia dónde desplazar. */
    private String interpretarAsimetria(double asimetria) {
        if (asimetria > 0.5) {
            return "Asimetría > 0: histograma cargado a la izquierda "
                    + "(imagen oscura); suele convenir desplazar a la derecha.";
        }
        if (asimetria < -0.5) {
            return "Asimetría < 0: histograma cargado a la derecha "
                    + "(imagen clara); suele convenir desplazar a la izquierda.";
        }
        return "Asimetría cercana a 0: histograma casi simétrico.";
    }

    // ------------------------------------------------------------
    //  2. Expansión / contracción
    // ------------------------------------------------------------

    private void ajustarContraste(boolean expandir) {
        if (!validarImagenA()) {
            return;
        }
        double k = vista.getFactor();
        double factor = expandir ? k : 1.0 / k;
        int[][] gris = grisA();
        int[][] resultado = modificador.ajustarContraste(gris, factor);

        PropiedadesHistograma antes = propiedades(gris);
        PropiedadesHistograma despues = propiedades(resultado);
        String extra = String.format(Locale.US,
                "%n%nFactor aplicado: %.3f%nVarianza esperada (k^2 * var): "
                + "%.3f%n(menor si hay recorte en 0 o 255)",
                factor, factor * factor * antes.getVarianza());

        PanelAntesDespues panel = vista.getPanelContraste();
        mostrarAntes(panel, gris, antes, "");
        mostrarDespues(panel, resultado, despues,
                String.format(Locale.US, expandir
                        ? "Expandida (k = %.2f)" : "Contraída (k = %.2f)",
                        factor), extra);
    }

    // ------------------------------------------------------------
    //  3. Igualación
    // ------------------------------------------------------------

    private void igualar() {
        if (!validarImagenA()) {
            return;
        }
        int[][] gris = grisA();

        int[] h = calcHistograma.calcular(gris);              // 3.1
        double[] p = calcProbabilidad.calcular(h);            // 3.2
        double[] d = calcAcumulada.distribucionAcumulada(p);  // 3.3
        int[] tabla = modificador.tablaIgualacion(d);         // 3.4
        int[][] igualada = modificador.aplicarTabla(gris, tabla);

        int[] hIgualado = calcHistograma.calcular(igualada);
        double[] dIgualada = calcAcumulada.distribucionAcumulada(
                calcProbabilidad.calcular(hIgualado));

        PropiedadesHistograma antes = new PropiedadesHistograma(h);
        PropiedadesHistograma despues = new PropiedadesHistograma(hIgualado);
        String texto = String.format(Locale.US,
                "%-10s %9s %9s%n%-10s %9.2f %9.2f%n%-10s %9.2f %9.2f%n"
                + "%-10s %9.3f %9.3f%n%-10s %9.3f %9.3f%n%n"
                + "Transformación:%ng' = round(255 * D(g))",
                "", "Antes", "Después",
                "Media", antes.getMedia(), despues.getMedia(),
                "Desv. est.", antes.getDesviacion(), despues.getDesviacion(),
                "Asimetría", antes.getAsimetria(), despues.getAsimetria(),
                "Entropía", antes.getEntropia(), despues.getEntropia());

        vista.mostrarIgualacion(conversor.aImagen(gris, 0),
                aDouble(h), p, d,
                conversor.aImagen(igualada, 0),
                aDouble(hIgualado), dIgualada, texto);
    }

    // ------------------------------------------------------------
    //  4. Correspondencia entre dos imágenes
    // ------------------------------------------------------------

    private void abrirImagenB() {
        JFileChooser selector = vista.getSelectorArchivo();
        int opcion = selector.showOpenDialog(
                SwingUtilities.getWindowAncestor(vista));
        if (opcion != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        LectorDeImagen lector = new LectorDeImagen(
                archivo.getParent() + File.separator, archivo.getName());
        lector.leerBufferedImagen();
        BufferedImage leida = lector.getBufferedImagen();
        if (leida == null) {
            aviso("No se pudo leer la imagen seleccionada.");
            return;
        }
        imagenB = leida;
        vista.setTextoImagenB("Imagen B: " + archivo.getName());
    }

    private void corresponder() {
        if (!validarImagenA()) {
            return;
        }
        if (imagenB == null) {
            aviso("Primero abre la imagen B (botón \"Abrir imagen B...\").");
            return;
        }
        int[][] grisA = grisA();
        int[][] grisB = conversor.aGris(imagenB, vista.getMetodoGris());

        int[] hA = calcHistograma.calcular(grisA);
        int[] hB = calcHistograma.calcular(grisB);
        double[] dA = calcAcumulada.distribucionAcumulada(
                calcProbabilidad.calcular(hA));
        double[] dB = calcAcumulada.distribucionAcumulada(
                calcProbabilidad.calcular(hB));

        // A toma el histograma de B, y B toma el de A
        int[][] aPrima = modificador.aplicarTabla(grisA,
                modificador.tablaCorrespondencia(dA, dB));
        int[][] bPrima = modificador.aplicarTabla(grisB,
                modificador.tablaCorrespondencia(dB, dA));

        vista.mostrarCorrespondencia(
                conversor.aImagen(grisA, 0), aDouble(hA),
                conversor.aImagen(aPrima, 0),
                aDouble(calcHistograma.calcular(aPrima)),
                conversor.aImagen(grisB, 0), aDouble(hB),
                conversor.aImagen(bPrima, 0),
                aDouble(calcHistograma.calcular(bPrima)));
    }

    // ------------------------------------------------------------
    //  apoyo
    // ------------------------------------------------------------

    private int[][] grisA() {
        return conversor.aGris(modelo.getImagenOriginal(),
                vista.getMetodoGris());
    }

    private PropiedadesHistograma propiedades(int[][] canal) {
        return new PropiedadesHistograma(calcHistograma.calcular(canal));
    }

    private void mostrarAntes(PanelAntesDespues panel, int[][] canal,
            PropiedadesHistograma prop, String extra) {
        panel.mostrarAntes(conversor.aImagen(canal, 0),
                aDouble(calcHistograma.calcular(canal)),
                prop.getMedia(), prop.getDesviacion(),
                prop.aTexto() + String.format(extra));
    }

    private void mostrarDespues(PanelAntesDespues panel, int[][] canal,
            PropiedadesHistograma prop, String titulo, String extra) {
        panel.mostrarDespues(titulo, conversor.aImagen(canal, 0),
                aDouble(calcHistograma.calcular(canal)),
                prop.getMedia(), prop.getDesviacion(),
                prop.aTexto() + extra);
    }

    private double[] aDouble(int[] origen) {
        double[] destino = new double[origen.length];
        for (int i = 0; i < origen.length; i++) {
            destino[i] = origen[i];
        }
        return destino;
    }

    private boolean validarImagenA() {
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
}
