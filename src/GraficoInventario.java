import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleUnaryOperator;
import javax.swing.JPanel;

final class GraficoInventario extends JPanel {
    static final Color AZUL = new Color(36, 91, 160);
    static final Color NARANJA = new Color(222, 108, 34);
    private static final Color TINTA = new Color(29, 49, 77);
    private static final Color SECUNDARIO = new Color(77, 97, 120);
    private static final Color REJILLA = new Color(224, 232, 242);
    private static final Color AZUL_SUAVE = new Color(231, 241, 255);
    private static final Color NARANJA_SUAVE = new Color(255, 233, 217);
    private Consumer<Graphics2D> dibujo;

    GraficoInventario() {
        setOpaque(false);
        getAccessibleContext().setAccessibleName("Gráfico de inventario");
        limpiar();
    }

    void limpiar() {
        cambiarDibujo(null, 286, "Calcula el modelo para ver el gráfico.");
    }

    void mostrarLeo(CalculosInventario.Leo datos) {
        cambiarDibujo(g -> dibujarLeo(g, datos), 286, "Inventario decreciente en dos ciclos de compra.");
    }

    void mostrarLep(CalculosInventario.Lep datos) {
        cambiarDibujo(g -> dibujarLep(g, datos), 286, "El inventario crece durante la producción y luego disminuye.");
    }

    void mostrarEscasez(CalculosInventario.Escasez datos) {
        cambiarDibujo(g -> dibujarEscasez(g, datos), 414, "El inventario cruza el cero. Abajo se amplían los pedidos pendientes.");
    }

    void mostrarDescuentos(CalculosInventario.Descuentos datos) {
        cambiarDibujo(g -> dibujarDescuentos(g, datos), 278, "Costos anuales de los cinco tramos. La barra naranja marca el menor costo.");
    }

    void mostrarProbabilistico(CalculosInventario.Probabilistico datos) {
        cambiarDibujo(g -> dibujarProbabilistico(g, datos), 238, "La demanda media y el stock de seguridad suman el punto de reorden teórico.");
    }

    private void cambiarDibujo(Consumer<Graphics2D> nuevo, int alto, String descripcion) {
        dibujo = nuevo;
        setPreferredSize(new Dimension(420, alto));
        setMinimumSize(new Dimension(0, alto));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        getAccessibleContext().setAccessibleDescription(descripcion);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        if (dibujo == null) {
            g.setColor(new Color(245, 248, 253));
            g.fill(new RoundRectangle2D.Double(0, 5, getWidth(), getHeight() - 10, 16, 16));
            g.setColor(SECUNDARIO);
            centrar(g, "Calcula el modelo para ver el gráfico", getWidth() / 2, getHeight() / 2);
        } else if (getWidth() >= 300 && getHeight() >= 200) {
            dibujo.accept(g);
        }
        g.dispose();
    }

    private void dibujarLeo(Graphics2D g, CalculosInventario.Leo datos) {
        leyenda(g, 14, 16, AZUL, "Inventario disponible");
        Ejes ejes = ejes(getHeight() - 94);
        escalaY(g, ejes, datos.lote, 0, 4, "Inventario (u.)");
        escalaX(g, ejes, 4, 1, "Tiempo (días)", fraccion -> datos.ciclo * (2 * fraccion));
        double[] x = {0, .5, .5, 1, 1};
        double[] y = {1, 0, 1, 0, 1};
        rellenar(g, ejes, AZUL_SUAVE, x, y, 0);
        trazar(g, ejes, AZUL, x, y);
    }

    private void dibujarLep(Graphics2D g, CalculosInventario.Lep datos) {
        int siguiente = leyenda(g, 14, 16, NARANJA, "Producción");
        leyenda(g, siguiente, 16, AZUL, "Consumo");
        Ejes ejes = ejes(getHeight() - 94);
        escalaY(g, ejes, datos.maximo, 0, 4, "Inventario (u.)");
        escalaX(g, ejes, 4, 1, "Tiempo (días)", fraccion -> datos.ciclo * fraccion);
        double finCorrida = Math.min(1, datos.corrida / datos.ciclo);
        rellenar(g, ejes, AZUL_SUAVE, new double[]{0, finCorrida, 1}, new double[]{0, 1, 0}, 0);
        trazar(g, ejes, NARANJA, new double[]{0, finCorrida}, new double[]{0, 1});
        trazar(g, ejes, AZUL, new double[]{finCorrida, 1}, new double[]{1, 0});
        g.fillOval(ejes.x(finCorrida) - 3, ejes.y(1) - 3, 6, 6);
    }

