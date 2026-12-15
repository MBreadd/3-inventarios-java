import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

enum ModeloInventario {
    LEO("LEO · Compras", "Lote económico de orden", "Cajas de cerveza · Diap. 19–23",
            "Se usa cuando la demanda es constante y cada pedido repone el inventario de una sola vez.",
            "Nivel de inventario",
            "Q = √(2D·Co / Ch)\nT = días · Q / D\nPedidos/año = D / Q\nr = (D / días) · L\nCT = D·Co / Q + Q·Ch / 2",
            parametro("Demanda anual (D)", "u./año", "104000"),
            parametro("Costo por pedido (Co)", "S/ por pedido", "32"),
            parametro("Costo anual de mantener (Ch)", "S/ por u.", "2"),
            parametro("Días laborables al año", "días", "250"),
            parametroConCero("Tiempo de entrega (L)", "días", "2")),
    LEP("LEP · Producción", "Lote económico de producción", "Refrescos · Diap. 33–34",
            "Se usa cuando el inventario se fabrica y se consume al mismo tiempo. La producción debe superar la demanda.",
            "Inventario durante el ciclo",
            "f = 1 − D / P\nQ = √(2D·Co / (Ch·f))\nImáx = Q·f\nCorrida = Q / (P / días)\nCorridas/año = D / Q\nT = días · Q / D\nr = (D / días) · L",
            parametro("Demanda anual (D)", "u./año", "26000"),
            parametro("Producción anual (P)", "u./año", "720000"),
            parametro("Costo de preparación (Co)", "S/ por corrida", "135"),
            parametro("Costo anual de mantener (Ch)", "S/ por u.", "1.08"),
            parametro("Días laborables al año", "días", "250"),
            parametroConCero("Plazo de preparación (L)", "días", "5")),
    ESCASEZ("Escasez planeada", "Inventario con escasez planeada", "Óptica · Diap. 41",
            "Se usa cuando los clientes pueden esperar y se conoce el costo anual de mantener unidades pendientes.",
            "Inventario y pedidos pendientes",
            "Q = √((2D·Co / Ch)·(Cb + Ch) / Cb)\nS = Q·Ch / (Cb + Ch)\nI = Q − S\nCT = Ch·I² / (2Q) + D·Co / Q\n          + Cb·S² / (2Q)",
            parametro("Demanda anual (D)", "u./año", "10000"),
            parametro("Costo por pedido (Co)", "S/ por pedido", "150"),
            parametro("Costo anual de mantener (Ch)", "S/ por u.", "0.42"),
            parametro("Costo anual de faltante (Cb)", "S/ por u.", "100")),
    DESCUENTOS("Descuentos por cantidad", "Descuentos por cantidad", "Minimarket · Diap. 44",
            "Se usa cuando el proveedor ofrece precios por tramo y aplica el precio correspondiente a todo el lote.",
            "Costo total por tramo",
            "i = tasa / 100\nCh = i·p\nQ teórico = √(2D·Co / Ch)\nCT = D·p + D·Co / Q + Q·Ch / 2\nPedidos/año = D / Q",
            parametro("Demanda anual (D)", "u./año", "80000"),
            parametro("Costo por pedido (Co)", "S/ por pedido", "20"),
            parametro("Tasa anual de mantenimiento", "%", "25")),
    PROBABILISTICO("Demanda probabilística", "Demanda probabilística", "Pelotas de vóley · Diap. 51–52",
            "Se usa cuando la demanda es aleatoria y el plazo de entrega es fijo. La reserva cubre parte de la variabilidad.",
            "Composición del punto de reorden",
            "D = μ · períodos al año\nQ = √(2D·Co / Ch)\nSS = Z·σ·√L\nr = μ·L + SS\nr recomendado = ⌈r⌉",
            parametro("Demanda media (μ)", "u./período", "200"),
            parametroConCero("Desviación estándar (σ)", "u./período", "25"),
            parametro("Períodos al año", "períodos", "52"),
            parametroConCero("Tiempo de entrega (L)", "períodos", "1"),
            parametro("Costo por pedido (Co)", "S/ por pedido", "20"),
            parametro("Costo anual de mantener (Ch)", "S/ por u.", "6"),
            parametroConCero("Factor de seguridad (Z)", "adimensional", "1.645"));

    static final String[] MINIMOS_EJEMPLO = {"1", "300", "600", "1000", "5000"};
    static final String[] PRECIOS_EJEMPLO = {"10", "9.8", "9.7", "9.5", "9.2"};
    static final String UNIDADES = "unidades";
    static final String MONEDA_ANUAL = "S/ al año";

    final String menu, titulo, ejercicio, descripcion, tituloGrafico, formulas;
    final Parametro[] parametros;

    ModeloInventario(String menu, String titulo, String ejercicio, String descripcion,
                     String tituloGrafico, String formulas, Parametro... parametros) {
        this.menu = menu;
        this.titulo = titulo;
        this.ejercicio = ejercicio;
        this.descripcion = descripcion;
        this.tituloGrafico = tituloGrafico;
        this.formulas = formulas;
        this.parametros = parametros;
    }

