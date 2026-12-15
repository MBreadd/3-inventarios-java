import java.util.ArrayList;
import java.util.List;

final class CalculosInventario {
    private CalculosInventario() {}

    static double loteLEO(double demanda, double costoPedido, double costoAlmacenamiento) {
        return Math.sqrt(2 * demanda * costoPedido / costoAlmacenamiento);
    }

    private static double costoLEO(double demanda, double costoPedido,
                                   double costoAlmacenamiento, double lote) {
        return demanda * costoPedido / lote + lote * costoAlmacenamiento / 2;
    }

    static Leo leo(double demanda, double costoPedido, double costoAlmacenamiento,
                   double dias, double entrega) {
        double lote = loteLEO(demanda, costoPedido, costoAlmacenamiento);
        return new Leo(lote, demanda / lote, dias * lote / demanda, demanda / dias * entrega,
                costoLEO(demanda, costoPedido, costoAlmacenamiento, lote));
    }

    static Lep produccion(double demanda, double produccion, double preparacion,
                          double almacenamiento, double dias, double plazo) {
        if (produccion <= demanda) {
            throw new IllegalArgumentException("La producción anual debe superar la demanda anual (P > D).");
        }
        // Durante la corrida se consume parte de lo producido.
        double factor = 1 - demanda / produccion;
        double lote = Math.sqrt(2 * demanda * preparacion / (almacenamiento * factor));
        return new Lep(lote, lote * factor, lote / (produccion / dias),
                demanda / lote, dias * lote / demanda, demanda / dias * plazo);
    }

    static Escasez escasez(double demanda, double costoPedido, double almacenamiento,
                           double costoPendiente) {
        double lote = Math.sqrt((2 * demanda * costoPedido / almacenamiento)
                * (costoPendiente + almacenamiento) / costoPendiente);
        double faltante = lote * almacenamiento / (costoPendiente + almacenamiento);
        double disponible = lote - faltante;
        double costo = almacenamiento * Math.pow(disponible, 2) / (2 * lote)
                + demanda * costoPedido / lote + costoPendiente * faltante * faltante / (2 * lote);
        return new Escasez(lote, faltante, disponible, costo);
    }

    static Descuentos descuentos(double demanda, double costoPedido, double tasaPorcentual,
                                 int[] minimos, double[] precios) {
        List<Alternativa> alternativas = new ArrayList<>();
        int mejorIndice = 0;
        for (int i = 0; i < precios.length; i++) {
            int maximo = i + 1 < minimos.length ? minimos[i + 1] - 1 : Integer.MAX_VALUE;
            double precio = precios[i];
            double almacenamiento = precio * (tasaPorcentual / 100);
            double teorico = loteLEO(demanda, costoPedido, almacenamiento);
            double ajustado = Math.max(minimos[i], Math.min(maximo, teorico));
            // Se evalúan los dos enteros vecinos del óptimo ajustado al tramo.
            int inferior = (int) Math.floor(ajustado);
            int superior = (int) Math.ceil(ajustado);
            double costoInferior = demanda * precio + costoLEO(demanda, costoPedido, almacenamiento, inferior);
            double costoSuperior = demanda * precio + costoLEO(demanda, costoPedido, almacenamiento, superior);
            int lote = costoInferior <= costoSuperior ? inferior : superior;
            double costo = Math.min(costoInferior, costoSuperior);
            alternativas.add(new Alternativa(minimos[i], maximo, precio, teorico, lote, costo));
            if (costo < alternativas.get(mejorIndice).costo) {
                mejorIndice = i;
            }
        }
        return new Descuentos(alternativas, mejorIndice, demanda / alternativas.get(mejorIndice).lote);
    }

    static Probabilistico probabilistico(double media, double desviacion, double periodos,
                                         double entrega, double costoPedido, double almacenamiento,
                                         double z) {
        double lote = loteLEO(media * periodos, costoPedido, almacenamiento);
        // Para demandas independientes, la desviación durante el plazo es σ√L.
        double seguridad = z * desviacion * Math.sqrt(entrega);
        double demandaPlazo = media * entrega;
        double reorden = demandaPlazo + seguridad;
        return new Probabilistico(lote, demandaPlazo, seguridad, reorden, Math.ceil(reorden));
    }

    static final class Leo {
        final double lote, pedidos, ciclo, reorden, costo;

        Leo(double lote, double pedidos, double ciclo, double reorden, double costo) {
            this.lote = lote;
            this.pedidos = pedidos;
            this.ciclo = ciclo;
            this.reorden = reorden;
            this.costo = costo;
        }
    }

    static final class Lep {
        final double lote, maximo, corrida, corridas, ciclo, reorden;

        Lep(double lote, double maximo, double corrida, double corridas, double ciclo, double reorden) {
            this.lote = lote;
            this.maximo = maximo;
            this.corrida = corrida;
            this.corridas = corridas;
            this.ciclo = ciclo;
            this.reorden = reorden;
        }
    }

    static final class Escasez {
        final double lote, faltante, disponible, costo;

        Escasez(double lote, double faltante, double disponible, double costo) {
            this.lote = lote;
            this.faltante = faltante;
            this.disponible = disponible;
            this.costo = costo;
        }
    }

    static final class Alternativa {
        final int minimo, maximo, lote;
        final double precio, teorico, costo;

        Alternativa(int minimo, int maximo, double precio, double teorico, int lote, double costo) {
            this.minimo = minimo;
            this.maximo = maximo;
            this.precio = precio;
            this.teorico = teorico;
            this.lote = lote;
            this.costo = costo;
        }
    }

    static final class Descuentos {
        final List<Alternativa> alternativas;
        final int mejorIndice;
        final double pedidos;

        Descuentos(List<Alternativa> alternativas, int mejorIndice, double pedidos) {
            this.alternativas = List.copyOf(alternativas);
            this.mejorIndice = mejorIndice;
            this.pedidos = pedidos;
        }

        Alternativa mejor() {
            return alternativas.get(mejorIndice);
        }
    }

    static final class Probabilistico {
        final double lote, demandaPlazo, seguridad, reorden, reordenEntero;

        Probabilistico(double lote, double demandaPlazo, double seguridad, double reorden, double reordenEntero) {
            this.lote = lote;
            this.demandaPlazo = demandaPlazo;
            this.seguridad = seguridad;
            this.reorden = reorden;
            this.reordenEntero = reordenEntero;
        }
    }
}
