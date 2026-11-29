package modelo.personal;
import modelo.pacientes.Paciente;
/** Enfermero que atiende pacientes de su especialidad, incluida medicina general. */
public class EnfermeroEspecialista extends Enfermero {
    private final int especialidad;
    /** Crea un enfermero especialista con sus datos iniciales. */
    public EnfermeroEspecialista(String nombre, int cedula, int especialidad) {
        super(nombre, cedula);
        if (especialidad < 1) {
            throw new IllegalArgumentException("ERROR : La especialidad debe ser mayor o igual a 1.");
        }
        this.especialidad = especialidad;
    }
    /** Obtiene la especialidad del enfermero. */
    @Override public int getEspecialidad() { return especialidad; }
    /** Consulta el nombre de la especialidad en el hospital. */
    public String consultarEspecialidad() {
        return getSistema() == null ? "Especialidad " + especialidad : getSistema().nombreEspecialidad(especialidad);
    }
    /** Verifica compatibilidad de sistema y especialidad con el paciente. */
    @Override protected boolean puedeAtender(Paciente paciente) {
        return paciente != null && getSistema() != null && paciente.getSistema() == getSistema()
                && paciente.getEspecialidad() == especialidad;
    }
}
