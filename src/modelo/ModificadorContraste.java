package modelo;

import java.awt.image.BufferedImage;

/**
 * Clase encargada de modificar el contraste de una imagen.
 *
 * El contraste se aplica alejando o acercando cada valor de pixel
 * respecto al punto medio (128). Se usa la formula clasica de
 * "contrast correction" (la misma que usan editores como GIMP):
 *
 *      factor = (259 * (nivel + 255)) / (255 * (259 - nivel))
 *      nuevoValor = factor * (valorOriginal - 128) + 128
 *
 * Con nivel = 0 no hay cambio (factor = 1). Con nivel positivo el
 * contraste aumenta (los oscuros se oscurecen mas y los claros se
 * aclaran mas). Con nivel negativo el contraste disminuye y la
 * imagen se ve mas plana / grisacea.
 *
 * @author sdelaot
 */
public class ModificadorContraste {

    /**
     * Aplica un cambio de contraste a la imagen recibida.
     *
     * @param origen la imagen original, no se modifica
     * @param nivelContraste nivel de contraste deseado.
     *        Rango recomendado: -255 a 255 (0 = sin cambio)
     *
     * @return una imagen nueva con el contraste modificado
     */
    public BufferedImage aplicarContraste(BufferedImage origen,
            int nivelContraste) {
        int ancho = origen.getWidth();
        int alto = origen.getHeight();
        BufferedImage resultado =
                new BufferedImage(ancho, alto, origen.getType());

        // Evitamos que el factor se indefina en los extremos
        int nivel = nivelContraste;
        if (nivel > 254) {
            nivel = 254;
        }
        if (nivel < -254) {
            nivel = -254;
        }

        double factor = (259.0 * (nivel + 255)) / (255.0 * (259 - nivel));

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = origen.getRGB(x, y);

                int alfa  = (pixel >> 24) & 0xff;
                int rojo  = (pixel >> 16) & 0xff;
                int verde = (pixel >> 8)  & 0xff;
                int azul  =  pixel        & 0xff;

                rojo  = limitar((int) (factor * (rojo  - 128) + 128));
                verde = limitar((int) (factor * (verde - 128) + 128));
                azul  = limitar((int) (factor * (azul  - 128) + 128));

                int nuevoPixel = (alfa << 24) | (rojo << 16)
                        | (verde << 8) | azul;
                resultado.setRGB(x, y, nuevoPixel);
            }
        }
        return resultado;
    }

    /**
     * Recorta un valor para que quede dentro del rango válido
     * de un canal de color: 0 a 255.
     *
     * @param valor el valor a limitar
     * @return el valor recortado entre 0 y 255
     */
    private int limitar(int valor) {
        if (valor < 0) {
            return 0;
        }
        if (valor > 255) {
            return 255;
        }
        return valor;
    }
}