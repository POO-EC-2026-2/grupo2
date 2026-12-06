import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Menu da diretoria (view/pginicial DIRETORIA.fxml).
 * - "Cadastro geral": cadastra pacientes e médicos.
 * - "Agendar consulta": marca consulta para um paciente já cadastrado
 *   (o paciente também pode agendar sozinho pela tela dele).
 */
public class DiretoriaHomeController
{
    private static final int DIAS = 30;
    private static final Locale PT_BR = new Locale("pt", "BR");

    @FXML
    private void cadastroGeral() {
        CadastroDialog.abrir(null).ifPresent(u ->
                App.info((u instanceof Medico ? "Médico" : "Paciente") + " " + u.getnome() + " cadastrado(a) com sucesso."));
    }

    /**
     * Escolhe paciente, médico e horário livre. Como no agendamento feito pelo
     * paciente, a consulta só é gravada depois do pré-formulário (a diretoria
     * preenche com as informações passadas pelo paciente).
     */
    @FXML
    private void agendarConsulta() {
        List<Medico> medicos = App.medicos.loadAll();
        if (medicos.isEmpty()) {
            App.erro("Nenhum médico cadastrado.");
            return;
        }

        ComboBox<Paciente> paciente = new ComboBox<>(FXCollections.observableArrayList(App.pacientes.loadAll()));
        paciente.setConverter(conversor(p -> p.getnome() + " - CPF " + DadosPacienteController.formatarCPF(p.getCPF())));
        paciente.setPromptText("Escolha o paciente");
        paciente.setPrefWidth(320);
        Button novoPaciente = new Button("Cadastrar paciente");
        novoPaciente.setOnAction(e -> CadastroDialog.abrir(CadastroDialog.PACIENTE).ifPresent(u -> {
            paciente.setItems(FXCollections.observableArrayList(App.pacientes.loadAll()));
            paciente.getItems().stream().filter(p -> p.getId() == u.getId()).findFirst()
                    .ifPresent(p -> paciente.getSelectionModel().select(p));
        }));

        ComboBox<Medico> medico = new ComboBox<>(FXCollections.observableArrayList(medicos));
        medico.setConverter(conversor(m -> m.getnome() + " (" + m.getEspecialidade() + ")"));
        medico.setPromptText("Escolha o médico");
        medico.setPrefWidth(320);

        ListView<LocalDateTime> horarios = new ListView<>();
        horarios.setPrefSize(440, 220);
        Label vazio = new Label("Escolha um médico para ver os horários livres.");
        horarios.setPlaceholder(vazio);
        horarios.setCellFactory(l -> new ListCell<LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime dh, boolean v) {
                super.updateItem(dh, v);
                setText(v || dh == null ? null : App.formatar(dh) + "  ("
                        + dh.getDayOfWeek().getDisplayName(TextStyle.FULL, PT_BR) + ")");
            }
        });

        Runnable carregar = () -> {
            Medico m = medico.getValue();
            if (m == null) { horarios.getItems().clear(); return; }
            LocalDate hoje = LocalDate.now();
            List<LocalDateTime> itens = new ArrayList<>();
            for (Map.Entry<LocalDate, List<LocalTime>> dia :
                    App.agendamento.listarHorariosDisponiveis(m.getId(), hoje, hoje.plusDays(DIAS)).entrySet())
                for (LocalTime h : dia.getValue()) itens.add(dia.getKey().atTime(h));
            vazio.setText("Nenhum horário livre nos próximos " + DIAS + " dias.\n"
                    + "O médico precisa cadastrar os horários em \"Meus horários\".");
            horarios.setItems(FXCollections.observableArrayList(itens));
        };
        medico.setOnAction(e -> carregar.run());

        Button agendar = new Button("Agendar (abre a pré-consulta)");
        agendar.setDefaultButton(true);
        agendar.setOnAction(e -> {
            Paciente p = paciente.getValue();
            Medico m = medico.getValue();
            LocalDateTime dh = horarios.getSelectionModel().getSelectedItem();
            if (p == null || m == null || dh == null) {
                App.erro("Escolha o paciente, o médico e um horário.");
                return;
            }
            boolean agendou = PreConsultaDialog.abrir("Pré-consulta de " + p.getnome() + " - " + App.formatar(dh), null,
                    f -> App.agendamento.agendarComPreConsulta(m.getId(), p.getId(), dh, f[0], f[1], f[2], f[3], f[4]));
            if (agendou)
                App.info("Consulta agendada:\n" + p.getnome() + " com " + m.getnome() + "\n" + App.formatar(dh));
            carregar.run();
        });

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(6);
        form.addRow(0, new Label("Paciente"), paciente, novoPaciente);
        form.addRow(1, new Label("Médico"), medico);

        VBox caixa = new VBox(10, form, new Label("Horários livres (próximos " + DIAS + " dias):"), horarios, agendar);
        caixa.setPadding(new Insets(10));

        Dialog<Void> dialogo = new Dialog<>();
        dialogo.initOwner(App.getPalco());
        dialogo.setTitle("Agendar consulta para paciente");
        dialogo.getDialogPane().setContent(caixa);
        dialogo.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialogo.showAndWait();
    }

    @FXML
    private void voltar() { App.sair(); }

    private static <T> StringConverter<T> conversor(java.util.function.Function<T, String> f) {
        return new StringConverter<T>() {
            @Override public String toString(T t) { return t == null ? "" : f.apply(t); }
            @Override public T fromString(String s) { return null; }
        };
    }
}
