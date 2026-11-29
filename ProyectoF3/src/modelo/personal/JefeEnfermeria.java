package modelo.personal;
import java.util.ArrayList;
import java.util.List;
import modelo.pacientes.Paciente;
/** Supervisor de turnos, asignaciones y medicamentos de una especialidad. */
public class JefeEnfermeria extends Enfermero {
    private final int areaEspecialidad;
    /** Crea un supervisor con sus datos iniciales. */
    public JefeEnfermeria(String nombre, int cedula, int areaEspecialidad) {
        super((nombre != null && !nombre.isBlank()) ? nombre : "Jefe de enfermería", cedula);
        if (areaEspecialidad < 1) {
            throw new IllegalArgumentException("ERROR : El área de especialidad debe ser mayor o igual a 1.");
        }
        this.areaEspecialidad = areaEspecialidad;
    }
    /** Obtiene el ID del área supervisada. */
    public int getAreaEspecialidad() { return areaEspecialidad; }
    /** Obtiene la especialidad del área supervisada. */
    @Override public int getEspecialidad() { return areaEspecialidad; }
    /** Un jefe de enfermería no atiende pacientes directamente. */
    @Override protected boolean puedeAtender(Paciente paciente) { return false; }
    /** El jefe coordina; el tratamiento corresponde al enfermero asignado. */
    @Override public boolean darTratamiento(Paciente paciente) { return false; }
    /** Comprueba si el enfermero pertenece al área del jefe. */
    public boolean supervisa(Enfermero enfermero) {
        return getSistema() != null && getSistema().getEnfermeros().contains(this)
                && enfermero instanceof EnfermeroEspecialista && getSistema().getEnfermeros().contains(enfermero)
                && enfermero.getSistema() == getSistema()
                && enfermero.getEspecialidad() == areaEspecialidad;
    }
    /** Obtiene los enfermeros del área, sin incluir supervisores. */
    public List<Enfermero> verEquipo() {
        List<Enfermero> equipo = new ArrayList<>();
        if (getSistema() != null) for (Enfermero enfermero : getSistema().getEnfermeros())
            if (supervisa(enfermero)) equipo.add(enfermero);
        return List.copyOf(equipo);
    }
    /** Muestra turnos y cupos del equipo del área. */
    public void supervisarEquipo() {
        List<Enfermero> equipo = verEquipo();
        if (equipo.isEmpty()) {
            System.out.println("INFO : Sin enfermeros en esta área.");
            return;
        }
        for (Enfermero enfermero : equipo) System.out.println(enfermero.getNombre() + " | " + enfermero.nombreTurno()
                + " | Pacientes: " + enfermero.getNoPacientes() + "/3");
    }
    /** Cambia el turno de un enfermero del área. */
    public boolean cambiarTurno(Enfermero enfermero, boolean turno) {
        return enfermero != null && enfermero.setTurno(turno, this);
    }
    /** Solicita el traslado de un paciente entre enfermeros compatibles. */
    public boolean cambiarEnfermero(Enfermero actual, Enfermero nuevo, Paciente paciente) {
        return actual != null && actual.trasladarPaciente(paciente, nuevo, this);
    }
    /** En esta simulación se aprueba toda solicitud válida del área. */
    public boolean autorizarMedicamentos(Paciente paciente) {
        return paciente != null && paciente.autorizarMedicamento(this);
    }
}
