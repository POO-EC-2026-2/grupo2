package controller;

import model.entidades.*;

public class Sessao
{
    private Paciente pacienteLogado;
    private Medico medicoLogado;
    private Diretor diretorLogado;
    private Medico medicoSelecionado;
    private Consulta consultaSelecionada;

    public Paciente getPacienteLogado() { return pacienteLogado; }
    public void setPacienteLogado(Paciente p) { this.pacienteLogado = p; }

    public Medico getMedicoLogado() { return medicoLogado; }
    public void setMedicoLogado(Medico m) { this.medicoLogado = m; }

    public Diretor getDiretorLogado() { return diretorLogado; }
    public void setDiretorLogado(Diretor d) { this.diretorLogado = d; }

    public Medico getMedicoSelecionado() { return medicoSelecionado; }
    public void setMedicoSelecionado(Medico m) { this.medicoSelecionado = m; }

    public Consulta getConsultaSelecionada() { return consultaSelecionada; }
    public void setConsultaSelecionada(Consulta c) { this.consultaSelecionada = c; }

    public void limpar() {
        pacienteLogado = null;
        medicoLogado = null;
        diretorLogado = null;
        medicoSelecionado = null;
        consultaSelecionada = null;
    }
}
