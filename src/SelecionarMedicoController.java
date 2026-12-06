import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Escolha do médico (view/PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml). */
public class SelecionarMedicoController extends DadosPacienteController
{
    @FXML private Label labelUnidade;
    @FXML private TableView<Medico> tabelaMedicos;
    @FXML private TableColumn<Medico, String> colNome;
    @FXML private TableColumn<Medico, String> colEspecialidade;
    @FXML private TableColumn<Medico, Void> colAcao;

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        labelUnidade.setText(App.UNIDADE);

        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getnome()));
        colEspecialidade.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecialidade()));
        // botão "Selecionar" em cada linha (ideia do arquivo de dicas da pasta view/PACIENTE)
        colAcao.setCellFactory(coluna -> new TableCell<Medico, Void>() {
            private final Button botao = new Button("Selecionar");
            {
                botao.setOnAction(e -> escolher(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean vazio) {
                super.updateItem(item, vazio);
                setGraphic(vazio ? null : botao);
            }
        });

        tabelaMedicos.setPlaceholder(new Label("Nenhum médico cadastrado."));
        tabelaMedicos.setItems(FXCollections.observableArrayList(App.medicos.loadAll()));
        tabelaMedicos.setOnMouseClicked(e -> {
            Medico m = tabelaMedicos.getSelectionModel().getSelectedItem();
            if (e.getClickCount() == 2 && m != null) escolher(m);
        });
    }

    private void escolher(Medico medico) {
        App.medicoSelecionado = medico;
        App.trocarTela("PACIENTE/concluiragendamento PACIENTE.fxml");
    }
}
