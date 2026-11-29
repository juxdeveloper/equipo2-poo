package modelo.personal;
import modelo.pacientes.Paciente;
import modelo.pacientes.PacienteEspecialidad;
/** Médico que atiende una sola especialidad. */
public class MedicoEspecialista extends Medico {
    private final int especialidad;
    /** Crea un médico especialista con sus datos iniciales. */
    public MedicoEspecialista(String nombre, int cedula, int especialidad) {
        super(nombre, cedula);
        if (especialidad < 2) {
            throw new IllegalArgumentException("ERROR : La especialidad debe ser mayor o igual a 2.");
        }
        this.especialidad = especialidad;
    }
    @Override public int getEspecialidad() { return especialidad; }
    /** Consulta el nombre de la especialidad en el hospital. */
    public String consultarEspecialidad() {
        return getSistema() == null ? "Especialidad " + especialidad : getSistema().nombreEspecialidad(especialidad);
    }
    @Override protected Paciente solicitarPaciente() { return getSistema() == null ? null : getSistema().asignarPaciente(this); }
    @Override public boolean darConsulta(Paciente paciente) {
        return paciente instanceof PacienteEspecialidad && paciente.getEspecialidad() == especialidad && super.darConsulta(paciente);
    }
}
