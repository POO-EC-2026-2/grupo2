import java.time.LocalDateTime;
import javafx.fxml.FXML;

/** Consultas futuras e ativas (view/PACIENTE/verconsultasagendadas PACIENTE.fxml).
 *  Clique duplo abre os detalhes, onde dá para cancelar. */
public class ConsultasAgendadasController extends ConsultasPacienteController
{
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
                App.consultaSelecionada = c;
                App.trocarTela("PACIENTE/verificarconsultaagendada(ou cancelar ) PACIENTE.fxml");
            }
        });
    }
}
