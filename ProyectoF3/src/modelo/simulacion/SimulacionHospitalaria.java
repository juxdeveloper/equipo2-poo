package modelo.simulacion;

import java.nio.file.Path;
import java.util.*;
import modelo.archivos.Bitacora;
import modelo.excepciones.*;
import modelo.pacientes.Paciente;
import modelo.personal.*;
import modelo.sistema.Sistema;

/** Coordina la simulación concurrente de atención hospitalaria y su bitácora. */
public class SimulacionHospitalaria {
    /** Receptor de eventos, progreso, cierre y errores de la simulación. */
    public interface Observador {
        void alEvento(String linea);
        void alProgreso(int atendidos, int total);
        void alFinalizar();
        void alError(String mensaje);
    }

    private final Sistema sistema;
    private final Bitacora bitacora = new Bitacora();
    private final Random rnd = new Random();
    private final Object lockEstado = new Object();
    private boolean enEjecucion;
    private boolean finalizada;
    private int atendidos;
    private int total;
    private volatile Observador observador;

    /** Crea una simulación vinculada al sistema hospitalario indicado. */
    public SimulacionHospitalaria(Sistema sistema) {
        if (sistema == null) {
            throw new IllegalArgumentException("ERROR : El sistema hospitalario no puede ser nulo.");
        }
        this.sistema = sistema;
    }

    /** Indica si la simulación está actualmente en ejecución. */
    public boolean isEnEjecucion() {
        synchronized (lockEstado) {
            return enEjecucion;
        }
    }

    /** Indica si la última simulación concluyó correctamente. */
    public boolean isFinalizada() {
        synchronized (lockEstado) {
            return finalizada;
        }
    }

    /** Devuelve la bitácora asociada a la simulación. */
    public Bitacora getBitacora() {
        return bitacora;
    }

    /** Inicia la simulación concurrente preparando pacientes reingresables. */
    public void iniciar(Observador obs) throws SimulacionHospitalException {
        List<Paciente> pacientes;
        synchronized (lockEstado) {
            if (enEjecucion) {
                throw new SimulacionHospitalException("ERROR : Ya existe una simulación en ejecución.");
            }
            pacientes = sistema.getPacientes();
            for (Paciente p : pacientes) {
                if (p.getEstado() == Paciente.Estado.EN_ALTA) {
                    p.reingresar();
                }
            }
            enEjecucion = true;
            finalizada = false;
            atendidos = 0;
            total = pacientes.size();
            observador = obs;
            bitacora.iniciar();
        }
        if (obs != null) {
            obs.alProgreso(0, pacientes.size());
        }
        Thread coordinador = new Thread(new Coordinador(pacientes), "Coordinador-Simulacion");
        coordinador.start();
    }

    /** Valida que la simulación haya terminado y guarda el archivo de bitácora. */
    public Path generarBitacora() throws SimulacionHospitalException {
        synchronized (lockEstado) {
            if (enEjecucion || !finalizada) {
                throw new SimulacionHospitalException("ERROR : La simulación debe finalizar antes de generar la bitácora.");
            }
        }
        return bitacora.guardarArchivo(sistema.getPacientes());
    }

    private void registrarEvento(String mensaje) {
        String linea = bitacora.registrar(mensaje);
        Observador actual = observador;
        if (actual != null) {
            actual.alEvento(linea);
        }
    }

    private void notificarError(String mensaje) {
        registrarEvento(mensaje);
        Observador actual = observador;
        if (actual != null) {
            actual.alError(mensaje);
        }
    }

    private void marcarAtendido() {
        int actualAtendidos;
        int actualTotal;
        synchronized (lockEstado) {
            atendidos++;
            actualAtendidos = atendidos;
            actualTotal = total;
        }
        Observador actual = observador;
        if (actual != null) {
            actual.alProgreso(actualAtendidos, actualTotal);
        }
    }

