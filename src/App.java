import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

/**
 * Ponto de entrada da aplicação JavaFX.
 *
 * Guarda o que é compartilhado entre as telas: a conexão com o banco, os
 * repositórios/serviço (Model) e o "estado da sessão" (quem está logado,
 * médico/consulta escolhidos). Os controllers acessam tudo por aqui.
 *
 * No BlueJ: clique com o botão direito em App e escolha "Run JavaFX Application".
 */
public class App extends Application
{
    public static final String UNIDADE = "Hospital Grupo 2";
    public static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** CPF e senha da diretoria criada automaticamente quando o banco está vazio. */
    public static final String CPF_DIRETORIA_PADRAO = "11144477735";
    public static final String SENHA_DIRETORIA_PADRAO = "admin";

    private static Stage palco;
    private static Database database;

    // ------------------------------------------------------------- Model
    public static PacienteRepository pacientes;
    public static MedicoRepository medicos;
    public static DiretorRepository diretores;
    public static AgendamentoService agendamento;

    // ------------------------------------------------------------- sessão
    public static Paciente pacienteLogado;
    public static Medico medicoLogado;
    public static Diretor diretorLogado;
    public static Medico medicoSelecionado;
    public static Consulta consultaSelecionada;

    @Override
    public void start(Stage stage) {
        database = new Database("hospital.db");
        pacientes = new PacienteRepository(database);
        medicos = new MedicoRepository(database);
        diretores = new DiretorRepository(database);
        agendamento = new AgendamentoService(database);
        criarDiretoriaPadrao();

        palco = stage;
        palco.setTitle(UNIDADE);
        palco.setResizable(false);
        trocarTela("paginainicial.fxml");
        palco.show();
    }

    @Override
    public void stop() {
        if (database != null) database.close();
    }

    /** Sem nenhum usuário da diretoria não haveria como cadastrar ninguém. */
    private static void criarDiretoriaPadrao() {
        if (diretores.count() > 0) return;
        Diretor d = new Diretor();
        d.setnome("Diretoria");
        d.setCPF(CPF_DIRETORIA_PADRAO);
        d.setSenha(SENHA_DIRETORIA_PADRAO);
        diretores.create(d);
        System.out.println("Usuário da diretoria criado: CPF " + CPF_DIRETORIA_PADRAO
                + " / senha " + SENHA_DIRETORIA_PADRAO + " (troque depois)");
    }

    /** Troca a tela atual. O caminho é relativo à pasta view (ex.: "PACIENTE/leitos PACIENTE.fxml"). */
    public static void trocarTela(String caminho) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/" + caminho));
            Parent raiz = loader.load();
            palco.setScene(new Scene(raiz));
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            erro("Não foi possível abrir a tela " + caminho + ":\n" + e.getMessage());
        }
    }

    /** Sai da conta e volta para a tela inicial. */
    public static void sair() {
        pacienteLogado = null;
        medicoLogado = null;
        diretorLogado = null;
        medicoSelecionado = null;
        consultaSelecionada = null;
        trocarTela("paginainicial.fxml");
    }

    // ------------------------------------------------------------- utilitários

    public static String formatar(LocalDateTime dataHora) {
        return dataHora == null ? "" : dataHora.format(FORMATO_DATA_HORA);
    }

    /** Médico pelo id (null se não existir). */
    public static Medico medico(int id) {
        return id > 0 ? medicos.loadFromId(id) : null;
    }

    public static void erro(String mensagem) {
        mostrar(Alert.AlertType.ERROR, mensagem);
    }

    public static void info(String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, mensagem);
    }

    public static boolean confirmar(String mensagem) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.initOwner(palco);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType tipo, String mensagem) {
        Alert a = new Alert(tipo, mensagem, ButtonType.OK);
        a.setHeaderText(null);
        if (palco != null && palco.getScene() != null) a.initOwner(palco);
        a.showAndWait();
    }

    public static Stage getPalco() { return palco; }

    public static void main(String[] args) {
        launch(args);
    }
}
