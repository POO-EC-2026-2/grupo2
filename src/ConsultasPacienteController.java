import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Tabela de consultas do paciente (colunas Locais / Médicos / Data).
 * As subclasses dizem quais consultas entram na lista.
 */
public abstract class ConsultasPacienteController
{
    @FXML protected TableView<Consulta> tabela;
    @FXML protected TableColumn<Consulta, String> colLocal;
    @FXML protected TableColumn<Consulta, String> colMedico;
    @FXML protected TableColumn<Consulta, String> colData;

    /** A consulta deve aparecer nesta tela? */
    protected abstract boolean mostrar(Consulta c, LocalDateTime agora);

    protected abstract String textoVazio();

    @FXML
    public void initialize() {
        Map<Integer, String> nomes = new HashMap<>();
        colLocal.setCellValueFactory(c -> new SimpleStringProperty(App.UNIDADE));
        colMedico.setCellValueFactory(c -> new SimpleStringProperty(
                nomes.computeIfAbsent(c.getValue().getMedicoId(), id -> {
                    Medico m = App.medico(id);
                    return m == null ? "?" : m.getnome();
                })));
        colData.setCellValueFactory(c -> new SimpleStringProperty(textoData(c.getValue())));
        tabela.setPlaceholder(new Label(textoVazio()));

        List<Consulta> lista = new ArrayList<>();
        LocalDateTime agora = LocalDateTime.now();
        if (App.pacienteLogado != null)
            for (Consulta c : App.agendamento.consultasDoPaciente(App.pacienteLogado.getId()))
                if (mostrar(c, agora)) lista.add(c);
        tabela.setItems(FXCollections.observableArrayList(lista));
    }

    protected String textoData(Consulta c) {
        return App.formatar(c.getDataHora());
    }

    @FXML
    protected void voltar() {
        App.trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
