package modelo;

/**
 * Operaciones mínimas con matrices 3x3 (double[3][3]) para las
 * conversiones de color: aplicar, multiplicar e invertir.
 *
 * @author sdelaot
 */
public final class Matriz3 {

    private Matriz3() {
    }

    /** Devuelve m * (a, b, c)^T. */
    public static double[] aplicar(double[][] m, double a, double b,
            double c) {
        return new double[] {
            m[0][0] * a + m[0][1] * b + m[0][2] * c,
            m[1][0] * a + m[1][1] * b + m[1][2] * c,
            m[2][0] * a + m[2][1] * b + m[2][2] * c
        };
    }

    /** Devuelve a * b (producto matricial). */
    public static double[][] multiplicar(double[][] a, double[][] b) {
        double[][] r = new double[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 3; k++) {
                    r[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return r;
    }

    /** Matriz diagonal con los valores dados. */
    public static double[][] diagonal(double d0, double d1, double d2) {
        return new double[][] {{d0, 0, 0}, {0, d1, 0}, {0, 0, d2}};
    }

    /** Inversa por cofactores (lanza excepción si es singular). */
    public static double[][] invertir(double[][] m) {
        double c00 = m[1][1] * m[2][2] - m[1][2] * m[2][1];
        double c01 = m[1][2] * m[2][0] - m[1][0] * m[2][2];
        double c02 = m[1][0] * m[2][1] - m[1][1] * m[2][0];
        double det = m[0][0] * c00 + m[0][1] * c01 + m[0][2] * c02;
        if (Math.abs(det) < 1e-12) {
            throw new ArithmeticException("Matriz singular");
        }
        double[][] inv = new double[3][3];
        inv[0][0] = c00 / det;
        inv[0][1] = (m[0][2] * m[2][1] - m[0][1] * m[2][2]) / det;
        inv[0][2] = (m[0][1] * m[1][2] - m[0][2] * m[1][1]) / det;
        inv[1][0] = c01 / det;
        inv[1][1] = (m[0][0] * m[2][2] - m[0][2] * m[2][0]) / det;
        inv[1][2] = (m[0][2] * m[1][0] - m[0][0] * m[1][2]) / det;
        inv[2][0] = c02 / det;
        inv[2][1] = (m[0][1] * m[2][0] - m[0][0] * m[2][1]) / det;
        inv[2][2] = (m[0][0] * m[1][1] - m[0][1] * m[1][0]) / det;
        return inv;
    }
}
