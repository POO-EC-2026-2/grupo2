package controller;

import model.entidades.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class VerificarConsultaController extends ConsultaAgendadaController
{
    @FXML private Label labelStatus;

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        Consulta c = App.consultaSelecionada;
        if (c != null && !c.isAtiva()) labelStatus.setText("Consulta cancelada");
    }

    @FXML
    private void cancelarConsulta() {
        Consulta c = App.consultaSelecionada;
        if (c == null) return;
        if (!App.confirmar("Cancelar a consulta de " + App.formatar(c.getDataHora()) + "?")) return;
        try {
            App.agendamento.cancelar(c);
            App.info("Consulta cancelada.");
            voltarParaLista();
        } catch (RuntimeException e) {
            App.erro(e.getMessage());
        }
    }

    @FXML
    private void editarPreConsulta() {
        Consulta c = App.consultaSelecionada;
        if (c == null) return;
        if (PreConsultaDialog.abrir("Pré-consulta - " + App.formatar(c.getDataHora()), c, f ->
                App.agendamento.atualizarPreConsulta(c, f[0], f[1], f[2], f[3], f[4])))
            App.info("Pré-consulta salva.");
    }

    @FXML
    private void voltarParaLista() {
        App.consultaSelecionada = null;
        App.trocarTela("PACIENTE/verconsultasagendadas PACIENTE.fxml");
    }
}
