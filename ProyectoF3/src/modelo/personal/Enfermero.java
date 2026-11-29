package modelo.personal;
import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import modelo.interfaces.AtencionMedica;
import modelo.pacientes.Paciente;
import modelo.sistema.Sistema;
/** Personal de enfermería con turno y hasta tres pacientes. */
public abstract class Enfermero implements AtencionMedica {
    /** Nombre completo del enfermero. */
    private String nombre;
    /** Cédula profesional única del enfermero. */
    private final int cedula;
    /** Turno laboral ({@code false} matutino, {@code true} vespertino). */
    private boolean turno;
    /** Hospital en el que está registrado el enfermero. */
    private Sistema sistema;
    /** Lista de pacientes actualmente asignados en tratamiento (máximo 3). */
    private final List<Paciente> pacientes = new ArrayList<>();
    /**
     * Crea un enfermero con sus datos iniciales.
     *
     * @param nombre nombre completo del enfermero (usa {@code "Enfermero"} si es nulo o en blanco)
     * @param cedula cédula profesional de al menos seis dígitos ({@code >= 100000})
     * @throws IllegalArgumentException si {@code cedula < 100000}
     */
    public Enfermero(String nombre, int cedula) {
        this.nombre = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Enfermero";
        if (cedula < 100000) {
            throw new IllegalArgumentException("ERROR : La cédula debe tener al menos 6 dígitos (>= 100000).");
        }
        this.cedula = cedula;
    }
    /**
     * Obtiene el nombre del enfermero.
     *
     * @return nombre del enfermero
     */
    public String getNombre() { return nombre; }
    /**
     * Actualiza el nombre del enfermero si no es nulo ni está en blanco.
     *
     * @param nombre nuevo nombre del enfermero
     */
    public void setNombre(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            this.nombre = nombre.trim();
        }
    }
    /**
     * Obtiene la cédula profesional del enfermero.
     *
     * @return número de cédula
     */
    public int getCedula() { return cedula; }
    /**
     * Obtiene el indicador booleano del turno laboral.
     *
     * @return {@code false} si es turno matutino; {@code true} si es vespertino
     */
    public boolean getTurno() { return turno; }
    /**
     * Actualiza el turno antes del registro en el sistema.
     *
     * @param turno {@code false} para matutino o {@code true} para vespertino
     */
    public void setTurno(boolean turno) {
        if (sistema == null) {
            this.turno = turno;
        }
    }
    /**
     * Actualiza el turno bajo autorización de un jefe supervisor del área.
     *
     * @param turno {@code false} para matutino o {@code true} para vespertino
     * @param jefe jefe de enfermería que supervisa a este enfermero
     * @return {@code true} si la autorización fue válida y cambió el turno; {@code false} en caso contrario
     */
    public boolean setTurno(boolean turno, JefeEnfermeria jefe) {
        if (jefe == null || !jefe.supervisa(this)) return false;
        this.turno = turno;
        return true;
    }
    /**
     * Obtiene el nombre legible del turno.
     *
     * @return {@code "Vespertino"} o {@code "Matutino"}
     */
    public String nombreTurno() { return turno ? "Vespertino" : "Matutino"; }
    /**
     * Obtiene el número de pacientes asignados actualmente.
     *
     * @return cantidad de pacientes en atención
     */
    public synchronized int getNoPacientes() { return pacientes.size(); }
    /**
     * Obtiene una copia no modificable de los pacientes asignados.
     *
     * @return lista inmutable de pacientes
     */
    public List<Paciente> getPacientes() { return List.copyOf(pacientes); }
    /**
     * Obtiene el sistema hospitalario en el que está registrado.
     *
     * @return instancia de {@code Sistema} o {@code null} si aún no se registra
     */
    public Sistema getSistema() { return sistema; }
    /**
     * Vincula el sistema hospitalario cuando este ya contiene al enfermero.
     *
     * @param sistema sistema hospitalario propietario del registro
     */
    public void setSistema(Sistema sistema) {
        if (sistema != null && sistema.getEnfermeros().contains(this) && (this.sistema == null || this.sistema == sistema)) {
            this.sistema = sistema;
        }
    }
    /**
     * Obtiene el identificador numérico de la especialidad del enfermero.
     *
     * @return identificador de especialidad
     */
    public abstract int getEspecialidad();
    /**
     * Evalúa si el enfermero puede atender al paciente indicado.
     *
     * @param paciente paciente a evaluar
     * @return {@code true} si cumple con las reglas de compatibilidad; {@code false} en caso contrario
     */
    protected abstract boolean puedeAtender(Paciente paciente);
    /**
     * Registra al enfermero en el hospital indicado.
     *
     * @param sistema hospital donde se registrará
     * @return {@code true} si el registro fue exitoso; {@code false} en caso contrario
     */
    public boolean registroEnSistema(Sistema sistema) { return sistema != null && sistema.registroEnfermero(this); }
    /**
     * Pide autorización al supervisor cuando el paciente necesita medicamento controlado.
     *
     * @param paciente paciente que requiere validación
     * @return {@code true} si no requiere autorización o si fue autorizado; {@code false} en caso contrario
     */
    public boolean solicitarAutorizacion(Paciente paciente) {
        if (paciente == null || sistema == null || paciente.getSistema() != sistema
                || paciente.getEspecialidad() != getEspecialidad()) return false;
        if (!paciente.getNecesitaMedicamento() || paciente.getMedicamentoAutorizado()) return true;
        JefeEnfermeria jefe = sistema.buscarJefe(getEspecialidad());
        return jefe != null && jefe.autorizarMedicamentos(paciente);
    }
    /**
     * Inicia el tratamiento de un paciente autorizado si hay cupo disponible.
     *
     * @param paciente paciente en consulta que pasará a tratamiento
     * @return {@code true} si se asignó e inició el tratamiento; {@code false} en caso contrario
     */
    @Override public synchronized boolean darTratamiento(Paciente paciente) {
        if (sistema == null || !sistema.getEnfermeros().contains(this)
                || !puedeAtender(paciente) || pacientes.size() >= 3 || pacientes.contains(paciente)
                || paciente.getEnfermero() != null || paciente.getEstado() != Paciente.Estado.EN_CONSULTA
                || paciente.getMedico() == null || !solicitarAutorizacion(paciente)) return false;
        if (paciente.getMedico().getEnConsulta() == paciente) {
            paciente.getMedico().finalizarConsulta(paciente);
        }
        pacientes.add(paciente);
        paciente.setEnfermero(this);
        paciente.setEstado(Paciente.Estado.EN_TRATAMIENTO);
        paciente.setTratamiento("Tratamiento hospitalario");
        return true;
    }
    /**
     * Libera a un paciente asignado para desocupar un lugar del cupo de tres.
     *
     * @param paciente paciente a retirar de la lista del enfermero
     * @return {@code true} si el paciente estaba asignado y fue liberado; {@code false} en caso contrario
     */
    public synchronized boolean liberarPaciente(Paciente paciente) {
        if (paciente == null || !pacientes.contains(paciente)) return false;
        pacientes.remove(paciente);
        if (paciente.getEnfermero() == this) paciente.setEnfermero(null);
        notifyAll();
        return true;
    }
    /**
     * Traslada un paciente solamente con un supervisor de su área.
     *
     * @param paciente paciente en tratamiento a trasladar
     * @param nuevo enfermero receptor del paciente
     * @param jefe jefe de enfermería que autoriza el traslado
     * @return {@code true} si el traslado fue exitoso; {@code false} en caso contrario
     */
    public synchronized boolean trasladarPaciente(Paciente paciente, Enfermero nuevo, JefeEnfermeria jefe) {
        if (jefe == null || !jefe.supervisa(this) || nuevo == this || !jefe.supervisa(nuevo)
                || !pacientes.contains(paciente) || paciente.getEnfermero() != this
                || paciente.getEstado() != Paciente.Estado.EN_TRATAMIENTO
                || !nuevo.puedeAtender(paciente) || nuevo.getNoPacientes() >= 3) return false;
        pacientes.remove(paciente);
        nuevo.pacientes.add(paciente);
        paciente.setEnfermero(nuevo);
        return true;
    }
    /**
     * Obtiene los pacientes ordenados alfabéticamente de A a Z.
     *
     * @return lista inmutable de pacientes ordenada con criterio {@code es-MX}
     */
    public List<Paciente> getPacientesOrdenados() {
        List<Paciente> lista = new ArrayList<>(pacientes);
        Collator c = Collator.getInstance(Locale.forLanguageTag("es-MX"));
        lista.sort((a, b) -> c.compare(a.getNombre(), b.getNombre()));
        return List.copyOf(lista);
    }
    /** Muestra en salida estándar apellidos, nombres y especialidad de A a Z. */
    public void verListaPacientes() {
        List<Paciente> lista = getPacientesOrdenados();
        if (lista.isEmpty()) {
            System.out.println("INFO : Sin pacientes asignados.");
            return;
        }
        for (Paciente paciente : lista) System.out.println(paciente);
    }
}
