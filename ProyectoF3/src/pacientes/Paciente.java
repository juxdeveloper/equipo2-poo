package pacientes;
import personal.*;
import sistema.Sistema;
/** Datos y estado de un paciente del hospital. */
public abstract class Paciente {
    /** Etapas de atención del paciente. */
    public enum Estado { EN_ESPERA, EN_CONSULTA, EN_TRATAMIENTO, EN_ALTA }
    private String nombre;
    private String tratamiento;
    private Estado estado = Estado.EN_ESPERA;
    private Sistema sistema;
    private Medico medico;
    private Enfermero enfermero;
    private boolean necesitaMedicamento = Math.random() < 0.5;
    private boolean medicamentoAutorizado;
    /** Crea un paciente en espera, con necesidad de medicamento aleatoria. */
    public Paciente(String nombre) {
        this.nombre = (nombre != null && !nombre.isBlank()) ? nombre.trim() : "Paciente";
    }
    /** Obtiene nombre. */
    public String getNombre() { return nombre; }
    /** Actualiza nombre. */
    public void setNombre(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            this.nombre = nombre.trim();
        }
    }
    /** Obtiene tratamiento. */
    public String getTratamiento() { return tratamiento; }
    /** Actualiza tratamiento. */
    public void setTratamiento(String tratamiento) {
        if ((estado == Estado.EN_CONSULTA || estado == Estado.EN_TRATAMIENTO)
                && tratamiento != null && !tratamiento.isBlank()) {
            this.tratamiento = tratamiento.trim();
        }
    }
    /** Muestra el tratamiento indicado. */
    public void verTratamiento() { System.out.println(tratamiento == null ? "INFO : Sin tratamiento indicado." : tratamiento); }
    /** Obtiene estado. */
    public Estado getEstado() { return estado; }
    /** Actualiza estado. */
    public void setEstado(Estado estado) {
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
        } else if (this.estado == Estado.EN_TRATAMIENTO && estado == Estado.EN_ALTA) {
            if (medico == null && enfermero == null) {
                this.estado = estado;
            }
        } else if (this.estado == Estado.EN_ALTA && estado == Estado.EN_ESPERA) {
            if (medico == null && enfermero == null) {
                this.estado = estado;
            }
        }
    }
    /** Obtiene sistema. */
    public Sistema getSistema() { return sistema; }
    /** Actualiza sistema. */
    public void setSistema(Sistema sistema) {
        if (sistema != null && (this.sistema == null || this.sistema == sistema)) {
            this.sistema = sistema;
        }
    }
    /** Obtiene medico. */
    public Medico getMedico() { return medico; }
    /** Actualiza medico. */
    public void setMedico(Medico medico) {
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
    /** Obtiene enfermero. */
    public Enfermero getEnfermero() { return enfermero; }
    /** Actualiza enfermero. */
    public void setEnfermero(Enfermero enfermero) {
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
    /** Indica si el paciente necesita medicamento controlado. */
    public boolean getNecesitaMedicamento() { return necesitaMedicamento; }
    /** Permite corregir el requerimiento antes de iniciar la atención. */
    public void setNecesitaMedicamento(boolean necesita) {
        if (estado == Estado.EN_ESPERA && necesita != necesitaMedicamento) {
            necesitaMedicamento = necesita;
            medicamentoAutorizado = false;
        }
    }
    /** Indica si el supervisor autorizó el medicamento. */
    public boolean getMedicamentoAutorizado() { return medicamentoAutorizado; }
    /** Guarda la autorización de un supervisor de la misma área. */
    public boolean autorizarMedicamento(JefeEnfermeria jefe) {
        if (sistema == null || !necesitaMedicamento || jefe == null || jefe.getSistema() != sistema
                || jefe.getEspecialidad() != getEspecialidad() || !sistema.getEnfermeros().contains(jefe)) return false;
        medicamentoAutorizado = true;
        return true;
    }
    /** Obtiene especialidad. */
    public abstract int getEspecialidad();
    /** Realiza la operación buscarMedico. */
    protected abstract Medico buscarMedico();
    /** Registra el objeto en el hospital. */
    public boolean registroEnSistema(Sistema sistema) { return sistema != null && sistema.registroPaciente(this); }
    /** Da de alta al paciente al finalizar su tratamiento, liberando médico y enfermero. */
    public boolean darAlta() {
        if (estado != Estado.EN_TRATAMIENTO) return false;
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
    /** Permite que un paciente dado de alta vuelva a la lista de espera para nueva consulta. */
    public boolean reingresar() {
        if (estado != Estado.EN_ALTA || medico != null || enfermero != null) return false;
        setEstado(Estado.EN_ESPERA);
        return true;
    }
    /** Busca un médico y solicita consulta sin perder una asignación previa. */
    public boolean solicitarConsulta() {
        if (sistema == null || estado != Estado.EN_ESPERA) return false;
        Medico disponible = medico == null ? buscarMedico() : medico;
        return disponible != null && disponible.darConsulta(this);
    }
    @Override
    public String toString() {
        return nombre + " | " + (sistema == null ? "Especialidad " + getEspecialidad() : sistema.nombreEspecialidad(getEspecialidad()))
                + " | " + estado;
    }
}
