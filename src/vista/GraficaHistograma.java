package vista;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Locale;
import javax.swing.JPanel;

/**
 * Dibuja un vector de 256 valores como gráfica de barras.
 * Sirve para las tres gráficas de la práctica: histograma h(i),
 * probabilidad p(i) y densidad de potencia d(i); solo cambian los
 * datos, el título y el color.
 *
 * Opcionalmente marca la media (línea amarilla) y la banda
 * media +/- desviación estándar (zona translúcida), que es la forma
 * gráfica de mostrar las propiedades del histograma.
 *
 * Es un JPanel (no un Canvas) porque es un componente ligero y
 * convive bien con el JTabbedPane de la ventana.
 *
 * @author sdelaot
 */
public class GraficaHistograma extends JPanel {

    private static final int MARGEN_IZQ = 50;
    private static final int MARGEN_DER = 8;
    private static final int MARGEN_SUP = 20;
    private static final int MARGEN_INF = 20;

    private double[] datos;
    private final String titulo;
    private final Color colorBarras;

    private boolean mostrarMarcas;
    private double media;
    private double desviacion;

    public GraficaHistograma(String titulo, Color colorBarras,
            int ancho, int alto) {
        this.titulo = titulo;
        this.colorBarras = colorBarras;
        setPreferredSize(new Dimension(ancho, alto));
        setBackground(new Color(30, 30, 30));
    }

    /** Cambia los datos (null limpia la gráfica). */
    public void setDatos(double[] datos) {
        this.datos = datos;
        repaint();
    }

    /** Activa la marca de media y de media +/- desviación. */
    public void setMarcas(double media, double desviacion) {
        this.mostrarMarcas = true;
        this.media = media;
        this.desviacion = desviacion;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));

        g2.setColor(Color.WHITE);
        g2.drawString(titulo, 6, 13);

        if (datos == null) {
            g2.drawString("Sin datos", MARGEN_IZQ, getHeight() / 2);
            g2.dispose();
            return;
        }

        int areaX = MARGEN_IZQ;
        int areaY = MARGEN_SUP;
        int areaW = getWidth() - MARGEN_IZQ - MARGEN_DER;
        int areaH = getHeight() - MARGEN_SUP - MARGEN_INF;
        if (areaW <= 0 || areaH <= 0) {
            g2.dispose();
            return;
        }

        double max = 0;
        for (double v : datos) {
            if (v > max) {
                max = v;
            }
        }
        if (max <= 0) {
            max = 1;
        }

        // barras: el nivel i ocupa el intervalo [i, i+1) del eje X
        g2.setColor(colorBarras);
        for (int i = 0; i < datos.length; i++) {
            int x1 = areaX + i * areaW / datos.length;
            int x2 = areaX + (i + 1) * areaW / datos.length;
            int alturaBarra = (int) (datos[i] / max * areaH);
            g2.fillRect(x1, areaY + areaH - alturaBarra,
                    Math.max(1, x2 - x1), alturaBarra);
        }

        if (mostrarMarcas) {
            double ini = Math.max(0, media - desviacion);
            double fin = Math.min(datos.length, media + desviacion + 1);
            int xIni = areaX + (int) (ini / datos.length * areaW);
            int xFin = areaX + (int) (fin / datos.length * areaW);
            g2.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, 0.25f));
            g2.setColor(Color.YELLOW);
            g2.fillRect(xIni, areaY, Math.max(1, xFin - xIni), areaH);
            g2.setComposite(AlphaComposite.SrcOver);
            int xMedia = areaX
                    + (int) ((media + 0.5) / datos.length * areaW);
            g2.drawLine(xMedia, areaY, xMedia, areaY + areaH);
        }

        // ejes y etiquetas
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawLine(areaX, areaY, areaX, areaY + areaH);
        g2.drawLine(areaX, areaY + areaH, areaX + areaW, areaY + areaH);
        g2.setColor(Color.WHITE);
        g2.drawString(formatear(max), 2, areaY + 8);
        g2.drawString("0", 2, areaY + areaH);
        g2.drawString("0", areaX, areaY + areaH + 13);
        g2.drawString("128", areaX + areaW / 2 - 8, areaY + areaH + 13);
        g2.drawString("255", areaX + areaW - 20, areaY + areaH + 13);
        g2.dispose();
    }

    private String formatear(double v) {
        if (v >= 100) {
            return String.format(Locale.US, "%.0f", v);
        }
        if (v < 0.001) {
            return String.format(Locale.US, "%.1e", v);
        }
        return String.format(Locale.US, "%.4f", v);
    }
}
