import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import modelo.pacientes.*;
import modelo.personal.*;
import modelo.sistema.Sistema;

/**
 * Menú para registrar, atender y supervisar un hospital en modo gráfico o consola.
 * Utiliza el constructor implícito por defecto sin parámetros.
 */
public class Main {
    /** Escáner de lectura para las opciones introducidas en el modo consola. */
    private static final Scanner entrada = new Scanner(System.in);
    /** Lista de hospitales creados o precargados durante la sesión en consola. */
    private static final List<Sistema> hospitales = new ArrayList<>();
    /** Hospital seleccionado actualmente en el modo consola. */
    private static Sistema hospital;
    /** Paciente seleccionado actualmente en el modo consola. */
    private static Paciente paciente;
    /** Bandera que indica si el usuario canceló la operación actual ingresando {@code 0}. */
    private static boolean cancelado;

    /**
     * Inicia la interfaz gráfica Swing o el modo consola cuando se pasa {@code --cli}.
     *
     * @param args argumentos de línea de comandos; {@code --cli} activa el menú de consola
     */
    public static void main(String[] args) {
        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) { iniciarCli(); return; }
        javax.swing.SwingUtilities.invokeLater(() -> new controlador.ControladorHospital());
    }

    /** Ejecuta el menú de consola hasta salir o cerrar la entrada. */
    private static void iniciarCli() {
        boolean limpiar = true;
        while (true) {
            if (limpiar) {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
            limpiar = true;
            cancelado = false;
            boolean opcionValida = true;
            System.out.println("Hospital activo: " + (hospital == null ? "Sin seleccionar" : hospital.getNombreHospital()));
            System.out.println("Paciente activo: " + (paciente == null ? "Sin seleccionar" : paciente.getNombre()));
            System.out.println("---------\nH. Cambiar hospital activo\nP. Cambiar paciente activo\n---------\nD. Precargar datos demo");
            System.out.println("---------\n1. Crear hospital\n2. Crear especialidad\n3. Registrar médico\n4. Registrar enfermero\n5. Registrar paciente");
            System.out.println("---------\n6. Solicitar consulta\n7. Dar tratamiento\n8. Solicitar paciente para un médico");
            System.out.println("---------\n9. Ver hospitales\n10. Ver especialidades\n11. Ver médicos y pacientes\n12. Ver enfermeros y pacientes\n13. Ver pacientes\n14. Ver paciente activo y tratamiento");
            System.out.println("---------\n15. Ver equipo y turnos de un jefe\n16. Cambiar turno de un enfermero\n17. Cambiar enfermero del paciente activo\n18. Autorizar medicamento controlado");
            System.out.println("---------\n19. Cambiar nombre del hospital\n20. Cambiar nombre del paciente\n21. Dar de alta al paciente activo\n22. Reingresar paciente dado de alta\n---------\n0. Salir");
            System.out.print("Opción: ");
            if (!entrada.hasNextLine()) return;
            String opcion = entrada.nextLine().trim().toUpperCase();
            if (opcion.equals("0")) return;
            if (hospital == null && !List.of("1", "H", "D", "9").contains(opcion)) {
                System.out.println("ERROR : Primero crea o selecciona un hospital.");
                opcionValida = false;
            } else switch (opcion) {
                case "H": {
                    Sistema sel = elegir(hospitales, "Hospital");
                    if (sel != null) { hospital = sel; paciente = null; }
                    break;
                }
                case "P": {
                    Paciente sel = elegir(hospital.getPacientes(), "Paciente");
                    if (sel != null) paciente = sel;
                    break;
                }
                case "D": demo(); break;
                case "1": crearHospital(texto("Nombre del hospital")); break;
                case "2": {
                    Integer idEsp = numero("ID de especialidad (2 a 99)", 2, 99);
                    if (idEsp != null) {
                        String nomEsp = texto("Nombre de la especialidad");
                        if (nomEsp != null) informar(hospital.registroEspecialidad(idEsp, nomEsp));
                    }
                    break;
                }
                case "3": registrarMedico(); break;
                case "4": registrarEnfermero(); break;
                case "5": registrarPaciente(); break;
                case "6": {
                    Paciente act = activo();
                    if (act != null) informar(act.solicitarConsulta());
                    break;
                }
                case "7": tratar(); break;
                case "8": {
                    Medico m = elegir(hospital.getMedicos(), "Médico");
                    if (m != null) informar(m.solicitarPacienteDisponible());
                    break;
                }
                case "9":
                    if (hospitales.isEmpty()) System.out.println("INFO : No hay hospitales registrados.");
                    else for (Sistema actual : hospitales) System.out.println(descripcion(actual));
                    break;
                case "10": verEspecialidades(); break;
                case "11":
                    for (Medico medico : hospital.getMedicos()) { System.out.println(descripcion(medico)); medico.verListaPacientes(); }
                    break;
                case "12":
                    for (Enfermero enfermero : hospital.getEnfermeros()) { System.out.println(descripcion(enfermero)); enfermero.verListaPacientes(); }
                    break;
                case "13": listar(hospital.getPacientes()); break;
                case "14": {
                    Paciente act = activo();
                    if (act != null) verPaciente(act);
                    break;
                }
                case "15": {
                    JefeEnfermeria j = jefe();
                    if (j != null) j.supervisarEquipo();
                    break;
                }
                case "16": {
                    JefeEnfermeria supervisor = jefe();
                    if (supervisor != null) {
                        Enfermero enfermero = elegir(supervisor.verEquipo(), "Enfermero");
                        if (enfermero != null) {
                            Integer turnoOpc = numero("1. Matutino\n2. Vespertino\nTurno", 1, 2);
                            if (turnoOpc != null) informar(supervisor.cambiarTurno(enfermero, turnoOpc == 2));
                        }
                    }
                    break;
                }
                case "17": {
                    Paciente actual = activo();
                    if (actual != null) {
                        if (actual.getEstado() != Paciente.Estado.EN_TRATAMIENTO || actual.getEnfermero() == null) {
                            System.out.println("ERROR : El paciente debe estar en tratamiento con un enfermero asignado.");
                        } else {
                            JefeEnfermeria responsable = elegir(hospital.buscarJefes(actual.getEspecialidad()), "Jefe de enfermería");
                            if (responsable != null) {
                                Enfermero nuevoEnf = elegir(responsable.verEquipo(), "Nuevo enfermero");
                                if (nuevoEnf != null) informar(responsable.cambiarEnfermero(actual.getEnfermero(), nuevoEnf, actual));
                            }
                        }
                    }
                    break;
                }
                case "18": {
                    Paciente act = activo();
                    if (act != null) {
                        JefeEnfermeria j = elegir(hospital.buscarJefes(act.getEspecialidad()), "Jefe de enfermería");
                        if (j != null) informar(j.autorizarMedicamentos(act));
                    }
                    break;
                }
                case "19": {
                    String nuevoNom = texto("Nuevo nombre del hospital");
                    if (nuevoNom != null) {
                        hospital.setNombreHospital(nuevoNom);
                        if (hospital.getNombreHospital().equals(nuevoNom.trim())) System.out.println("INFO : Nombre del hospital actualizado.");
                        else System.out.println("ERROR : No se pudo cambiar el nombre del hospital.");
                    }
                    break;
                }
                case "20": {
                    Paciente act = activo();
                    if (act != null) {
                        String nuevoNom = texto("Apellidos y nombres");
                        if (nuevoNom != null) {
                            act.setNombre(nuevoNom);
                            if (act.getNombre().equals(nuevoNom.trim())) System.out.println("INFO : Nombre del paciente actualizado.");
                            else System.out.println("ERROR : No se pudo cambiar el nombre del paciente.");
                        }
                    }
                    break;
                }
                case "21": {
                    Paciente act = activo();
                    if (act != null) informar(act.darAlta());
                    break;
                }
                case "22": {
                    Paciente act = activo();
                    if (act != null) informar(act.reingresar());
                    break;
                }
                default:
                    System.out.println("ERROR : Opción no válida.");
                    opcionValida = false;
            }
            if (!cancelado && opcionValida) {
                System.out.print("Presiona Enter para continuar...");
                if (entrada.hasNextLine()) entrada.nextLine();
            } else if (!opcionValida) {
                limpiar = false;
            }
        }
    }

    /**
     * Lee texto desde consola; ingresar {@code 0} cancela la operación completa.
     *
     * @param campo etiqueta descriptiva del dato solicitado
     * @return texto capturado sin espacios extremos o {@code null} si se canceló o cerró la entrada
     */
    private static String texto(String campo) {
        while (true) {
            System.out.print(campo + " (0 cancelar): ");
            if (!entrada.hasNextLine()) return null;
            String valor = entrada.nextLine().trim();
            if (valor.equals("0")) { cancelado = true; return null; }
            if (!valor.isEmpty()) return valor;
            System.out.println("ERROR : Escribe un valor.");
        }
    }

    /**
     * Pide un número entero válido dentro de un intervalo y permite cancelar con cero.
     *
     * @param campo etiqueta descriptiva del valor solicitado
     * @param minimo límite inferior permitido (inclusive)
     * @param maximo límite superior permitido (inclusive)
     * @return número entero validado o {@code null} si la operación fue cancelada
     */
    private static Integer numero(String campo, int minimo, int maximo) {
        while (true) {
            String textoLeido = texto(campo);
            if (textoLeido == null) return null;
            boolean esNumero = true;
            for (int i = 0; i < textoLeido.length(); i++) {
                if (textoLeido.charAt(i) < '0' || textoLeido.charAt(i) > '9') {
                    esNumero = false;
                    break;
                }
            }
            if (esNumero && !textoLeido.isEmpty()) {
                long valor = 0;
                boolean desborde = false;
                for (int i = 0; i < textoLeido.length(); i++) {
                    valor = valor * 10 + (textoLeido.charAt(i) - '0');
                    if (valor > Integer.MAX_VALUE) {
                        desborde = true;
                        break;
                    }
                }
                if (!desborde && valor >= minimo && valor <= maximo) return (int) valor;
            }
            System.out.println("ERROR : Ingresa un número entre " + minimo + " y " + maximo + ".");
        }
    }

    /**
     * Selecciona una persona u hospital de una lista numerada.
     *
     * @param <T> tipo de elemento contenido en la lista
     * @param lista lista de opciones disponibles
     * @param campo nombre descriptivo del elemento a seleccionar
     * @return elemento elegido o {@code null} si la lista está vacía o se cancela
     */
    private static <T> T elegir(List<T> lista, String campo) {
        if (lista == null || lista.isEmpty()) {
            System.out.println("INFO : No hay registros disponibles.");
            return null;
        }
        for (int i = 0; i < lista.size(); i++) System.out.println((i + 1) + ". " + descripcion(lista.get(i)));
        Integer sel = numero(campo, 1, lista.size());
        if (sel == null) return null;
        return lista.get(sel - 1);
    }

    /** Muestra el catálogo de especialidades del hospital activo con sus identificadores reales. */
    private static void verEspecialidades() {
        if (hospital == null) return;
        for (Map.Entry<Integer, String> entrada : hospital.getEspecialidades().entrySet())
            System.out.println(entrada.getKey() + ". " + entrada.getValue());
    }

    /**
     * Elige un ID de especialidad existente, aunque los números no sean consecutivos.
     *
     * @return identificador de especialidad seleccionado o {@code null} si no hay hospital activo o se cancela
     */
    private static Integer especialidad() {
        if (hospital == null) return null;
        verEspecialidades();
        while (true) {
            Integer id = numero("ID de especialidad", 1, 99);
            if (id == null) return null;
            if (hospital.getEspecialidades().containsKey(id)) return id;
            System.out.println("ERROR : Ese ID no está registrado.");
        }
    }

    /**
     * Solicita una cédula profesional válida de al menos seis dígitos disponible en el hospital activo.
     *
     * @return cédula disponible o {@code null} si no hay hospital activo o se cancela
     */
    private static Integer cedula() {
        if (hospital == null) return null;
        while (true) {
            Integer valor = numero("Cédula (mínimo seis dígitos)", 100000, Integer.MAX_VALUE);
            if (valor == null) return null;
            if (hospital.cedulaDisponible(valor)) return valor;
            System.out.println("ERROR : La cédula ya está registrada.");
        }
    }

    /**
     * Crea un nuevo hospital, lo agrega a la lista de sesión y lo selecciona como activo.
     *
     * @param nombre nombre del nuevo hospital o {@code null} si la entrada fue cancelada
     */
    private static void crearHospital(String nombre) {
        if (nombre == null) return;
        hospital = new Sistema(nombre);
        hospitales.add(hospital);
        paciente = null;
    }

    /** Solicita datos por consola y registra un médico general o especialista en el hospital activo. */
    private static void registrarMedico() {
        String nombre = texto("Nombre completo del médico");
        if (nombre == null) return;
        Integer cedula = cedula();
        if (cedula == null) return;
        Integer id = especialidad();
        if (id == null) return;
        Medico medico = id == 1 ? new MedicoGeneral(nombre, cedula) : new MedicoEspecialista(nombre, cedula, id);
        informar(medico.registroEnSistema(hospital));
    }

    /** Solicita datos por consola y registra un enfermero especialista o jefe de enfermería. */
    private static void registrarEnfermero() {
        Integer tipo = numero("1. Enfermero especialista\n2. Jefe de enfermería\nTipo", 1, 2);
        if (tipo == null) return;
        String nombre = texto("Nombre completo del enfermero");
        if (nombre == null) return;
        Integer cedula = cedula();
        if (cedula == null) return;
        Integer id = especialidad();
        if (id == null) return;
        Integer turnoOpc = numero("1. Matutino\n2. Vespertino\nTurno", 1, 2);
        if (turnoOpc == null) return;
        boolean turno = turnoOpc == 2;
        Enfermero enfermero = tipo == 1 ? new EnfermeroEspecialista(nombre, cedula, id) : new JefeEnfermeria(nombre, cedula, id);
        enfermero.setTurno(turno);
        if (!enfermero.registroEnSistema(hospital)) System.out.println("ERROR : No se pudo registrar: máximo dos jefes por especialidad.");
        else informar(true);
    }

    /** Solicita datos por consola, registra un paciente y lo selecciona como paciente activo. */
    private static void registrarPaciente() {
        String nombre = texto("Apellidos y nombres del paciente");
        if (nombre == null) return;
        Integer id = especialidad();
        if (id == null) return;
        Paciente nuevo;
        if (id == 1) {
            String motivo = texto("Motivo de consulta");
            if (motivo == null) return;
            nuevo = new PacienteGeneral(nombre, motivo);
        } else {
            nuevo = new PacienteEspecialidad(nombre, id);
        }
        if (nuevo.registroEnSistema(hospital)) { paciente = nuevo; verPaciente(nuevo); }
        else { informar(false); }
    }

    /**
     * Obtiene el paciente activo en consola o muestra un mensaje de error si no hay selección.
     *
     * @return paciente activo o {@code null} si ninguno está seleccionado
     */
    private static Paciente activo() {
        if (paciente == null) {
            System.out.println("ERROR : Selecciona un paciente con P o regístralo con 5.");
            return null;
        }
        return paciente;
    }

    /**
     * Permite elegir un jefe de enfermería registrado en el hospital activo.
     *
     * @return jefe de enfermería seleccionado o {@code null} si no hay hospital activo o se cancela
     */
    private static JefeEnfermeria jefe() {
        if (hospital == null) return null;
        List<JefeEnfermeria> jefes = new ArrayList<>();
        for (Enfermero enfermero : hospital.getEnfermeros()) if (enfermero instanceof JefeEnfermeria) jefes.add((JefeEnfermeria) enfermero);
        return elegir(jefes, "Jefe de enfermería");
    }

    /** Gestiona la asignación de tratamiento al paciente activo cuando se encuentra en consulta. */
    private static void tratar() {
        Paciente actual = activo();
        if (actual == null) return;
        if (actual.getEstado() != Paciente.Estado.EN_CONSULTA) {
            System.out.println("ERROR : El paciente debe estar en consulta.");
            return;
        }
        modelo.interfaces.AtencionMedica atencion = actual.getMedico();
        if (atencion == null) {
            System.out.println("ERROR : El paciente no tiene médico asignado.");
            return;
        }
        String indicacion = texto("Tratamiento indicado");
        if (indicacion == null) return;
        if (atencion.darTratamiento(actual)) {
            if (!indicacion.equals(actual.getTratamiento())) actual.setTratamiento(indicacion);
            informar(true);
            verPaciente(actual);
        } else {
            System.out.println("ERROR : Sin enfermero compatible con cupo o falta un supervisor para autorizar el medicamento. El paciente sigue en consulta.");
        }
    }

    /**
     * Imprime en consola un mensaje estándar de éxito o error según el resultado booleano.
     *
     * @param correcto {@code true} para mostrar confirmación; {@code false} para mostrar error
     */
    private static void informar(boolean correcto) {
        System.out.println(correcto ? "INFO : Operación realizada." : "ERROR : No se pudo realizar: revisa especialidad, estado, cupo y registros.");
    }

    /**
     * Construye una descripción legible de un hospital, médico, enfermero u otro objeto.
     *
     * @param objeto instancia de {@code Sistema}, {@code Medico}, {@code Enfermero} u otro tipo
     * @return cadena descriptiva para menús numerados
     */
    private static String descripcion(Object objeto) {
        if (objeto instanceof Sistema) {
            Sistema sistema = (Sistema) objeto;
            return sistema.getNombreHospital() + " | Médicos: " + sistema.getNoMedicos() + " | Enfermeros: " + sistema.getNoEnfermeros() + " | Pacientes: " + sistema.getNoPacientes();
        }
        if (objeto instanceof Medico) {
            Medico medico = (Medico) objeto;
            return medico.getNombre() + " | Cédula: " + medico.getCedula() + " | " + hospital.nombreEspecialidad(medico.getEspecialidad())
                    + " | Pacientes: " + medico.getNoPacientes() + "/10 | En consulta: " + (medico.getEnConsulta() == null ? "Nadie" : medico.getEnConsulta().getNombre());
        }
        if (objeto instanceof Enfermero) {
            Enfermero enfermero = (Enfermero) objeto;
            return enfermero.getNombre() + " | Cédula: " + enfermero.getCedula() + " | " + hospital.nombreEspecialidad(enfermero.getEspecialidad())
                    + " | " + enfermero.nombreTurno() + (enfermero instanceof JefeEnfermeria ? " | Supervisor" : " | Pacientes: " + enfermero.getNoPacientes() + "/3");
        }
        return objeto.toString();
    }

    /**
     * Muestra en consola el detalle completo de un paciente, su personal y tratamiento.
     *
     * @param actual paciente cuya información se imprimirá
     */
    private static void verPaciente(Paciente actual) {
        System.out.println(actual + " | Médico: " + (actual.getMedico() == null ? "Sin asignar" : actual.getMedico().getNombre())
                + " | Enfermero: " + (actual.getEnfermero() == null ? "Sin asignar" : actual.getEnfermero().getNombre()));
        if (actual instanceof PacienteGeneral) System.out.println("Motivo: " + ((PacienteGeneral) actual).getMotivoConsulta());
        System.out.println("Medicamento controlado: " + (actual.getNecesitaMedicamento() ? "Necesario" : "No necesario")
                + " | Autorizado: " + (actual.getMedicamentoAutorizado() ? "Sí" : "No"));
        actual.verTratamiento();
    }

    /**
     * Lista en consola los pacientes ordenados alfabéticamente según configuración regional {@code es-MX}.
     *
     * @param pacientes lista de pacientes a ordenar y mostrar
     */
    private static void listar(List<Paciente> pacientes) {
        List<Paciente> lista = new ArrayList<>(pacientes);
        Collator c = Collator.getInstance(Locale.forLanguageTag("es-MX"));
        lista.sort((a, b) -> c.compare(a.getNombre(), b.getNombre()));
        for (Paciente actual : lista) verPaciente(actual);
        if (lista.isEmpty()) System.out.println("INFO : Sin pacientes.");
    }

    /** Carga un hospital de demostración y selecciona su primer paciente. */
    private static void demo() {
        Sistema nuevo = Sistema.cargarDemoAleatoria();
        hospitales.add(nuevo);
        hospital = nuevo;
        paciente = nuevo.getPacientes().isEmpty() ? null : nuevo.getPacientes().get(0);
        System.out.println("INFO : Demo cargada: " + hospital.getNombreHospital());
    }
}
