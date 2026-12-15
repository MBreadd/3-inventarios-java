import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

final class VentanaInventarios extends JFrame {
    private static final Color MARINO = new Color(17, 37, 63);
    private static final Color MENU_ACTIVO = new Color(38, 66, 102);
    private static final Color MENU_TEXTO = new Color(210, 222, 239);
    private static final Color TEXTO = new Color(24, 44, 70);
    private static final Color SECUNDARIO = new Color(77, 97, 120);
    private static final Color FONDO = new Color(241, 245, 250);
    private static final Color LINEA = new Color(218, 228, 240);
    private static final Color FONDO_CAMPO = new Color(248, 250, 253);
    private static final Color NARANJA = new Color(248, 158, 76);
    private static final Color NARANJA_CLARO = new Color(255, 239, 225);
    private static final Color NARANJA_OSCURO = new Color(150, 63, 15);
    private static final Color TEXTO_ERROR = new Color(166, 47, 48);
    private static final int ANCHO_MENU = 236;
    private final Map<ModeloInventario, VistaModelo> vistas = new EnumMap<>(ModeloInventario.class);
    private final Map<ModeloInventario, JToggleButton> opciones = new EnumMap<>(ModeloInventario.class);
    private final JScrollPane desplazamiento = new JScrollPane();

