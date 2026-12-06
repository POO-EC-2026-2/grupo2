import javafx.fxml.FXML;

/** Tela inicial: escolha do tipo de acesso (view/paginainicial.fxml). */
public class PaginaInicialController
{
    @FXML
    private void abrirPaciente() { App.trocarTela("loginPACIENTE.fxml"); }

    @FXML
    private void abrirMedico() { App.trocarTela("loginMÉDICO.fxml"); }

    @FXML
    private void abrirDiretoria() { App.trocarTela("loginDIRETORIA.fxml"); }
}
