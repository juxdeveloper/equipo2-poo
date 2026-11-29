package modelo.interfaces;
import modelo.pacientes.Paciente;
/** Atención que pueden proporcionar médicos y enfermeros. */
public interface AtencionMedica {
    /**
     * Intenta proporcionar tratamiento al paciente indicado.
     *
     * @param paciente paciente que solicita o recibe el tratamiento
     * @return {@code true} si el tratamiento fue iniciado o asignado; {@code false} en caso contrario
     */
    boolean darTratamiento(Paciente paciente);
}
