import javafx.fxml.FXML;

/** Menu do paciente (view/PACIENTE/paginainicial PACIENTE.fxml). */
public class PacienteHomeController
{
    @FXML
    private void agendarConsulta() {
        App.trocarTela("PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml");
    }

    @FXML
    private void consultasAgendadas() { App.trocarTela("PACIENTE/verconsultasagendadas PACIENTE.fxml"); }

    @FXML
    private void consultasAnteriores() { App.trocarTela("PACIENTE/verconsultasantigas PACIENTE.fxml"); }

    @FXML
    private void voltar() { App.sair(); }
}
