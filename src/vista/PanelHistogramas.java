package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

/**
 * Pestaña de la práctica de histogramas (solo vista, sin lógica).
 *
 * Distribución:
 *   - Arriba: combo para elegir el método de gris y botón "Calcular".
 *   - Fila de 4 columnas (Rojo, Verde, Azul, Gris): cada una con la
 *     imagen del canal y el texto de sus propiedades (punto 3).
 *   - Debajo, pestañas internas, cada una con 4 gráficas:
 *       3. Histograma (con media y desviación marcadas)
 *       4. Probabilidad de aparición
 *       5. Densidad de potencia
 *
 * @author sdelaot
 */
public class PanelHistogramas extends JPanel {

    public static final int COLUMNAS = 4;     // R, G, B, gris
    public static final int INDICE_GRIS = 3;

    private static final String[] NOMBRES = {
        "Canal Rojo", "Canal Verde", "Canal Azul", "Niveles de gris"
    };
    private static final Color[] COLORES = {
        new Color(220, 70, 70), new Color(70, 200, 90),
        new Color(80, 130, 240), new Color(200, 200, 200)
    };

    private static final int ANCHO_LIENZO = 230;
    private static final int ALTO_LIENZO = 130;
    private static final int ANCHO_GRAFICA = 230;
    private static final int ALTO_GRAFICA = 210;

    private JComboBox<String> comboGris;
    private JButton botonCalcular;

    private final LienzoImagen[] lienzos = new LienzoImagen[COLUMNAS];
    private final JTextArea[] textos = new JTextArea[COLUMNAS];
    private final GraficaHistograma[] graficasHistograma =
            new GraficaHistograma[COLUMNAS];
    private final GraficaHistograma[] graficasProbabilidad =
            new GraficaHistograma[COLUMNAS];
    private final GraficaHistograma[] graficasDensidad =
            new GraficaHistograma[COLUMNAS];
    private TitledBorder bordeGris;

    public PanelHistogramas() {
        super(new BorderLayout(6, 6));
        add(construirControles(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.add(construirFilaImagenes(), BorderLayout.NORTH);
        centro.add(construirPestanasGraficas(), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    private JPanel construirControles() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Controles"));
        // el orden de los items debe coincidir con las constantes
        // GRIS_HSI_I = 0, GRIS_YIQ_Y = 1, GRIS_HSV_V = 2 del modelo
        comboGris = new JComboBox<>(new String[] {
            "I de HSI: (R+G+B)/3",
            "Y de YIQ: 0.299R + 0.587G + 0.114B",
            "V de HSV: max(R,G,B)"
        });
        botonCalcular = new JButton("Calcular histogramas");
        panel.add(new JLabel("Método de gris:"));
        panel.add(comboGris);
        panel.add(botonCalcular);
        return panel;
    }

    private JPanel construirFilaImagenes() {
        JPanel fila = new JPanel(new GridLayout(1, COLUMNAS, 8, 8));
        for (int i = 0; i < COLUMNAS; i++) {
            lienzos[i] = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);

            textos[i] = new JTextArea(11, 24);
            textos[i].setEditable(false);
            textos[i].setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            textos[i].setText("Sin datos");

            JPanel columna = new JPanel(new BorderLayout());
            TitledBorder borde =
                    BorderFactory.createTitledBorder(NOMBRES[i]);
            columna.setBorder(borde);
            if (i == INDICE_GRIS) {
                bordeGris = borde;
            }
            columna.add(lienzos[i], BorderLayout.NORTH);
            columna.add(textos[i], BorderLayout.CENTER);
            fila.add(columna);
        }
        return fila;
    }

    private JTabbedPane construirPestanasGraficas() {
        for (int i = 0; i < COLUMNAS; i++) {
            graficasHistograma[i] = new GraficaHistograma(
                    "Histograma h(i) - " + NOMBRES[i], COLORES[i],
                    ANCHO_GRAFICA, ALTO_GRAFICA);
            graficasProbabilidad[i] = new GraficaHistograma(
                    "Probabilidad p(i) - " + NOMBRES[i], COLORES[i],
                    ANCHO_GRAFICA, ALTO_GRAFICA);
            graficasDensidad[i] = new GraficaHistograma(
                    "Densidad de potencia - " + NOMBRES[i], COLORES[i],
                    ANCHO_GRAFICA, ALTO_GRAFICA);
        }
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("3. Histograma y propiedades",
                filaDeGraficas(graficasHistograma));
        pestanas.addTab("4. Probabilidad",
                filaDeGraficas(graficasProbabilidad));
        pestanas.addTab("5. Densidad de potencia",
                filaDeGraficas(graficasDensidad));
        return pestanas;
    }

    private JPanel filaDeGraficas(GraficaHistograma[] graficas) {
        JPanel fila = new JPanel(new GridLayout(1, COLUMNAS, 8, 8));
        for (GraficaHistograma g : graficas) {
            fila.add(g);
        }
        return fila;
    }

    /** Cambia el título de la columna de gris (según el método). */
    public void setTituloGris(String titulo) {
        bordeGris.setTitle(titulo);
        repaint();
    }

    // ---------- getters usados por el controlador ----------

    public JComboBox<String> getComboGris() {
        return comboGris;
    }

    public JButton getBotonCalcular() {
        return botonCalcular;
    }

    public LienzoImagen getLienzo(int columna) {
        return lienzos[columna];
    }

    public JTextArea getTexto(int columna) {
        return textos[columna];
    }

    public GraficaHistograma getGraficaHistograma(int columna) {
        return graficasHistograma[columna];
    }

    public GraficaHistograma getGraficaProbabilidad(int columna) {
        return graficasProbabilidad[columna];
    }

    public GraficaHistograma getGraficaDensidad(int columna) {
        return graficasDensidad[columna];
    }
}
