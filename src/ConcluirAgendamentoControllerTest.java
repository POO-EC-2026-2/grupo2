package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ConcluirAgendamentoControllerTest {

    private ConcluirAgendamentoController controller;

    @BeforeEach
    public void setUp() {
        controller = new ConcluirAgendamentoController();
    }

    @AfterEach
    public void tearDown() {
        App.medicoSelecionado = null;
        App.pacienteLogado = null;
        App.consultaSelecionada = null;
        App.agendamento = null;
    }

    @Test
    public void ct267_deveInstanciarConcluirAgendamentoControllerSemErro() {
        assertNotNull(controller,
                "ConcluirAgendamentoController deve possuir construtor público padrão.");
    }

    @Test
    public void ct268_devePossuirTodosOsCamposFxmlObrigatoriosDoFormularioDeAgendamento() throws NoSuchFieldException {
        Field labelUnidade = ConcluirAgendamentoController.class.getDeclaredField("labelUnidade");
        Field labelMedico = ConcluirAgendamentoController.class.getDeclaredField("labelMedico");
        Field labelEspecialidade = ConcluirAgendamentoController.class.getDeclaredField("labelEspecialidade");
        Field campoData = ConcluirAgendamentoController.class.getDeclaredField("campoData");
        Field comboHorario = ConcluirAgendamentoController.class.getDeclaredField("comboHorario");

        assertNotNull(labelUnidade, "Deve existir o campo labelUnidade.");
        assertNotNull(labelMedico, "Deve existir o campo labelMedico.");
        assertNotNull(labelEspecialidade, "Deve existir o campo labelEspecialidade.");
        assertNotNull(campoData, "Deve existir o DatePicker campoData.");
        assertNotNull(comboHorario, "Deve existir o ComboBox comboHorario.");
    }

    @Test
    public void ct269_devePossuirHandlersConcluirEVoltarMapeadosParaFxml() throws NoSuchMethodException {
        Method concluir = ConcluirAgendamentoController.class.getDeclaredMethod("concluir");
        Method voltar = ConcluirAgendamentoController.class.getDeclaredMethod("voltar");

        assertNotNull(concluir, "Deve existir o handler concluir() para confirmar a consulta.");
        assertNotNull(voltar, "Deve existir o handler voltar() para retornar à seleção de médico.");
    }

    @Test
    public void ct270_deveGarantirExistenciaDosArquivosFxmlDeDestino() {
        assertNotNull(ConcluirAgendamentoController.class.getResource("/view/PACIENTE/consultaagendada PACIENTE.fxml"),
                "A tela de confirmação de consulta agendada deve existir em /view/PACIENTE/.");
        assertNotNull(ConcluirAgendamentoController.class.getResource("/view/PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml"),
                "A tela anterior de seleção de médico deve existir em /view/PACIENTE/.");
    }

    @Test
    public void ct271_FALHA_BACKEND_initializeEstouraNullPointerQuandoMedicoSelecionadoForNulo() {
        App.medicoSelecionado = null;

        // BUG PARA O BACKEND: initialize() acessa App.medicoSelecionado.getnome() sem validar se médico foi selecionado!
        assertThrows(IllegalStateException.class, () -> {
            controller.initialize();
        }, "BUG BACKEND: initialize() deveria lançar IllegalStateException se App.medicoSelecionado for null, mas estoura NullPointerException.");
    }

    @Test
    public void ct272_FALHA_BACKEND_concluirEstouraNullPointerQuandoPacienteLogadoForNulo() {
        App.pacienteLogado = null;
        App.medicoSelecionado = new Medico();

        // BUG PARA O BACKEND: concluir() tenta acessar App.pacienteLogado.getId() ou comboHorario sem validar sessão!
        assertThrows(IllegalStateException.class, () -> {
            Method concluir = ConcluirAgendamentoController.class.getDeclaredMethod("concluir");
            concluir.setAccessible(true);
            try {
                concluir.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: concluir() deveria validar se App.pacienteLogado != null antes de processar o agendamento.");
    }

    @Test
    public void ct273_FALHA_BACKEND_voltarNaoValidaPalcoNuloAntesDeTrocarTela() {
        assertThrows(IllegalStateException.class, () -> {
            Method voltar = ConcluirAgendamentoController.class.getDeclaredMethod("voltar");
            voltar.setAccessible(true);
            try {
                voltar.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: voltar() deveria lançar IllegalStateException controlada quando o palco gráfico for nulo.");
    }
}
