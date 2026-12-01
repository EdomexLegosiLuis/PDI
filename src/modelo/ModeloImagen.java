package modelo;

import java.awt.image.BufferedImage;

/**
 * Guarda la imagen abierta para que TODOS los controladores
 * (práctica 1 y práctica 2) trabajen sobre la misma imagen.
 *
 * Antes la imagen vivía como atributo privado de
 * ControladorPrincipal; al haber dos controladores hace falta
 * un lugar común. Esta clase no conoce a la vista ni a los
 * controladores: solo guarda datos (es "modelo" puro).
 *
 * @author sdelaot
 */
public class ModeloImagen {

    private BufferedImage imagenOriginal;

    public BufferedImage getImagenOriginal() {
        return imagenOriginal;
    }

    public void setImagenOriginal(BufferedImage imagenOriginal) {
        this.imagenOriginal = imagenOriginal;
    }

    public boolean hayImagen() {
        return imagenOriginal != null;
    }
}
