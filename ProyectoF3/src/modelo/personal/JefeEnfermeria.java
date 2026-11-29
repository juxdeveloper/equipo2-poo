package modelo.personal;
import java.util.ArrayList;
import java.util.List;
import modelo.pacientes.Paciente;
/** Supervisor de turnos, asignaciones y medicamentos de una especialidad. */
public class JefeEnfermeria extends Enfermero {
    /** Identificador numérico del área de especialidad supervisada. */
    private final int areaEspecialidad;
    /**
     * Crea un supervisor con sus datos iniciales.
     *
     * @param nombre nombre completo del jefe de enfermería (usa {@code "Jefe de enfermería"} si es nulo o en blanco)
     * @param cedula cédula profesional de al menos seis dígitos ({@code >= 100000})
     * @param areaEspecialidad identificador del área de especialidad supervisada (mayor o igual a {@code 1})
     * @throws IllegalArgumentException si {@code cedula < 100000} o {@code areaEspecialidad < 1}
     */
    public JefeEnfermeria(String nombre, int cedula, int areaEspecialidad) {
        super((nombre != null && !nombre.isBlank()) ? nombre : "Jefe de enfermería", cedula);
        if (areaEspecialidad < 1) {
            throw new IllegalArgumentException("ERROR : El área de especialidad debe ser mayor o igual a 1.");
        }
        this.areaEspecialidad = areaEspecialidad;
    }
    /**
     * Obtiene el ID del área supervisada.
     *
     * @return identificador del área supervisada
     */
    public int getAreaEspecialidad() { return areaEspecialidad; }
    /**
     * Obtiene la especialidad del área supervisada.
     *
     * @return identificador de especialidad del área supervisada
     */
    @Override public int getEspecialidad() { return areaEspecialidad; }
    /**
     * Indica si puede atender directamente a un paciente; un jefe de enfermería no atiende pacientes directamente.
     *
     * @param paciente paciente evaluado
     * @return siempre {@code false}
     */
    @Override protected boolean puedeAtender(Paciente paciente) { return false; }
    /**
     * El jefe coordina; el tratamiento corresponde al enfermero asignado.
     *
     * @param paciente paciente que solicita tratamiento
     * @return siempre {@code false}
     */
    @Override public boolean darTratamiento(Paciente paciente) { return false; }
    /**
     * Comprueba si el enfermero pertenece al área del jefe.
     *
     * @param enfermero enfermero a verificar
     * @return {@code true} si {@code enfermero} es un {@code EnfermeroEspecialista} registrado en la misma área y sistema; {@code false} en caso contrario
     */
    public boolean supervisa(Enfermero enfermero) {
        return getSistema() != null && getSistema().getEnfermeros().contains(this)
                && enfermero instanceof EnfermeroEspecialista && getSistema().getEnfermeros().contains(enfermero)
                && enfermero.getSistema() == getSistema()
                && enfermero.getEspecialidad() == areaEspecialidad;
    }
    /**
     * Obtiene los enfermeros del área, sin incluir supervisores.
     *
     * @return lista inmutable de enfermeros supervisados en el área
     */
    public List<Enfermero> verEquipo() {
        List<Enfermero> equipo = new ArrayList<>();
        if (getSistema() != null) for (Enfermero enfermero : getSistema().getEnfermeros())
            if (supervisa(enfermero)) equipo.add(enfermero);
        return List.copyOf(equipo);
    }
    /** Muestra en salida estándar los turnos y cupos del equipo del área. */
    public void supervisarEquipo() {
        List<Enfermero> equipo = verEquipo();
        if (equipo.isEmpty()) {
            System.out.println("INFO : Sin enfermeros en esta área.");
            return;
        }
        for (Enfermero enfermero : equipo) System.out.println(enfermero.getNombre() + " | " + enfermero.nombreTurno()
                + " | Pacientes: " + enfermero.getNoPacientes() + "/3");
    }
    /**
     * Cambia el turno de un enfermero del área.
     *
     * @param enfermero enfermero perteneciente al equipo supervisado
     * @param turno {@code false} para matutino o {@code true} para vespertino
     * @return {@code true} si se actualizó el turno; {@code false} en caso contrario
     */
    public boolean cambiarTurno(Enfermero enfermero, boolean turno) {
        return enfermero != null && enfermero.setTurno(turno, this);
    }
    /**
     * Solicita el traslado de un paciente entre enfermeros compatibles.
     *
     * @param actual enfermero que atiende actualmente al paciente
     * @param nuevo enfermero destino del traslado
     * @param paciente paciente en tratamiento a trasladar
     * @return {@code true} si el traslado se completó; {@code false} en caso contrario
     */
    public boolean cambiarEnfermero(Enfermero actual, Enfermero nuevo, Paciente paciente) {
        return actual != null && actual.trasladarPaciente(paciente, nuevo, this);
    }
    /**
     * En esta simulación se aprueba toda solicitud válida del área.
     *
     * @param paciente paciente que requiere medicamento controlado
     * @return {@code true} si el medicamento fue autorizado; {@code false} en caso contrario
     */
    public boolean autorizarMedicamentos(Paciente paciente) {
        return paciente != null && paciente.autorizarMedicamento(this);
    }
}
