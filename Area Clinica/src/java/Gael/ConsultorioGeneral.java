package gael;

import java.util.List;
import rogelio.Paciente;

public final class ConsultorioGeneral {

    private final MedicoGeneral medico;
    private final Paciente paciente;
    private final List<Paciente> pacientesEnObservacion;

    ConsultorioGeneral(MedicoGeneral medico, Paciente paciente,
            List<Paciente> pacientesEnObservacion) {
        this.medico = medico;
        this.paciente = paciente;
        this.pacientesEnObservacion = pacientesEnObservacion;
    }

    public MedicoGeneral getMedico() {
        return medico;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public boolean isOcupado() {
        return paciente != null;
    }

    public List<Paciente> getPacientesEnObservacion() {
        return pacientesEnObservacion;
    }
}
