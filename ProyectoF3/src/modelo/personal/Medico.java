package modelo.personal;
import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import modelo.interfaces.AtencionMedica;
import modelo.pacientes.Paciente;
import modelo.pacientes.PacienteEspecialidad;
import modelo.pacientes.PacienteGeneral;
import modelo.sistema.Sistema;

/** Médico con hasta diez pacientes y una sola consulta activa. */
public abstract class Medico implements AtencionMedica {
    /** Nombre completo del médico. */
    private String nombre;
    /** Cédula profesional única del médico. */
    private final int cedula;
    /** Hospital en el que está registrado el médico. */
    private Sistema sistema;
    /** Paciente que se encuentra actualmente en consulta con este médico. */
    private Paciente enConsulta;
    /** Lista de pacientes asignados al médico (máximo 10). */
    private final List<Paciente> pacientes = new ArrayList<>();
    /**
     * Crea un médico con sus datos iniciales.
     *
     * @param nombre nombre completo del médico (usa {@code "Médico"} si es nulo o en blanco)
     * @param cedula cédula profesional de al menos seis dígitos ({@code >= 100000})
     * @throws IllegalArgumentException si {@code cedula < 100000}
     */
    public Medico(String nombre, int cedula) {
        this.nombre = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Médico";
        if (cedula < 100000) {
            throw new IllegalArgumentException("ERROR : La cédula debe tener al menos 6 dígitos (>= 100000).");
        }
        this.cedula = cedula;
    }

