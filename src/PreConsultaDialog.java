import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * Pré-formulário que o paciente preenche ao marcar a consulta (sintomas,
 * quando começaram, medicamentos, alergias e observações).
 */
public class PreConsultaDialog
{
    /**
     * Abre o formulário.
     * @param existente consulta para preencher os campos (edição) ou null
     * @param acao recebe {sintomas, inicio, medicamentos, alergias, observacoes};
     *             se lançar exceção, a mensagem aparece e o formulário continua aberto
     * @return true se a ação foi concluída, false se o paciente cancelou
     */
    public static boolean abrir(String titulo, Consulta existente, Consumer<String[]> acao) {
        TextArea sintomas = area("Ex.: dor de cabeça forte, febre de 38 °C, enjoo");
        TextField inicio = new TextField();
        inicio.setPromptText("Ex.: há 3 dias, desde 01/12");
        TextField medicamentos = new TextField();
        medicamentos.setPromptText("Ex.: dipirona 500 mg (deixe em branco se nenhum)");
        TextField alergias = new TextField();
        alergias.setPromptText("Ex.: penicilina (deixe em branco se nenhuma)");
        TextArea observacoes = area("Algo mais que o médico deva saber");

        if (existente != null && existente.temPreConsulta()) {
            sintomas.setText(existente.getSintomas());
            inicio.setText(existente.getInicioSintomas());
            medicamentos.setText(existente.getMedicamentosEmUso());
            alergias.setText(existente.getAlergias());
            observacoes.setText(existente.getObservacoesPaciente());
        }

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Quais são os sintomas? *"), sintomas);
        form.addRow(1, new Label("Quando começaram? *"), inicio);
        form.addRow(2, new Label("Medicamentos em uso"), medicamentos);
        form.addRow(3, new Label("Alergias"), alergias);
        form.addRow(4, new Label("Observações"), observacoes);
        form.add(new Label("* obrigatório"), 1, 5);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(App.getPalco());
        dialogo.setTitle(titulo);
        dialogo.setHeaderText("Conte ao médico como você está se sentindo.");
        dialogo.getDialogPane().setContent(form);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        boolean[] ok = { false };
        dialogo.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, e -> {
            try {
                acao.accept(new String[] { sintomas.getText(), inicio.getText(), medicamentos.getText(),
                        alergias.getText(), observacoes.getText() });
                ok[0] = true;
            } catch (RuntimeException ex) {
                App.erro(ex.getMessage());
                e.consume();
            }
        });
        dialogo.showAndWait();
        return ok[0];
    }

    private static TextArea area(String dica) {
        TextArea a = new TextArea();
        a.setPromptText(dica);
        a.setPrefRowCount(3);
        a.setPrefColumnCount(30);
        a.setWrapText(true);
        return a;
    }
}
