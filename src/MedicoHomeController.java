import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Menu do médico (view/paginicial MÉDICO.fxml).
 * Como ainda não existem telas FXML específicas do médico, a agenda e o
 * cadastro de horários abrem em janelas de diálogo montadas aqui.
 */
public class MedicoHomeController
{
    private static final Locale PT_BR = new Locale("pt", "BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Agenda da semana (segunda a domingo), agrupada por dia, com o nome do
     * paciente. Botões para ir à semana anterior/seguinte e cancelar consulta.
     */
    @FXML
    private void consultarAgenda() {
        Medico m = App.medicoLogado;
        if (m == null) return;
        LocalDate[] segunda = { semanaInicial(m) };

        Label titulo = new Label();
        titulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        // a lista mistura cabeçalhos de dia (String) e consultas (Consulta)
        ListView<Object> lista = new ListView<>();
        lista.setPrefSize(520, 360);
        Label vazio = new Label();
        lista.setPlaceholder(vazio);
        lista.setCellFactory(l -> new ListCell<Object>() {
            @Override
            protected void updateItem(Object item, boolean vazio) {
                super.updateItem(item, vazio);
                setStyle(null);
                if (vazio || item == null) { setText(null); return; }
                if (item instanceof String) {
                    setText((String) item);
                    setStyle("-fx-font-weight: bold; -fx-background-color: #D4F1E5;");
                    return;
                }
                Consulta c = (Consulta) item;
                Paciente p = App.pacientes.loadFromId(c.getPacienteId());
                setText("    " + c.getDataHora().toLocalTime() + " - " + c.getFim().toLocalTime() + "   "
                        + (p == null ? "?" : p.getnome())
                        + (c.temPreConsulta() ? "" : "   (sem pré-consulta)")
                        + (c.temPosConsulta() ? "   ✔ pós-consulta registrada" : ""));
            }
        });

        Runnable recarregar = () -> {
            LocalDate ini = segunda[0], fim = ini.plusDays(6);
            titulo.setText("Semana de " + ini.format(DATA) + " a " + fim.format(DATA));
            List<Object> itens = new ArrayList<>();
            LocalDate diaAtual = null;
            for (Consulta c : App.agendamento.consultasDoMedico(m.getId())) {
                LocalDate dia = c.getDataHora().toLocalDate();
                if (!c.isAtiva() || dia.isBefore(ini) || dia.isAfter(fim)) continue;
                if (!dia.equals(diaAtual)) {
                    diaAtual = dia;
                    String nomeDia = dia.getDayOfWeek().getDisplayName(TextStyle.FULL, PT_BR);
                    itens.add(nomeDia.substring(0, 1).toUpperCase() + nomeDia.substring(1) + ", " + dia.format(DATA));
                }
                itens.add(c);
            }
            lista.setItems(FXCollections.observableArrayList(itens));
            Consulta prox = proximaConsulta(m);
            vazio.setText("Nenhuma consulta nesta semana."
                    + (prox == null ? "" : "\nPróxima consulta: " + App.formatar(prox.getDataHora())));
        };
        recarregar.run();

        Button anterior = new Button("< Semana anterior");
        anterior.setOnAction(e -> { segunda[0] = segunda[0].minusWeeks(1); recarregar.run(); });
        Button atual = new Button("Esta semana");
        atual.setOnAction(e -> {
            segunda[0] = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            recarregar.run();
        });
        Button proxima = new Button("Próxima semana >");
        proxima.setOnAction(e -> { segunda[0] = segunda[0].plusWeeks(1); recarregar.run(); });

        Button abrir = new Button("Abrir consulta (pré e pós-consulta)");
        abrir.setDefaultButton(true);
        Runnable abrirSelecionada = () -> {
            Object sel = lista.getSelectionModel().getSelectedItem();
            if (!(sel instanceof Consulta)) { App.erro("Selecione uma consulta."); return; }
            abrirConsulta((Consulta) sel);
            recarregar.run();
        };
        abrir.setOnAction(e -> abrirSelecionada.run());
        lista.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && lista.getSelectionModel().getSelectedItem() instanceof Consulta)
                abrirSelecionada.run();
        });

        Button cancelar = new Button("Cancelar consulta selecionada");
        cancelar.setOnAction(e -> {
            Object sel = lista.getSelectionModel().getSelectedItem();
            if (!(sel instanceof Consulta)) { App.erro("Selecione uma consulta."); return; }
            Consulta c = (Consulta) sel;
            if (!App.confirmar("Cancelar a consulta de " + App.formatar(c.getDataHora()) + "?")) return;
            try {
                App.agendamento.cancelar(c);
            } catch (RuntimeException ex) {
                App.erro(ex.getMessage());
            }
            recarregar.run();
        });

        VBox caixa = new VBox(10, titulo, new HBox(8, anterior, atual, proxima), lista,
                new Label("Clique duas vezes numa consulta para abrir."), new HBox(8, abrir, cancelar));
        caixa.setPadding(new Insets(10));
        mostrarDialogo("Agenda da semana", caixa);
    }

    /** Cadastro e remoção dos blocos semanais de atendimento. */
    @FXML
    private void meusHorarios() {
        Medico m = App.medicoLogado;
        if (m == null) return;

        ListView<DisponibilidadeMedico> lista = new ListView<>();
        lista.setPrefSize(480, 180);
        lista.setPlaceholder(new Label("Nenhum horário cadastrado."));
        lista.setCellFactory(l -> new ListCell<DisponibilidadeMedico>() {
            @Override
            protected void updateItem(DisponibilidadeMedico d, boolean vazio) {
                super.updateItem(d, vazio);
                setText(vazio || d == null ? null : descrever(d));
            }
        });
        Runnable recarregar = () -> lista.setItems(
                FXCollections.observableArrayList(App.agendamento.listarDisponibilidades(m.getId())));
        recarregar.run();

        Button remover = new Button("Remover selecionado");
        remover.setOnAction(e -> {
            DisponibilidadeMedico d = lista.getSelectionModel().getSelectedItem();
            if (d == null) { App.erro("Selecione um horário."); return; }
            if (!App.confirmar("Remover " + descrever(d) + "?\nConsultas já marcadas não são canceladas.")) return;
            App.agendamento.removerDisponibilidade(d);
            recarregar.run();
        });

        ComboBox<DayOfWeek> dia = new ComboBox<>(FXCollections.observableArrayList(DayOfWeek.values()));
        dia.setConverter(new StringConverter<DayOfWeek>() {
            @Override public String toString(DayOfWeek d) { return d == null ? "" : d.getDisplayName(TextStyle.FULL, PT_BR); }
            @Override public DayOfWeek fromString(String s) { return null; }
        });
        TextField inicio = new TextField();
        inicio.setPromptText("08:00");
        TextField fim = new TextField();
        fim.setPromptText("12:00");
        TextField duracao = new TextField("30");
        DatePicker de = new DatePicker(LocalDate.now());
        DatePicker ate = new DatePicker();
        ate.setPromptText("sem data final");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(6);
        form.addRow(0, new Label("Dia da semana"), dia);
        form.addRow(1, new Label("Início (hh:mm)"), inicio);
        form.addRow(2, new Label("Fim (hh:mm)"), fim);
        form.addRow(3, new Label("Duração de cada consulta (min)"), duracao);
        form.addRow(4, new Label("Válido de"), de);
        form.addRow(5, new Label("Válido até"), ate);

        Button adicionar = new Button("Adicionar horário");
        adicionar.setOnAction(e -> {
            try {
                if (dia.getValue() == null) throw new IllegalArgumentException("Escolha o dia da semana");
                LocalTime hi = hora(inicio.getText(), "início");
                LocalTime hf = hora(fim.getText(), "fim");
                int dur;
                try {
                    dur = Integer.parseInt(duracao.getText().trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Duração deve ser um número de minutos");
                }
                App.agendamento.adicionarDisponibilidade(m.getId(), dia.getValue(), hi, hf, dur,
                        de.getValue(), ate.getValue());
                recarregar.run();
            } catch (IllegalArgumentException ex) {
                App.erro(ex.getMessage());
            }
        });

        VBox caixa = new VBox(10, new Label("Horários de atendimento:"), lista, remover,
                new Label("Novo horário:"), form, adicionar);
        caixa.setPadding(new Insets(10));
        mostrarDialogo("Meus horários", caixa);
    }

    @FXML
    private void voltar() { App.sair(); }

    /**
     * Ficha da consulta: dados do paciente, pré-formulário (somente leitura),
     * histórico de consultas anteriores do paciente e o pós-consulta editável.
     */
    private void abrirConsulta(Consulta c) {
        Paciente p = App.pacientes.loadFromId(c.getPacienteId());

        Label cabecalho = new Label((p == null ? "Paciente ?" : p.getnome())
                + (p != null && p.getIdade() >= 0 ? ", " + p.getIdade() + " anos" : "")
                + (p != null && p.getsexo() != null ? ", " + p.getsexo() : "")
                + "\nConsulta em " + App.formatar(c.getDataHora()));
        cabecalho.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TextArea pre = leitura(c.temPreConsulta()
                ? "Sintomas: " + c.getSintomas()
                  + "\nComeçaram: " + c.getInicioSintomas()
                  + "\nMedicamentos em uso: " + ouNada(c.getMedicamentosEmUso())
                  + "\nAlergias: " + ouNada(c.getAlergias())
                  + "\nObservações: " + ouNada(c.getObservacoesPaciente())
                : "O paciente não preencheu a pré-consulta.", 6);

        StringBuilder hist = new StringBuilder();
        for (Consulta antiga : App.agendamento.consultasDoPaciente(c.getPacienteId())) {
            if (antiga.getId() == c.getId() || !antiga.temPosConsulta()) continue;
            Medico med = App.medico(antiga.getMedicoId());
            hist.append(App.formatar(antiga.getDataHora())).append(" - ")
                .append(med == null ? "?" : med.getnome()).append("\n  Anotações: ").append(antiga.getAnotacoesMedico());
            if (!antiga.getDiagnostico().isEmpty()) hist.append("\n  Diagnóstico: ").append(antiga.getDiagnostico());
            if (!antiga.getPrescricao().isEmpty()) hist.append("\n  Prescrição: ").append(antiga.getPrescricao());
            hist.append("\n\n");
        }
        TextArea historico = leitura(hist.length() == 0 ? "Nenhum atendimento anterior registrado." : hist.toString().trim(), 4);

        TextArea anotacoes = editavel(c.getAnotacoesMedico(), "Exame, observações e especificações do paciente", 4);
        TextField diagnostico = new TextField(c.getDiagnostico());
        TextField prescricao = new TextField(c.getPrescricao());
        prescricao.setPromptText("Medicamentos, exames pedidos, orientações, retorno...");

        GridPane pos = new GridPane();
        pos.setHgap(8);
        pos.setVgap(6);
        pos.addRow(0, new Label("Anotações *"), anotacoes);
        pos.addRow(1, new Label("Diagnóstico"), diagnostico);
        pos.addRow(2, new Label("Prescrição"), prescricao);

        VBox caixa = new VBox(8, cabecalho,
                titulo("Pré-consulta (preenchida pelo paciente)"), pre,
                titulo("Histórico do paciente"), historico,
                titulo("Pós-consulta"), pos);
        caixa.setPadding(new Insets(10));
        caixa.setPrefWidth(560);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(App.getPalco());
        dialogo.setTitle("Consulta - " + (p == null ? "" : p.getnome()));
        dialogo.getDialogPane().setContent(caixa);
        ButtonType salvar = new ButtonType("Salvar pós-consulta", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(salvar, ButtonType.CLOSE);
        dialogo.getDialogPane().lookupButton(salvar).addEventFilter(ActionEvent.ACTION, e -> {
            try {
                App.agendamento.registrarPosConsulta(c, anotacoes.getText(), diagnostico.getText(), prescricao.getText());
                App.info("Pós-consulta salva.");
            } catch (RuntimeException ex) {
                App.erro(ex.getMessage());
                e.consume();
            }
        });
        dialogo.showAndWait();
    }

    // ------------------------------------------------------------------ auxiliares

    private static Label titulo(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
        return l;
    }

    private static TextArea leitura(String texto, int linhas) {
        TextArea a = editavel(texto, null, linhas);
        a.setEditable(false);
        a.setStyle("-fx-control-inner-background: #F1F5F9;");
        return a;
    }

    private static TextArea editavel(String texto, String dica, int linhas) {
        TextArea a = new TextArea(texto);
        a.setPromptText(dica);
        a.setPrefRowCount(linhas);
        a.setWrapText(true);
        return a;
    }

    private static String ouNada(String s) { return s.isEmpty() ? "nenhum(a) informado(a)" : s; }

    /** Próxima consulta ativa (a partir de agora), ou null. A lista já vem ordenada por data. */
    private static Consulta proximaConsulta(Medico m) {
        LocalDateTime agora = LocalDateTime.now();
        for (Consulta c : App.agendamento.consultasDoMedico(m.getId()))
            if (c.isAtiva() && c.getDataHora().isAfter(agora)) return c;
        return null;
    }

    /**
     * Semana mostrada ao abrir a agenda: a atual; mas se não sobrar nenhuma
     * consulta nesta semana (ex.: é sábado e a próxima é segunda), abre já na
     * semana da próxima consulta.
     */
    private static LocalDate semanaInicial(Medico m) {
        LocalDate esta = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Consulta prox = proximaConsulta(m);
        if (prox == null) return esta;
        LocalDate semanaDaProxima = prox.getDataHora().toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return semanaDaProxima.isAfter(esta) ? semanaDaProxima : esta;
    }

    private static LocalTime hora(String texto, String nome) {
        try {
            return LocalTime.parse(texto.trim().length() == 4 ? "0" + texto.trim() : texto.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Hora de " + nome + " inválida (use hh:mm)");
        }
    }

    private static String descrever(DisponibilidadeMedico d) {
        String periodo = (d.getValidoDe() == null ? "" : " de " + d.getValidoDe().format(DATA))
                + (d.getValidoAte() == null ? "" : " até " + d.getValidoAte().format(DATA));
        return d.getDiaSemana().getDisplayName(TextStyle.FULL, PT_BR) + ", " + d.getHoraInicio() + " às "
                + d.getHoraFim() + " (" + d.getDuracaoMinutos() + " min)" + periodo;
    }

    private static void mostrarDialogo(String titulo, javafx.scene.Node conteudo) {
        Dialog<Void> dialogo = new Dialog<>();
        dialogo.initOwner(App.getPalco());
        dialogo.setTitle(titulo);
        dialogo.getDialogPane().setContent(conteudo);
        dialogo.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialogo.showAndWait();
    }
}
