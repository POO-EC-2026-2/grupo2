import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Lógica comum das três telas de login. Cada subclasse diz onde procurar o
 * usuário e para qual tela ir depois de entrar.
 */
public abstract class LoginController
{
    @FXML protected TextField campoCPF;
    @FXML protected PasswordField campoSenha;

    /** Procura o usuário pelo CPF no repositório certo (null se não existir). */
    protected abstract Usuario buscar(String cpf);

    /** Guarda o usuário na sessão e abre a página inicial dele. */
    protected abstract void abrirInicio(Usuario usuario);

    /** Tipo usado no "Criar conta" (CadastroDialog.PACIENTE/MEDICO); null = sem autocadastro. */
    protected String tipoCadastro() { return null; }

    @FXML
    protected void entrar() {
        String cpf = campoCPF.getText() == null ? "" : campoCPF.getText().trim();
        String senha = campoSenha.getText();
        if (cpf.isEmpty() || senha == null || senha.isEmpty()) {
            App.erro("Informe o CPF e a senha.");
            return;
        }
        try {
            Usuario u = buscar(cpf);
            if (u == null) {
                App.erro("Nenhuma conta com este CPF." + (tipoCadastro() != null
                        ? "\nClique em \"Criar conta\" para se cadastrar."
                        : "\nO cadastro é feito pela diretoria."));
                return;
            }
            if (!u.verificarSenha(senha)) {
                App.erro("Senha incorreta.");
                campoSenha.clear();
                return;
            }
            abrirInicio(u);
        } catch (RuntimeException e) {
            // antes um erro aqui era engolido e a tela simplesmente não fazia nada
            e.printStackTrace();
            App.erro("Erro ao entrar: " + e);
        }
    }

    @FXML
    protected void criarConta() {
        if (tipoCadastro() == null) return;
        CadastroDialog.abrir(tipoCadastro()).ifPresent(u -> {
            App.info("Conta criada! Bem-vindo(a), " + u.getnome() + ".");
            abrirInicio(u);
        });
    }

    @FXML
    protected void voltar() {
        App.trocarTela("paginainicial.fxml");
    }
}