    private void dibujarEscasez(Graphics2D g, CalculosInventario.Escasez datos) {
        int siguiente = leyenda(g, 14, 16, AZUL, "Inventario disponible");
        leyenda(g, siguiente, 16, NARANJA, "Pedidos pendientes");
        Ejes ejes = ejes(144);
        double escala = Math.max(datos.disponible, datos.faltante);
        double positivo = datos.disponible / escala;
        double negativo = Math.max(datos.faltante / escala, positivo * .18);
        double cero = negativo / (positivo + negativo);
        double cruce = datos.disponible / datos.lote;
        double minimo = (negativo - datos.faltante / escala) / (positivo + negativo);
        escalaY(g, ejes, datos.disponible, cero, 3, "Inventario neto (u.)");
        if (ejes.y(0) - ejes.y(cero) >= 18) {
            marcaY(g, ejes, 0, compacto(-negativo * escala), false);
        }
        escalaX(g, ejes, 4, 1, "Tiempo (% del ciclo)", fraccion -> 100 * fraccion);
        rellenar(g, ejes, AZUL_SUAVE, new double[]{0, cruce}, new double[]{1, cero}, cero);
        rellenar(g, ejes, NARANJA_SUAVE, new double[]{cruce, 1}, new double[]{cero, minimo}, cero);
        trazar(g, ejes, AZUL, new double[]{0, cruce}, new double[]{1, cero});
        trazar(g, ejes, NARANJA, new double[]{cruce, 1}, new double[]{cero, minimo});
        g.fillOval(ejes.x(1) - 3, ejes.y(minimo) - 3, 6, 6);

        Ejes detalle = new Ejes(ejes.izquierda, 290, ejes.ancho, getHeight() - 338);
        g.setColor(TINTA);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 13));
        g.drawString("Ampliación del tramo con faltante", detalle.izquierda, detalle.arriba - 28);
        g.setFont(g.getFont().deriveFont(Font.PLAIN, 12));
        rotuloY(g, detalle, "Inventario neto (u.)");
        marcaY(g, detalle, 1, "0", true);
        marcaY(g, detalle, .5, compacto(-datos.faltante / 2), false);
        marcaY(g, detalle, 0, compacto(-datos.faltante), false);
        escalaX(g, detalle, 4, 1, "Tiempo (% del tramo con faltante)", fraccion -> 100 * fraccion);
        rellenar(g, detalle, NARANJA_SUAVE, new double[]{0, 1}, new double[]{1, 0}, 1);
        trazar(g, detalle, NARANJA, new double[]{0, 1}, new double[]{1, 0});
    }

    private void dibujarDescuentos(Graphics2D g, CalculosInventario.Descuentos datos) {
        leyenda(g, 14, 16, NARANJA, "Alternativa de menor costo");
        Ejes ejes = ejes(getHeight() - 94);
        double maximo = datos.alternativas.stream().mapToDouble(a -> a.costo).max().orElse(1);
        escalaY(g, ejes, maximo, 0, 4, "Costo total (S/ al año)");
        int cantidad = datos.alternativas.size();
        int anchoBarra = Math.max(12, ejes.ancho / (cantidad * 2));
        for (int i = 0; i < cantidad; i++) {
            double costo = datos.alternativas.get(i).costo;
            int centro = ejes.x((i + .5) / cantidad);
            int superior = ejes.y(costo / maximo);
            g.setColor(i == datos.mejorIndice ? NARANJA : AZUL);
            g.fillRect(centro - anchoBarra / 2, superior, anchoBarra, ejes.y(0) - superior);
            g.setColor(SECUNDARIO);
            centrar(g, Integer.toString(i + 1), centro, ejes.y(0) + 19);
        }
        rotuloX(g, ejes, "Tramo de precio");
    }

    private void dibujarProbabilistico(Graphics2D g, CalculosInventario.Probabilistico datos) {
        int siguiente = leyenda(g, 14, 16, AZUL, "Demanda media");
        siguiente = leyenda(g, siguiente, 16, NARANJA, "Stock de seguridad");
        leyenda(g, siguiente, 16, TINTA, "Reorden teórico");
        Ejes ejes = new Ejes(70, 48, getWidth() - 100, getHeight() - 100);
        double escala = datos.reorden > 0 ? datos.reorden : 1;
        int finMedia = ejes.x(datos.demandaPlazo / escala * .88);
        int reorden = ejes.x(datos.reorden / escala * .88);
        if (datos.reorden > 0) {
            escalaX(g, ejes, 4, .88, "Demanda durante la entrega (u.)", fraccion -> escala * fraccion);
        } else {
            escalaX(g, ejes, 1, 1, "Demanda durante la entrega (u.)", fraccion -> fraccion);
        }
        int centro = ejes.y(.48);
        g.setColor(new Color(239, 244, 251));
        g.fill(new RoundRectangle2D.Double(ejes.izquierda, centro - 17, ejes.ancho, 34, 10, 10));
        g.setColor(AZUL);
        g.fillRect(ejes.izquierda, centro - 17, finMedia - ejes.izquierda, 34);
        g.setColor(NARANJA);
        g.fillRect(finMedia, centro - 17, reorden - finMedia, 34);
        g.setColor(TINTA);
        g.setStroke(new BasicStroke(2));
        g.drawLine(reorden, centro - 26, reorden, centro + 26);
        g.setFont(g.getFont().deriveFont(Font.BOLD));
        String etiqueta = "r = " + ModeloInventario.numero(datos.reorden) + " u.";
        int mitad = g.getFontMetrics().stringWidth(etiqueta) / 2;
        int posicion = Math.max(mitad, Math.min(reorden, getWidth() - mitad - 2));
        centrar(g, etiqueta, posicion, centro - 34);
    }

    private Ejes ejes(int alto) {
        return new Ejes(70, 46, getWidth() - 98, alto);
    }

    private static void escalaY(Graphics2D g, Ejes ejes, double maximo, double cero, int divisiones, String unidad) {
        rotuloY(g, ejes, unidad);
        marcaY(g, ejes, cero, "0", true);
        int marcas = Math.min(divisiones, (ejes.y(cero) - ejes.y(1)) / 22);
        for (int i = 1; i <= marcas; i++) {
            double fraccion = (double) i / marcas;
            marcaY(g, ejes, cero + (1 - cero) * fraccion, compacto(maximo * fraccion), false);
        }
    }

    private static void rotuloY(Graphics2D g, Ejes ejes, String unidad) {
        g.setColor(SECUNDARIO);
        g.drawString(unidad, ejes.izquierda, ejes.arriba - 11);
    }

    private static void marcaY(Graphics2D g, Ejes ejes, double y, String etiqueta, boolean base) {
        int altura = ejes.y(y);
        g.setColor(base ? SECUNDARIO : REJILLA);
        g.setStroke(new BasicStroke(1));
        g.drawLine(ejes.izquierda, altura, ejes.x(1), altura);
        g.setColor(SECUNDARIO);
        int anchoTexto = g.getFontMetrics().stringWidth(etiqueta);
        g.drawString(etiqueta, ejes.izquierda - anchoTexto - 8, altura + 4);
    }

    private static void escalaX(Graphics2D g, Ejes ejes, int divisiones, double anchoRelativo,
                                String unidad, DoubleUnaryOperator valorEn) {
        for (int i = 0; i <= divisiones; i++) {
            double fraccion = (double) i / divisiones;
            int x = ejes.x(fraccion * anchoRelativo);
            int base = ejes.y(0);
            g.setColor(REJILLA);
            g.setStroke(new BasicStroke(1));
            g.drawLine(x, ejes.y(1), x, base);
            g.setColor(SECUNDARIO);
            centrar(g, compacto(valorEn.applyAsDouble(fraccion)), x, base + 19);
        }
        rotuloX(g, ejes, unidad);
    }

    private static void rotuloX(Graphics2D g, Ejes ejes, String unidad) {
        g.setColor(SECUNDARIO);
        centrar(g, unidad, ejes.x(.5), ejes.y(0) + 39);
    }

    private static int leyenda(Graphics2D g, int x, int y, Color color, String etiqueta) {
        g.setColor(color);
        g.fillRoundRect(x, y - 9, 10, 10, 4, 4);
        g.setColor(SECUNDARIO);
        g.drawString(etiqueta, x + 16, y);
        return x + 29 + g.getFontMetrics().stringWidth(etiqueta);
    }

    private static String compacto(double numero) {
        double magnitud = Math.abs(numero);
        if (magnitud >= 1e9 || !Double.isFinite(numero) || (magnitud != 0 && magnitud < .01)) {
            return String.format(Locale.US, "%.1e", numero);
        }
        if (magnitud >= 1e6) {
            return String.format(Locale.US, "%.2f M", numero / 1e6);
        }
        if (magnitud >= 1e4) {
            return String.format(Locale.US, "%.2f mil", numero / 1e3);
        }
        String etiqueta = String.format(Locale.US, "%.2f", numero);
        return etiqueta.replaceFirst("\\.?0+$", "");
    }

    private static void centrar(Graphics2D g, String texto, int x, int y) {
        FontMetrics medidas = g.getFontMetrics();
        g.drawString(texto, x - medidas.stringWidth(texto) / 2, y);
    }

    private static void trazar(Graphics2D g, Ejes ejes, Color color, double[] x, double[] y) {
        g.setColor(color);
        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(ruta(ejes, x, y));
    }

    private static void rellenar(Graphics2D g, Ejes ejes, Color color, double[] x, double[] y, double base) {
        Path2D curva = ruta(ejes, x, y);
        curva.lineTo(ejes.x(x[x.length - 1]), ejes.y(base));
        curva.lineTo(ejes.x(x[0]), ejes.y(base));
        curva.closePath();
        g.setColor(color);
        g.fill(curva);
    }

    private static Path2D ruta(Ejes ejes, double[] x, double[] y) {
        Path2D ruta = new Path2D.Double();
        ruta.moveTo(ejes.x(x[0]), ejes.y(y[0]));
        for (int i = 1; i < x.length; i++) {
            ruta.lineTo(ejes.x(x[i]), ejes.y(y[i]));
        }
        return ruta;
    }

    private static final class Ejes {
        final int izquierda, arriba, ancho, alto;

        Ejes(int izquierda, int arriba, int ancho, int alto) {
            this.izquierda = izquierda;
            this.arriba = arriba;
            this.ancho = ancho;
            this.alto = alto;
        }

        int x(double fraccion) {
            return izquierda + (int) Math.round(fraccion * ancho);
        }

        int y(double fraccion) {
            return arriba + alto - (int) Math.round(fraccion * alto);
        }
    }
}
