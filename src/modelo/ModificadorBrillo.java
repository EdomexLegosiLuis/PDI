package modelo;

import java.awt.image.BufferedImage;

/**
 * Clase encargada de modificar el brillo de una imagen.
 * Trabaja sumando (o restando) una misma cantidad a los tres
 * canales (rojo, verde, azul) de cada pixel.
 *
 * Si se le pasa una imagen en niveles de gris, como los tres
 * canales tienen el mismo valor, el resultado también será gris,
 * por eso esta misma clase sirve tanto para el punto 4 (brillo en
 * gris) como para el punto 6 opcional (brillo en color).
 *
 * @author sdelaot
 */
public class ModificadorBrillo {

    /**
     * Aplica un cambio de brillo a la imagen recibida.
     *
     * @param origen la imagen original, no se modifica
     * @param valorBrillo cantidad a sumar a cada pixel.
     *        Positivo aclara la imagen, negativo la oscurece.
     *        Rango recomendado: -255 a 255
     *
     * @return una imagen nueva con el brillo modificado
     */
    public BufferedImage aplicarBrillo(BufferedImage origen, int valorBrillo) {
        int ancho = origen.getWidth();
        int alto = origen.getHeight();
        BufferedImage resultado =
                new BufferedImage(ancho, alto, origen.getType());

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = origen.getRGB(x, y);

                int alfa  = (pixel >> 24) & 0xff;
                int rojo  = (pixel >> 16) & 0xff;
                int verde = (pixel >> 8)  & 0xff;
                int azul  =  pixel        & 0xff;

                rojo  = limitar(rojo  + valorBrillo);
                verde = limitar(verde + valorBrillo);
                azul  = limitar(azul  + valorBrillo);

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