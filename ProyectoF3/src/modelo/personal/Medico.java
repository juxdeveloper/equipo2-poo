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
    private String nombre;
    private final int cedula;
    private Sistema sistema;
    private Paciente enConsulta;
    private final List<Paciente> pacientes = new ArrayList<>();
    /** Crea un médico con sus datos iniciales. */
    public Medico(String nombre, int cedula) {
        this.nombre = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Médico";
        if (cedula < 100000) {
            throw new IllegalArgumentException("ERROR : La cédula debe tener al menos 6 dígitos (>= 100000).");
        }
        this.cedula = cedula;
    }

    /** Obtiene nombre. */
    public String getNombre() { return nombre; }
    /** Actualiza nombre. */
    public void setNombre(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            this.nombre = nombre.trim();
        }
    }
    /** Obtiene cedula. */
    public int getCedula() { return cedula; }
    /** Obtiene el número de pacientes. */
    public synchronized int getNoPacientes() { return pacientes.size(); }
    /** Obtiene una copia no modificable de los pacientes. */
    public List<Paciente> getPacientes() { return List.copyOf(pacientes); }
    /** Obtiene paciente. */
    public Paciente getPaciente(int i) {
        if (i < 0 || i >= pacientes.size()) {
            throw new IllegalArgumentException("ERROR : Índice fuera de rango: " + i);
        }
        return pacientes.get(i);
    }
    /** Obtiene sistema. */
    public Sistema getSistema() { return sistema; }
    /** Actualiza sistema. */
    public void setSistema(Sistema sistema) {
        if (sistema != null && sistema.getMedicos().contains(this) && (this.sistema == null || this.sistema == sistema)) {
            this.sistema = sistema;
        }
    }    

    /** Obtiene el paciente que está en consulta. */
    public synchronized Paciente getEnConsulta() { return enConsulta; }
    /** Obtiene especialidad. */
    public abstract int getEspecialidad();
    /** Registra el objeto en el hospital. */
    public boolean registroEnSistema(Sistema sistema) { return sistema != null && sistema.registroMedico(this); }
    /** Agrega un paciente compatible sin superar el cupo. */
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

    /** Comprueba si el paciente está en la lista del médico. */
    public boolean tienePaciente(Paciente paciente) { return pacientes.contains(paciente); }
    /** Busca un paciente compatible en el hospital. */
    protected abstract Paciente solicitarPaciente();
    /** Solicita un paciente en espera de la misma especialidad. */
    public boolean solicitarPacienteDisponible() { return solicitarPaciente() != null; }
    /** Inicia una consulta cuando el médico y el paciente están disponibles. */
    public synchronized boolean darConsulta(Paciente paciente) {
        if (!pacientes.contains(paciente) || enConsulta != null || paciente.getEstado() != Paciente.Estado.EN_ESPERA) return false;
        enConsulta = paciente;
        paciente.setEstado(Paciente.Estado.EN_CONSULTA);
        return true;
    }
    /** Finaliza la consulta activa del paciente y notifica a hilos en espera. */
    public synchronized boolean finalizarConsulta(Paciente paciente) {
        if (paciente == null || enConsulta != paciente) return false;
        enConsulta = null;
        notifyAll();
        return true;
    }
    @Override public synchronized boolean darTratamiento(Paciente paciente) {
        if (paciente == null || sistema == null || enConsulta != paciente || !sistema.asignarPaciente(paciente)) return false;
        enConsulta = null;
        return true;
    }
    /** Remueve a un paciente de la lista del médico para liberar su cupo de 10. */
    public synchronized boolean liberarPaciente(Paciente paciente) {
        if (paciente == null || enConsulta == paciente || !pacientes.contains(paciente)) return false;
        return pacientes.remove(paciente);
    }
    /** Obtiene los pacientes ordenados alfabéticamente de A a Z. */
    public List<Paciente> getPacientesOrdenados() {
        List<Paciente> lista = new ArrayList<>(pacientes);
        Collator c = Collator.getInstance(Locale.forLanguageTag("es-MX"));
        lista.sort((a, b) -> c.compare(a.getNombre(), b.getNombre()));
        return List.copyOf(lista);
    }
    /** Muestra apellidos, nombres y especialidad de A a Z. */
    public void verListaPacientes() {
        List<Paciente> lista = getPacientesOrdenados();
        if (lista.isEmpty()) {
            System.out.println("INFO : Sin pacientes asignados.");
            return;
        }
        for (Paciente paciente : lista) System.out.println(paciente);
    }
}
