package controlador;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import modelo.CalculadorDensidadPotencia;
import modelo.CalculadorHistograma;
import modelo.CalculadorProbabilidad;
import modelo.ConversorEspacioColor;
import modelo.EcualizadorHistograma;
import modelo.ModeloImagen;
import modelo.ModificadorHistograma;
import modelo.PropiedadesHistograma;
import modelo.TipoEcualizacion;
import vista.PanelEcualizacion;

/**
 * Controlador de la práctica 7 (modificación del histograma 2).
 *
 * Aplica el algoritmo del tema 2.4.3 a la imagen A en niveles de gris:
 *   1. histograma  2. probabilidad P(i)  3. acumulada D(i)
 *   4. LUT con la función de transferencia elegida (tabla 2.2)
 *   5. aplicar la LUT a cada pixel (redondeo al entero más cercano).
 *
 * @author sdelaot
 */
public class ControladorEcualizacion implements ActionListener {

    private final PanelEcualizacion vista;
    private final ModeloImagen modelo;

    private final ConversorEspacioColor conversor =
            new ConversorEspacioColor();
    private final CalculadorHistograma calcHistograma =
            new CalculadorHistograma();
    private final CalculadorProbabilidad calcProbabilidad =
            new CalculadorProbabilidad();
    private final CalculadorDensidadPotencia calcAcumulada =
            new CalculadorDensidadPotencia();
    private final EcualizadorHistograma ecualizador =
            new EcualizadorHistograma();
    private final ModificadorHistograma modificador =
            new ModificadorHistograma();

    public ControladorEcualizacion(PanelEcualizacion vista,
            ModeloImagen modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.getBotonAplicar().addActionListener(this);
        vista.getBotonComparar().addActionListener(this);
        vista.getComboTipo().addActionListener(this);
        actualizarControles();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == vista.getComboTipo()) {
            actualizarControles();
        } else if (origen == vista.getBotonAplicar()) {
            aplicarUna();
        } else if (origen == vista.getBotonComparar()) {
            aplicarTodas();
        }
    }

    /** Muestra la fórmula y habilita solo los parámetros que se usan. */
    private void actualizarControles() {
        TipoEcualizacion tipo = vista.getTipo();
        vista.setFormula(tipo.getFormula());
        vista.setParametrosActivos(
                tipo == TipoEcualizacion.EXPONENCIAL,
                tipo == TipoEcualizacion.RAYLEIGH,
                tipo == TipoEcualizacion.HIPERBOLICA_RAICES);
    }

    // ------------------------------------------------------------

    private void aplicarUna() {
        if (!validar()) {
            return;
        }
        TipoEcualizacion tipo = vista.getTipo();
        int[][] gris = grisA();
        int[] h = calcHistograma.calcular(gris);
        double[] d = acumulada(h);

        double[] f = ecualizador.tabla(d, tipo, vista.getFmin(),
                vista.getFmax(), alfaPara(tipo), vista.getPotencia());
        int[][] resultado = modificador.aplicarTabla(gris,
                ecualizador.aEnteros(f));
        int[] hResultado = calcHistograma.calcular(resultado);

        vista.mostrarUna(conversor.aImagen(gris, 0), aDouble(h), d,
                conversor.aImagen(resultado, 0), aDouble(hResultado), f);

        PropiedadesHistograma antes = new PropiedadesHistograma(h);
        PropiedadesHistograma despues =
                new PropiedadesHistograma(hResultado);
        String nota = (tipo == TipoEcualizacion.HIPERBOLICA_LOG
                && vista.getFmin() < 1)
                ? "   (logarítmica: fmin se tomó como 1)" : "";
        vista.setEstado(String.format(Locale.US,
                "Media %.1f -> %.1f   |   Desv. est. %.1f -> %.1f   |   "
                + "Entropía %.2f -> %.2f bits%s",
                antes.getMedia(), despues.getMedia(),
                antes.getDesviacion(), despues.getDesviacion(),
                antes.getEntropia(), despues.getEntropia(), nota));
    }

    private void aplicarTodas() {
        if (!validar()) {
            return;
        }
        TipoEcualizacion[] tipos = TipoEcualizacion.values();
        int[][] gris = grisA();
        int[] h = calcHistograma.calcular(gris);
        double[] d = acumulada(h);

        Image[] imagenes = new Image[tipos.length + 1];
        double[][] histogramas = new double[tipos.length + 1][];
        imagenes[0] = conversor.aImagen(gris, 0);
        histogramas[0] = aDouble(h);

        for (int i = 0; i < tipos.length; i++) {
            double[] f = ecualizador.tabla(d, tipos[i], vista.getFmin(),
                    vista.getFmax(), alfaPara(tipos[i]),
                    vista.getPotencia());
            int[][] resultado = modificador.aplicarTabla(gris,
                    ecualizador.aEnteros(f));
            imagenes[i + 1] = conversor.aImagen(resultado, 0);
            histogramas[i + 1] = aDouble(calcHistograma.calcular(resultado));
        }
        vista.mostrarComparacion(imagenes, histogramas);
    }

    // ------------------------------------------------------------

    private double alfaPara(TipoEcualizacion tipo) {
        return (tipo == TipoEcualizacion.RAYLEIGH)
                ? vista.getAlfaRayleigh() : vista.getAlfaExponencial();
    }

    private int[][] grisA() {
        return conversor.aGris(modelo.getImagenOriginal(),
                vista.getMetodoGris());
    }

    /** Pasos 2 y 3 del algoritmo: P(i) y D(i). */
    private double[] acumulada(int[] histograma) {
        return calcAcumulada.distribucionAcumulada(
                calcProbabilidad.calcular(histograma));
    }

    private double[] aDouble(int[] origen) {
        double[] destino = new double[origen.length];
        for (int i = 0; i < origen.length; i++) {
            destino[i] = origen[i];
        }
        return destino;
    }

    private boolean validar() {
        if (!modelo.hayImagen()) {
            aviso("Primero abre una imagen (Archivo > Abrir imagen JPEG...)");
            return false;
        }
        if (vista.getFmin() >= vista.getFmax()) {
            aviso("fmin debe ser menor que fmax.");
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
