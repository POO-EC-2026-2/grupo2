package controller;

import model.entidades.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ConsultaAgendadaController extends ControladorBase
{
    @FXML protected Label labelUnidade;
    @FXML protected Label labelMedico;
    @FXML protected Label labelEspecialidade;
    @FXML protected TextField campoData;
    public ConsultaAgendadaController(Contexto ctx) {
        super(ctx);
    }

    @FXML
    public void initialize() {
        Consulta c = sessao().getConsultaSelecionada();
        if (c == null) return;
        Medico m = ctx.medico(c.getMedicoId());
        labelUnidade.setText(Contexto.UNIDADE);
        labelMedico.setText(m == null ? "Médico não encontrado" : m.getnome());
        labelEspecialidade.setText(m == null ? "" : m.getEspecialidade());
        campoData.setText(Formato.dataHora(c.getDataHora()));
        campoData.setEditable(false);
    }

    @FXML
    protected void concluir() {
        sessao().setConsultaSelecionada(null);
        navegador().trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
