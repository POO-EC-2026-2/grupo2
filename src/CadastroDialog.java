import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * Formulário de cadastro de Paciente ou Médico.
 * Usado pela diretoria ("Cadastro geral") e pelo botão "Criar conta" das telas de login.
 */
public class CadastroDialog
{
    public static final String PACIENTE = "Paciente";
    public static final String MEDICO = "Médico";

    /**
     * Abre o formulário e salva no banco.
     * @param tipoFixo PACIENTE ou MEDICO para travar o tipo; null para deixar escolher
     * @return o usuário cadastrado, ou vazio se cancelou
     */
    public static Optional<Usuario> abrir(String tipoFixo) {
        ComboBox<String> tipo = new ComboBox<>(FXCollections.observableArrayList(PACIENTE, MEDICO));
        tipo.setValue(tipoFixo == null ? PACIENTE : tipoFixo);
        tipo.setDisable(tipoFixo != null);
        TextField nome = new TextField();
        TextField cpf = new TextField();
        cpf.setPromptText("000.000.000-00");
        DatePicker nascimento = new DatePicker();
        nascimento.setPromptText("dd/mm/aaaa");
        ComboBox<String> sexo = new ComboBox<>(FXCollections.observableArrayList("Feminino", "Masculino", "Outro"));
        TextField endereco = new TextField();
        PasswordField senha = new PasswordField();
        PasswordField senha2 = new PasswordField();
        TextField crm = new TextField();
        ComboBox<String> uf = new ComboBox<>(FXCollections.observableArrayList(Medico.UFS));
        TextField especialidade = new TextField();

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(6);
        int l = 0;
        form.addRow(l++, new Label("Tipo"), tipo);
        form.addRow(l++, new Label("Nome completo"), nome);
        form.addRow(l++, new Label("CPF"), cpf);
        form.addRow(l++, new Label("Data de nascimento"), nascimento);
        form.addRow(l++, new Label("Sexo"), sexo);
        form.addRow(l++, new Label("Endereço"), endereco);
        form.addRow(l++, new Label("Senha (mín. 4)"), senha);
        form.addRow(l++, new Label("Repita a senha"), senha2);
        Node[] soMedico = { new Label("CRM"), crm, new Label("UF do CRM"), uf, new Label("Especialidade"), especialidade };
        form.addRow(l++, soMedico[0], soMedico[1]);
        form.addRow(l++, soMedico[2], soMedico[3]);
        form.addRow(l++, soMedico[4], soMedico[5]);
        Runnable ajustar = () -> {
            boolean medico = MEDICO.equals(tipo.getValue());
            for (Node n : soMedico) { n.setVisible(medico); n.setManaged(medico); }
            if (form.getScene() != null) form.getScene().getWindow().sizeToScene();
        };
        tipo.setOnAction(e -> ajustar.run());
        ajustar.run();

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(App.getPalco());
        dialogo.setTitle(tipoFixo == null ? "Cadastro geral" : "Criar conta - " + tipoFixo);
        dialogo.getDialogPane().setContent(form);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Usuario[] criado = new Usuario[1];
        // valida ao clicar em OK; se der erro, mostra a mensagem e mantém o formulário aberto
        dialogo.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, e -> {
            try {
                Usuario u = MEDICO.equals(tipo.getValue()) ? new Medico() : new Paciente();
                u.setnome(nome.getText());
                u.setCPF(cpf.getText());
                // o DatePicker só guarda o texto digitado quando perde o foco; força a leitura
                if (!nascimento.getEditor().getText().isBlank())
                    nascimento.setValue(nascimento.getConverter().fromString(nascimento.getEditor().getText()));
                if (nascimento.getValue() == null)
                    throw new IllegalArgumentException("Data de nascimento é obrigatória");
                u.setBirthday(Date.from(nascimento.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()));
                u.setsexo(sexo.getValue());
                u.setendereco(endereco.getText());
                if (!senha.getText().equals(senha2.getText()))
                    throw new IllegalArgumentException("As senhas não conferem");
                u.setSenha(senha.getText());
                if (u instanceof Medico) {
                    Medico m = (Medico) u;
                    m.setCRM(crm.getText());
                    m.setufcrm(uf.getValue());
                    m.setEspecialidade(especialidade.getText());
                    App.medicos.create(m);
                } else {
                    App.pacientes.create((Paciente) u);
                }
                criado[0] = u;
            } catch (RuntimeException ex) {
                App.erro(ex.getMessage() != null ? ex.getMessage() : ex.toString());
                e.consume();
            }
        });
        dialogo.showAndWait();
        return Optional.ofNullable(criado[0]);
    }
}
