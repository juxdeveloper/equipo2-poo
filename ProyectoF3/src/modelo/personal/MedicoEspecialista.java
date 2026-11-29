package modelo.personal;
import modelo.pacientes.Paciente;
import modelo.pacientes.PacienteEspecialidad;
/** Médico que atiende una sola especialidad. */
public class MedicoEspecialista extends Medico {
    /** Identificador numérico de la especialidad médica atendida. */
    private final int especialidad;
    /**
     * Crea un médico especialista con sus datos iniciales.
     *
     * @param nombre nombre completo del médico
     * @param cedula cédula profesional de al menos seis dígitos ({@code >= 100000})
     * @param especialidad identificador de especialidad mayor o igual a {@code 2}
     * @throws IllegalArgumentException si {@code cedula < 100000} o {@code especialidad < 2}
     */
    public MedicoEspecialista(String nombre, int cedula, int especialidad) {
        super(nombre, cedula);
        if (especialidad < 2) {
            throw new IllegalArgumentException("ERROR : La especialidad debe ser mayor o igual a 2.");
        }
        this.especialidad = especialidad;
    }
    /**
     * Obtiene el identificador numérico de la especialidad del médico.
     *
     * @return identificador de la especialidad
     */
    @Override public int getEspecialidad() { return especialidad; }
    /**
     * Consulta el nombre de la especialidad en el hospital.
     *
     * @return nombre de la especialidad en el sistema o representación con el ID si no está registrado
     */
    public String consultarEspecialidad() {
        return getSistema() == null ? "Especialidad " + especialidad : getSistema().nombreEspecialidad(especialidad);
    }
    /**
     * Solicita al sistema un paciente compatible disponible para este médico especialista.
     *
     * @return paciente asignado o {@code null} si no hay sistema o paciente compatible disponible
     */
    @Override protected Paciente solicitarPaciente() { return getSistema() == null ? null : getSistema().asignarPaciente(this); }
    /**
     * Inicia una consulta si el paciente corresponde a {@code PacienteEspecialidad} de la misma área.
     *
     * @param paciente paciente a consultar
     * @return {@code true} si la consulta inició; {@code false} en caso contrario
     */
    @Override public boolean darConsulta(Paciente paciente) {
        return paciente instanceof PacienteEspecialidad && paciente.getEspecialidad() == especialidad && super.darConsulta(paciente);
    }
}
