package controller;

import model.persistencia.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class PaginaInicialControllerTest {
    private Database database;
    private Contexto ctx;
    private PaginaInicialController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new PaginaInicialController(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    @Test
    public void ct313_deveInstanciarPaginaInicialControllerSemErro() {
        assertNotNull(controller,
                "PaginaInicialController deve possuir construtor padrão público para o FXMLLoader.");
    }

    @Test
    public void ct314_devePossuirTodosOsMetodosDeNavegacaoMapeadosParaFxml() throws NoSuchMethodException {
        Method abrirPaciente = PaginaInicialController.class.getDeclaredMethod("abrirPaciente");
        Method abrirMedico = PaginaInicialController.class.getDeclaredMethod("abrirMedico");
        Method abrirDiretoria = PaginaInicialController.class.getDeclaredMethod("abrirDiretoria");

        assertNotNull(abrirPaciente, "Deve existir o handler abrirPaciente().");
        assertNotNull(abrirMedico, "Deve existir o handler abrirMedico().");
        assertNotNull(abrirDiretoria, "Deve existir o handler abrirDiretoria().");
    }

    @Test
    public void ct315_deveGarantirQueOsArquivosFxmlDeDestinoExistemNosRecursos() {
        assertNotNull(PaginaInicialController.class.getResource("/view/loginPACIENTE.fxml"),
                "O arquivo /view/loginPACIENTE.fxml deve existir nos recursos.");
        assertNotNull(PaginaInicialController.class.getResource("/view/loginMÉDICO.fxml"),
                "O arquivo /view/loginMÉDICO.fxml deve existir nos recursos.");
        assertNotNull(PaginaInicialController.class.getResource("/view/loginDIRETORIA.fxml"),
                "O arquivo /view/loginDIRETORIA.fxml deve existir nos recursos.");
    }


}