    /**
     * Obtiene el nombre del médico.
     *
     * @return nombre del médico
     */
    public String getNombre() { return nombre; }
    /**
     * Actualiza el nombre del médico si no es nulo ni está en blanco.
     *
     * @param nombre nuevo nombre del médico
     */
    public void setNombre(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            this.nombre = nombre.trim();
        }
    }
    /**
     * Obtiene la cédula profesional del médico.
     *
     * @return número de cédula
     */
    public int getCedula() { return cedula; }
    /**
     * Obtiene el número de pacientes asignados actualmente.
     *
     * @return cantidad de pacientes asignados
     */
    public synchronized int getNoPacientes() { return pacientes.size(); }
    /**
     * Obtiene una copia no modificable de los pacientes asignados.
     *
     * @return lista inmutable de pacientes
     */
    public List<Paciente> getPacientes() { return List.copyOf(pacientes); }
    /**
     * Obtiene el paciente en la posición indicada dentro de la lista del médico.
     *
     * @param i índice basado en cero del paciente
     * @return paciente en el índice {@code i}
     * @throws IllegalArgumentException si {@code i} está fuera del rango válido
     */
    public Paciente getPaciente(int i) {
        if (i < 0 || i >= pacientes.size()) {
            throw new IllegalArgumentException("ERROR : Índice fuera de rango: " + i);
        }
        return pacientes.get(i);
    }
    /**
     * Obtiene el sistema hospitalario en el que está registrado.
     *
     * @return instancia de {@code Sistema} o {@code null} si aún no se registra
     */
    public Sistema getSistema() { return sistema; }
    /**
     * Vincula el sistema hospitalario cuando este ya contiene al médico.
     *
     * @param sistema sistema hospitalario propietario del registro
     */
    public void setSistema(Sistema sistema) {
        if (sistema != null && sistema.getMedicos().contains(this) && (this.sistema == null || this.sistema == sistema)) {
            this.sistema = sistema;
        }
    }    

    /**
     * Obtiene el paciente que está en consulta.
     *
     * @return paciente actualmente en consulta o {@code null} si no hay consulta activa
     */
    public synchronized Paciente getEnConsulta() { return enConsulta; }
    /**
     * Obtiene el identificador numérico de la especialidad del médico.
     *
     * @return identificador de especialidad
     */
    public abstract int getEspecialidad();
    /**
     * Registra al médico en el hospital indicado.
     *
     * @param sistema hospital donde se registrará
     * @return {@code true} si el registro fue exitoso; {@code false} en caso contrario
     */
    public boolean registroEnSistema(Sistema sistema) { return sistema != null && sistema.registroMedico(this); }
    /**
     * Agrega un paciente compatible sin superar el cupo de diez.
     *
     * @param paciente paciente a asignar al médico
     * @return {@code true} si fue agregado y vinculado; {@code false} en caso contrario
     */
    public synchronized boolean addPaciente(Paciente paciente) {
        if (paciente == null || sistema == null || paciente.getSistema() != sistema
                || paciente.getEspecialidad() != getEspecialidad() || pacientes.size() >= 10
                || paciente.getMedico() != null || pacientes.contains(paciente)) return false;
        boolean tipoCompatible = (this instanceof MedicoGeneral) ? (paciente instanceof PacienteGeneral)
                : !(this instanceof MedicoEspecialista) || (paciente instanceof PacienteEspecialidad);
        if (!tipoCompatible) return false;
        pacientes.add(paciente);
        paciente.setMedico(this);
        return true;
    }

    /**
     * Comprueba si el paciente está en la lista del médico.
     *
     * @param paciente paciente a consultar
     * @return {@code true} si está asignado a este médico; {@code false} en caso contrario
     */
    public boolean tienePaciente(Paciente paciente) { return pacientes.contains(paciente); }
    /**
     * Busca un paciente compatible en espera dentro del hospital.
     *
     * @return paciente asignado o {@code null} si no hay ninguno disponible
     */
    protected abstract Paciente solicitarPaciente();
    /**
     * Solicita un paciente en espera de la misma especialidad.
     *
     * @return {@code true} si se logró asignar un paciente disponible; {@code false} en caso contrario
     */
    public boolean solicitarPacienteDisponible() { return solicitarPaciente() != null; }
    /**
     * Inicia una consulta cuando el médico y el paciente están disponibles.
     *
     * @param paciente paciente asignado que iniciará consulta
     * @return {@code true} si la consulta inició; {@code false} en caso contrario
     */
    public synchronized boolean darConsulta(Paciente paciente) {
        if (!pacientes.contains(paciente) || enConsulta != null || paciente.getEstado() != Paciente.Estado.EN_ESPERA) return false;
        enConsulta = paciente;
        paciente.setEstado(Paciente.Estado.EN_CONSULTA);
        return true;
    }
    /**
     * Finaliza la consulta activa del paciente y notifica a hilos en espera.
     *
     * @param paciente paciente cuya consulta concluye
     * @return {@code true} si {@code paciente} estaba en consulta y fue liberado; {@code false} en caso contrario
     */
    public synchronized boolean finalizarConsulta(Paciente paciente) {
        if (paciente == null || enConsulta != paciente) return false;
        enConsulta = null;
        notifyAll();
        return true;
    }
    /**
     * Solicita al sistema asignar tratamiento al paciente que está en consulta con este médico.
     *
     * @param paciente paciente actualmente en consulta
     * @return {@code true} si el tratamiento fue asignado y concluyó la consulta; {@code false} en caso contrario
     */
    @Override public synchronized boolean darTratamiento(Paciente paciente) {
        if (paciente == null || sistema == null || enConsulta != paciente || !sistema.asignarPaciente(paciente)) return false;
        enConsulta = null;
        return true;
    }
    /**
     * Remueve a un paciente de la lista del médico para liberar su cupo de 10.
     *
     * @param paciente paciente a remover de la lista
     * @return {@code true} si fue removido; {@code false} en caso contrario
     */
    public synchronized boolean liberarPaciente(Paciente paciente) {
        if (paciente == null || enConsulta == paciente || !pacientes.contains(paciente)) return false;
        return pacientes.remove(paciente);
    }
    /**
     * Obtiene los pacientes ordenados alfabéticamente de A a Z.
     *
     * @return lista inmutable ordenada con criterio {@code es-MX}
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
