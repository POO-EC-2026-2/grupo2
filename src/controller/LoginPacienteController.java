package controller;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import model.entidades.*;
public class LoginPacienteController extends LoginController
{
    public LoginPacienteController(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected Usuario buscar(String cpf) { return ctx.pacientes().loadByCPF(cpf); }

    @Override
    protected String tipoCadastro() { return CadastroDialog.PACIENTE; }

    @Override
    protected void abrirInicio(Usuario usuario) {
        sessao().setPacienteLogado((Paciente) usuario);
        navegador().trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }


@FXML
protected void alterarSenha() {
    String cpf = campoCPF.getText();

    if (cpf == null || cpf.isBlank()) {
        navegador().erro("Informe seu CPF no campo de login.");
        return;
    }

    Paciente paciente = ctx.pacientes().loadByCPF(cpf);

    if (paciente == null) {
        navegador().erro("Não foi encontrado um paciente com esse CPF.");
        return;
    }

    PasswordField senhaAtual = new PasswordField();
    PasswordField novaSenha = new PasswordField();
    PasswordField confirmarSenha = new PasswordField();

    senhaAtual.setPromptText("Senha atual");
    novaSenha.setPromptText("Nova senha");
    confirmarSenha.setPromptText("Confirme a nova senha");

    GridPane form = new GridPane();
    form.setHgap(8);
    form.setVgap(8);

    form.addRow(0, new Label("Senha atual"), senhaAtual);
    form.addRow(1, new Label("Nova senha"), novaSenha);
    form.addRow(2, new Label("Confirmar senha"), confirmarSenha);

    Dialog<ButtonType> dialogo = new Dialog<>();
    dialogo.initOwner(ctx.navegador().getPalco());
    dialogo.setTitle("Alterar senha");
    dialogo.getDialogPane().setContent(form);
    dialogo.getDialogPane().getButtonTypes().addAll(
        ButtonType.OK, ButtonType.CANCEL
    );

    boolean[] alterada = {false};

    dialogo.getDialogPane().lookupButton(ButtonType.OK)
        .addEventFilter(ActionEvent.ACTION, e -> {
            try {
                if (senhaAtual.getText().isBlank()
                    || novaSenha.getText().isBlank()
                    || confirmarSenha.getText().isBlank()) {
                    throw new IllegalArgumentException(
                        "Preencha todos os campos."
                    );
                }

                if (!novaSenha.getText().equals(confirmarSenha.getText())) {
                    throw new IllegalArgumentException(
                        "A confirmação da nova senha não confere."
                    );
                }

                paciente.alterarSenha(
                    senhaAtual.getText(),
                    novaSenha.getText()
                );

                ctx.pacientes().update(paciente);
                alterada[0] = true;

            } catch (RuntimeException ex) {
                navegador().erro(
                    ex.getMessage() != null
                        ? ex.getMessage()
                        : ex.toString()
                );
                e.consume();
            }
        });

    dialogo.showAndWait();

    if (alterada[0]) {
        navegador().info("Senha alterada com sucesso.");
    }
}

}
