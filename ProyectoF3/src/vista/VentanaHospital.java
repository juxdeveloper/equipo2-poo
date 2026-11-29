package vista;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.Border;

/** Ventana principal Swing para visualizar la simulación hospitalaria. */
public final class VentanaHospital extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color AZUL = c("#2563EB"), BORDE = c("#CBD5E1"), NEUTRO_BG = c("#E2E8F0"), NEUTRO_FG = c("#64748B");
    private static final Font SANS_12 = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private final JMenuItem itemNuevaDemo = new JMenuItem("Precargar nueva demo aleatoria");
    private final JLabel lblHospital = etiqueta("Hospital · 0 pacientes", SANS_12.deriveFont(Font.BOLD), NEUTRO_BG);
    private final JButton btnIniciar = crearBoton("Iniciar simulación");
    private final JButton btnBitacora = crearBoton("Generar bitácora");
    private final JTextArea txtBitacora = new JTextArea();
    private final JLabel lblEstado = etiqueta("Listo", SANS_12, c("#334155"));
    private final JProgressBar barraProgreso = new JProgressBar(0, 100);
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

    private void construirInterfaz() {
        JPanel titulos = panel(new GridLayout(2, 1, 0, 4), null, null);
        titulos.setOpaque(false);
        titulos.add(etiqueta("Sistema Hospitalario", new Font(Font.SANS_SERIF, Font.BOLD, 20), Color.WHITE));
        titulos.add(etiqueta("Simulación concurrente de consultas, tratamientos y bitácora", new Font(Font.SANS_SERIF, Font.PLAIN, 13), c("#94A3B8")));

        JPanel badgeBox = panel(new GridBagLayout(), null, null);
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

    private static Color c(String hex) { return Color.decode(hex); }
    private static Border borde(Border ext, int v, int h) { return BorderFactory.createCompoundBorder(ext, BorderFactory.createEmptyBorder(v, h, v, h)); }
    private static JPanel panel(LayoutManager l, Color bg, Border b) { JPanel p = new JPanel(l); if (bg != null) p.setBackground(bg); if (b != null) p.setBorder(b); return p; }
    private static JLabel etiqueta(String t, Font f, Color fg) { JLabel l = new JLabel(t); l.setFont(f); l.setForeground(fg); return l; }

    private static JButton crearBoton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static void estilizarBoton(JButton b, Color bg, Color fg, Color linea) {
        b.setBackground(bg);
        b.setForeground(fg);
        b.setBorder(borde(BorderFactory.createLineBorder(linea), 7, 14));
    }

    public void onIniciar(ActionListener l) { btnIniciar.addActionListener(l); }
    public void onGenerarBitacora(ActionListener l) { btnBitacora.addActionListener(l); }
    public void onNuevaDemo(ActionListener l) { itemNuevaDemo.addActionListener(l); }

    /** Actualiza el badge de hospital y cantidad de pacientes en la cabecera. */
    public void setHospital(String nombre, int pacientes) {
        lblHospital.setText((nombre != null && !nombre.isBlank() ? nombre : "Hospital") + " · " + Math.max(0, pacientes) + " pacientes");
    }

    /** Habilita y aplica los estilos activo/inactivo a los controles de acción. */
    public void setEstadoControles(boolean iniciarOn, boolean bitacoraOn, boolean demoOn) {
        btnIniciar.setEnabled(iniciarOn);
        estilizarBoton(btnIniciar, iniciarOn ? AZUL : NEUTRO_BG, iniciarOn ? Color.WHITE : NEUTRO_FG, iniciarOn ? c("#1D4ED8") : BORDE);
        btnBitacora.setEnabled(bitacoraOn);
        estilizarBoton(btnBitacora, bitacoraOn ? c("#DCFCE7") : NEUTRO_BG, bitacoraOn ? c("#166534") : NEUTRO_FG, bitacoraOn ? c("#86EFAC") : BORDE);
        itemNuevaDemo.setEnabled(demoOn);
    }

    public void limpiarLog() { txtBitacora.setText(""); }

    /** Agrega una línea al registro cronológico y desplaza el cursor al final. */
    public void agregarEvento(String evento) {
        if (evento != null) {
            txtBitacora.append(evento + "\n");
            txtBitacora.setCaretPosition(txtBitacora.getDocument().getLength());
        }
    }

    /** Actualiza el texto de estado, la barra de progreso y el conteo de pacientes. */
    public void actualizarEstado(String estado, int completados, int total) {
        lblEstado.setText(estado != null ? estado : "");
        int segurosTotal = Math.max(0, total), segurosComp = Math.max(0, completados);
        barraProgreso.setValue(segurosTotal > 0 ? Math.min(100, (segurosComp * 100) / segurosTotal) : 0);
        lblConteo.setText(segurosComp + "/" + segurosTotal + " pacientes");
    }

    public void mostrarInfo(String msg) { JOptionPane.showMessageDialog(this, msg, "Información", JOptionPane.INFORMATION_MESSAGE); }
    public void mostrarError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}
