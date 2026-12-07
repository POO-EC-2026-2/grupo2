package controller;

import model.entidades.*;
import java.time.LocalDateTime;
import javafx.fxml.FXML;

public class ConsultasAgendadasController extends ConsultasPacienteController
{
    public ConsultasAgendadasController(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected boolean mostrar(Consulta c, LocalDateTime agora) {
        return c.isAtiva() && c.getDataHora().isAfter(agora);
    }

    @Override
    protected String textoVazio() { return "Você não tem consultas agendadas."; }

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        tabela.setOnMouseClicked(e -> {
            Consulta c = tabela.getSelectionModel().getSelectedItem();
            if (e.getClickCount() == 2 && c != null) {
                sessao().setConsultaSelecionada(c);
                navegador().trocarTela("PACIENTE/verificarconsultaagendada(ou cancelar ) PACIENTE.fxml");
            }
        });
    }
}
