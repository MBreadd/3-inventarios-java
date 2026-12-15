import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PruebasModelos {
    public static void main(String[] args) {
        probar(ModeloInventario.LEO,
                "1,824.28", "832.00", "3,648.56", "57.01", "4.39");
        probar(ModeloInventario.LEP,
                "2,596.83", "2,503.05", "520.00", "0.90", "10.01", "24.97");
        probar(ModeloInventario.ESCASEZ,
                "2,678.22", "11.20", "2,667.02", "1,120.15");
        ModeloInventario.Resultado descuentos = probar(ModeloInventario.DESCUENTOS,
                "5,000", "742,070.00", "16.00");
        probarTramos(descuentos);
        probar(ModeloInventario.PROBABILISTICO,
                "263.31", "41.13", "242", "200.00", "241.13");
        probarEdicionYValidacion();
        System.out.println("Los cinco ejemplos coinciden con DEMO.txt. Validaciones correctas.");
    }

    private static ModeloInventario.Resultado probar(ModeloInventario modelo, String... esperado) {
        ModeloInventario.Resultado resultado = calcular(modelo, ejemplo(modelo));
        List<String> obtenido = new ArrayList<>();
        resultado.principales.forEach(indicador -> obtenido.add(indicador.texto));
        resultado.adicionales.forEach(indicador -> obtenido.add(indicador.texto));
        comparar(modelo.name(), Arrays.asList(esperado), obtenido);
        System.out.println(modelo.name() + " -> " + String.join(" | ", obtenido));
        return resultado;
    }

    private static void probarTramos(ModeloInventario.Resultado resultado) {
        String[] leo = {"1,131.37", "1,142.86", "1,148.73", "1,160.76", "1,179.54"};
        int[] lotes = {299, 599, 999, 1161, 5000};
        String[] costos = {"805,724.92", "787,404.89", "778,812.89", "762,756.81", "742,070.00"};
        for (int i = 0; i < lotes.length; i++) {
            CalculosInventario.Alternativa alternativa = resultado.alternativas.get(i);
            comparar("LEO teórico del tramo " + (i + 1), leo[i], ModeloInventario.numero(alternativa.teorico));
            comparar("Lote válido del tramo " + (i + 1), lotes[i], alternativa.lote);
            comparar("Costo del tramo " + (i + 1), costos[i], ModeloInventario.numero(alternativa.costo));
        }
        comparar("Tramo ganador", 4, resultado.mejorTramo);
    }

    private static void probarEdicionYValidacion() {
        String[] leo = ejemplo(ModeloInventario.LEO);
        leo[4] = "2,5";
        comparar("Decimal con coma", "1,040.00", calcular(ModeloInventario.LEO, leo).principales.get(1).texto);
        leo[4] = "0";
        comparar("Plazo de entrega cero", "0.00", calcular(ModeloInventario.LEO, leo).principales.get(1).texto);
        leo[0] = "";
        esperarError("Completa", () -> calcular(ModeloInventario.LEO, leo));
        leo[0] = "-10";
        esperarError("mayor que cero", () -> calcular(ModeloInventario.LEO, leo));
        leo[0] = "NaN";
        esperarError("mayor que cero", () -> calcular(ModeloInventario.LEO, leo));
        leo[0] = "1e308";
        esperarError("rango numérico", () -> calcular(ModeloInventario.LEO, leo));

        String[] lep = ejemplo(ModeloInventario.LEP);
        lep[1] = lep[0];
        esperarError("P > D", () -> calcular(ModeloInventario.LEP, lep));

        String[] precios = ModeloInventario.PRECIOS_EJEMPLO.clone();
        precios[4] = "20.5";
        String[] tramos = ModeloInventario.MINIMOS_EJEMPLO.clone();
        String[] descuento = ejemplo(ModeloInventario.DESCUENTOS);
        comparar("Nuevo tramo ganador", 3, ModeloInventario.DESCUENTOS.calcular(descuento, tramos, precios).mejorTramo);
        tramos[1] = "300.5";
        esperarError("entero", () -> ModeloInventario.DESCUENTOS.calcular(descuento, tramos, precios));
        tramos[1] = "600";
        esperarError("crecientes", () -> ModeloInventario.DESCUENTOS.calcular(descuento, tramos, precios));

        String[] probabilistico = ejemplo(ModeloInventario.PROBABILISTICO);
        probabilistico[1] = "0";
        ModeloInventario.Resultado sinReserva = calcular(ModeloInventario.PROBABILISTICO, probabilistico);
        comparar("Reserva con desviación cero", "0.00", sinReserva.principales.get(1).texto);
        comparar("Reorden sin variación de demanda", "200", sinReserva.principales.get(2).texto);
    }

    private static String[] ejemplo(ModeloInventario modelo) {
        String[] entradas = new String[modelo.parametros.length];
        for (int i = 0; i < entradas.length; i++) {
            entradas[i] = modelo.parametros[i].ejemplo;
        }
        return entradas;
    }

    private static ModeloInventario.Resultado calcular(ModeloInventario modelo, String[] entradas) {
        return modelo.calcular(entradas, ModeloInventario.MINIMOS_EJEMPLO, ModeloInventario.PRECIOS_EJEMPLO);
    }

    private static void esperarError(String texto, Runnable operacion) {
        try {
            operacion.run();
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains(texto)) {
                return;
            }
            throw new AssertionError("Mensaje inesperado: " + e.getMessage(), e);
        }
        throw new AssertionError("Validación esperada: " + texto);
    }

    private static void comparar(String caso, Object esperado, Object obtenido) {
        if (!esperado.equals(obtenido)) {
            throw new AssertionError(caso + " esperaba " + esperado + " y obtuvo " + obtenido);
        }
    }
}
