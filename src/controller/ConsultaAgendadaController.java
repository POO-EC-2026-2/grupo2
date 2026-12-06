package controller;

import model.entidades.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ConsultaAgendadaController
{
    @FXML protected Label labelUnidade;
    @FXML protected Label labelMedico;
    @FXML protected Label labelEspecialidade;
    @FXML protected TextField campoData;

    @FXML
    public void initialize() {
        Consulta c = App.consultaSelecionada;
        if (c == null) return;
        Medico m = App.medico(c.getMedicoId());
        labelUnidade.setText(App.UNIDADE);
        labelMedico.setText(m == null ? "Médico não encontrado" : m.getnome());
        labelEspecialidade.setText(m == null ? "" : m.getEspecialidade());
        campoData.setText(App.formatar(c.getDataHora()));
        campoData.setEditable(false);
    }

    @FXML
    protected void concluir() {
        App.consultaSelecionada = null;
        App.trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
