import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

/**
 * Telas do paciente que ainda não têm backend (leitos e fila de espera):
 * mostram a tabela vazia com um aviso e permitem voltar.
 */
public class EmConstrucaoController
{
    @FXML private TableView<Object> tabela;

    @FXML
    public void initialize() {
        tabela.setPlaceholder(new Label("Funcionalidade ainda não disponível."));
    }

    @FXML
    private void voltar() {
        App.trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
