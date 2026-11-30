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
        /**
         * Notifica un nuevo acontecimiento formateado de la simulación.
         *
         * @param linea línea de evento con marca de tiempo
         */
        void alEvento(String linea);
        /**
         * Notifica el avance de pacientes que ya concluyeron su atención.
         *
         * @param atendidos cantidad de pacientes finalizados
         * @param total cantidad total de pacientes en la simulación
         */
        void alProgreso(int atendidos, int total);
        /** Notifica la conclusión completa de la simulación. */
        void alFinalizar();
        /**
         * Notifica un error ocurrido durante la simulación concurrente.
         *
         * @param mensaje descripción del error detectado
         */
        void alError(String mensaje);
    }

    /** Sistema hospitalario sobre el cual se ejecuta la simulación. */
    private final Sistema sistema;
    /** Bitácora donde se registran los acontecimientos y se exporta el archivo de texto. */
    private final Bitacora bitacora = new Bitacora();
    /** Generador aleatorio para simular duraciones de consultas y tratamientos. */
    private final Random rnd = new Random();
    /** Monitor de sincronización para proteger las banderas y contadores de estado. */
    private final Object lockEstado = new Object();
    /** Indica si hay una simulación actualmente en curso. */
    private boolean enEjecucion;
    /** Indica si la última simulación terminó correctamente. */
    private boolean finalizada;
    /** Número de pacientes que han concluido su proceso de atención. */
    private int atendidos;
    /** Número total de pacientes considerados en la simulación activa. */
    private int total;
    /** Observador suscrito para recibir eventos y actualizaciones de progreso. */
    private volatile Observador observador;

    /**
     * Crea una simulación vinculada al sistema hospitalario indicado.
     *
     * @param sistema instancia de {@code Sistema} a simular
     * @throws IllegalArgumentException si {@code sistema} es {@code null}
     */
    public SimulacionHospitalaria(Sistema sistema) {
        if (sistema == null) {
            throw new IllegalArgumentException("ERROR : El sistema hospitalario no puede ser nulo.");
        }
        this.sistema = sistema;
    }

    /**
     * Indica si la simulación está actualmente en ejecución.
     *
     * @return {@code true} si está en ejecución; {@code false} en caso contrario
     */
    public boolean isEnEjecucion() {
        synchronized (lockEstado) {
            return enEjecucion;
        }
    }

    /**
     * Indica si la última simulación concluyó correctamente.
     *
     * @return {@code true} si ya finalizó; {@code false} en caso contrario
     */
    public boolean isFinalizada() {
        synchronized (lockEstado) {
            return finalizada;
        }
    }

    /**
     * Devuelve la bitácora asociada a la simulación.
     *
     * @return instancia de {@code Bitacora} de esta simulación
     */
    public Bitacora getBitacora() {
        return bitacora;
    }

    /**
     * Inicia la simulación concurrente preparando pacientes reingresables.
     *
     * @param obs observador que recibirá notificaciones de progreso y eventos, o {@code null}
     * @throws SimulacionHospitalException si ya existe una simulación en ejecución
     */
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

    /**
     * Valida que la simulación haya terminado y guarda el archivo de bitácora.
     *
     * @return ruta {@code Path} del archivo generado
     * @throws SimulacionHospitalException si la simulación sigue activa, no ha finalizado o falla la escritura
     */
    public Path generarBitacora() throws SimulacionHospitalException {
        synchronized (lockEstado) {
            if (enEjecucion || !finalizada) {
                throw new SimulacionHospitalException("ERROR : La simulación debe finalizar antes de generar la bitácora.");
            }
        }
        return bitacora.guardarArchivo(sistema.getPacientes());
    }

    /**
     * Registra un acontecimiento en la bitácora y lo reenvía al observador si existe.
     *
     * @param mensaje descripción del acontecimiento
     */
    private void registrarEvento(String mensaje) {
        String linea = bitacora.registrar(mensaje);
        Observador actual = observador;
        if (actual != null) {
            actual.alEvento(linea);
        }
    }

    /**
     * Registra un mensaje de error en bitácora y lo notifica al observador.
     *
     * @param mensaje descripción del error ocurrido
     */
    private void notificarError(String mensaje) {
        registrarEvento(mensaje);
        Observador actual = observador;
        if (actual != null) {
            actual.alError(mensaje);
        }
    }

    /** Incrementa de forma sincronizada el conteo de pacientes atendidos y notifica el avance. */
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

    /**
     * Selecciona y asigna un médico compatible con cupo disponible, esperando si todos están llenos.
     *
     * @param p paciente que requiere consulta médica
     * @return médico asignado al paciente
     * @throws AsignacionHospitalException si no existe ningún médico de la especialidad requerida
     * @throws InterruptedException si el hilo es interrumpido mientras espera cupo disponible
     */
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

    /**
     * Verifica si existe al menos un enfermero especialista registrado para la especialidad dada.
     *
     * @param especialidad identificador de especialidad requerido
     * @return {@code true} si existe al menos un enfermero compatible; {@code false} en caso contrario
     */
    private boolean hayEnfermeroCompatible(int especialidad) {
        for (Enfermero e : sistema.getEnfermeros()) {
            if (e instanceof EnfermeroEspecialista && e.getEspecialidad() == especialidad) {
                return true;
            }
        }
        return false;
    }

    /**
     * Busca el enfermero especialista de menor carga con cupo menor a tres pacientes.
     *
     * @param especialidad identificador de especialidad requerido
     * @return enfermero especialista disponible o {@code null} si todos están ocupados
     */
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

    /**
     * Ejecuta entre una y dos validaciones deliberadamente inválidas al azar durante la corrida
     * para evidenciar el manejo real de excepciones personalizadas en la bitácora sin detener la simulación.
     *
     * @param pacientes lista de pacientes participantes en la simulación actual
     */
    private void demostrarExcepcionesAleatorias(List<Paciente> pacientes) {
        int cantidad = 1 + rnd.nextInt(2);
        List<Integer> triggers = new ArrayList<>(Arrays.asList(0, 1, 2));
        Collections.shuffle(triggers, rnd);
        int mostradas = 0;
        for (int trigger : triggers) {
            if (mostradas >= cantidad) {
                break;
            }
            try {
                if (trigger == 0) {
                    Paciente elegido = null;
                    Medico incompatible = null;
                    for (Paciente p : pacientes) {
                        for (Medico m : sistema.getMedicos()) {
                            if (m.getEspecialidad() != p.getEspecialidad()) {
                                elegido = p;
                                incompatible = m;
                                break;
                            }
                        }
                        if (elegido != null) {
                            break;
                        }
                    }
                    if (elegido != null) {
                        sistema.asignarMedicoValidado(elegido, incompatible);
                    }
                } else if (trigger == 1) {
                    Paciente elegido = pacientes.isEmpty() ? null : pacientes.get(rnd.nextInt(pacientes.size()));
                    Enfermero jefe = null;
                    for (Enfermero e : sistema.getEnfermeros()) {
                        if (e instanceof JefeEnfermeria) {
                            jefe = e;
                            break;
                        }
                    }
                    if (elegido != null && jefe != null) {
                        sistema.asignarEnfermeroValidado(elegido, jefe);
                    }
                } else {
                    generarBitacora();
                }
            } catch (AsignacionHospitalException | SimulacionHospitalException ex) {
                registrarEvento("EXCEPCIÓN (" + ex.getClass().getSimpleName() + "): " + ex.getMessage());
                mostradas++;
            }
        }
    }

    /** Orquesta el arranque, supervisión, espera de hilos y cierre de la simulación. */
    private final class Coordinador implements Runnable {
        /** Instantánea de pacientes que participarán en la corrida actual. */
        private final List<Paciente> pacientes;

        /**
         * Crea el coordinador con la lista de pacientes a simular.
         *
         * @param pacientes lista de pacientes registrados al iniciar
         */
        private Coordinador(List<Paciente> pacientes) {
            this.pacientes = List.copyOf(pacientes);
        }

        /** Ejecuta la apertura, lanza los hilos de paciente, espera su término y cierra la bitácora. */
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
            demostrarExcepcionesAleatorias(pacientes);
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
        /** Paciente atendido durante la ejecución de este hilo. */
        private final Paciente p;

        /**
         * Crea la tarea concurrente asociada al paciente indicado.
         *
         * @param p paciente a atender en consulta y, si aplica, en tratamiento
         */
        private TareaPaciente(Paciente p) {
            this.p = p;
        }

        /** Ejecuta la consulta médica, la autorización de medicamento, el tratamiento y el alta del paciente. */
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
