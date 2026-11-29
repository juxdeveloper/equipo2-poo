package controlador;

import java.nio.file.Path;
import javax.swing.SwingUtilities;
import modelo.excepciones.SimulacionHospitalException;
import modelo.simulacion.SimulacionHospitalaria;
import modelo.sistema.Sistema;
import vista.VentanaHospital;

/** Controlador MVC que coordina la vista con el sistema hospitalario y su simulación. */
public class ControladorHospital {
    /** Sistema hospitalario activo administrado por el controlador. */
    private Sistema sistema;
    /** Instancia de simulación concurrente asociada al sistema activo. */
    private SimulacionHospitalaria simulacion;
    /** Ventana gráfica principal que muestra eventos, estado y mensajes. */
    private final VentanaHospital vista;

    /** Inicializa la ventana, precarga una demo aleatoria y enlaza los eventos de control. */
    public ControladorHospital() {
        this.vista = new VentanaHospital();
        cargarNuevaDemo();
        this.vista.onIniciar(e -> iniciarSimulacion());
        this.vista.onGenerarBitacora(e -> generarBitacora());
        this.vista.onNuevaDemo(e -> cargarNuevaDemo());
        this.vista.setVisible(true);
    }

    /** Crea un escenario aleatorio independiente y restablece el estado visual. */
    private void cargarNuevaDemo() {
        sistema = Sistema.cargarDemoAleatoria();
        simulacion = new SimulacionHospitalaria(sistema);
        vista.limpiarLog();
        vista.setHospital(sistema.getNombreHospital(), sistema.getNoPacientes());
        vista.agregarEvento("INFO : Escenario listo (" + sistema.getNombreHospital()
                + ", " + sistema.getNoPacientes() + " pacientes).");
        vista.actualizarEstado("Listo", 0, sistema.getNoPacientes());
        vista.setEstadoControles(true, false, true);
    }

    /** Inicia la simulación concurrente actualizando la vista exclusivamente en el EDT. */
    private void iniciarSimulacion() {
        try {
            int totalPacientes = sistema.getNoPacientes();
            vista.limpiarLog();
            vista.setEstadoControles(false, false, false);
            vista.actualizarEstado("En ejecución...", 0, totalPacientes);
            simulacion.iniciar(new SimulacionHospitalaria.Observador() {
                @Override
                public void alEvento(String linea) {
                    SwingUtilities.invokeLater(() -> vista.agregarEvento(linea));
                }

                @Override
                public void alProgreso(int atendidos, int total) {
                    SwingUtilities.invokeLater(() -> vista.actualizarEstado("En ejecución...", atendidos, total));
                }

                @Override
                public void alFinalizar() {
                    SwingUtilities.invokeLater(() -> {
                        vista.actualizarEstado("Simulación finalizada", totalPacientes, totalPacientes);
                        vista.setEstadoControles(true, true, true);
                    });
                }

                @Override
                public void alError(String msg) {
                    SwingUtilities.invokeLater(() -> vista.mostrarError(msg));
                }
            });
        } catch (SimulacionHospitalException ex) {
            vista.mostrarError(ex.getMessage());
            vista.setEstadoControles(true, simulacion.isFinalizada(), true);
        }
    }

    /** Exporta la bitácora de la última simulación finalizada. */
    private void generarBitacora() {
        try {
            Path archivo = simulacion.generarBitacora();
            vista.mostrarInfo("INFO : Bitácora generada en:\n" + archivo.toAbsolutePath());
        } catch (SimulacionHospitalException ex) {
            vista.mostrarError(ex.getMessage());
        }
    }
}
