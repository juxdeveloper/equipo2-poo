package modelo.personal;
import modelo.pacientes.Paciente;
import modelo.pacientes.PacienteGeneral;
/** Médico responsable de la consulta general. */
public class MedicoGeneral extends Medico {
    /** Descripción fija del servicio de consulta general. */
    private final String servicio = "Consulta general";
    /**
     * Crea un médico general con sus datos iniciales.
     *
     * @param nombre nombre completo del médico
     * @param cedula cédula profesional de al menos seis dígitos ({@code >= 100000})
     * @throws IllegalArgumentException si {@code cedula < 100000}
     */
    public MedicoGeneral(String nombre, int cedula) { super(nombre, cedula); }
    /**
     * Obtiene el nombre del servicio atendido.
     *
     * @return cadena {@code "Consulta general"}
     */
    public String getServicio() { return servicio; }
    /**
     * Obtiene el identificador de medicina general ({@code 1}).
     *
     * @return {@code 1}, correspondiente a medicina general
     */
    @Override public int getEspecialidad() { return 1; }
    /**
     * Solicita al sistema un paciente de medicina general disponible.
     *
     * @return paciente asignado o {@code null} si no hay sistema o paciente disponible
     */
    @Override protected Paciente solicitarPaciente() { return getSistema() == null ? null : getSistema().asignarPaciente(this); }
    /**
     * Inicia una consulta si el paciente corresponde a {@code PacienteGeneral}.
     *
     * @param paciente paciente a consultar
     * @return {@code true} si la consulta inició; {@code false} en caso contrario
     */
    @Override public boolean darConsulta(Paciente paciente) { return paciente instanceof PacienteGeneral && super.darConsulta(paciente); }
}
