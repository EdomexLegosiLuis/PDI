package vista;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Vista principal de la aplicación (patrón MVC).
 *
 * Esta clase SOLO construye y expone los componentes gráficos.
 * No contiene lógica de procesamiento de imagen: eso vive en el
 * paquete modelo. La conexión entre los botones/sliders y la
 * lógica del modelo la hace el paquete controlador.
 *
 * CAMBIO: ahora la ventana tiene un JTabbedPane con tres pestañas:
 *   - Práctica 1: lo que ya existía (canales, gris, brillo, contraste).
 *   - Práctica 2: PanelHistogramas (histogramas, probabilidad y
 *     densidad de potencia).
 *   - Práctica 3: PanelModelosColor (conversiones directas e inversas
 *     entre RGB y CMY, CMYK, YIQ, HSI, HSV, XYZ, LMS y Lab).
 * El menú Archivo > Abrir es común a las dos.
 *
 * @author sdelaot
 */
public class VentanaPrincipal extends JFrame {

    // --- ancho/alto fijo de cada lienzo, para mantener orden en la grilla ---
    private static final int ANCHO_LIENZO = 220;
    private static final int ALTO_LIENZO = 180;

    // --- controles de menú / botones ---
    private JMenuItem menuItemAbrir;
    private JButton botonExtraerCanales;
    private JButton botonGenerarGris;

    // --- sliders de brillo y contraste ---
    private JSlider sliderBrillo;
    private JSlider sliderContraste;
    private JLabel etiquetaValorBrillo;
    private JLabel etiquetaValorContraste;

    // --- lienzos donde se dibuja cada resultado ---
    private LienzoImagen lienzoOriginal;
    private LienzoImagen lienzoCanalRojo;
    private LienzoImagen lienzoCanalVerde;
    private LienzoImagen lienzoCanalAzul;
    private LienzoImagen lienzoGris;
    private LienzoImagen lienzoBrillo;
    private LienzoImagen lienzoContraste;

    // --- opcional: color con brillo/contraste ---
    private LienzoImagen lienzoBrilloColor;
    private LienzoImagen lienzoContrasteColor;

    // --- práctica 2 ---
    private PanelHistogramas panelHistogramas;

    // --- práctica 3 ---
    private PanelModelosColor panelModelosColor;
    
    // --- práctica 4 ---
    private PanelBinarizacion panelBinarizacion;
    
    // --- práctica 5 ---
    private PanelOperaciones panelOperaciones;
    
    // --- práctica 6 ---
    private PanelModificarHistograma panelModificarHistograma;
    
    // --- práctica 7 ---
    private PanelEcualizacion panelEcualizacion;
    
    // --- practica 8 ---
    private PanelConvolucion panelConvolucion;
    
    // --- practica 9 ---
    private PanelFiltrosNoLineales panelFiltrosNoLineales;
    
    // --- practica 10 ---
    private PanelMorfologia panelMorfologia;

    // --- practica 11 --
    private PanelMorfologiaGris panelMorfologiaGris;

    private final JFileChooser selectorArchivo;

