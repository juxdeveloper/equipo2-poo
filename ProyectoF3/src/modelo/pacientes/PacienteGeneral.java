package modelo.pacientes;
import modelo.personal.Medico;
/** Paciente de medicina general. */
public class PacienteGeneral extends Paciente {
    /** Motivo de consulta indicado para el paciente general. */
    private String motivoConsulta;
    /**
     * Crea un paciente general con motivo de consulta predeterminado.
     *
     * @param nombre nombre completo del paciente
     */
    public PacienteGeneral(String nombre) { this(nombre, "Revisión general"); }
    /**
     * Crea un paciente general con sus datos iniciales.
     *
     * @param nombre nombre completo del paciente
     * @param motivo motivo de la consulta médica
     */
    public PacienteGeneral(String nombre, String motivo) {
        super(nombre);
        this.motivoConsulta = (motivo != null && !motivo.isBlank()) ? motivo.trim() : "Revisión general";
    }
    /**
     * Obtiene el motivo de consulta.
     *
     * @return texto descriptivo del motivo de consulta
     */
    public String getMotivoConsulta() { return motivoConsulta; }
    /**
     * Actualiza el motivo de consulta si no es nulo ni está en blanco.
     *
     * @param motivo nuevo motivo de consulta
     */
    public void setMotivoConsulta(String motivo) {
        if (motivo != null && !motivo.isBlank()) {
            motivoConsulta = motivo.trim();
        }
    }
    /**
     * Obtiene el identificador de medicina general ({@code 1}).
     *
     * @return {@code 1}, correspondiente a medicina general
     */
    @Override public int getEspecialidad() { return 1; }
    /**
     * Solicita al hospital la asignación de un médico general disponible.
     *
     * @return médico asignado o {@code null} si no hay sistema registrado o médico disponible
     */
    @Override protected Medico buscarMedico() { return getSistema() == null ? null : getSistema().asignarPaciente(this); }
}
