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
    private String nombre;
    private final int cedula;
    private boolean turno;
    private Sistema sistema;
    private final List<Paciente> pacientes = new ArrayList<>();
    /** Crea un enfermero con sus datos iniciales. */
    public Enfermero(String nombre, int cedula) {
        this.nombre = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Enfermero";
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
    /** Obtiene turno. */
    public boolean getTurno() { return turno; }
    /** Actualiza turno antes del registro en el sistema. */
    public void setTurno(boolean turno) {
        if (sistema == null) {
            this.turno = turno;
        }
    }
    /** Actualiza turno bajo autorización de un jefe supervisor del área. */
    public boolean setTurno(boolean turno, JefeEnfermeria jefe) {
        if (jefe == null || !jefe.supervisa(this)) return false;
        this.turno = turno;
        return true;
    }
    /** Obtiene el nombre del turno. */
    public String nombreTurno() { return turno ? "Vespertino" : "Matutino"; }
    /** Obtiene el número de pacientes. */
    public synchronized int getNoPacientes() { return pacientes.size(); }
    /** Obtiene una copia no modificable de los pacientes. */
    public List<Paciente> getPacientes() { return List.copyOf(pacientes); }
    /** Obtiene sistema. */
    public Sistema getSistema() { return sistema; }
    /** Actualiza sistema. */
    public void setSistema(Sistema sistema) {
        if (sistema != null && sistema.getEnfermeros().contains(this) && (this.sistema == null || this.sistema == sistema)) {
            this.sistema = sistema;
        }
    }
    /** Obtiene especialidad. */
    public abstract int getEspecialidad();
    /** Realiza la operación puedeAtender. */
    protected abstract boolean puedeAtender(Paciente paciente);
    /** Registra el objeto en el hospital. */
    public boolean registroEnSistema(Sistema sistema) { return sistema != null && sistema.registroEnfermero(this); }
    /** Pide autorización al supervisor cuando el paciente la necesita. */
    public boolean solicitarAutorizacion(Paciente paciente) {
        if (paciente == null || sistema == null || paciente.getSistema() != sistema
                || paciente.getEspecialidad() != getEspecialidad()) return false;
        if (!paciente.getNecesitaMedicamento() || paciente.getMedicamentoAutorizado()) return true;
        JefeEnfermeria jefe = sistema.buscarJefe(getEspecialidad());
        return jefe != null && jefe.autorizarMedicamentos(paciente);
    }
    /** Inicia el tratamiento de un paciente autorizado si hay cupo disponible. */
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
    /** Libera a un paciente asignado para desocupar un lugar del cupo de tres. */
    public synchronized boolean liberarPaciente(Paciente paciente) {
        if (paciente == null || !pacientes.contains(paciente)) return false;
        pacientes.remove(paciente);
        if (paciente.getEnfermero() == this) paciente.setEnfermero(null);
        notifyAll();
        return true;
    }
    /** Traslada un paciente solamente con un supervisor de su área. */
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
