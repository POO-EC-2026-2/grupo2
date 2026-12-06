package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class SelecionarMedicoControllerTest {

    private SelecionarMedicoController controller;

    @BeforeEach
    public void setUp() {
        controller = new SelecionarMedicoController();
    }

    @AfterEach
    public void tearDown() {
        App.medicos = null;
        App.medicoSelecionado = null;
        App.pacienteLogado = null;
    }

    @Test
    public void ct260_deveInstanciarSelecionarMedicoControllerComConstrutorPadrao() {
        assertNotNull(controller,
                "SelecionarMedicoController deve ser instanciável pelo FXMLLoader sem argumentos.");
    }

    @Test
    public void ct261_devePossuirCampoFxmlListaDeMedicos() throws NoSuchFieldException {
        Field lista = SelecionarMedicoController.class.getDeclaredField("lista");
        assertNotNull(lista, "Deve existir o atributo ListView<Medico> lista mapeado para o FXML.");
    }

    @Test
    public void ct262_devePossuirMetodosDeAcaoInitializeEVoltar() throws NoSuchMethodException {
        Method init = SelecionarMedicoController.class.getDeclaredMethod("initialize");
        Method voltar = SelecionarMedicoController.class.getDeclaredMethod("voltar");

        assertNotNull(init, "Deve existir o método initialize() para carregar os médicos.");
        assertNotNull(voltar, "Deve existir o método voltar() para retornar ao menu do paciente.");
    }

    @Test
    public void ct263_deveGarantirExistenciaDosArquivosFxmlDeOrigemEDestino() {
        assertNotNull(SelecionarMedicoController.class.getResource("/view/PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml"),
                "O FXML da tela de seleção de médico deve existir em /view/PACIENTE/.");
        assertNotNull(SelecionarMedicoController.class.getResource("/view/PACIENTE/concluiragendamento PACIENTE.fxml"),
                "O FXML de conclusão de agendamento (próximo passo) deve existir em /view/PACIENTE/.");
    }

    @Test
    public void ct264_FALHA_BACKEND_initializeEstouraNullPointerQuandoRepositorioMedicosForNulo() {
        App.medicos = null;

        // BUG PARA O BACKEND: initialize() chama App.medicos.loadAll() sem validar if (App.medicos == null)!
        assertThrows(IllegalStateException.class, () -> {
            controller.initialize();
        }, "BUG BACKEND: initialize() deveria lançar IllegalStateException se App.medicos for null, mas estoura NullPointerException.");
    }

    @Test
    public void ct265_FALHA_BACKEND_initializeEstouraNullPointerQuandoListaFxmlNaoForInjetada() {
        Database db = new Database(":memory:");
        try {
            App.medicos = new MedicoRepository(db);

            // BUG PARA O BACKEND: Mesmo com banco válido, chama lista.setItems(...) sem validar if (lista != null)!
            assertThrows(IllegalStateException.class, () -> {
                controller.initialize();
            }, "BUG BACKEND: initialize() deveria validar se o componente FXML 'lista' foi injetado.");
        } finally {
            db.close();
        }
    }

    @Test
    public void ct266_FALHA_BACKEND_voltarNaoValidaSePalcoJavaFxFoiInicializado() {
        // BUG PARA O BACKEND: Acionar voltar() sem palco gráfico ativo estoura NullPointerException em App.trocarTela().
        assertThrows(IllegalStateException.class, () -> {
            Method voltar = SelecionarMedicoController.class.getDeclaredMethod("voltar");
            voltar.setAccessible(true);
            try {
                voltar.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: voltar() deveria lançar IllegalStateException controlada quando o palco for nulo.");
    }
}
