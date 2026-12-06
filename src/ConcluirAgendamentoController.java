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

/** Escolha do horário e confirmação (view/PACIENTE/concluiragendamento PACIENTE.fxml). */
public class ConcluirAgendamentoController extends DadosPacienteController
{
    /** quantos dias à frente mostrar horários */
    private static final int DIAS = 30;
    private static final DateTimeFormatter ENTRADA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    @FXML private Label labelUnidade;
    @FXML private Label labelMedico;
    @FXML private Label labelEspecialidade;
    @FXML private ListView<LocalDateTime> listaHorarios;
    @FXML private TextField campoData;

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        Medico m = App.medicoSelecionado;
        if (m == null) return;
        labelUnidade.setText(App.UNIDADE);
        labelMedico.setText(m.getnome());
        labelEspecialidade.setText(m.getEspecialidade());

        listaHorarios.setCellFactory(l -> new ListCell<LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime dh, boolean vazio) {
                super.updateItem(dh, vazio);
                setText(vazio || dh == null ? null : App.formatar(dh) + "  ("
                        + dh.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("pt", "BR")) + ")");
            }
        });
        listaHorarios.setPlaceholder(new Label("Nenhum horário livre nos próximos " + DIAS + " dias."));
        listaHorarios.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) campoData.setText(App.formatar(novo));
        });
        carregarHorarios();
    }

    private void carregarHorarios() {
        LocalDate hoje = LocalDate.now();
        Map<LocalDate, List<LocalTime>> livres =
                App.agendamento.listarHorariosDisponiveis(App.medicoSelecionado.getId(), hoje, hoje.plusDays(DIAS));
        List<LocalDateTime> itens = new ArrayList<>();
        for (Map.Entry<LocalDate, List<LocalTime>> dia : livres.entrySet())
            for (LocalTime hora : dia.getValue())
                itens.add(dia.getKey().atTime(hora));
        listaHorarios.setItems(FXCollections.observableArrayList(itens));
    }

    @FXML
    private void agendar() {
        if (App.medicoSelecionado == null || App.pacienteLogado == null) return;
        LocalDateTime dataHora;
        try {
            dataHora = LocalDateTime.parse(campoData.getText().trim(), ENTRADA);
        } catch (DateTimeParseException e) {
            App.erro("Escolha um horário na lista ou digite no formato dd/mm/aaaa hh:mm.");
            return;
        }
        // a consulta só é gravada depois que o pré-formulário for preenchido
        int medicoId = App.medicoSelecionado.getId(), pacienteId = App.pacienteLogado.getId();
        boolean agendou = PreConsultaDialog.abrir("Pré-consulta - " + App.formatar(dataHora), null, f ->
                App.consultaSelecionada = App.agendamento.agendarComPreConsulta(
                        medicoId, pacienteId, dataHora, f[0], f[1], f[2], f[3], f[4]));
        if (agendou)
            App.trocarTela("PACIENTE/consultaagendada PACIENTE.fxml");
        else
            carregarHorarios(); // o horário pode ter sido ocupado nesse meio-tempo
    }

    @Override
    @FXML
    protected void voltar() {
        App.trocarTela("PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml");
    }
}
