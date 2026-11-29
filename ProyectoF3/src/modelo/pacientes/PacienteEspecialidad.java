package modelo.pacientes;
import modelo.personal.Medico;
/** Paciente que requiere una especialidad del catálogo. */
public class PacienteEspecialidad extends Paciente {
    private final int especialidad;
    /** Crea un paciente de especialidad con sus datos iniciales. */
    public PacienteEspecialidad(String nombre, int especialidad) {
        super(nombre);
        if (especialidad < 2) {
            throw new IllegalArgumentException("ERROR : La especialidad debe ser mayor o igual a 2.");
        }
        this.especialidad = especialidad;
    }
    @Override public int getEspecialidad() { return especialidad; }
    /** Consulta el nombre de la especialidad en el hospital. */
    public String consultarEspecialidad() { return getSistema() == null ? "Sin especialidad" : getSistema().nombreEspecialidad(especialidad); }
    @Override protected Medico buscarMedico() { return getSistema() == null ? null : getSistema().asignarPaciente(this); }
}
