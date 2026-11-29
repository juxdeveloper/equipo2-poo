package modelo.excepciones;
/** Excepción lanzada cuando ocurre un error al asignar personal o pacientes en el hospital. */
public class AsignacionHospitalException extends Exception {
    /** Identificador de versión para la serialización de {@code AsignacionHospitalException}. */
    private static final long serialVersionUID = 1L;
    /**
     * Crea la excepción con un mensaje descriptivo.
     *
     * @param mensaje detalle del error de asignación ocurrido
     */
    public AsignacionHospitalException(String mensaje) {
        super(mensaje);
    }
}
