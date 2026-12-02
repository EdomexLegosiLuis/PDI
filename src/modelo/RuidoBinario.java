package modelo;

import java.util.Random;

/**
 * Ruido impulsivo sobre una imagen binaria (0 / 255).
 *
 *   sal:      con probabilidad p un píxel pasa a 255 (puntos blancos)
 *   pimienta: con probabilidad p un píxel pasa a 0   (puntos negros)
 *
 * El ruido de sal se nota en fondo oscuro; el de pimienta en fondo claro.
 *
 * @author sdelaot
 */
public class RuidoBinario {

    public int[][] agregarSal(int[][] a, double p, Random azar) {
        return agregar(a, p, azar, MorfologiaBinaria.BLANCO);
    }

    public int[][] agregarPimienta(int[][] a, double p, Random azar) {
        return agregar(a, p, azar, MorfologiaBinaria.NEGRO);
    }

    private int[][] agregar(int[][] a, double p, Random azar, int valor) {
        int h = a.length;
        int w = a[0].length;
        int[][] r = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                r[y][x] = (azar.nextDouble() < p) ? valor : a[y][x];
            }
        }
        return r;
    }
}