    private Medico elegirMedico(Paciente p) throws AsignacionHospitalException, InterruptedException {
        synchronized (sistema) {
            if (p.getMedico() != null) {
                return p.getMedico();
            }
            boolean compatible = false;
            for (Medico m : sistema.getMedicos()) {
                if (m.getEspecialidad() == p.getEspecialidad()) {
                    compatible = true;
                    break;
                }
            }
            if (!compatible) {
                throw new AsignacionHospitalException("ERROR : No hay médico disponible para la especialidad "
                        + sistema.nombreEspecialidad(p.getEspecialidad()) + ".");
            }
            while (true) {
                Medico mejor = null;
                for (Medico m : sistema.getMedicos()) {
                    if (m.getEspecialidad() == p.getEspecialidad() && m.getNoPacientes() < 10) {
                        if (mejor == null || m.getNoPacientes() < mejor.getNoPacientes()) {
                            mejor = m;
                        }
                    }
                }
                if (mejor != null) {
                    sistema.asignarMedicoValidado(p, mejor);
                    return mejor;
                }
                sistema.wait();
            }
        }
    }

    private boolean hayEnfermeroCompatible(int especialidad) {
        for (Enfermero e : sistema.getEnfermeros()) {
            if (e instanceof EnfermeroEspecialista && e.getEspecialidad() == especialidad) {
                return true;
            }
        }
        return false;
    }

    private EnfermeroEspecialista buscarEnfermeroLibre(int especialidad) {
        EnfermeroEspecialista mejor = null;
        for (Enfermero e : sistema.getEnfermeros()) {
            if (e instanceof EnfermeroEspecialista && e.getEspecialidad() == especialidad && e.getNoPacientes() < 3) {
                EnfermeroEspecialista candidato = (EnfermeroEspecialista) e;
                if (mejor == null || candidato.getNoPacientes() < mejor.getNoPacientes()) {
                    mejor = candidato;
                }
            }
        }
        return mejor;
    }

    /** Orquesta el arranque, supervisión, espera de hilos y cierre de la simulación. */
    private final class Coordinador implements Runnable {
        private final List<Paciente> pacientes;

        private Coordinador(List<Paciente> pacientes) {
            this.pacientes = List.copyOf(pacientes);
        }

        @Override
        public void run() {
            registrarEvento("Inicio de simulación en " + sistema.getNombreHospital()
                    + " | Médicos: " + sistema.getNoMedicos()
                    + " | Enfermeros: " + sistema.getNoEnfermeros()
                    + " | Pacientes: " + pacientes.size());
            for (Medico m : sistema.getMedicos()) {
                registrarEvento("Médico registrado: " + m.getNombre()
                        + " (" + sistema.nombreEspecialidad(m.getEspecialidad()) + ")");
            }
            for (Enfermero e : sistema.getEnfermeros()) {
                if (e instanceof EnfermeroEspecialista) {
                    registrarEvento("Enfermero registrado: " + e.getNombre()
                            + " (" + sistema.nombreEspecialidad(e.getEspecialidad())
                            + ", turno " + e.nombreTurno() + ")");
                }
            }
            for (Paciente p : pacientes) {
                registrarEvento("Paciente en espera: " + p.getNombre()
                        + " (" + sistema.nombreEspecialidad(p.getEspecialidad()) + ")");
            }
            for (Enfermero e : sistema.getEnfermeros()) {
                if (e instanceof JefeEnfermeria) {
                    JefeEnfermeria jefe = (JefeEnfermeria) e;
                    List<Enfermero> equipo = jefe.verEquipo();
                    registrarEvento("Supervisión de " + jefe.getNombre()
                            + " en " + sistema.nombreEspecialidad(jefe.getEspecialidad())
                            + ": " + equipo.size() + " enfermero(s) asignado(s).");
                }
            }

            List<Thread> hilos = new ArrayList<>();
            for (Paciente p : pacientes) {
                Thread t = new Thread(new TareaPaciente(p), "Paciente-" + p.getNombre());
                hilos.add(t);
                t.start();
            }
            for (Thread t : hilos) {
                try {
                    t.join();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    notificarError("ERROR : Coordinador interrumpido esperando a " + t.getName() + ".");
                }
            }

            int totalAtendidos;
            int totalEsperados;
            synchronized (lockEstado) {
                bitacora.finalizar();
                finalizada = true;
                enEjecucion = false;
                totalAtendidos = atendidos;
                totalEsperados = total;
            }
            registrarEvento("Resumen de simulación: " + totalAtendidos + " de " + totalEsperados + " paciente(s) atendido(s).");
            Observador actual = observador;
            if (actual != null) {
                actual.alFinalizar();
            }
        }
    }