    String[] entradasEjemplo() {
        String[] entradas = new String[parametros.length];
        for (int i = 0; i < entradas.length; i++) {
            entradas[i] = parametros[i].ejemplo;
        }
        return entradas;
    }

    Resultado calcular(String[] entradas, String[] desde, String[] precios) {
        double[] valores = new double[parametros.length];
        for (int i = 0; i < parametros.length; i++) {
            Parametro p = parametros[i];
            valores[i] = leerNumero(entradas[i], p.nombre, p.admiteCero);
        }
        switch (this) {
            case LEO: return resultadoLeo(valores);
            case LEP: return resultadoLep(valores);
            case ESCASEZ: return resultadoEscasez(valores);
            case DESCUENTOS: return resultadoDescuentos(valores, desde, precios);
            case PROBABILISTICO: return resultadoProbabilistico(valores);
            default: throw new AssertionError(this);
        }
    }

    private static Resultado resultadoLeo(double[] v) {
        CalculosInventario.Leo r = CalculosInventario.leo(v[0], v[1], v[2], v[3], v[4]);
        exigirPositivo(r.lote, r.ciclo);
        return new Resultado(g -> g.mostrarLeo(r),
                "Pide " + numero(r.lote) + " unidades por ciclo. Cuando la posición de inventario llegue a "
                        + numero(r.reorden) + " unidades, emite el siguiente pedido.",
                List.of(indicador("Lote económico", r.lote, UNIDADES),
                        indicador("Punto de reorden", r.reorden, UNIDADES),
                        indicador("Costo relevante", r.costo, MONEDA_ANUAL)),
                List.of(indicador("Pedidos al año", r.pedidos, "pedidos/año"),
                        indicador("Tiempo entre pedidos", r.ciclo, "días")), List.of(), -1);
    }

    private static Resultado resultadoLep(double[] v) {
        CalculosInventario.Lep r = CalculosInventario.produccion(v[0], v[1], v[2], v[3], v[4], v[5]);
        exigirPositivo(r.lote, r.ciclo);
        return new Resultado(g -> g.mostrarLep(r),
                "Fabrica " + numero(r.lote) + " unidades por corrida. El inventario sube mientras se produce "
                        + "y llega a " + numero(r.maximo) + " unidades antes de descender por el consumo.",
                List.of(indicador("Lote de producción", r.lote, UNIDADES),
                        indicador("Inventario máximo", r.maximo, UNIDADES),
                        indicador("Punto de reorden", r.reorden, UNIDADES)),
                List.of(indicador("Duración de corrida", r.corrida, "días"),
                        indicador("Corridas al año", r.corridas, "corridas/año"),
                        indicador("Tiempo entre corridas", r.ciclo, "días")), List.of(), -1);
    }

    private static Resultado resultadoEscasez(double[] v) {
        CalculosInventario.Escasez r = CalculosInventario.escasez(v[0], v[1], v[2], v[3]);
        exigirPositivo(r.lote);
        return new Resultado(g -> g.mostrarEscasez(r),
                "Con un pedido de " + numero(r.lote) + " unidades puedes acumular hasta "
                        + numero(r.faltante) + " unidades pendientes. El nuevo lote atiende esos pedidos y repone el inventario.",
                List.of(indicador("Lote económico", r.lote, UNIDADES),
                        indicador("Escasez máxima", r.faltante, UNIDADES),
                        indicador("Inventario máximo", r.disponible, UNIDADES)),
                List.of(indicador("Costo relevante", r.costo, MONEDA_ANUAL)), List.of(), -1);
    }

    private static Resultado resultadoDescuentos(double[] v, String[] desde, String[] precios) {
        int[] minimos = new int[desde.length];
        double[] importes = new double[precios.length];
        for (int i = 0; i < desde.length; i++) {
            double minimo = leerNumero(desde[i], "Cantidad inicial del tramo " + (i + 1), false);
            if (minimo != Math.floor(minimo) || minimo > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("La cantidad inicial del tramo " + (i + 1)
                        + " debe ser un entero entre 1 y " + Integer.MAX_VALUE + ".");
            }
            minimos[i] = (int) minimo;
            if (i == 0 && minimos[i] != 1) {
                throw new IllegalArgumentException("El primer tramo debe comenzar en 1 unidad.");
            }
            if (i > 0 && minimos[i] <= minimos[i - 1]) {
                throw new IllegalArgumentException("Las cantidades iniciales de los tramos deben ser crecientes.");
            }
            importes[i] = leerNumero(precios[i], "Precio del tramo " + (i + 1), false);
        }
        CalculosInventario.Descuentos r = CalculosInventario.descuentos(v[0], v[1], v[2], minimos, importes);
        for (CalculosInventario.Alternativa alternativa : r.alternativas) {
            exigirPositivo(alternativa.teorico, alternativa.lote, alternativa.costo);
        }
        CalculosInventario.Alternativa mejor = r.mejor();
        return new Resultado(g -> g.mostrarDescuentos(r),
                "El tramo " + (r.mejorIndice + 1) + " da el menor costo anual. Pide " + entero(mejor.lote)
                        + " unidades a S/ " + numero(mejor.precio) + " por unidad.",
                List.of(indicadorEntero("Cantidad por pedido", mejor.lote, UNIDADES),
                        indicador("Costo total mínimo", mejor.costo, MONEDA_ANUAL),
                        indicador("Pedidos al año", r.pedidos, "pedidos/año")),
                List.of(), r.alternativas, r.mejorIndice);
    }

