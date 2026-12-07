package controller;

import model.entidades.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class ConcluirAgendamentoController extends DadosPacienteController
{
    private static final int DIAS = 30;
    private static final DateTimeFormatter ENTRADA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    @FXML private Label labelUnidade;
    @FXML private Label labelMedico;
    @FXML private Label labelEspecialidade;
    @FXML private ListView<LocalDateTime> listaHorarios;
    @FXML private TextField campoData;

    public ConcluirAgendamentoController(Contexto ctx) {
        super(ctx);
    }

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        Medico m = sessao().getMedicoSelecionado();
        if (m == null) return;
        labelUnidade.setText(Contexto.UNIDADE);
        labelMedico.setText(m.getnome());
        labelEspecialidade.setText(m.getEspecialidade());

        listaHorarios.setCellFactory(l -> new ListCell<LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime dh, boolean vazio) {
                super.updateItem(dh, vazio);
                setText(vazio || dh == null ? null : Formato.dataHora(dh) + "  ("
                        + dh.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("pt", "BR")) + ")");
            }
        });
        listaHorarios.setPlaceholder(new Label("Nenhum horário livre nos próximos " + DIAS + " dias."));
        listaHorarios.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) campoData.setText(Formato.dataHora(novo));
        });
        carregarHorarios();
    }

    private void carregarHorarios() {
        LocalDate hoje = LocalDate.now();
        Map<LocalDate, List<LocalTime>> livres =
                ctx.agendamento().listarHorariosDisponiveis(sessao().getMedicoSelecionado().getId(), hoje, hoje.plusDays(DIAS));
        List<LocalDateTime> itens = new ArrayList<>();
        for (Map.Entry<LocalDate, List<LocalTime>> dia : livres.entrySet())
            for (LocalTime hora : dia.getValue())
                itens.add(dia.getKey().atTime(hora));
        listaHorarios.setItems(FXCollections.observableArrayList(itens));
    }

    @FXML
    private void agendar() {
        if (sessao().getMedicoSelecionado() == null || sessao().getPacienteLogado() == null) return;
        LocalDateTime dataHora;
        try {
            dataHora = LocalDateTime.parse(campoData.getText().trim(), ENTRADA);
        } catch (DateTimeParseException e) {
            navegador().erro("Escolha um horário na lista ou digite no formato dd/mm/aaaa hh:mm.");
            return;
        }
        int medicoId = sessao().getMedicoSelecionado().getId(), pacienteId = sessao().getPacienteLogado().getId();
        boolean agendou = PreConsultaDialog.abrir(navegador(), "Pré-consulta - " + Formato.dataHora(dataHora), null, f ->
                sessao().setConsultaSelecionada(ctx.agendamento().agendarComPreConsulta(
                        medicoId, pacienteId, dataHora, f[0], f[1], f[2], f[3], f[4])));
        if (agendou)
            navegador().trocarTela("PACIENTE/consultaagendada PACIENTE.fxml");
        else
            carregarHorarios();
    }

    @Override
    @FXML
    protected void voltar() {
        navegador().trocarTela("PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml");
    }
}
