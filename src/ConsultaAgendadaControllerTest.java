package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

public class ConsultaAgendadaControllerTest {

    private ConsultaAgendadaController controller;

    @BeforeEach
    public void setUp() {
        controller = new ConsultaAgendadaController();
    }

    @AfterEach
    public void tearDown() {
        App.consultaSelecionada = null;
        App.medicos = null;
        App.pacienteLogado = null;
    }

    @Test
    public void ct333_deveInstanciarConsultaAgendadaControllerSemErro() {
        assertNotNull(controller,
                "ConsultaAgendadaController deve possuir construtor padrão.");
    }

    @Test
    public void ct334_deveRetornarSemErroQuandoConsultaSelecionadaForNulaEmInitialize() {
        App.consultaSelecionada = null;

        assertDoesNotThrow(() -> controller.initialize(),
                "Quando App.consultaSelecionada for null, initialize() deve retornar antecipadamente sem NullPointerException.");
    }

    @Test
    public void ct335_devePossuirTodosOsComponentesFxmlDeExibicaoDaConsulta() throws NoSuchFieldException {
        Field unidade = ConsultaAgendadaController.class.getDeclaredField("labelUnidade");
        Field medico = ConsultaAgendadaController.class.getDeclaredField("labelMedico");
        Field especialidade = ConsultaAgendadaController.class.getDeclaredField("labelEspecialidade");
        Field data = ConsultaAgendadaController.class.getDeclaredField("campoData");

        assertNotNull(unidade);
        assertNotNull(medico);
        assertNotNull(especialidade);
        assertNotNull(data);
    }

    @Test
    public void ct336_devePossuirMetodoVoltarParaMenuDoPaciente() throws NoSuchMethodException {
        Method voltar = ConsultaAgendadaController.class.getDeclaredMethod("voltar");
        assertNotNull(voltar, "Deve existir o método voltar().");
    }

    @Test
    public void ct337_FALHA_BACKEND_initializeEstouraNullPointerQuandoConsultaExisteMasLabelsFxmlSaoNulos() {
        Database db = new Database(":memory:");
        try {
            App.medicos = new MedicoRepository(db);
            App.consultaSelecionada = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);

            // BUG PARA O BACKEND: Quando App.consultaSelecionada != null, initialize() acessa labelUnidade.setText() sem checar null!
            assertThrows(IllegalStateException.class, () -> controller.initialize(),
                    "BUG BACKEND: initialize() deveria validar componentes FXML antes de invocar setText().");
        } finally {
            db.close();
        }
    }

    @Test
    public void ct338_FALHA_BACKEND_voltarNaoValidaSePalcoJavaFxFoiIniciado() {
        assertThrows(IllegalStateException.class, () -> {
            Method voltar = ConsultaAgendadaController.class.getDeclaredMethod("voltar");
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