    VentanaInventarios(boolean demostracion) {
        super("Modelos de Inventarios | Grupo 5");
        UIManager.put("ScrollBar.width", 12);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 610));
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1340, pantalla.width), Math.min(880, pantalla.height));
        setLocationRelativeTo(null);

        for (ModeloInventario modelo : ModeloInventario.values()) {
            vistas.put(modelo, new VistaModelo(modelo));
        }
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.add(crearMenu(), BorderLayout.WEST);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.getViewport().setBackground(FONDO);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(22);
        raiz.add(desplazamiento, BorderLayout.CENTER);
        setContentPane(raiz);
        if (demostracion) {
            activarDemostracion();
        } else {
            vistas.get(ModeloInventario.LEO).cargarEjemplo();
            mostrar(ModeloInventario.LEO);
        }
    }

    private JPanel crearMenu() {
        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(MARINO);
        menu.setPreferredSize(new Dimension(ANCHO_MENU, 0));
        menu.setBorder(borde(28, 16, 20, 16));

        JPanel arriba = columna();
        JPanel marca = columna();
        marca.setBorder(borde(0, 9, 0, 0));
        agregar(marca, etiqueta("GRUPO 5", 12, Font.BOLD, NARANJA), 8);
        agregar(marca, etiqueta("Modelos de", 25, Font.BOLD, Color.WHITE), 0);
        agregar(marca, etiqueta("inventarios", 25, Font.BOLD, Color.WHITE), 7);
        agregar(marca, etiqueta("Modelos y Simulación", 13, Font.PLAIN, MENU_TEXTO), 0);
        agregar(arriba, marca, 30);

        ButtonGroup grupo = new ButtonGroup();
        for (ModeloInventario modelo : ModeloInventario.values()) {
            JToggleButton boton = new JToggleButton(modelo.menu) {
                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D g = suave(graphics);
                    if (isSelected() || getModel().isRollover()) {
                        g.setColor(MENU_ACTIVO);
                        g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    }
                    if (isSelected()) {
                        g.setColor(NARANJA);
                        g.fillRoundRect(0, 9, 4, getHeight() - 18, 4, 4);
                    }
                    if (isFocusOwner()) {
                        g.setColor(new Color(108, 135, 171));
                        g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
                    }
                    g.dispose();
                    super.paintComponent(graphics);
                }
            };
            boton.setFont(fuente(14, Font.BOLD));
            boton.setForeground(Color.WHITE);
            boton.setContentAreaFilled(false);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
            boton.setHorizontalAlignment(SwingConstants.LEFT);
            boton.setBorder(borde(0, 13, 0, 6));
            boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            boton.setPreferredSize(new Dimension(190, 44));
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            boton.addActionListener(e -> mostrar(modelo));
            opciones.put(modelo, boton);
            grupo.add(boton);
            agregar(arriba, boton, 6);
        }
        menu.add(arriba, BorderLayout.NORTH);

        JPanel abajo = columna();
        JButton demo = boton("Modo demostración", NARANJA, MARINO, NARANJA);
        demo.addActionListener(e -> activarDemostracion());
        agregar(abajo, demo, 7);
        agregar(abajo, texto("Carga los cinco ejemplos.", 12, MENU_TEXTO), 0);
        menu.add(abajo, BorderLayout.SOUTH);
        return menu;
    }

    private void mostrar(ModeloInventario modelo) {
        VistaModelo vista = vistas.get(modelo);
        opciones.get(modelo).setSelected(true);
        if (desplazamiento.getViewport().getView() != vista) {
            desplazamiento.setViewportView(vista);
            desplazamiento.getViewport().setViewPosition(new Point(0, 0));
        }
        getRootPane().setDefaultButton(vista.calcular);
    }

    private void activarDemostracion() {
        for (VistaModelo vista : vistas.values()) {
            vista.cargarEjemplo();
        }
        mostrar(ModeloInventario.LEO);
        desplazamiento.getVerticalScrollBar().setValue(0);
    }

    private static final class VistaModelo extends JPanel implements Scrollable {
        private final ModeloInventario modelo;
        private final JTextField[] campos;
        private final JTextField[] minimos;
        private final JTextField[] precios;
        private final JButton calcular = boton("Calcular", NARANJA, MARINO, NARANJA);
        private final JTextArea estado = texto("", 13, SECUNDARIO);
        private final JPanel espacio = new JPanel(new GridBagLayout());
        private final JPanel izquierda = columna();
        private final JPanel derecha = columna();
        private final JPanel tarjetas = new JPanel(new GridLayout(1, 3, 10, 0));
        private final JPanel detalles = tarjeta(17);
        private final GraficoInventario grafico = new GraficoInventario();
        private boolean actualizando;
        private boolean conResultado;
        private boolean apilado;

        VistaModelo(ModeloInventario modelo) {
            this.modelo = modelo;
            campos = new JTextField[modelo.parametros.length];
            int cantidadTramos = modelo == ModeloInventario.DESCUENTOS ? ModeloInventario.MINIMOS_EJEMPLO.length : 0;
            minimos = new JTextField[cantidadTramos];
            precios = new JTextField[cantidadTramos];
            setBackground(FONDO);
            setBorder(borde(23, 25, 26, 25));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

            JPanel encabezado = columna();
            agregar(encabezado, etiqueta(modelo.ejercicio, 13, Font.BOLD, NARANJA_OSCURO), 6);
            agregar(encabezado, etiqueta(modelo.titulo, 32, Font.BOLD, TEXTO), 7);
            agregar(encabezado, texto(modelo.descripcion, 15, SECUNDARIO), 0);
            agregar(this, encabezado, 21);

            agregar(izquierda, crearFormulario(), 13);
            agregar(izquierda, crearFormulas(), 0);

            tarjetas.setOpaque(false);
            agregar(derecha, tarjetas, 13);
            JPanel panelGrafico = tarjeta(16);
            agregar(panelGrafico, etiqueta(modelo.tituloGrafico, 18, Font.BOLD, TEXTO), 6);
            agregar(panelGrafico, grafico, 0);
            agregar(derecha, panelGrafico, 13);
            agregar(derecha, detalles, 0);

            espacio.setOpaque(false);
            agregar(this, espacio, 0);
            organizar(false);
            limpiarResultado();
        }

        @Override
        public void doLayout() {
            boolean deberiaApilar = getWidth() < 870;
            if (apilado != deberiaApilar) {
                organizar(deberiaApilar);
            }
            super.doLayout();
        }

        private void organizar(boolean enUnaColumna) {
            apilado = enUnaColumna;
            espacio.removeAll();
            GridBagConstraints c = new GridBagConstraints();
            c.anchor = GridBagConstraints.NORTHWEST;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = enUnaColumna ? 1 : 0;
            c.insets = enUnaColumna ? new Insets(0, 0, 14, 0) : new Insets(0, 0, 0, 15);
            espacio.add(izquierda, c);
            c.gridx = enUnaColumna ? 0 : 1;
            c.gridy = enUnaColumna ? 1 : 0;
            c.weightx = 1;
            c.insets = new Insets(0, 0, 0, 0);
            espacio.add(derecha, c);
            espacio.revalidate();
            espacio.repaint();
        }

        private JPanel crearFormulario() {
            JPanel panel = tarjeta(17);
            agregar(panel, etiqueta("Parámetros", 19, Font.BOLD, TEXTO), 12);
            for (int i = 0; i < campos.length; i++) {
                ModeloInventario.Parametro parametro = modelo.parametros[i];
                JTextField campo = campoEditable(parametro.nombre);
                campos[i] = campo;
                JPanel fila = new JPanel(new BorderLayout(5, 0));
                fila.setOpaque(false);
                JLabel nombre = etiqueta(parametro.nombre, 13, Font.BOLD, TEXTO);
                nombre.setLabelFor(campo);
                fila.add(nombre, BorderLayout.WEST);
                fila.add(etiqueta(parametro.unidad, 12, Font.PLAIN, SECUNDARIO), BorderLayout.EAST);
                agregar(panel, fila, 4);
                agregar(panel, campo, 8);
            }

            if (modelo == ModeloInventario.DESCUENTOS) {
                agregar(panel, crearTramos(), 9);
            }
            if (modelo == ModeloInventario.PROBABILISTICO) {
                agregar(panel, texto("Usa el mismo período para μ, σ y L. Valores de Z: 90 % → 1.282 · 95 % → 1.645 · 99 % → 2.326.", 12, SECUNDARIO), 8);
            }

            calcular.addActionListener(e -> calcular());
            agregar(panel, calcular, 7);
            JButton ejemplo = boton("Cargar ejemplo", FONDO_CAMPO, TEXTO, LINEA);
            ejemplo.addActionListener(e -> cargarEjemplo());
            JButton reiniciar = boton("Restablecer", Color.WHITE, TEXTO, LINEA);
            reiniciar.addActionListener(e -> restablecer());
            JPanel filaBotones = new JPanel(new GridLayout(1, 2, 7, 0));
            filaBotones.setOpaque(false);
            filaBotones.add(ejemplo);
            filaBotones.add(reiniciar);
            agregar(panel, filaBotones, 0);

            estado.setBorder(borde(8, 0, 0, 0));
            estado.setVisible(false);
            agregar(panel, estado, 0);
            return panel;
        }

        private JPanel crearTramos() {
            JPanel panel = columna();
            agregar(panel, etiqueta("Precios por tramo", 14, Font.BOLD, TEXTO), 4);
            JPanel tabla = new JPanel(new GridLayout(minimos.length + 1, 3, 5, 4));
            tabla.setOpaque(false);
            tabla.add(etiqueta("Tramo", 12, Font.PLAIN, SECUNDARIO));
            tabla.add(etiqueta("Desde (u.)", 12, Font.PLAIN, SECUNDARIO));
            tabla.add(etiqueta("S/ por u.", 12, Font.PLAIN, SECUNDARIO));
            for (int i = 0; i < minimos.length; i++) {
                tabla.add(etiqueta(Integer.toString(i + 1), 13, Font.BOLD, TEXTO));
                minimos[i] = campoEditable("Cantidad inicial del tramo " + (i + 1));
                precios[i] = campoEditable("Precio del tramo " + (i + 1));
                minimos[i].setColumns(4);
                precios[i].setColumns(4);
                tabla.add(minimos[i]);
                tabla.add(precios[i]);
            }
            minimos[0].setText("1");
            minimos[0].setEditable(false);
            agregar(panel, tabla, 5);
            agregar(panel, texto("Cada tramo termina antes del siguiente. El último queda abierto.", 12, SECUNDARIO), 0);
            return panel;
        }

        private JPanel crearFormulas() {
            JPanel panel = tarjeta(17);
            agregar(panel, etiqueta("Fórmulas", 18, Font.BOLD, TEXTO), 7);
            JTextArea formulas = texto(modelo.formulas, 14, TEXTO);
            formulas.setFont(fuente(14, Font.PLAIN));
            formulas.setMargin(new Insets(1, 0, 1, 0));
            agregar(panel, formulas, 0);
            if (modelo == ModeloInventario.DESCUENTOS) {
                agregar(panel, Box.createVerticalStrut(6), 0);
                agregar(panel, texto("Para cada precio p, se ajusta Q al tramo. Se comparan los enteros vecinos y se elige el menor CT.", 12, SECUNDARIO), 0);
            }
            return panel;
        }

        private JTextField campoEditable(String nombre) {
            JTextField campo = new JTextField(16);
            campo.setFont(fuente(15, Font.PLAIN));
            campo.setBackground(FONDO_CAMPO);
            campo.setForeground(TEXTO);
            campo.setCaretColor(TEXTO);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LINEA), borde(5, 8, 5, 8)));
            campo.getAccessibleContext().setAccessibleName(nombre);
            campo.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { marcarEdicion(); }
                public void removeUpdate(DocumentEvent e) { marcarEdicion(); }
                public void changedUpdate(DocumentEvent e) { marcarEdicion(); }
            });
            return campo;
        }

        private void marcarEdicion() {
            if (!actualizando) {
                mensaje(conResultado ? "Hay cambios pendientes. Pulsa Calcular para actualizar." : "", false);
            }
        }

        void cargarEjemplo() {
            actualizando = true;
            for (int i = 0; i < campos.length; i++) {
                campos[i].setText(modelo.parametros[i].ejemplo);
            }
            for (int i = 0; i < minimos.length; i++) {
                minimos[i].setText(ModeloInventario.MINIMOS_EJEMPLO[i]);
                precios[i].setText(ModeloInventario.PRECIOS_EJEMPLO[i]);
            }
            actualizando = false;
            calcular();
        }

        private void restablecer() {
            actualizando = true;
            for (JTextField campo : campos) {
                campo.setText("");
            }
            for (int i = 0; i < minimos.length; i++) {
                minimos[i].setText(i == 0 ? "1" : "");
                precios[i].setText("");
            }
            actualizando = false;
            mensaje("", false);
            limpiarResultado();
            campos[0].requestFocusInWindow();
        }

        private void calcular() {
            try {
                ModeloInventario.Resultado resultado = modelo.calcular(valores(campos), valores(minimos), valores(precios));
                mostrarResultado(resultado);
                mensaje("", false);
            } catch (IllegalArgumentException ex) {
                limpiarResultado();
                mensaje(ex.getMessage(), true);
            }
        }

        private void mensaje(String mensaje, boolean error) {
            estado.setText(mensaje);
            estado.setForeground(error ? TEXTO_ERROR : SECUNDARIO);
            estado.setVisible(!mensaje.isEmpty());
        }

        private void limpiarResultado() {
            conResultado = false;
            tarjetas.removeAll();
            detalles.removeAll();
            detalles.setVisible(false);
            grafico.limpiar();
            revalidate();
            repaint();
        }

        private void mostrarResultado(ModeloInventario.Resultado resultado) {
            conResultado = true;
            tarjetas.removeAll();
            for (int i = 0; i < resultado.principales.size(); i++) {
                tarjetas.add(tarjetaIndicador(resultado.principales.get(i), i == 0));
            }
            resultado.graficar.accept(grafico);
            detalles.removeAll();
            detalles.setVisible(true);
            agregar(detalles, etiqueta("Interpretación", 18, Font.BOLD, TEXTO), 6);
            agregar(detalles, texto(resultado.interpretacion, 14, SECUNDARIO), 0);
            if (!resultado.adicionales.isEmpty()) {
                agregar(detalles, Box.createVerticalStrut(9), 0);
                for (ModeloInventario.Indicador dato : resultado.adicionales) {
                    JPanel fila = new JPanel(new BorderLayout(6, 0));
                    fila.setOpaque(false);
                    fila.setBorder(borde(4, 0, 3, 0));
                    fila.add(etiqueta(dato.etiqueta, 13, Font.PLAIN, SECUNDARIO), BorderLayout.WEST);
                    fila.add(etiqueta(dato.texto + " " + dato.unidad, 13, Font.BOLD, TEXTO), BorderLayout.EAST);
                    agregar(detalles, fila, 0);
                }
            }
            if (!resultado.alternativas.isEmpty()) {
                agregar(detalles, Box.createVerticalStrut(12), 0);
                agregar(detalles, tablaCostos(resultado.alternativas, resultado.mejorTramo), 0);
            }
            revalidate();
            repaint();
        }

        private JPanel tarjetaIndicador(ModeloInventario.Indicador dato, boolean principal) {
            JPanel panel = tarjeta(13, principal ? NARANJA_CLARO : Color.WHITE,
                    principal ? new Color(247, 214, 187) : LINEA);
            agregar(panel, texto(dato.etiqueta, 13, TEXTO), 4);
            JLabel valor = etiqueta(dato.texto, dato.texto.length() > 10 ? 20 : 25, Font.BOLD, TEXTO);
            agregar(panel, valor, 1);
            agregar(panel, etiqueta(dato.unidad, 12, Font.PLAIN, SECUNDARIO), 0);
            return panel;
        }

        private JPanel tablaCostos(List<CalculosInventario.Alternativa> alternativas, int mejorTramo) {
            String[] columnas = {"Tramo", "Rango (u.)", "S/ por u.", "LEO (u.)", "Lote (u.)", "S/ al año"};
            Object[][] datos = new Object[alternativas.size()][columnas.length];
            for (int i = 0; i < alternativas.size(); i++) {
                CalculosInventario.Alternativa a = alternativas.get(i);
                String rango = ModeloInventario.entero(a.minimo)
                        + (i == alternativas.size() - 1 ? "+" : "–" + ModeloInventario.entero(a.maximo));
                datos[i] = new Object[]{i + 1, rango, ModeloInventario.numero(a.precio),
                        ModeloInventario.numero(a.teorico), ModeloInventario.entero(a.lote), ModeloInventario.numero(a.costo)};
            }
            JTable tabla = new JTable(new DefaultTableModel(datos, columnas) {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            });
            tabla.setFont(fuente(13, Font.PLAIN));
            tabla.setRowHeight(26);
            tabla.setShowVerticalLines(false);
            tabla.setShowHorizontalLines(false);
            tabla.setRowSelectionAllowed(false);
            tabla.getTableHeader().setReorderingAllowed(false);
            tabla.getTableHeader().setResizingAllowed(false);
            tabla.getTableHeader().setPreferredSize(new Dimension(0, 25));
            tabla.getTableHeader().setFont(fuente(12, Font.BOLD));
            tabla.getTableHeader().setBackground(FONDO);
            tabla.getTableHeader().setForeground(TEXTO);
            tabla.getColumnModel().getColumn(0).setPreferredWidth(43);
            tabla.getColumnModel().getColumn(1).setPreferredWidth(100);
            tabla.getColumnModel().getColumn(5).setPreferredWidth(97);
            tabla.getAccessibleContext().setAccessibleName("Costos y lotes por tramo");
            tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionado,
                                                                boolean foco, int fila, int columna) {
                    super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
                    setHorizontalAlignment(columna < 2 ? LEFT : RIGHT);
                    setBorder(borde(0, 5, 0, 6));
                    setFont(fuente(13, fila == mejorTramo ? Font.BOLD : Font.PLAIN));
                    setForeground(TEXTO);
                    setBackground(fila == mejorTramo ? NARANJA_CLARO : (fila % 2 == 0 ? Color.WHITE : FONDO_CAMPO));
                    setToolTipText(String.valueOf(valor));
                    return this;
                }
            });
            JPanel panel = new JPanel(new BorderLayout());
            panel.setOpaque(false);
            panel.add(tabla.getTableHeader(), BorderLayout.NORTH);
            panel.add(tabla, BorderLayout.CENTER);
            return panel;
        }

        private static String[] valores(JTextField[] campos) {
            String[] valores = new String[campos.length];
            for (int i = 0; i < campos.length; i++) {
                valores[i] = campos[i].getText();
            }
            return valores;
        }

        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) { return 22; }
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) { return visible.height - 44; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static JPanel columna() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private static JPanel tarjeta(int margen) {
        return tarjeta(margen, Color.WHITE, LINEA);
    }

    private static JPanel tarjeta(int margen, Color fondo, Color linea) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = suave(graphics);
                g.setColor(fondo);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g.setColor(linea);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(borde(margen, margen, margen, margen));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private static JButton boton(String titulo, Color fondo, Color texto, Color linea) {
        JButton boton = new JButton(titulo) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = suave(graphics);
                g.setColor(getModel().isPressed() || getModel().isRollover() ? fondo.darker() : fondo);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g.setColor(isFocusOwner() ? GraficoInventario.AZUL : linea);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        boton.setFont(fuente(13, Font.BOLD));
        boton.setForeground(texto);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setBorder(borde(10, 10, 10, 10));
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
        return boton;
    }

    private static void agregar(JPanel panel, Component componente, int espacio) {
        if (componente instanceof JComponent) {
            ((JComponent) componente).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        panel.add(componente);
        if (espacio > 0) {
            panel.add(Box.createVerticalStrut(espacio));
        }
    }

    private static JLabel etiqueta(String texto, int tamanio, int estilo, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(tamanio, estilo));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    private static JTextArea texto(String contenido, int tamanio, Color color) {
        JTextArea texto = new JTextArea(contenido);
        texto.setOpaque(false);
        texto.setEditable(false);
        texto.setFocusable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setFont(fuente(tamanio, Font.PLAIN));
        texto.setForeground(color);
        return texto;
    }

    private static Font fuente(int tamanio, int estilo) {
        return new Font(Font.SANS_SERIF, estilo, tamanio);
    }

    private static javax.swing.border.Border borde(int arriba, int izquierda, int abajo, int derecha) {
        return BorderFactory.createEmptyBorder(arriba, izquierda, abajo, derecha);
    }

    private static Graphics2D suave(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }
}
