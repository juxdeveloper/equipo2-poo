package modelo.pacientes;
import modelo.personal.*;
import modelo.sistema.Sistema;
/** Datos y estado de un paciente del hospital. */
public abstract class Paciente {
    /** Etapas de atención del paciente. */
    public enum Estado {
        /** Paciente en espera de ser atendido en consulta médica. */
        EN_ESPERA,
        /** Paciente actualmente en consulta médica. */
        EN_CONSULTA,
        /** Paciente recibiendo tratamiento con enfermería. */
        EN_TRATAMIENTO,
        /** Paciente dado de alta al concluir su atención. */
        EN_ALTA
    }
    /** Nombre completo del paciente. */
    private String nombre;
    /** Descripción del tratamiento indicado al paciente. */
    private String tratamiento;
    /** Estado actual del ciclo de atención del paciente. */
    private Estado estado = Estado.EN_ESPERA;
    /** Sistema hospitalario en el que está registrado el paciente. */
    private Sistema sistema;
    /** Médico asignado al paciente. */
    private Medico medico;
    /** Enfermero asignado al tratamiento del paciente. */
    private Enfermero enfermero;
    /** Indica si el paciente requiere tratamiento posterior a la consulta. */
    private boolean requiereTratamiento = Math.random() < 0.7;
    /** Indica si el paciente necesita medicamento controlado. */
    private boolean necesitaMedicamento = Math.random() < 0.5;
    /** Indica si el medicamento controlado ya fue autorizado por un jefe de enfermería. */
    private boolean medicamentoAutorizado;
    /**
     * Crea un paciente en espera, con necesidad de medicamento aleatoria.
     *
     * @param nombre nombre completo del paciente (usa {@code "Paciente"} si es nulo o en blanco)
     */
    public Paciente(String nombre) {
        this.nombre = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Paciente";
    }
    /**
     * Obtiene el nombre del paciente.
     *
     * @return nombre completo del paciente
     */
    public String getNombre() { return nombre; }
    /**
     * Actualiza el nombre del paciente si no es nulo ni está en blanco.
     *
     * @param nombre nuevo nombre del paciente
     */
    public void setNombre(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            this.nombre = nombre.trim();
        }
    }
    /**
     * Obtiene la descripción del tratamiento indicado.
     *
     * @return texto del tratamiento o {@code null} si no se ha indicado
     */
    public String getTratamiento() { return tratamiento; }
    /**
     * Actualiza la descripción del tratamiento durante consulta o tratamiento activo.
     *
     * @param tratamiento descripción del tratamiento indicado
     */
    public void setTratamiento(String tratamiento) {
        if ((estado == Estado.EN_CONSULTA || estado == Estado.EN_TRATAMIENTO)
                && tratamiento != null && !tratamiento.isBlank()) {
            this.tratamiento = tratamiento.trim();
        }
    }
    /** Muestra en salida estándar el tratamiento indicado o un aviso si no existe. */
    public void verTratamiento() { System.out.println(tratamiento == null ? "INFO : Sin tratamiento indicado." : tratamiento); }
    /**
     * Obtiene el estado actual de atención del paciente.
     *
     * @return valor de {@code Estado} actual
     */
    public Estado getEstado() { return estado; }
    /**
     * Actualiza el estado del paciente validando las transiciones permitidas.
     *
     * @param estado nuevo estado de atención solicitado
     */
    public synchronized void setEstado(Estado estado) {
        if (estado == null || estado == this.estado) return;
        if (this.estado == Estado.EN_ESPERA && estado == Estado.EN_CONSULTA) {
            if (medico != null && medico.getEnConsulta() == this) {
                this.estado = estado;
            }
        } else if (this.estado == Estado.EN_CONSULTA && estado == Estado.EN_TRATAMIENTO) {
            if (enfermero != null && enfermero.getPacientes().contains(this)
                    && (!necesitaMedicamento || medicamentoAutorizado)) {
                this.estado = estado;
            }
        } else if ((this.estado == Estado.EN_TRATAMIENTO || (this.estado == Estado.EN_CONSULTA && !requiereTratamiento))
                && estado == Estado.EN_ALTA) {
            if (medico == null && enfermero == null) {
                this.estado = estado;
            }
        } else if (this.estado == Estado.EN_ALTA && estado == Estado.EN_ESPERA) {
            if (medico == null && enfermero == null) {
                this.estado = estado;
            }
        }
    }
    /**
     * Obtiene el sistema hospitalario en el que está registrado el paciente.
     *
     * @return instancia de {@code Sistema} o {@code null} si aún no se registra
     */
    public Sistema getSistema() { return sistema; }
    /**
     * Vincula al paciente con el sistema hospitalario indicado.
     *
     * @param sistema sistema hospitalario donde se registra el paciente
     */
    public void setSistema(Sistema sistema) {
        if (sistema != null && (this.sistema == null || this.sistema == sistema)) {
            this.sistema = sistema;
        }
    }
    /**
     * Obtiene el médico asignado al paciente.
     *
     * @return médico asignado o {@code null} si no tiene médico
     */
    public Medico getMedico() { return medico; }
    /**
     * Actualiza o libera la referencia al médico asignado de forma consistente.
     *
     * @param medico médico asignado o {@code null} para desvincularlo
     */
    public synchronized void setMedico(Medico medico) {
        if (medico == null) {
            if (this.medico == null || (!this.medico.tienePaciente(this) && this.medico.getEnConsulta() != this)) {
                this.medico = null;
            }
            return;
        }
        if (sistema != null && (this.medico == null || this.medico == medico)
                && medico.getSistema() == sistema && medico.getEspecialidad() == getEspecialidad()
                && sistema.getMedicos().contains(medico) && sistema.getPacientes().contains(this)
                && medico.tienePaciente(this)) {
            this.medico = medico;
        }
    }
    /**
     * Obtiene el enfermero asignado al paciente.
     *
     * @return enfermero asignado o {@code null} si no tiene enfermero
     */
    public Enfermero getEnfermero() { return enfermero; }
    /**
     * Actualiza o libera la referencia al enfermero asignado de forma consistente.
     *
     * @param enfermero enfermero asignado o {@code null} para desvincularlo
     */
    public synchronized void setEnfermero(Enfermero enfermero) {
        if (enfermero == null) {
            if (this.enfermero == null || !this.enfermero.getPacientes().contains(this)) {
                this.enfermero = null;
            }
            return;
        }
        if (sistema != null && !(enfermero instanceof JefeEnfermeria)
                && (this.enfermero == null || this.enfermero == enfermero || !this.enfermero.getPacientes().contains(this))
                && enfermero.getSistema() == sistema && enfermero.getEspecialidad() == getEspecialidad()
                && sistema.getEnfermeros().contains(enfermero) && sistema.getPacientes().contains(this)
                && enfermero.getPacientes().contains(this)) {
            this.enfermero = enfermero;
        }
    }
    /**
     * Indica si el paciente requiere tratamiento posterior a la consulta.
     *
     * @return {@code true} si requiere tratamiento; {@code false} si puede egresar tras consulta
     */
    public boolean getRequiereTratamiento() { return requiereTratamiento; }
    /**
     * Ajusta si requiere tratamiento mientras permanece en espera.
     *
     * @param requiere {@code true} si requiere tratamiento; {@code false} en caso contrario
     */
    public synchronized void setRequiereTratamiento(boolean requiere) {
        if (estado == Estado.EN_ESPERA) {
            requiereTratamiento = requiere;
            if (!requiere) {
                necesitaMedicamento = false;
                medicamentoAutorizado = false;
            }
        }
    }
    /**
     * Indica si el paciente necesita medicamento controlado.
     *
     * @return {@code true} si necesita medicamento controlado; {@code false} en caso contrario
     */
    public boolean getNecesitaMedicamento() { return necesitaMedicamento; }
    /**
     * Permite corregir el requerimiento antes de iniciar la atención.
     *
     * @param necesita {@code true} si necesita medicamento controlado; {@code false} en caso contrario
     */
    public void setNecesitaMedicamento(boolean necesita) {
        if (estado == Estado.EN_ESPERA && necesita != necesitaMedicamento) {
            necesitaMedicamento = necesita;
            medicamentoAutorizado = false;
        }
    }
    /**
     * Indica si el supervisor autorizó el medicamento.
     *
     * @return {@code true} si el medicamento ya fue autorizado; {@code false} en caso contrario
     */
    public boolean getMedicamentoAutorizado() { return medicamentoAutorizado; }
    /**
     * Guarda la autorización de un supervisor de la misma área.
     *
     * @param jefe jefe de enfermería que otorga la autorización
     * @return {@code true} si la autorización procedió; {@code false} en caso contrario
     */
    public synchronized boolean autorizarMedicamento(JefeEnfermeria jefe) {
        if (sistema == null || !necesitaMedicamento || jefe == null || jefe.getSistema() != sistema
                || jefe.getEspecialidad() != getEspecialidad() || !sistema.getEnfermeros().contains(jefe)) return false;
        medicamentoAutorizado = true;
        return true;
    }
    /**
     * Obtiene el identificador numérico de la especialidad requerida.
     *
     * @return identificador de especialidad
     */
    public abstract int getEspecialidad();
    /**
     * Busca un médico compatible en el hospital para atender al paciente.
     *
     * @return médico asignado o {@code null} si no hay disponibilidad
     */
    protected abstract Medico buscarMedico();
    /**
     * Registra al paciente en el hospital indicado.
     *
     * @param sistema sistema hospitalario donde se registrará
     * @return {@code true} si el registro fue exitoso; {@code false} en caso contrario
     */
    public boolean registroEnSistema(Sistema sistema) { return sistema != null && sistema.registroPaciente(this); }
    /**
     * Da de alta al paciente al finalizar su atención, liberando médico y enfermero.
     *
     * @return {@code true} si el paciente pasó a {@code EN_ALTA}; {@code false} en caso contrario
     */
    public synchronized boolean darAlta() {
        if (estado != Estado.EN_TRATAMIENTO && !(estado == Estado.EN_CONSULTA && !requiereTratamiento)) return false;
        if (medico != null) {
            medico.liberarPaciente(this);
            setMedico(null);
        }
        if (enfermero != null) {
            enfermero.liberarPaciente(this);
            setEnfermero(null);
        }
        tratamiento = null;
        medicamentoAutorizado = false;
        setEstado(Estado.EN_ALTA);
        return true;
    }
    /**
     * Permite que un paciente dado de alta vuelva a la lista de espera para nueva consulta.
     *
     * @return {@code true} si el reingreso a {@code EN_ESPERA} fue exitoso; {@code false} en caso contrario
     */
    public synchronized boolean reingresar() {
        if (estado != Estado.EN_ALTA || medico != null || enfermero != null) return false;
        setEstado(Estado.EN_ESPERA);
        return true;
    }
    /**
     * Busca un médico y solicita consulta sin perder una asignación previa.
     *
     * @return {@code true} si la consulta inició; {@code false} en caso contrario
     */
    public boolean solicitarConsulta() {
        if (sistema == null || estado != Estado.EN_ESPERA) return false;
        Medico disponible = medico == null ? buscarMedico() : medico;
        return disponible != null && disponible.darConsulta(this);
    }
    /**
     * Devuelve la representación textual con nombre, especialidad y estado del paciente.
     *
     * @return cadena descriptiva del paciente
     */
    @Override
    public String toString() {
        return nombre + " | " + (sistema == null ? "Especialidad " + getEspecialidad() : sistema.nombreEspecialidad(getEspecialidad()))
                + " | " + estado;
    }
}
