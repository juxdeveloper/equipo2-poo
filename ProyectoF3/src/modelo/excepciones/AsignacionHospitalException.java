package modelo.excepciones;
/** Excepción lanzada cuando ocurre un error al asignar personal o pacientes en el hospital. */
public class AsignacionHospitalException extends Exception {
    private static final long serialVersionUID = 1L;
    /** Crea la excepción con un mensaje descriptivo. */
    public AsignacionHospitalException(String mensaje) {
        super(mensaje);
    }
}
