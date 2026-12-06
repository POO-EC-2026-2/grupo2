package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class PaginaInicialControllerTest {

    private PaginaInicialController controller;

    @BeforeEach
    public void setUp() {
        controller = new PaginaInicialController();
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

    @Test
    public void ct316_FALHA_BACKEND_abrirPacienteEstouraNullPointerQuandoPalcoNaoEstaInicializado() {
        // BUG PARA O BACKEND: App.trocarTela() estoura NullPointerException se palco for null
        // em vez de lançar IllegalStateException informando que a interface não foi inicializada!
        assertThrows(IllegalStateException.class, () -> {
            Method m = PaginaInicialController.class.getDeclaredMethod("abrirPaciente");
            m.setAccessible(true);
            try {
                m.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: abrirPaciente() deveria lançar IllegalStateException controlada quando o palco gráfico for null.");
    }

    @Test
    public void ct317_FALHA_BACKEND_abrirDiretoriaEstouraNullPointerQuandoPalcoNaoEstaInicializado() {
        assertThrows(IllegalStateException.class, () -> {
            Method m = PaginaInicialController.class.getDeclaredMethod("abrirDiretoria");
            m.setAccessible(true);
            try {
                m.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: abrirDiretoria() deveria lançar IllegalStateException controlada quando o palco gráfico for null.");
    }
}
