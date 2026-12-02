package aplicacion;

import javax.swing.SwingUtilities;
import controlador.ControladorHistogramas;
import controlador.ControladorModelosColor;
import controlador.ControladorPrincipal;
import controlador.ControladorBinarizacion;
import controlador.ControladorEcualizacion;
import controlador.ControladorOperaciones;
import controlador.ControladorModificarHistograma;
import controlador.ControladorConvolucion;
import controlador.ControladorFiltrosNoLineales;
import controlador.ControladorMorfologia;
import controlador.ControladorMorfologiaGris;
import modelo.ModeloImagen;
import vista.VentanaPrincipal;

/**
 * Punto de entrada de la aplicación.
 *
 * Crea el modelo compartido, la vista y los tres controladores
 * (prácticas 1, 2 y 3) y muestra la ventana. No contiene
 * ninguna lógica propia, para respetar el patrón MVC.
 *
 * @author sdelaot
 */
public class Main {
    public static void main(String[] args) {
        // Todo lo relacionado a Swing debe correr en el
        // Event Dispatch Thread (EDT), no en el hilo principal.
        SwingUtilities.invokeLater(() -> {
            ModeloImagen modelo = new ModeloImagen();
            VentanaPrincipal vista = new VentanaPrincipal();
            new ControladorPrincipal(vista, modelo);
            new ControladorHistogramas(vista.getPanelHistogramas(), modelo);
            new ControladorModelosColor(vista.getPanelModelosColor(), modelo);
            new ControladorBinarizacion(vista.getPanelBinarizacion(), modelo);
            new ControladorOperaciones(vista.getPanelOperaciones(), modelo);
            new ControladorModificarHistograma(vista.getPanelModificarHistograma(), modelo);
            new ControladorEcualizacion(vista.getPanelEcualizacion(), modelo);
            new ControladorConvolucion(vista.getPanelConvolucion(), modelo);
            new ControladorFiltrosNoLineales(vista.getPanelFiltrosNoLineales(), modelo);
            new ControladorMorfologia(vista.getPanelMorfologia(), modelo);
            new ControladorMorfologiaGris(vista.getPanelMorfologiaGris(), modelo);
            vista.setVisible(true);
        });
    }
}
