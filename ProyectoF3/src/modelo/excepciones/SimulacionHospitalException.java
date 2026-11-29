package modelo.excepciones;
/** Excepción lanzada cuando ocurre un error durante la ejecución de la simulación hospitalaria. */
public class SimulacionHospitalException extends Exception {
    /** Identificador de versión para la serialización de {@code SimulacionHospitalException}. */
    private static final long serialVersionUID = 1L;
    /**
     * Crea la excepción con un mensaje descriptivo.
     *
     * @param mensaje detalle del error ocurrido durante la simulación
     */
    public SimulacionHospitalException(String mensaje) {
        super(mensaje);
    }
}
