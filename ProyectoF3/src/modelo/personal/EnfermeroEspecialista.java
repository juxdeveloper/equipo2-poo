package modelo.personal;
import modelo.pacientes.Paciente;
/** Enfermero que atiende pacientes de su especialidad, incluida medicina general. */
public class EnfermeroEspecialista extends Enfermero {
    /** Identificador numérico de la especialidad asignada al enfermero. */
    private final int especialidad;
    /**
     * Crea un enfermero especialista con sus datos iniciales.
     *
     * @param nombre nombre completo del enfermero
     * @param cedula cédula profesional de al menos seis dígitos ({@code >= 100000})
     * @param especialidad identificador de especialidad mayor o igual a {@code 1}
     * @throws IllegalArgumentException si {@code cedula < 100000} o {@code especialidad < 1}
     */
    public EnfermeroEspecialista(String nombre, int cedula, int especialidad) {
        super(nombre, cedula);
        if (especialidad < 1) {
            throw new IllegalArgumentException("ERROR : La especialidad debe ser mayor o igual a 1.");
        }
        this.especialidad = especialidad;
    }
    /**
     * Obtiene la especialidad del enfermero.
     *
     * @return identificador numérico de la especialidad
     */
    @Override public int getEspecialidad() { return especialidad; }
    /**
     * Consulta el nombre de la especialidad en el hospital.
     *
     * @return nombre registrado en el catálogo del sistema o representación con el ID si no está registrado
     */
    public String consultarEspecialidad() {
        return getSistema() == null ? "Especialidad " + especialidad : getSistema().nombreEspecialidad(especialidad);
    }
    /**
     * Verifica compatibilidad de sistema y especialidad con el paciente.
     *
     * @param paciente paciente candidato a recibir tratamiento
     * @return {@code true} si pertenece al mismo sistema y especialidad; {@code false} en caso contrario
     */
    @Override protected boolean puedeAtender(Paciente paciente) {
        return paciente != null && getSistema() != null && paciente.getSistema() == getSistema()
                && paciente.getEspecialidad() == especialidad;
    }
}
