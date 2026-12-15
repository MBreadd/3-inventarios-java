# Modelos de inventarios · Grupo 5

Aplicación para exponer cinco modelos del curso de Modelos y Simulación. Puedes usar una ventana Swing con gráficos Java2D o un menú de consola. Ambos modos usan las mismas fórmulas y ejemplos. Requiere Java 11 o superior.

## Ejecutar

Abre una terminal en la carpeta `inventarios-java` y ejecuta el JAR incluido con Java 11 o superior.

```sh
java -jar Inventarios-Grupo5.jar
```

Para abrir la ventana con los cinco ejercicios precargados, usa `java -jar Inventarios-Grupo5.jar --demo`.

Para abrir el menú de consola, ejecuta este comando.

```sh
java -jar Inventarios-Grupo5.jar --consola
```

Las opciones **1–5** permiten elegir un modelo. La consola solicita los datos uno por uno. Pulsa **Enter** para conservar el valor del ejemplo que aparece entre corchetes. La opción **6** muestra los cinco ejemplos directamente y **0** sale. También puedes ejecutar `java -jar Inventarios-Grupo5.jar --consola --demo` para imprimir los resultados de los cinco y terminar.

Para compilar el código fuente y regenerar el JAR, necesitas un JDK 11 o superior.

```sh
javac --release 11 -encoding UTF-8 -sourcepath src -d out/app src/Main.java
java -cp out/app Main
java -cp out/app Main --consola
jar --create --file Inventarios-Grupo5.jar --main-class Main -C out/app .
```

## Usar la aplicación

1. Selecciona un modelo en el menú lateral. El ejemplo de LEO aparece calculado al iniciar.
2. Edita los parámetros y pulsa **Calcular** para actualizar las tarjetas, el gráfico y la interpretación. Puedes escribir decimales con coma o punto, sin separadores de miles.
3. Pulsa **Cargar ejemplo** para recuperar y calcular el ejercicio del modelo abierto. **Restablecer** borra sus datos editables y resultados.
4. Pulsa **Modo demostración** para sustituir los valores de los cinco modelos por sus ejemplos originales, calcularlos y volver a LEO. Recorre el menú para presentar cada ejercicio.

En descuentos, la cantidad inicial de cada tramo determina el final del anterior. El primer tramo comienza en una unidad y el último se extiende hasta el máximo entero que admite el cálculo. El precio del tramo se aplica a todas las unidades del lote. En probabilidad, usa la misma unidad de tiempo para la demanda media, la desviación y el plazo. Se supone que la demanda por período es normal e independiente y que el plazo es fijo. El punto de reorden operativo de ese modelo se redondea hacia arriba.

## Estructura

| Archivo | Responsabilidad |
| --- | --- |
| `src/Main.java` | Lee las opciones de arranque y abre el modo elegido. |
| `src/ConsolaInventarios.java` | Muestra el menú con `Scanner`, solicita los datos e imprime los resultados. |
| `src/VentanaInventarios.java` | Menú, formularios, validación visible, tarjetas, tabla de descuentos y controles de demostración. |
| `src/ModeloInventario.java` | Define parámetros, ejemplos y fórmulas visibles. Valida la entrada de texto y prepara los resultados con sus unidades. |
| `src/CalculosInventario.java` | Implementa las fórmulas numéricas, sin depender de la interfaz. |
| `src/GraficoInventario.java` | Dibuja curvas, ejes y barras con Java2D a partir de los resultados. |
| `pruebas/PruebasModelos.java` | Compara los cinco ejercicios con el registro del proyecto y comprueba entradas editadas e inválidas. |
| `DEMO.txt` | Salida original de consola con los ejercicios base. |

| Modelo | Método de cálculo en `CalculosInventario` | Método de gráfico en `GraficoInventario` |
| --- | --- | --- |
| Lote económico de orden (LEO) | `leo()` | `mostrarLeo()` |
| Lote económico de producción (LEP) | `produccion()` | `mostrarLep()` |
| Escasez planeada | `escasez()` | `mostrarEscasez()` |
| Descuentos por cantidad | `descuentos()` | `mostrarDescuentos()` |
| Demanda probabilística | `probabilistico()` | `mostrarProbabilistico()` |

## Cómo explicar el código

1. `Main` abre la ventana o el menú de consola. Los dos reciben los datos del usuario y llaman a `ModeloInventario.calcular()`.
2. `ModeloInventario` guarda los ejemplos, valida los campos y elige uno de los cinco métodos de `CalculosInventario`.
3. `CalculosInventario` aplica las fórmulas con operaciones de Java como `Math.sqrt()` y devuelve los resultados. La consola los imprime y Swing los muestra en tarjetas y gráficos.

Para seguir un caso completo, abre `CalculosInventario.leo()`. El método calcula el lote óptimo con `loteLEO()` y lo usa para obtener los pedidos al año, el tiempo entre pedidos y el costo anual. El punto de reorden se obtiene multiplicando la demanda diaria por el plazo de entrega.

## Pruebas de los ejemplos

El proyecto atribuye los casos a las diapositivas *Modelos de Inventarios* (2017). La comparación utiliza los valores de referencia registrados por el proyecto en [DEMO.txt](DEMO.txt). Las diapositivas no están incluidas en la carpeta.

| Modelo y ejercicio | Indicadores comparados | Referencia del proyecto | Resultado de la aplicación |
| --- | --- | --- | --- |
| LEO · Cerveza, diap. 19–23 | Lote, reorden, costo anual | 1,824.28 u. · 832.00 u. · S/ 3,648.56 | 1,824.28 u. · 832.00 u. · S/ 3,648.56 |
| LEP · Refrescos, diap. 33–34 | Lote, inventario máximo, reorden | 2,596.83 u. · 2,503.05 u. · 520.00 u. | 2,596.83 u. · 2,503.05 u. · 520.00 u. |
| Escasez · Óptica, diap. 41 | Lote, faltante máximo, costo anual | 2,678.22 u. · 11.20 u. · S/ 1,120.15 | 2,678.22 u. · 11.20 u. · S/ 1,120.15 |
| Descuentos · Minimarket, diap. 44 | Lote entero, costo anual mínimo, pedidos al año | 5,000 u. · S/ 742,070.00 · 16.00 | 5,000 u. · S/ 742,070.00 · 16.00 |
| Probabilístico · Vóley, diap. 51–52 | Lote, stock de seguridad, reorden entero | 263.31 u. · 41.13 u. · 242 u. | 263.31 u. · 41.13 u. · 242 u. |

La prueba también compara los resultados secundarios y los lotes teóricos, lotes válidos y costos de los cinco tramos de descuento. Comprueba decimales con coma, plazo cero, entradas vacías o negativas, producción insuficiente, tramos inválidos y variación de demanda cero.

```sh
javac --release 11 -encoding UTF-8 -sourcepath src -d out/pruebas pruebas/PruebasModelos.java
java -cp out/pruebas PruebasModelos
```
