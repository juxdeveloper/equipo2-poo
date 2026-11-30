package vista;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.Border;

/** Ventana principal Swing para visualizar la simulación hospitalaria. */
public final class VentanaHospital extends JFrame {
    /** Identificador de versión para la serialización de {@code VentanaHospital}. */
    private static final long serialVersionUID = 1L;
    /** Colores de la paleta visual aplicada a la ventana y sus controles. */
    private static final Color AZUL = c("#2563EB"), BORDE = c("#CBD5E1"), NEUTRO_BG = c("#E2E8F0"), NEUTRO_FG = c("#64748B");
    /** Tipografía base de 12 puntos utilizada en etiquetas y controles. */
    private static final Font SANS_12 = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    /** Opción de menú para precargar un nuevo escenario aleatorio de demostración. */
    private final JMenuItem itemNuevaDemo = new JMenuItem("Precargar nueva demo aleatoria");
    /** Etiqueta de cabecera con el nombre del hospital y total de pacientes. */
    private final JLabel lblHospital = etiqueta("Hospital · 0 pacientes", SANS_12.deriveFont(Font.BOLD), NEUTRO_BG);
    /** Botón para iniciar la simulación concurrente. */
    private final JButton btnIniciar = crearBoton("Iniciar simulación");
    /** Botón para generar el archivo de bitácora al concluir la simulación. */
    private final JButton btnBitacora = crearBoton("Generar bitácora");
    /** Área de texto de solo lectura para mostrar los acontecimientos cronológicos. */
    private final JTextArea txtBitacora = new JTextArea();
    /** Etiqueta de pie de ventana que muestra el estado actual de la simulación. */
    private final JLabel lblEstado = etiqueta("Listo", SANS_12, c("#334155"));
    /** Barra de progreso del porcentaje de pacientes atendidos. */
    private final JProgressBar barraProgreso = new JProgressBar(0, 100);
    /** Etiqueta con el conteo numérico de pacientes atendidos sobre el total. */
    private final JLabel lblConteo = etiqueta("0/0 pacientes", SANS_12.deriveFont(Font.BOLD), c("#334155"));

    /** Construye y organiza los componentes gráficos de la ventana. */
    public VentanaHospital() {
        super("Simulador de Sistema Hospitalario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 600);
        setMinimumSize(new Dimension(700, 480));
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        menuBar.setOpaque(true);
        menuBar.setBackground(Color.WHITE);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, NEUTRO_BG));
        JMenu menuDemo = new JMenu("Demo");
        menuDemo.add(itemNuevaDemo);
        menuBar.add(menuDemo);
        setJMenuBar(menuBar);

