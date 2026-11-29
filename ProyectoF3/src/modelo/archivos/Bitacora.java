package modelo.archivos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import modelo.excepciones.SimulacionHospitalException;
import modelo.pacientes.Paciente;

/**
 * Bitácora cronológica de eventos y persistencia de la simulación hospitalaria.
 * Utiliza el constructor implícito por defecto sin parámetros.
 */
public class Bitacora {
    /** Formato de hora para prefijar cada acontecimiento registrado. */
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    /** Formato de fecha y hora para el encabezado de la bitácora escrita. */
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    /** Formato de marca temporal para distinguir los nombres de archivo generados. */
    private static final DateTimeFormatter ARCHIVO_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    /** Lista ordenada cronológicamente de líneas de acontecimientos registradas. */
    private final List<String> eventos = new ArrayList<>();
    /** Marca de fecha y hora de inicio de la simulación. */
    private LocalDateTime inicio;
    /** Marca de fecha y hora de finalización de la simulación. */
    private LocalDateTime fin;

    /** Reinicia el registro y marca la hora de inicio de la simulación. */
    public synchronized void iniciar() {
        eventos.clear();
        inicio = LocalDateTime.now();
        fin = null;
    }

    /**
     * Agrega un evento con marca de tiempo y devuelve la línea formateada.
     *
     * @param mensaje descripción del acontecimiento ocurrido
     * @return línea completa con marca de tiempo agregada a la bitácora
     */
    public synchronized String registrar(String mensaje) {
        String linea = "[" + LocalDateTime.now().format(HORA) + "] " + (mensaje != null ? mensaje : "");
        eventos.add(linea);
        return linea;
    }

    /** Marca la hora de finalización de la simulación. */
    public synchronized void finalizar() {
        fin = LocalDateTime.now();
    }

    /**
     * Devuelve una copia inmutable de los eventos registrados.
     *
     * @return lista inmutable con las líneas registradas en orden cronológico
     */
    public synchronized List<String> getEventos() {
        return List.copyOf(eventos);
    }

    /**
     * Genera y guarda el archivo de bitácora con encabezado, eventos y resumen de pacientes.
     *
     * @param pacientes lista de pacientes para incluir en el resumen final
     * @return ruta {@code Path} del archivo de texto generado
     * @throws SimulacionHospitalException si la simulación no ha finalizado o ocurre un error de escritura
     */
    public synchronized Path guardarArchivo(List<Paciente> pacientes) throws SimulacionHospitalException {
        if (inicio == null || fin == null) {
            throw new SimulacionHospitalException("ERROR : La simulación debe finalizar antes de generar la bitácora.");
        }
        List<Paciente> listaPacientes = pacientes != null ? pacientes : List.of();
        String contenido = construirContenido(listaPacientes);
        Path archivo = Path.of("test", "bitacoras", "bitacora_" + fin.format(ARCHIVO_FMT) + ".txt");
        boolean ok = false;
        try {
            Files.createDirectories(archivo.getParent());
            Files.writeString(archivo, contenido,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            ok = true;
            return archivo;
        } catch (IOException e) {
            throw new SimulacionHospitalException("ERROR : No se pudo guardar la bitácora: " + e.getMessage());
        } finally {
            // Conserva el rastro del fallo en la bitácora en memoria si la escritura aborta.
            if (!ok) {
                registrar("ERROR : Intento fallido al guardar " + archivo.getFileName());
            }
        }
    }

    /**
     * Construye el texto completo de la bitácora con fechas, eventos y resumen de pacientes.
     *
     * @param pacientes lista de pacientes a incluir en el resumen
     * @return contenido textual formateado para escribir en el archivo
     */
    private String construirContenido(List<Paciente> pacientes) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== BITACORA DE SIMULACION HOSPITALARIA ===\n");
        sb.append("Inicio: ").append(inicio.format(FECHA_HORA)).append("\n");
        sb.append("Fin:    ").append(fin.format(FECHA_HORA)).append("\n\n");
        sb.append("--- Acontecimientos (orden cronológico) ---\n");
        for (String evento : eventos) {
            sb.append(evento).append("\n");
        }
        sb.append("\n--- Resumen de pacientes atendidos (").append(pacientes.size()).append(") ---\n");
        for (Paciente p : pacientes) {
            sb.append(" * ").append(p).append("\n");
        }
        return sb.toString();
    }
}