    private static Resultado resultadoProbabilistico(double[] v) {
        CalculosInventario.Probabilistico r = CalculosInventario.probabilistico(v[0], v[1], v[2], v[3], v[4], v[5], v[6]);
        exigirPositivo(r.lote);
        return new Resultado(g -> g.mostrarProbabilistico(r),
                "Emite un pedido de " + numero(r.lote) + " unidades cuando la posición de inventario llegue a "
                        + entero(r.reordenEntero) + ". La reserva cubre parte de la demanda imprevista durante el plazo.",
                List.of(indicador("Lote económico", r.lote, UNIDADES),
                        indicador("Stock de seguridad", r.seguridad, UNIDADES),
                        indicadorEntero("Reorden recomendado", r.reordenEntero, UNIDADES)),
                List.of(indicador("Demanda media en el plazo", r.demandaPlazo, UNIDADES),
                        indicador("Reorden teórico", r.reorden, UNIDADES)), List.of(), -1);
    }

    static double leerNumero(String entrada, String nombre, boolean admiteCero) {
        String texto = entrada.trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Completa el campo «" + nombre + "».");
        }
        if (texto.matches("[+-]?(?:\\d+(?:[.,]\\d*)?|[.,]\\d+)(?:[eE][+-]?\\d+)?")) {
            double valor = Double.parseDouble(texto.replace(',', '.'));
            if (Double.isFinite(valor) && (valor > 0 || (admiteCero && valor == 0))) {
                return valor;
            }
        }
        throw new IllegalArgumentException("«" + nombre + "» requiere un número "
                + (admiteCero ? "mayor o igual a cero." : "mayor que cero."));
    }

    private static void exigirPositivo(double... valores) {
        for (double valor : valores) {
            if (!Double.isFinite(valor) || valor <= 0) {
                throw fueraDeRango();
            }
        }
    }

    private static IllegalArgumentException fueraDeRango() {
        return new IllegalArgumentException("Los valores producen un resultado fuera del rango numérico.");
    }

    static String numero(double valor) {
        return formato(valor, "%,.2f");
    }

    static String entero(double valor) {
        return formato(valor, "%,.0f");
    }

    private static String formato(double valor, String formatoNormal) {
        String formato = Math.abs(valor) >= 1e10 || (valor != 0 && Math.abs(valor) < 0.005)
                ? "%.2e" : formatoNormal;
        return String.format(Locale.US, formato, valor);
    }

    private static Parametro parametro(String nombre, String unidad, String ejemplo) {
        return new Parametro(nombre, unidad, ejemplo, false);
    }

    private static Parametro parametroConCero(String nombre, String unidad, String ejemplo) {
        return new Parametro(nombre, unidad, ejemplo, true);
    }

    private static Indicador indicador(String etiqueta, double valor, String unidad) {
        return new Indicador(etiqueta, valor, unidad, false);
    }

    private static Indicador indicadorEntero(String etiqueta, double valor, String unidad) {
        return new Indicador(etiqueta, valor, unidad, true);
    }

    static final class Parametro {
        final String nombre, unidad, ejemplo;
        final boolean admiteCero;

        Parametro(String nombre, String unidad, String ejemplo, boolean admiteCero) {
            this.nombre = nombre;
            this.unidad = unidad;
            this.ejemplo = ejemplo;
            this.admiteCero = admiteCero;
        }
    }

    static final class Indicador {
        final String etiqueta, unidad, texto;

        Indicador(String etiqueta, double valor, String unidad, boolean cantidadEntera) {
            if (!Double.isFinite(valor) || valor < 0) {
                throw fueraDeRango();
            }
            this.etiqueta = etiqueta;
            this.unidad = unidad;
            this.texto = cantidadEntera ? entero(valor) : numero(valor);
        }
    }

    static final class Resultado {
        final Consumer<GraficoInventario> graficar;
        final String interpretacion;
        final List<Indicador> principales, adicionales;
        final List<CalculosInventario.Alternativa> alternativas;
        final int mejorTramo;

        Resultado(Consumer<GraficoInventario> graficar, String interpretacion,
                  List<Indicador> principales, List<Indicador> adicionales,
                  List<CalculosInventario.Alternativa> alternativas, int mejorTramo) {
            this.graficar = graficar;
            this.interpretacion = interpretacion;
            this.principales = principales;
            this.adicionales = adicionales;
            this.alternativas = alternativas;
            this.mejorTramo = mejorTramo;
        }
    }
}
