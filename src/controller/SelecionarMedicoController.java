package controller;

import model.entidades.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class SelecionarMedicoController extends ControladorBase
{
    @FXML private Label labelUnidade;
    @FXML private TableView<Medico> tabelaMedicos;
    @FXML private TableColumn<Medico, String> colNome;
    @FXML private TableColumn<Medico, String> colEspecialidade;
    @FXML private TableColumn<Medico, Void> colAcao;
    public SelecionarMedicoController(Contexto ctx) {
        super(ctx);
    }


    @FXML
    public void initialize() {

        labelUnidade.setText(Contexto.UNIDADE);

        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getnome()));
        colEspecialidade.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecialidade()));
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
        tabelaMedicos.setItems(FXCollections.observableArrayList(ctx.medicos().loadAll()));
        tabelaMedicos.setOnMouseClicked(e -> {
            Medico m = tabelaMedicos.getSelectionModel().getSelectedItem();
            if (e.getClickCount() == 2 && m != null) escolher(m);
        });
    }

    @FXML
    protected void voltar(){

        navegador().trocarTela("PACIENTE/paginainicial PACIENTE.fxml");

    }

    private void escolher(Medico medico) {
        sessao().setMedicoSelecionado(medico);
        navegador().trocarTela("PACIENTE/concluiragendamento PACIENTE.fxml");
    }
}