    public VentanaPrincipal() {
        super("Procesamiento de imágenes (MVC)");
        selectorArchivo = new JFileChooser();
        selectorArchivo.setFileFilter(new FileNameExtensionFilter(
                "Imágenes JPEG", "jpg", "jpeg"));

        construirMenu();

        // pestaña 1: lo que ya existía, dentro de su propio panel
        JPanel panelPractica1 = new JPanel(new BorderLayout());
        construirPanelControles(panelPractica1);
        construirPanelLienzos(panelPractica1);

        // pestaña 2: histogramas
        panelHistogramas = new PanelHistogramas();

        // pestaña 3: conversión entre modelos de color
        panelModelosColor = new PanelModelosColor();
        
        // pestaña 4: binarización con YIQ
        panelBinarizacion = new PanelBinarizacion();
        
        // pestaña 5: Operaciones entre imagenes
        panelOperaciones = new PanelOperaciones();
        
        // pestaña 6: Modificacion del histograma
        panelModificarHistograma = new PanelModificarHistograma();
        
        // pestaña 7 Modificacion del histrograma 2
        panelEcualizacion = new PanelEcualizacion();
        
        // pestaña 8 Filtros lineales
        panelConvolucion = new PanelConvolucion();
        
        // pestaña 9
        panelFiltrosNoLineales = new PanelFiltrosNoLineales();
        
        // pestaña 10
        panelMorfologia = new PanelMorfologia();

        // pestaña 11 
        panelMorfologiaGris = new PanelMorfologiaGris();


        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Práctica 1: Brillo y contraste", panelPractica1);
        pestanas.addTab("Práctica 2: Histogramas", panelHistogramas);
        pestanas.addTab("Práctica 3: Modelos de color", panelModelosColor);
        pestanas.addTab("Práctica 4: Binarización", panelBinarizacion);
        pestanas.addTab("Práctica 5: Operaciones", panelOperaciones);
        pestanas.addTab("Práctica 6: Histograma", panelModificarHistograma);
        pestanas.addTab("Práctica 7: Ecualización", panelEcualizacion);
        pestanas.addTab("Práctica 8: Convolución y filtros", panelConvolucion);
        pestanas.addTab("Práctica 9: Filtros no lineales", panelFiltrosNoLineales);
        pestanas.addTab("Práctica 10: Morfología binaria", panelMorfologia);
        pestanas.addTab("Práctica 11: Lattices", panelMorfologiaGris);



        add(pestanas, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void construirMenu() {
        JMenuBar barraMenu = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");
        menuItemAbrir = new JMenuItem("Abrir imagen JPEG...");
        menuArchivo.add(menuItemAbrir);
        barraMenu.add(menuArchivo);
        setJMenuBar(barraMenu);
    }

    private void construirPanelControles(JPanel contenedor) {
        JPanel panelControles = new JPanel();
        panelControles.setBorder(BorderFactory.createTitledBorder(
                "Controles"));

        botonExtraerCanales = new JButton("1. Extraer canales RGB");
        botonGenerarGris = new JButton("2. Generar escala de grises");

        sliderBrillo = new JSlider(-255, 255, 0);
        sliderContraste = new JSlider(-255, 255, 0);
        etiquetaValorBrillo = new JLabel("Brillo: 0");
        etiquetaValorContraste = new JLabel("Contraste: 0");

        panelControles.add(botonExtraerCanales);
        panelControles.add(botonGenerarGris);
        panelControles.add(etiquetaValorBrillo);
        panelControles.add(sliderBrillo);
        panelControles.add(etiquetaValorContraste);
        panelControles.add(sliderContraste);

        contenedor.add(panelControles, BorderLayout.NORTH);
    }

    private void construirPanelLienzos(JPanel contenedor) {
        // 3 columnas x 3 filas: original, R, G, B, gris, brillo,
        // contraste, brillo color, contraste color
        JPanel panelLienzos = new JPanel(new GridLayout(3, 3, 8, 8));

        lienzoOriginal = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        lienzoCanalRojo = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        lienzoCanalVerde = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        lienzoCanalAzul = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        lienzoGris = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        lienzoBrillo = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        lienzoContraste = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        lienzoBrilloColor = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        lienzoContrasteColor = new LienzoImagen(ANCHO_LIENZO, ALTO_LIENZO);
        

        panelLienzos.add(envolverConTitulo(lienzoOriginal, "Original"));
        panelLienzos.add(envolverConTitulo(lienzoCanalRojo, "Canal Rojo"));
        panelLienzos.add(envolverConTitulo(lienzoCanalVerde, "Canal Verde"));
        panelLienzos.add(envolverConTitulo(lienzoCanalAzul, "Canal Azul"));
        panelLienzos.add(envolverConTitulo(lienzoGris, "Escala de grises"));
        panelLienzos.add(envolverConTitulo(lienzoBrillo, "Brillo (gris)"));
        panelLienzos.add(envolverConTitulo(lienzoContraste,
                "Contraste (gris)"));
        panelLienzos.add(envolverConTitulo(lienzoBrilloColor,
                "Brillo (color) - opcional"));
        panelLienzos.add(envolverConTitulo(lienzoContrasteColor,
                "Contraste (color) - opcional"));
        

        contenedor.add(new JScrollPane(panelLienzos), BorderLayout.CENTER);
    }

    private JPanel envolverConTitulo(LienzoImagen lienzo, String titulo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        panel.add(lienzo, BorderLayout.CENTER);
        return panel;
    }

    // ---------- getters usados por el controlador ----------

    public JFileChooser getSelectorArchivo() {
        return selectorArchivo;
    }

    public JMenuItem getMenuItemAbrir() {
        return menuItemAbrir;
    }

    public JButton getBotonExtraerCanales() {
        return botonExtraerCanales;
    }

    public JButton getBotonGenerarGris() {
        return botonGenerarGris;
    }

    public JSlider getSliderBrillo() {
        return sliderBrillo;
    }

    public JSlider getSliderContraste() {
        return sliderContraste;
    }

    public JLabel getEtiquetaValorBrillo() {
        return etiquetaValorBrillo;
    }

    public JLabel getEtiquetaValorContraste() {
        return etiquetaValorContraste;
    }

    public LienzoImagen getLienzoOriginal() {
        return lienzoOriginal;
    }

    public LienzoImagen getLienzoCanalRojo() {
        return lienzoCanalRojo;
    }

    public LienzoImagen getLienzoCanalVerde() {
        return lienzoCanalVerde;
    }

    public LienzoImagen getLienzoCanalAzul() {
        return lienzoCanalAzul;
    }

    public LienzoImagen getLienzoGris() {
        return lienzoGris;
    }

    public LienzoImagen getLienzoBrillo() {
        return lienzoBrillo;
    }

    public LienzoImagen getLienzoContraste() {
        return lienzoContraste;
    }

    public LienzoImagen getLienzoBrilloColor() {
        return lienzoBrilloColor;
    }

    public LienzoImagen getLienzoContrasteColor() {
        return lienzoContrasteColor;
    }

    public PanelHistogramas getPanelHistogramas() {
        return panelHistogramas;
    }

    public PanelModelosColor getPanelModelosColor() {
        return panelModelosColor;
    }
    
    public PanelBinarizacion getPanelBinarizacion() {
        return panelBinarizacion;
    }
    
    public PanelOperaciones getPanelOperaciones() {
        return panelOperaciones;
    }
    
    public PanelModificarHistograma getPanelModificarHistograma() {
        return panelModificarHistograma;
    }
    
    public PanelEcualizacion getPanelEcualizacion() {
        return panelEcualizacion;
    }
    
    public PanelConvolucion getPanelConvolucion() {
        return panelConvolucion;
    }
    
    public PanelFiltrosNoLineales getPanelFiltrosNoLineales() { 
        return panelFiltrosNoLineales; 
    }
    
    public PanelMorfologia getPanelMorfologia() {
        return panelMorfologia;
    }
    
    public PanelMorfologiaGris getPanelMorfologiaGris() {
       return panelMorfologiaGris;
    }
    
}
