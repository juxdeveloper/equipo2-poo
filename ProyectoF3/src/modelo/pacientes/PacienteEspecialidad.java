package modelo.pacientes;
import modelo.personal.Medico;
/** Paciente que requiere una especialidad del catálogo. */
public class PacienteEspecialidad extends Paciente {
    /** Identificador numérico de la especialidad médica requerida por el paciente. */
    private final int especialidad;
    /**
     * Crea un paciente de especialidad con sus datos iniciales.
     *
     * @param nombre nombre completo del paciente
     * @param especialidad identificador numérico de la especialidad requerida (mayor o igual a {@code 2})
     * @throws IllegalArgumentException si {@code especialidad} es menor que {@code 2}
     */
    public PacienteEspecialidad(String nombre, int especialidad) {
        super(nombre);
        if (especialidad < 2) {
            throw new IllegalArgumentException("ERROR : La especialidad debe ser mayor o igual a 2.");
        }
        this.especialidad = especialidad;
    }
    /**
     * Obtiene el identificador numérico de la especialidad requerida.
     *
     * @return identificador de la especialidad del paciente
     */
    @Override public int getEspecialidad() { return especialidad; }
    /**
     * Consulta el nombre de la especialidad en el hospital.
     *
     * @return nombre de la especialidad o {@code "Sin especialidad"} si aún no tiene hospital asignado
     */
    public String consultarEspecialidad() { return getSistema() == null ? "Sin especialidad" : getSistema().nombreEspecialidad(especialidad); }
    /**
     * Solicita al hospital la asignación de un médico compatible con la especialidad del paciente.
     *
     * @return médico asignado o {@code null} si no hay sistema registrado o médico disponible
     */
    @Override protected Medico buscarMedico() { return getSistema() == null ? null : getSistema().asignarPaciente(this); }
}
