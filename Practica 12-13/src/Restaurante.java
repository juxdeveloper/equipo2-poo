import java.util.Scanner;

/**
 * Simula la atención ordenada de pedidos en un restaurante usando hilos.
 *
 * @author Equipo 2
 * @version 1.0
 */
public class Restaurante {

    /** Cantidad acumulada de pedidos que ya fueron preparados y entregados. */
    private int pedidosAtendidos;

    /**
     * Crea un restaurante con el contador de pedidos atendidos en {@code 0}.
     */
    public Restaurante() {
        this.pedidosAtendidos = 0;
    }

    /**
     * Atiende un pedido en orden consecutivo mediante sincronización por monitor.
     * Si el número del objeto {@code pedido} no coincide con el siguiente turno,
     * el hilo espera hasta recibir notificación.
     *
     * @param pedido pedido que solicita ser preparado y entregado
     */
    public synchronized void atender(Pedido pedido) {
        while (pedido.getNumero() != pedidosAtendidos + 1) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        System.out.println("Pedido #" + pedido.getNumero() + " preparado y entregado.");
        pedidosAtendidos++;
        notifyAll();
    }

    /**
     * Devuelve el total de pedidos atendidos hasta el momento.
     *
     * @return total de pedidos preparados y entregados
     */
    public synchronized int getPedidosAtendidos() {
        return pedidosAtendidos;
    }

    /**
     * Punto de entrada de la simulación. Solicita la cantidad de pedidos,
     * crea e inicia un hilo por cada pedido, espera su término con {@code join}
     * y muestra el total atendido.
     *
     * @param args argumentos de la línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        try (Scanner entrada = new Scanner(System.in)) {
            System.out.println("Ingresa la cantidad de pedidos:");
            int cantidad = entrada.nextInt();
            Restaurante restaurante = new Restaurante();
            Thread[] hilos = new Thread[Math.max(0, cantidad)];
            for (int i = 0; i < hilos.length; i++) {
                hilos[i] = new Thread(new Pedido(i + 1, restaurante));
                hilos[i].start();
            }
            for (Thread hilo : hilos) {
                try {
                    hilo.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println("Total de pedidos atendidos: " + restaurante.getPedidosAtendidos());
        }
    }
}
