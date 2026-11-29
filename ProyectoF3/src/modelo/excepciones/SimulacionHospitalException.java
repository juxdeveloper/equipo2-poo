package modelo.excepciones;
/** Excepción lanzada cuando ocurre un error durante la ejecución de la simulación hospitalaria. */
public class SimulacionHospitalException extends Exception {
    private static final long serialVersionUID = 1L;
    /** Crea la excepción con un mensaje descriptivo. */
    public SimulacionHospitalException(String mensaje) {
        super(mensaje);
    }
}
