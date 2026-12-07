package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class EmConstrucaoController extends ControladorBase
{
    @FXML private TableView<Object> tabela;
    public EmConstrucaoController(Contexto ctx) {
        super(ctx);
    }

    @FXML
    public void initialize() {
        tabela.setPlaceholder(new Label("Funcionalidade ainda não disponível."));
    }

    @FXML
    private void voltar() {
        navegador().trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
