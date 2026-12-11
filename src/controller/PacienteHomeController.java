package controller;

import javafx.fxml.FXML;

public class PacienteHomeController extends ControladorBase
{
    public PacienteHomeController(Contexto ctx) {
        super(ctx);
    }

    @FXML
    private void agendarConsulta() {
        navegador().trocarTela("PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml");
    }

    @FXML
    private void consultasAgendadas() { navegador().trocarTela("PACIENTE/verconsultasagendadas PACIENTE.fxml"); }

    @FXML
    private void consultasAnteriores() { navegador().trocarTela("PACIENTE/verconsultasantigas PACIENTE.fxml"); }

    @FXML
    private void meusDados() {
    navegador().trocarTela("PACIENTE/paginagendamento PACIENTE.fxml");
    }

    @FXML
    private void voltar() { navegador().sair(); }
}
