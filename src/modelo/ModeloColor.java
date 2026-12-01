package modelo;

/**
 * Modelos de color a los que se puede convertir una imagen RGB
 * (tema 2.3.3). Cada modelo conoce:
 *   - su nombre y el de sus canales,
 *   - el rango teórico de cada canal (para pasarlo a niveles de gris),
 *   - una descripción de la conversión y de cómo se pinta cada canal
 *     "en color".
 *
 * Lab se refiere al espacio l-alfa-beta del artículo de Reinhard et al.
 * ("Color Transfer between Images"), NO al CIE L*a*b*. Su rango depende
 * de la imagen (es logarítmico), por eso se calcula con los datos.
 *
 * @author sdelaot
 */
public enum ModeloColor {

    CMY("CMY", new String[] {"C", "M", "Y"},
            new double[] {0, 0, 0}, new double[] {1, 1, 1},
            "C = 1-R,  M = 1-G,  Y = 1-B   (ec. 2.46)",
            "Cada canal se pinta como su tinta sola: C en cian, M en "
            + "magenta, Y en amarillo (las otras tintas en 0)."),

    CMYK("CMYK", new String[] {"C", "M", "Y", "K"},
            new double[] {0, 0, 0, 0}, new double[] {1, 1, 1, 1},
            "CMY = 1-RGB;  K = min(C,M,Y)\n"
            + "C = (C-K)/(1-K), igual M e Y; si K=1 -> C=M=Y=0\n"
            + "(ec. 2.47 a 2.51)",
            "C, M, Y como tinta sola; K como tinta negra (gris)."),

    YIQ("YIQ", new String[] {"Y", "I", "Q"},
            new double[] {0, -0.596, -0.523}, new double[] {1, 0.596, 0.523},
            "Y = 0.299R + 0.587G + 0.114B\n"
            + "I = 0.596R - 0.274G - 0.322B\n"
            + "Q = 0.211R - 0.523G + 0.312B   (ec. 2.56)",
            "Y = gris. I y Q se pintan con Y=0.5 y el otro canal en 0 "
            + "(ejes naranja-cian y verde-magenta)."),

    HSI("HSI", new String[] {"H", "S", "I"},
            new double[] {0, 0, 0}, new double[] {360, 1, 1},
            "theta = acos( 0.5[(R-G)+(R-B)] / sqrt((R-G)^2+(R-B)(G-B)) )\n"
            + "H = theta si B<=G, 360-theta si B>G\n"
            + "S = 1 - 3 min(R,G,B)/(R+G+B);  I = (R+G+B)/3\n"
            + "(ec. 2.58 a 2.61)",
            "H: matiz puro (S=1, I=1/3). S: con el matiz del píxel e "
            + "I=1/3. I: gris."),

    HSV("HSV", new String[] {"H", "S", "V"},
            new double[] {0, 0, 0}, new double[] {360, 1, 1},
            "M = max(R,G,B), m = min(R,G,B)\n"
            + "V = M;  S = 1 - m/M (0 si M=0)\n"
            + "H = acos( (R-0.5G-0.5B)/sqrt(R^2+G^2+B^2-RG-RB-GB) )\n"
            + "    si G>=B, o 360 menos eso si B>G   (ec. 2.73 a 2.77)",
            "H: matiz puro (S=1, V=1). S: con el matiz del píxel y V=1. "
            + "V: gris."),

    XYZ("XYZ (intermedio)", new String[] {"X", "Y", "Z"},
            new double[] {0, 0, 0}, new double[] {1, 1, 1},
            "[X Y Z] = M1 [R G B], con M1 de la ec. 2.99 (filas\n"
            + "normalizadas para que blanco RGB = blanco XYZ)",
            "Cada canal solo, reconstruido a RGB (se recorta a 0..1)."),

    LMS("LMS (intermedio)", new String[] {"L", "M", "S"},
            new double[] {0, 0, 0}, new double[] {1, 1, 1},
            "[L M S] = M2 [X Y Z] (ec. 2.100), combinado con el paso\n"
            + "anterior en una sola matriz RGB->LMS (ec. 2.101)",
            "Cada canal solo, reconstruido a RGB (se recorta a 0..1)."),

    LAB("L\u03b1\u03b2 (Lab del art\u00edculo)",
            new String[] {"l", "\u03b1", "\u03b2"}, null, null,
            "RGB -> LMS (ec. 2.101) -> log10 de L, M, S (ec. 2.102) ->\n"
            + "[l a b] = diag(1/sqrt3, 1/sqrt6, 1/sqrt2) * [[1,1,1],\n"
            + "[1,1,-2],[1,-1,0]] * [L M S]   (ec. 2.103)\n"
            + "l = acromático, alfa = amarillo-azul, beta = rojo-verde",
            "l: gris. alfa y beta se pintan con l de un gris medio y el "
            + "otro canal en 0.");

    private final String nombre;
    private final String[] canales;
    private final double[] minimos;   // null = rango dinámico
    private final double[] maximos;
    private final String descripcion;
    private final String descripcionColor;

    ModeloColor(String nombre, String[] canales, double[] minimos,
            double[] maximos, String descripcion, String descripcionColor) {
        this.nombre = nombre;
        this.canales = canales;
        this.minimos = minimos;
        this.maximos = maximos;
        this.descripcion = descripcion;
        this.descripcionColor = descripcionColor;
    }

    public String getNombre() { return nombre; }
    public String[] getCanales() { return canales; }
    public int getNumCanales() { return canales.length; }
    public String getDescripcion() { return descripcion; }
    public String getDescripcionColor() { return descripcionColor; }

    /** true si el rango depende de la imagen (caso de Lab). */
    public boolean tieneRangoDinamico() { return minimos == null; }

    public double getMinimo(int canal) { return minimos[canal]; }
    public double getMaximo(int canal) { return maximos[canal]; }

    @Override
    public String toString() {
        return nombre;
    }
}
