package controller;

import model.entidades.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class VerificarConsultaController extends ConsultaAgendadaController
{
    @FXML private Label labelStatus;
    public VerificarConsultaController(Contexto ctx) {
        super(ctx);
    }

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        Consulta c = sessao().getConsultaSelecionada();
        if (c != null && !c.isAtiva()) labelStatus.setText("Consulta cancelada");
    }

    @FXML
    private void cancelarConsulta() {
        Consulta c = sessao().getConsultaSelecionada();
        if (c == null) return;
        if (!navegador().confirmar("Cancelar a consulta de " + Formato.dataHora(c.getDataHora()) + "?")) return;
        try {
            ctx.agendamento().cancelar(c);
            navegador().info("Consulta cancelada.");
            voltarParaLista();
        } catch (RuntimeException e) {
            navegador().erro(e.getMessage());
        }
    }

    @FXML
    private void editarPreConsulta() {
        Consulta c = sessao().getConsultaSelecionada();
        if (c == null) return;
        if (PreConsultaDialog.abrir(navegador(), "Pré-consulta - " + Formato.dataHora(c.getDataHora()), c, f ->
                ctx.agendamento().atualizarPreConsulta(c, f[0], f[1], f[2], f[3], f[4])))
            navegador().info("Pré-consulta salva.");
    }

    @FXML
    private void voltarParaLista() {
        sessao().setConsultaSelecionada(null);
        navegador().trocarTela("PACIENTE/verconsultasagendadas PACIENTE.fxml");
    }
}
