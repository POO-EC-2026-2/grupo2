package controller;

import model.entidades.*;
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

public abstract class ConsultasPacienteController extends ControladorBase
{
    @FXML protected TableView<Consulta> tabela;
    @FXML protected TableColumn<Consulta, String> colLocal;
    @FXML protected TableColumn<Consulta, String> colMedico;
    @FXML protected TableColumn<Consulta, String> colData;
    protected ConsultasPacienteController(Contexto ctx) {
        super(ctx);
    }

    protected abstract boolean mostrar(Consulta c, LocalDateTime agora);

    protected abstract String textoVazio();

    @FXML
    public void initialize() {
        Map<Integer, String> nomes = new HashMap<>();
        colLocal.setCellValueFactory(c -> new SimpleStringProperty(Contexto.UNIDADE));
        colMedico.setCellValueFactory(c -> new SimpleStringProperty(
                nomes.computeIfAbsent(c.getValue().getMedicoId(), id -> {
                    Medico m = ctx.medico(id);
                    return m == null ? "?" : m.getnome();
                })));
        colData.setCellValueFactory(c -> new SimpleStringProperty(textoData(c.getValue())));
        tabela.setPlaceholder(new Label(textoVazio()));

        List<Consulta> lista = new ArrayList<>();
        LocalDateTime agora = LocalDateTime.now();
        if (sessao().getPacienteLogado() != null)
            for (Consulta c : ctx.agendamento().consultasDoPaciente(sessao().getPacienteLogado().getId()))
                if (mostrar(c, agora)) lista.add(c);
        tabela.setItems(FXCollections.observableArrayList(lista));
    }

    protected String textoData(Consulta c) {
        return Formato.dataHora(c.getDataHora());
    }

    @FXML
    protected void voltar() {
        navegador().trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
