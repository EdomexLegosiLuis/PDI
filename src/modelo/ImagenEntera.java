package modelo;

import java.awt.Color;
import java.awt.Image;
import java.awt.image.BufferedImage;

import java.awt.image.MemoryImageSource;
//import javax.imageio.ImageIO;
import javax.swing.JFrame;

/**
 *
 * @author Saul
 */
public class ImagenEntera {
    private int [][] imagenInt;
    private BufferedImage bufferedImage;
    private Image imagen;
    //private ImageIO imageIo;
    public ImagenEntera(BufferedImage bufferedImage) {
        this.bufferedImage = bufferedImage;
        int ancho = bufferedImage.getWidth();
        int alto = bufferedImage.getHeight();
        imagenInt = new int[alto][ancho];
        int pixel = 0;
        for(int y=0; y<alto; y++) {
            for(int x=0; x<ancho; x++) {
                pixel = bufferedImage.getRGB(x,y);
                int rojo  = (pixel & 0x00ff0000) >> 16;
                int verde = (pixel & 0x0000ff00) >> 8;
                int azul  =  pixel & 0x000000ff;
                //System.out.println(rojo + ", " + verde + ", "+ azul);
                pixel = (rojo+verde+azul) / 3;
                imagenInt[y][x] = pixel;
                //System.out.println(x + ", " + y + ") "+ imagenInt[y][x]);
                }
            }
    }
    /**
     * 
     * @param selector 1 = rojo, 2 = verde, 3 = azul
     */
    public void extraerRGB(int selector) {
        int ancho = bufferedImage.getWidth();
        int alto = bufferedImage.getHeight();
        int pixel = 0;
        for(int y=0; y<alto; y++) {
            for(int x=0; x<ancho; x++) {
                pixel = bufferedImage.getRGB(x,y);
                int rojo  = (pixel & 0x00ff0000) >> 16;
                int verde = (pixel & 0x0000ff00) >> 8;
                int azul  =  pixel & 0x000000ff;
                //System.out.println(rojo + ", " + verde + ", "+ azul);
                switch(selector) {
                    case 1:
                        pixel = rojo;
                        break;
                    case 2:
                        pixel = verde;
                        break;
                    case 3:
                        pixel = azul;
                    }
                //pixel = (rojo+verde+azul) / 3;
                imagenInt[y][x] = pixel;
                //System.out.println(x + ", " + y + ") "+ imagenInt[y][x]);
                }
            }
    }
    public Image getImage() {
        int ancho = bufferedImage.getWidth();
        int alto = bufferedImage.getHeight();
        int [][] imagenIntTemporal = new int[alto][ancho];
        int pixel = 0;
        for(int y=0; y<alto; y++) {
            for(int x=0; x<ancho; x++) {
                pixel = imagenInt[y][x];
                Color color = new Color(pixel, pixel, pixel);
                imagenIntTemporal[y][x] = color.getRGB();
                }
            }
        JFrame padre = new JFrame();
        imagen = padre.createImage(new MemoryImageSource(ancho,
                alto, convertirInt2DAInt1D(imagenIntTemporal, ancho, alto),
                0, ancho));
        
        return imagen;
    }
    /**
     * Convierte un buffer de tipo double y de dos dimensiones de imagen a uno
     * de una dimension de tipo entero.
     * 
     * @param matriz la matriz a convertir
     * @param ancho ancho de la imagen en pixeles
     * @param alto alto de la imagen en pixeles
     * 
     * @return el vector de la image convertida
     */
    public int [] convertirInt2DAInt1D(int[][] matriz, int ancho, int alto) {
        int index = 0;
        int [] bufferInt = null;
        try {
            bufferInt = new int[ancho * alto];
            for(int y = 0; y < alto; y++) {
                for(int x=0; x < ancho; x++) {
                    bufferInt[index++] = matriz[y][x];
                    }
                }
        } catch (NegativeArraySizeException e) {
            System.out.println(" Error alto, ancho o ambos negativos"
                + " en  convierteInt2DAInt1D( double [][] ) "
                + e);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println(" Error desbordamiento en bufferInt"
                + " en  convierteInt2DAInt1D( double [][] ) "
                + e);
        } catch (NullPointerException e) {
            System.out.println(" Error bufferInt nulo"
                + " en  convierteInt2DAInt1D( double [][] ) "
                + e);
        }
        return bufferInt;
    }
    public int[][] getImagenInt() {
        return imagenInt;
    }
}
