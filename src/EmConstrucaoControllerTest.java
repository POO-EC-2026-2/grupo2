package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class EmConstrucaoControllerTest {

    private EmConstrucaoController controller;

    @BeforeEach
    public void setUp() {
        controller = new EmConstrucaoController();
    }

    @Test
    public void ct329_deveInstanciarEmConstrucaoControllerSemErro() {
        assertNotNull(controller,
                "EmConstrucaoController deve possuir construtor público padrão.");
    }

    @Test
    public void ct330_devePossuirTabelaFxmlEMetodoVoltarParaMenuPaciente() throws NoSuchFieldException, NoSuchMethodException {
        Field tabela = EmConstrucaoController.class.getDeclaredField("tabela");
        Method voltar = EmConstrucaoController.class.getDeclaredMethod("voltar");

        assertNotNull(tabela, "Deve possuir o campo TableView tabela.");
        assertNotNull(voltar, "Deve possuir o método voltar().");
    }

    @Test
    public void ct331_FALHA_BACKEND_initializeEstouraNullPointerQuandoTabelaFxmlNaoForInjetada() {
        // BUG PARA O BACKEND: initialize() chama tabela.setPlaceholder(...) sem validar if (tabela != null)!
        assertThrows(IllegalStateException.class, () -> {
            controller.initialize();
        }, "BUG BACKEND: initialize() deveria lançar IllegalStateException controlada se tabela FXML for null.");
    }

    @Test
    public void ct332_FALHA_BACKEND_voltarEstouraNullPointerQuandoPalcoNaoFoiInicializado() {
        assertThrows(IllegalStateException.class, () -> {
            Method voltar = EmConstrucaoController.class.getDeclaredMethod("voltar");
            voltar.setAccessible(true);
            try {
                voltar.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: voltar() deveria lançar IllegalStateException controlada quando o palco gráfico for null.");
    }
}