    /** Ejecuta el ciclo completo de consulta y tratamiento para un paciente. */
    private final class TareaPaciente implements Runnable {
        private final Paciente p;

        private TareaPaciente(Paciente p) {
            this.p = p;
        }

        @Override
        public void run() {
            Medico m = null;
            try {
                m = elegirMedico(p);
                synchronized (m) {
                    while (m.getEnConsulta() != null) {
                        m.wait();
                    }
                    if (!m.darConsulta(p)) {
                        throw new AsignacionHospitalException("ERROR : No se pudo iniciar la consulta de " + p.getNombre() + ".");
                    }
                    registrarEvento("Consulta iniciada: " + p.getNombre() + " con " + m.getNombre()
                            + " (" + sistema.nombreEspecialidad(p.getEspecialidad()) + ").");
                    Thread.sleep(700 + rnd.nextInt(700));
                    m.finalizarConsulta(p);
                    registrarEvento("Consulta finalizada: " + p.getNombre() + " con " + m.getNombre() + ".");
                }

                if (!p.getRequiereTratamiento()) {
                    p.darAlta();
                    synchronized (sistema) {
                        sistema.notifyAll();
                    }
                    registrarEvento("Alta directa sin tratamiento: " + p.getNombre() + ".");
                    marcarAtendido();
                    return;
                }

                if (p.getNecesitaMedicamento()) {
                    JefeEnfermeria jefe = sistema.buscarJefe(p.getEspecialidad());
                    if (jefe == null || !jefe.autorizarMedicamentos(p)) {
                        throw new AsignacionHospitalException("ERROR : Sin jefe de enfermería para autorizar medicamento de " + p.getNombre() + ".");
                    }
                    registrarEvento("Medicamento autorizado por " + jefe.getNombre() + " para " + p.getNombre() + ".");
                }

                EnfermeroEspecialista enf;
                synchronized (sistema) {
                    if (!hayEnfermeroCompatible(p.getEspecialidad())) {
                        throw new AsignacionHospitalException("ERROR : No hay enfermero especialista para "
                                + sistema.nombreEspecialidad(p.getEspecialidad()) + ".");
                    }
                    while ((enf = buscarEnfermeroLibre(p.getEspecialidad())) == null) {
                        sistema.wait();
                    }
                    sistema.asignarEnfermeroValidado(p, enf);
                }
                registrarEvento("Tratamiento iniciado: " + p.getNombre() + " con " + enf.getNombre()
                        + " (" + enf.nombreTurno() + ").");

                Thread.sleep(900 + rnd.nextInt(900));
                p.darAlta();
                synchronized (sistema) {
                    sistema.notifyAll();
                }
                registrarEvento("Tratamiento finalizado y alta: " + p.getNombre() + " (" + enf.getNombre() + ").");
                marcarAtendido();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                if (m != null && m.getEnConsulta() == p) {
                    m.finalizarConsulta(p);
                }
                if (p.getEstado() == Paciente.Estado.EN_TRATAMIENTO) {
                    p.darAlta();
                    synchronized (sistema) {
                        sistema.notifyAll();
                    }
                }
                notificarError("ERROR : Atención interrumpida para " + p.getNombre() + ".");
            } catch (AsignacionHospitalException ex) {
                notificarError(ex.getMessage());
            }
        }
    }
}
