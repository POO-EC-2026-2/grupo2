import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Mostra os dados de uma consulta (App.consultaSelecionada).
 * Usada em view/PACIENTE/consultaagendada PACIENTE.fxml e é a base da tela
 * de verificar/cancelar consulta.
 */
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

    /** "Não desejo fazer alterações" e "Voltar" levam ao menu do paciente. */
    @FXML
    protected void concluir() {
        App.consultaSelecionada = null;
        App.trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
