package controller;

import model.persistencia.*;
import model.entidades.*;
import java.io.IOException;
import java.util.Optional;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.stage.Window;

public class App extends Application implements Navegador
{
    public static final String CPF_DIRETORIA_PADRAO = "11144477735";
    public static final String SENHA_DIRETORIA_PADRAO = "admin";

    private Stage palco;
    private Database database;
    private Contexto contexto;

    @Override
    public void start(Stage stage) {
        database = new Database("hospital.db");
        contexto = new Contexto(database, this);
        criarDiretoriaPadrao(contexto.diretores());

        palco = stage;
        palco.setTitle(Contexto.UNIDADE);
        palco.setResizable(false);
        trocarTela("paginainicial.fxml");
        palco.show();
    }

    @Override
    public void stop() {
        if (database != null) database.close();
    }

    static void criarDiretoriaPadrao(DiretorRepository diretores) {
        if (diretores.count() > 0) return;
        Diretor d = new Diretor();
        d.setnome("Diretoria");
        d.setCPF(CPF_DIRETORIA_PADRAO);
        d.setSenha(SENHA_DIRETORIA_PADRAO);
        diretores.create(d);
        System.out.println("Usuário da diretoria criado: CPF " + CPF_DIRETORIA_PADRAO
                + " / senha " + SENHA_DIRETORIA_PADRAO + " (troque depois)");
    }

    @Override
    public void trocarTela(String caminho) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/" + caminho));
            loader.setControllerFactory(this::criarController);
            Parent raiz = loader.load();
            palco.setScene(new Scene(raiz));
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            erro("Não foi possível abrir a tela " + caminho + ":\n" + e.getMessage());
        }
    }

    private Object criarController(Class<?> tipo) {
        try {
            return tipo.getConstructor(Contexto.class).newInstance(contexto);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("O controller " + tipo.getSimpleName()
                    + " precisa de um construtor público que receba Contexto", e);
        }
    }

    @Override
    public void sair() {
        contexto.sessao().limpar();
        trocarTela("paginainicial.fxml");
    }

    @Override
    public void erro(String mensagem) {
        mostrar(Alert.AlertType.ERROR, mensagem);
    }

    @Override
    public void info(String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, mensagem);
    }

    @Override
    public boolean confirmar(String mensagem) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.initOwner(palco);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }

    private void mostrar(Alert.AlertType tipo, String mensagem) {
        Alert a = new Alert(tipo, mensagem, ButtonType.OK);
        a.setHeaderText(null);
        if (palco != null && palco.getScene() != null) a.initOwner(palco);
        a.showAndWait();
    }

    @Override
    public Window getPalco() { return palco; }

    public static void main(String[] args) {
        launch(args);
    }
}
