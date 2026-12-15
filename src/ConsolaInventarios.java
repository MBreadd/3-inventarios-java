import java.util.Scanner;

final class ConsolaInventarios {
    private static final ModeloInventario[] MODELOS = ModeloInventario.values();

    private ConsolaInventarios() {}

    static void ejecutar(boolean demostracion) {
        if (demostracion) {
            mostrarEjemplos();
            return;
        }
        try (Scanner entrada = new Scanner(System.in)) {
            while (true) {
                mostrarMenu();
                if (!entrada.hasNextLine()) {
                    return;
                }
                String opcion = entrada.nextLine().trim();
                if (opcion.equals("0")) {
                    return;
                }
                if (opcion.equals("6")) {
                    mostrarEjemplos();
                } else if (opcion.matches("[1-5]")) {
                    ejecutarModelo(MODELOS[Integer.parseInt(opcion) - 1], entrada);
                } else {
                    System.out.println("Elige una opción del 0 al 6.");
                }
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n=== MODELOS DE INVENTARIOS | GRUPO 5 ===");
        for (int i = 0; i < MODELOS.length; i++) {
            System.out.printf("%d. %s%n", i + 1, MODELOS[i].titulo);
        }
        System.out.println("6. Mostrar los cinco ejemplos");
        System.out.println("0. Salir");
        System.out.print("Opción: ");
    }

    private static void ejecutarModelo(ModeloInventario modelo, Scanner entrada) {
        System.out.println("\n" + modelo.titulo + " · " + modelo.ejercicio);
        System.out.println(modelo.descripcion);
        System.out.println("Pulsa Enter para aceptar el valor entre corchetes.");
        String[] valores = modelo.entradasEjemplo();
        for (int i = 0; i < valores.length; i++) {
            ModeloInventario.Parametro p = modelo.parametros[i];
            valores[i] = pedirDato(entrada, p.nombre, p.unidad, p.ejemplo, p.admiteCero);
            if (valores[i] == null) {
                return;
            }
        }

        String[] minimos = ModeloInventario.MINIMOS_EJEMPLO.clone();
        String[] precios = ModeloInventario.PRECIOS_EJEMPLO.clone();
        if (modelo == ModeloInventario.DESCUENTOS) {
            for (int i = 0; i < minimos.length; i++) {
                if (i > 0) {
                    minimos[i] = pedirDato(entrada, "Desde el tramo " + (i + 1), "u.", minimos[i], false);
                    if (minimos[i] == null) {
                        return;
                    }
                }
                precios[i] = pedirDato(entrada, "Precio del tramo " + (i + 1), "S/ por u.", precios[i], false);
                if (precios[i] == null) {
                    return;
                }
            }
        }
        try {
            mostrarResultado(modelo.calcular(valores, minimos, precios));
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private static String pedirDato(Scanner entrada, String nombre, String unidad,
                                   String ejemplo, boolean admiteCero) {
        while (true) {
            System.out.printf("%s (%s) [%s]: ", nombre, unidad, ejemplo);
            if (!entrada.hasNextLine()) {
                return null;
            }
            String valor = entrada.nextLine().trim();
            if (valor.isEmpty()) {
                return ejemplo;
            }
            try {
                ModeloInventario.leerNumero(valor, nombre, admiteCero);
                return valor;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private static void mostrarEjemplos() {
        for (ModeloInventario modelo : MODELOS) {
            System.out.println("\n--- " + modelo.titulo + " · " + modelo.ejercicio + " ---");
            mostrarResultado(modelo.calcular(modelo.entradasEjemplo(),
                    ModeloInventario.MINIMOS_EJEMPLO, ModeloInventario.PRECIOS_EJEMPLO));
        }
    }

    private static void mostrarResultado(ModeloInventario.Resultado resultado) {
        System.out.println();
        for (ModeloInventario.Indicador dato : resultado.principales) {
            mostrarIndicador(dato);
        }
        for (ModeloInventario.Indicador dato : resultado.adicionales) {
            mostrarIndicador(dato);
        }
        if (!resultado.alternativas.isEmpty()) {
            System.out.printf("%n%-8s %10s %14s %12s %15s%n", "Tramo", "S/ por u.", "LEO (u.)", "Lote (u.)", "S/ al año");
            for (int i = 0; i < resultado.alternativas.size(); i++) {
                CalculosInventario.Alternativa alternativa = resultado.alternativas.get(i);
                System.out.printf("%-8s %10s %14s %12s %15s%n", i + 1,
                        ModeloInventario.numero(alternativa.precio), ModeloInventario.numero(alternativa.teorico),
                        ModeloInventario.entero(alternativa.lote), ModeloInventario.numero(alternativa.costo));
            }
        }
        System.out.println("\n" + resultado.interpretacion);
    }

    private static void mostrarIndicador(ModeloInventario.Indicador indicador) {
        System.out.printf("%-30s %s %s%n", indicador.etiqueta, indicador.texto, indicador.unidad);
    }
}
