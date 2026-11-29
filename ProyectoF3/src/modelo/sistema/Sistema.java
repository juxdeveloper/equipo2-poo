package modelo.sistema;
import java.util.*;
import modelo.excepciones.AsignacionHospitalException;
import modelo.pacientes.*;
import modelo.personal.*;
/** Registra personas y asigna atención dentro de un hospital. */
public class Sistema {
    /** Nombre identificador del hospital. */
    private String nombreHospital;
    /** Cantidad acumulada de médicos registrados. */
    private int noMedicos;
    /** Cantidad acumulada de enfermeros registrados. */
    private int noEnfermeros;
    /** Cantidad acumulada de pacientes registrados. */
    private int noPacientes;
    /** Catálogo de especialidades médicas indexado por su identificador numérico. */
    private final Map<Integer, String> especialidades = new LinkedHashMap<>();
    /** Lista de médicos registrados en el hospital. */
    private final List<Medico> medicos = new ArrayList<>();
    /** Lista de enfermeros y jefes de enfermería registrados en el hospital. */
    private final List<Enfermero> enfermeros = new ArrayList<>();
    /** Lista de pacientes registrados en el hospital. */
    private final List<Paciente> pacientes = new ArrayList<>();
    /**
     * Crea un hospital con sus datos iniciales y registra Medicina general ({@code 1}).
     *
     * @param nombre nombre del hospital (usa {@code "Hospital"} si es nulo o en blanco)
     */
    public Sistema(String nombre) {
        this.nombreHospital = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Hospital";
        especialidades.put(1, "Medicina general");
    }
    /**
     * Obtiene el nombre del hospital.
     *
     * @return nombre del hospital
     */
    public String getNombreHospital() { return nombreHospital; }
    /**
     * Actualiza el nombre del hospital si no es nulo ni está en blanco.
     *
     * @param nombre nuevo nombre del hospital
     */
    public void setNombreHospital(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            nombreHospital = nombre.trim();
        }
    }
    /**
     * Obtiene el número de médicos registrados.
     *
     * @return cantidad de médicos
     */
    public int getNoMedicos() { return noMedicos; }
    /**
     * Obtiene el número de enfermeros registrados.
     *
     * @return cantidad de enfermeros
     */
    public int getNoEnfermeros() { return noEnfermeros; }
    /**
     * Obtiene el número de pacientes registrados.
     *
     * @return cantidad de pacientes
     */
    public int getNoPacientes() { return noPacientes; }
    /**
     * Obtiene una copia no modificable de los médicos.
     *
     * @return lista inmutable de médicos
     */
    public List<Medico> getMedicos() { return List.copyOf(medicos); }
    /**
     * Obtiene una copia no modificable de los enfermeros.
     *
     * @return lista inmutable de enfermeros
     */
    public List<Enfermero> getEnfermeros() { return List.copyOf(enfermeros); }
    /**
     * Obtiene una copia no modificable de los pacientes.
     *
     * @return lista inmutable de pacientes
     */
    public List<Paciente> getPacientes() { return List.copyOf(pacientes); }
    /**
     * Obtiene el catálogo sin permitir cambios externos.
     *
     * @return mapa inmutable de identificadores y nombres de especialidad
     */
    public Map<Integer, String> getEspecialidades() { return Collections.unmodifiableMap(especialidades); }
    /**
     * Obtiene el nombre asociado al ID.
     *
     * @param id identificador numérico de la especialidad
     * @return nombre de la especialidad o {@code "Sin especialidad"} si no existe
     */
    public String nombreEspecialidad(int id) { return especialidades.getOrDefault(id, "Sin especialidad"); }
    /**
     * Agrega un ID y nombre al catálogo.
     *
     * @param id identificador de especialidad entre {@code 2} y {@code 99}
     * @param nombre nombre único de la especialidad
     * @return {@code true} si se registró la especialidad; {@code false} en caso contrario
     */
    public boolean registroEspecialidad(int id, String nombre) {
        if (id < 2 || id > 99 || nombre == null || nombre.isBlank() || especialidades.containsKey(id)) return false;
        for (String existente : especialidades.values()) if (existente.equalsIgnoreCase(nombre.trim())) return false;
        especialidades.put(id, nombre.trim());
        return true;
    }
    /**
     * Comprueba que la cédula sea válida y no esté registrada.
     *
     * @param cedula número de cédula profesional ({@code >= 100000})
     * @return {@code true} si es válida y está disponible; {@code false} en caso contrario
     */
    public boolean cedulaDisponible(int cedula) {
        if (cedula < 100000) return false;
        for (Medico medico : medicos) if (medico.getCedula() == cedula) return false;
        for (Enfermero enfermero : enfermeros) if (enfermero.getCedula() == cedula) return false;
        return true;
    }
    /**
     * Registra un médico compatible con el catálogo.
     *
     * @param medico médico a registrar en el sistema
     * @return {@code true} si fue registrado; {@code false} en caso contrario
     */
    public boolean registroMedico(Medico medico) {
        if (medico == null || medicos.contains(medico) || !cedulaDisponible(medico.getCedula())
                || !especialidades.containsKey(medico.getEspecialidad())
                || (medico instanceof MedicoEspecialista && medico.getEspecialidad() < 2)
                || medico.getSistema() != null) return false;
        medicos.add(medico); medico.setSistema(this); noMedicos++;
        return true;
    }
    /**
     * Registra un enfermero y limita los jefes a dos por área.
     *
     * @param enfermero enfermero o jefe de enfermería a registrar
     * @return {@code true} si fue registrado; {@code false} en caso contrario
     */
    public boolean registroEnfermero(Enfermero enfermero) {
        if (enfermero == null || !cedulaDisponible(enfermero.getCedula()) || !especialidades.containsKey(enfermero.getEspecialidad())
                || enfermero.getSistema() != null && enfermero.getSistema() != this) return false;
        if (enfermero instanceof JefeEnfermeria) {
            int jefes = 0;
            for (Enfermero actual : enfermeros) if (actual instanceof JefeEnfermeria
                    && actual.getEspecialidad() == enfermero.getEspecialidad()) jefes++;
            if (jefes >= 2) return false;
        }
        enfermeros.add(enfermero); enfermero.setSistema(this); noEnfermeros++;
        return true;
    }
    /**
     * Registra un paciente sin duplicar su entrada.
     *
     * @param paciente paciente a registrar
     * @return {@code true} si fue registrado; {@code false} en caso contrario
     */
    public boolean registroPaciente(Paciente paciente) {
        if (paciente == null || pacientes.contains(paciente) || !especialidades.containsKey(paciente.getEspecialidad())
                || (paciente instanceof PacienteEspecialidad && paciente.getEspecialidad() < 2)
                || paciente.getSistema() != null) return false;
        String nombreNuevo = paciente.getNombre().trim();
        for (Paciente existente : pacientes) {
            if (existente.getNombre().trim().equalsIgnoreCase(nombreNuevo)) return false;
        }
        pacientes.add(paciente); paciente.setSistema(this); noPacientes++;
        return true;
    }
    /**
     * Busca y asigna un médico disponible compatible con el paciente en espera.
     *
     * @param paciente paciente que solicita médico
     * @return médico asignado o {@code null} si no hay disponibilidad
     */
    private Medico buscarMedico(Paciente paciente) {
        if (paciente == null || paciente.getSistema() != this || !pacientes.contains(paciente)
                || paciente.getEstado() != Paciente.Estado.EN_ESPERA) return null;
        Medico asignado = paciente.getMedico();
        if (asignado != null) {
            return (asignado.getSistema() == this && medicos.contains(asignado)) ? asignado : null;
        }
        for (Medico medico : medicos) if (medico.getEspecialidad() == paciente.getEspecialidad()
                && medico.getEnConsulta() == null && medico.addPaciente(paciente)) return medico;
        return null;
    }
    /**
     * Asigna atención médica a un {@code PacienteGeneral}.
     *
     * @param paciente paciente general que solicita consulta
     * @return médico asignado o {@code null} si no hay disponibilidad
     */
    public Medico asignarPaciente(PacienteGeneral paciente) { return buscarMedico(paciente); }
    /**
     * Asigna atención médica a un {@code PacienteEspecialidad}.
     *
     * @param paciente paciente de especialidad que solicita consulta
     * @return médico asignado o {@code null} si no hay disponibilidad
     */
    public Medico asignarPaciente(PacienteEspecialidad paciente) { return buscarMedico(paciente); }
    /**
     * Busca un paciente en espera compatible con el médico indicado.
     *
     * @param medico médico que solicita paciente
     * @return paciente asignado o {@code null} si no hay paciente disponible
     */
    private Paciente buscarPaciente(Medico medico) {
        if (medico == null || !medicos.contains(medico)) return null;
        for (Paciente paciente : pacientes) if (paciente.getEstado() == Paciente.Estado.EN_ESPERA && medico.addPaciente(paciente)) return paciente;
        return null;
    }
    /**
     * Asigna un paciente en espera a un {@code MedicoGeneral}.
     *
     * @param medico médico general disponible
     * @return paciente asignado o {@code null} si no hay ninguno disponible
     */
    public Paciente asignarPaciente(MedicoGeneral medico) { return buscarPaciente(medico); }
    /**
     * Asigna un paciente en espera a un {@code MedicoEspecialista}.
     *
     * @param medico médico especialista disponible
     * @return paciente asignado o {@code null} si no hay ninguno disponible
     */
    public Paciente asignarPaciente(MedicoEspecialista medico) { return buscarPaciente(medico); }
    /**
     * Selecciona un enfermero disponible para dar tratamiento al paciente en consulta.
     *
     * @param paciente paciente actualmente en consulta que requiere tratamiento
     * @return {@code true} si algún enfermero inició el tratamiento; {@code false} en caso contrario
     */
    public boolean asignarPaciente(Paciente paciente) {
        if (paciente == null || paciente.getSistema() != this || !pacientes.contains(paciente)
                || paciente.getEstado() != Paciente.Estado.EN_CONSULTA) return false;
        for (Enfermero enfermero : enfermeros) if (enfermero.darTratamiento(paciente)) return true;
        return false;
    }
    /**
     * Asigna un paciente a un médico validando compatibilidad y cupo.
     *
     * @param p paciente a asignar
     * @param m médico destino
     * @throws AsignacionHospitalException si alguno es nulo, difieren en especialidad, el médico supera el cupo de 10 o falla la asignación
     */
    public synchronized void asignarMedicoValidado(Paciente p, Medico m) throws AsignacionHospitalException {
        if (p == null || m == null) {
            throw new AsignacionHospitalException("ERROR : El paciente y el médico no pueden ser nulos.");
        }
        if (m.getEspecialidad() != p.getEspecialidad()) {
            throw new AsignacionHospitalException("ERROR : La especialidad del médico no coincide con la del paciente.");
        }
        if (m.getNoPacientes() >= 10) {
            throw new AsignacionHospitalException("ERROR : El médico ya alcanzó el cupo máximo de 10 pacientes.");
        }
        if (!m.addPaciente(p)) {
            throw new AsignacionHospitalException("ERROR : No se pudo asignar el paciente al médico.");
        }
    }
    /**
     * Asigna tratamiento con un enfermero especialista validando rol, área y cupo.
     *
     * @param p paciente que recibirá tratamiento
     * @param e enfermero asignado al tratamiento
     * @throws AsignacionHospitalException si alguno es nulo, es {@code JefeEnfermeria}, difiere en especialidad, supera el cupo de 3 o falla el inicio del tratamiento
     */
    public synchronized void asignarEnfermeroValidado(Paciente p, Enfermero e) throws AsignacionHospitalException {
        if (p == null || e == null) {
            throw new AsignacionHospitalException("ERROR : El paciente y el enfermero no pueden ser nulos.");
        }
        if (e instanceof JefeEnfermeria) {
            throw new AsignacionHospitalException("ERROR : Un jefe de enfermería no puede administrar tratamiento.");
        }
        if (e.getEspecialidad() != p.getEspecialidad()) {
            throw new AsignacionHospitalException("ERROR : La especialidad del enfermero no coincide con la del paciente.");
        }
        if (e.getNoPacientes() >= 3) {
            throw new AsignacionHospitalException("ERROR : El enfermero ya alcanzó el cupo máximo de 3 pacientes.");
        }
        if (!e.darTratamiento(p)) {
            throw new AsignacionHospitalException("ERROR : No se pudo asignar el tratamiento al paciente.");
        }
    }
    /**
     * Obtiene los supervisores registrados de la especialidad (hasta dos).
     *
     * @param especialidad identificador numérico de la especialidad
     * @return lista inmutable con hasta dos objetos {@code JefeEnfermeria}
     */
    public List<JefeEnfermeria> buscarJefes(int especialidad) {
        List<JefeEnfermeria> jefes = new ArrayList<>();
        for (Enfermero enfermero : enfermeros) {
            if (enfermero instanceof JefeEnfermeria && enfermero.getSistema() == this
                    && enfermero.getEspecialidad() == especialidad) {
                jefes.add((JefeEnfermeria) enfermero);
                if (jefes.size() == 2) break;
            }
        }
        return List.copyOf(jefes);
    }
    /**
     * Busca un supervisor registrado de la especialidad.
     *
     * @param especialidad identificador numérico de la especialidad
     * @return primer {@code JefeEnfermeria} del área o {@code null} si no existe
     */
    public JefeEnfermeria buscarJefe(int especialidad) {
        List<JefeEnfermeria> jefes = buscarJefes(especialidad);
        return jefes.isEmpty() ? null : jefes.get(0);
    }
    /**
     * Crea un hospital demo aleatorio cubriendo áreas, turnos y rutas base de atención.
     *
     * @return instancia de {@code Sistema} precargada con médicos, enfermeros, jefes y 12 pacientes
     */
    public static Sistema cargarDemoAleatoria() {
        Random rnd = new Random();
        String[] hospitales = {"Hospital Central", "Hospital San José", "Hospital Universitario", "Clínica del Norte"};
        Sistema s = new Sistema(hospitales[rnd.nextInt(hospitales.length)] + " #" + (100 + rnd.nextInt(900)));
        int[] espIds = {2, 3, 4, 5, 6, 7, 8, 9};
        String[] espNoms = {"Cardiología", "Pediatría", "Neurología", "Traumatología", "Dermatología", "Oftalmología", "Ginecología", "Oncología"};
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < espIds.length; i++) idx.add(i);
        Collections.shuffle(idx, rnd);
        int esp1 = espIds[idx.get(0)], esp2 = espIds[idx.get(1)];
        s.registroEspecialidad(esp1, espNoms[idx.get(0)]);
        s.registroEspecialidad(esp2, espNoms[idx.get(1)]);

        String[] nombres = {"Ana", "Luis", "María", "Carlos", "Elena", "Pedro", "Julia", "Diego", "Sofía", "Jorge", "Lucía", "Mateo"};
        String[] apellidos = {"López", "García", "Zamora", "Ruiz", "Aguilar", "Pérez", "Torres", "Díaz", "Méndez", "Soto", "Cano", "Herrera"};
        String[] motivos = {"Chequeo general", "Fiebre", "Dolor de cabeza", "Control preventivo", "Malestar estomacal", "Tos persistente"};
        int ced = 100000 + rnd.nextInt(800000);
        Set<String> usados = new HashSet<>();

        s.registroMedico(new MedicoGeneral(nombreSimple(rnd, usados, nombres, apellidos), ced++));
        s.registroMedico(new MedicoGeneral(nombreSimple(rnd, usados, nombres, apellidos), ced++));
        s.registroMedico(new MedicoEspecialista(nombreSimple(rnd, usados, nombres, apellidos), ced++, esp1));
        s.registroMedico(new MedicoEspecialista(nombreSimple(rnd, usados, nombres, apellidos), ced++, esp2));

        int[] areasEnf = {1, 1, esp1, esp2};
        List<Boolean> turnos = new ArrayList<>(List.of(false, true, false, true));
        Collections.shuffle(turnos, rnd);
        for (int i = 0; i < areasEnf.length; i++) {
            Enfermero e = new EnfermeroEspecialista(nombreSimple(rnd, usados, nombres, apellidos), ced++, areasEnf[i]);
            e.setTurno(turnos.get(i));
            s.registroEnfermero(e);
        }
        for (int area : new int[]{1, esp1, esp2}) {
            JefeEnfermeria j = new JefeEnfermeria(nombreSimple(rnd, usados, nombres, apellidos), ced++, area);
            j.setTurno(rnd.nextBoolean());
            s.registroEnfermero(j);
        }

        List<Paciente> lista = new ArrayList<>();
        int[] espPac = {esp1, esp2};
        for (int i = 0; i < 6; i++) {
            int ruta = i % 3;
            Paciente pg = new PacienteGeneral(nombrePaciente(rnd, usados, nombres, apellidos), motivos[rnd.nextInt(motivos.length)]);
            configurarRuta(pg, ruta);
            lista.add(pg);
            Paciente pe = new PacienteEspecialidad(nombrePaciente(rnd, usados, nombres, apellidos), espPac[i % 2]);
            configurarRuta(pe, ruta);
            lista.add(pe);
        }
        Collections.shuffle(lista, rnd);
        for (Paciente p : lista) s.registroPaciente(p);
        return s;
    }
    /**
     * Genera un nombre y apellido únicos para personal médico o de enfermería.
     *
     * @param rnd generador aleatorio utilizado
     * @param usados conjunto de nombres ya generados
     * @param nombres catálogo de nombres propios
     * @param apellidos catálogo de apellidos
     * @return nombre completo no repetido
     */
    private static String nombreSimple(Random rnd, Set<String> usados, String[] nombres, String[] apellidos) {
        String nom;
        do {
            nom = nombres[rnd.nextInt(nombres.length)] + " " + apellidos[rnd.nextInt(apellidos.length)];
        } while (!usados.add(nom));
        return nom;
    }
    /**
     * Genera un nombre completo único en formato apellidos y nombre para pacientes.
     *
     * @param rnd generador aleatorio utilizado
     * @param usados conjunto de nombres ya generados
     * @param nombres catálogo de nombres propios
     * @param apellidos catálogo de apellidos
     * @return nombre formateado no repetido
     */
    private static String nombrePaciente(Random rnd, Set<String> usados, String[] nombres, String[] apellidos) {
        String nom;
        do {
            nom = apellidos[rnd.nextInt(apellidos.length)] + " " + apellidos[rnd.nextInt(apellidos.length)] + ", " + nombres[rnd.nextInt(nombres.length)];
        } while (!usados.add(nom));
        return nom;
    }
    /**
     * Configura si un paciente demo requiere tratamiento y medicamento controlado según su ruta.
     *
     * @param p paciente a configurar
     * @param ruta código de ruta ({@code 0} alta directa, {@code 1} tratamiento simple, {@code 2} tratamiento con medicamento controlado)
     */
    private static void configurarRuta(Paciente p, int ruta) {
        p.setRequiereTratamiento(ruta != 0);
        if (ruta != 0) p.setNecesitaMedicamento(ruta == 2);
    }
}
