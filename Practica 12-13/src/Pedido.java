/**
 * Representa un pedido de restaurante que se procesa en un hilo mediante
 * la interfaz {@code Runnable}.
 *
 * @author Equipo 2
 * @version 1.0
 */
public class Pedido implements Runnable {

    /** Número identificador consecutivo del pedido. */
    private final int numero;

    /** Restaurante encargado de atender este pedido. */
    private final Restaurante restaurante;

    /**
     * Crea un pedido con su número identificador y el restaurante que lo atiende.
     *
     * @param numero número consecutivo del pedido
     * @param restaurante instancia del restaurante compartido entre hilos
     */
    public Pedido(int numero, Restaurante restaurante) {
        this.numero = numero;
        this.restaurante = restaurante;
    }

    /**
     * Devuelve el número identificador de este pedido.
     *
     * @return número consecutivo del pedido
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Ejecuta la atención de este pedido dentro de su hilo llamando al
     * método sincronizado {@code atender} del atributo {@code restaurante}.
     */
    @Override
    public void run() {
        restaurante.atender(this);
    }
}