        lblHospital.setOpaque(true);
        lblHospital.setBackground(c("#1E293B"));
        lblHospital.setBorder(borde(BorderFactory.createLineBorder(c("#334155")), 6, 12));
        txtBitacora.setEditable(false);
        txtBitacora.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtBitacora.setBackground(Color.WHITE);
        txtBitacora.setForeground(c("#0F172A"));
        txtBitacora.setMargin(new Insets(12, 14, 12, 14));
        txtBitacora.setLineWrap(true);
        txtBitacora.setWrapStyleWord(true);
        barraProgreso.setStringPainted(true);
        barraProgreso.setBackground(NEUTRO_BG);
        barraProgreso.setForeground(AZUL);
        barraProgreso.setBorder(BorderFactory.createLineBorder(BORDE));
        barraProgreso.setPreferredSize(new Dimension(220, 20));
        construirInterfaz();
        setEstadoControles(true, false, true);
    }

    /** Distribuye cabecera, barra de acciones, bitácora y barra de estado en la ventana. */
    private void construirInterfaz() {
        JPanel titulos = panel(new BorderLayout(0, 4), null, null);
        titulos.setOpaque(false);
        titulos.add(etiqueta("Sistema Hospitalario", new Font(Font.SANS_SERIF, Font.BOLD, 20), Color.WHITE), BorderLayout.NORTH);
        titulos.add(etiqueta("Simulación concurrente de consultas, tratamientos y bitácora", new Font(Font.SANS_SERIF, Font.PLAIN, 13), c("#94A3B8")), BorderLayout.SOUTH);

        JPanel badgeBox = panel(new FlowLayout(FlowLayout.RIGHT, 0, 8), null, null);
        badgeBox.setOpaque(false);
        badgeBox.add(lblHospital);

        JPanel cabecera = panel(new BorderLayout(16, 0), c("#0F172A"), borde(BorderFactory.createMatteBorder(0, 0, 3, 0, AZUL), 14, 20));
        cabecera.add(titulos, BorderLayout.CENTER);
        cabecera.add(badgeBox, BorderLayout.EAST);

        JPanel acciones = panel(new FlowLayout(FlowLayout.LEFT, 10, 10), Color.WHITE, borde(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE), 2, 10));
        acciones.add(btnIniciar);
        acciones.add(btnBitacora);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(cabecera, BorderLayout.NORTH);
        norte.add(acciones, BorderLayout.SOUTH);

        JLabel tituloTarjeta = etiqueta("Registro cronológico de acontecimientos", new Font(Font.SANS_SERIF, Font.BOLD, 11), c("#475569"));
        tituloTarjeta.setOpaque(true);
        tituloTarjeta.setBackground(c("#F8FAFC"));
        tituloTarjeta.setBorder(borde(BorderFactory.createMatteBorder(0, 0, 1, 0, NEUTRO_BG), 7, 12));

        JScrollPane scroll = new JScrollPane(txtBitacora);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel tarjeta = panel(new BorderLayout(), Color.WHITE, BorderFactory.createLineBorder(BORDE));
        tarjeta.add(tituloTarjeta, BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);

        JPanel centro = panel(new BorderLayout(), c("#F1F5F9"), BorderFactory.createEmptyBorder(14, 18, 14, 18));
        centro.add(tarjeta, BorderLayout.CENTER);

        JPanel pie = panel(new BorderLayout(14, 0), Color.WHITE, borde(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE), 10, 18));
        pie.add(lblEstado, BorderLayout.WEST);
        pie.add(barraProgreso, BorderLayout.CENTER);
        pie.add(lblConteo, BorderLayout.EAST);

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
    }

    /**
     * Convierte un código hexadecimal de color en un objeto {@code Color}.
     *
     * @param hex representación hexadecimal del color (por ejemplo {@code "#2563EB"})
     * @return instancia de {@code Color} equivalente
     */
    private static Color c(String hex) { return Color.decode(hex); }
    /**
     * Combina un borde exterior con un margen interno vertical y horizontal.
     *
     * @param ext borde exterior
     * @param v relleno vertical en píxeles
     * @param h relleno horizontal en píxeles
     * @return borde compuesto resultante
     */
    private static Border borde(Border ext, int v, int h) { return BorderFactory.createCompoundBorder(ext, BorderFactory.createEmptyBorder(v, h, v, h)); }
    /**
     * Crea un {@code JPanel} con administrador de diseño, color de fondo y borde opcionales.
     *
     * @param l administrador de diseño a asignar
     * @param bg color de fondo o {@code null} para conservar el predeterminado
     * @param b borde a aplicar o {@code null} si no se requiere
     * @return panel configurado
     */
    private static JPanel panel(LayoutManager l, Color bg, Border b) { JPanel p = new JPanel(l); if (bg != null) p.setBackground(bg); if (b != null) p.setBorder(b); return p; }
    /**
     * Crea un {@code JLabel} con texto, fuente y color de primer plano.
     *
     * @param t texto de la etiqueta
     * @param f fuente tipográfica
     * @param fg color de texto
     * @return etiqueta configurada
     */
    private static JLabel etiqueta(String t, Font f, Color fg) { JLabel l = new JLabel(t); l.setFont(f); l.setForeground(fg); return l; }

    /**
     * Crea un {@code JButton} con estilo tipográfico y cursor de mano.
     *
     * @param texto etiqueta visible del botón
     * @return botón configurado
     */
    private static JButton crearBoton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Aplica colores de fondo, texto y borde a un botón dado.
     *
     * @param b botón a estilizar
     * @param bg color de fondo
     * @param fg color de texto
     * @param linea color de la línea del borde
     */
    private static void estilizarBoton(JButton b, Color bg, Color fg, Color linea) {
        b.setBackground(bg);
        b.setForeground(fg);
        b.setBorder(borde(BorderFactory.createLineBorder(linea), 7, 14));
    }

    /**
     * Registra el oyente para el botón de inicio de simulación.
     *
     * @param l oyente de acción a asociar a {@code btnIniciar}
     */
    public void onIniciar(ActionListener l) { btnIniciar.addActionListener(l); }
    /**
     * Registra el oyente para el botón de generación de bitácora.
     *
     * @param l oyente de acción a asociar a {@code btnBitacora}
     */
    public void onGenerarBitacora(ActionListener l) { btnBitacora.addActionListener(l); }
    /**
     * Registra el oyente para la opción de menú de nueva demo aleatoria.
     *
     * @param l oyente de acción a asociar a {@code itemNuevaDemo}
     */
    public void onNuevaDemo(ActionListener l) { itemNuevaDemo.addActionListener(l); }

    /**
     * Actualiza el badge de hospital y cantidad de pacientes en la cabecera.
     *
     * @param nombre nombre del hospital activo
     * @param pacientes número total de pacientes registrados
     */
    public void setHospital(String nombre, int pacientes) {
        lblHospital.setText((nombre != null && !nombre.isBlank() ? nombre : "Hospital") + " · " + Math.max(0, pacientes) + " pacientes");
    }

    /**
     * Habilita y aplica los estilos activo/inactivo a los controles de acción.
     *
     * @param iniciarOn {@code true} para habilitar el botón de inicio
     * @param bitacoraOn {@code true} para habilitar el botón de generación de bitácora
     * @param demoOn {@code true} para habilitar la opción de menú de nueva demo
     */
    public void setEstadoControles(boolean iniciarOn, boolean bitacoraOn, boolean demoOn) {
        btnIniciar.setEnabled(iniciarOn);
        estilizarBoton(btnIniciar, iniciarOn ? AZUL : NEUTRO_BG, iniciarOn ? Color.WHITE : NEUTRO_FG, iniciarOn ? c("#1D4ED8") : BORDE);
        btnBitacora.setEnabled(bitacoraOn);
        estilizarBoton(btnBitacora, bitacoraOn ? c("#DCFCE7") : NEUTRO_BG, bitacoraOn ? c("#166534") : NEUTRO_FG, bitacoraOn ? c("#86EFAC") : BORDE);
        itemNuevaDemo.setEnabled(demoOn);
    }

    /** Limpia todo el texto mostrado en el registro cronológico. */
    public void limpiarLog() { txtBitacora.setText(""); }

    /**
     * Agrega una línea al registro cronológico y desplaza el cursor al final.
     *
     * @param evento línea de acontecimiento a añadir
     */
    public void agregarEvento(String evento) {
        if (evento != null) {
            txtBitacora.append(evento + "\n");
            txtBitacora.setCaretPosition(txtBitacora.getDocument().getLength());
        }
    }

    /**
     * Actualiza el texto de estado, la barra de progreso y el conteo de pacientes.
     *
     * @param estado texto descriptivo del estado actual
     * @param completados número de pacientes que concluyeron atención
     * @param total número total de pacientes de la simulación
     */
    public void actualizarEstado(String estado, int completados, int total) {
        lblEstado.setText(estado != null ? estado : "");
        int segurosTotal = Math.max(0, total), segurosComp = Math.max(0, completados);
        barraProgreso.setValue(segurosTotal > 0 ? Math.min(100, (segurosComp * 100) / segurosTotal) : 0);
        lblConteo.setText(segurosComp + "/" + segurosTotal + " pacientes");
    }

    /**
     * Muestra un cuadro de diálogo informativo al usuario.
     *
     * @param msg mensaje informativo a presentar
     */
    public void mostrarInfo(String msg) { JOptionPane.showMessageDialog(this, msg, "Información", JOptionPane.INFORMATION_MESSAGE); }
    /**
     * Muestra un cuadro de diálogo de error al usuario.
     *
     * @param msg mensaje de error a presentar
     */
    public void mostrarError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}
