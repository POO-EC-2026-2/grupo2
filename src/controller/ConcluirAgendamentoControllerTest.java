package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ConcluirAgendamentoControllerTest {
    private Database database;
    private Contexto ctx;
    private ConcluirAgendamentoController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new ConcluirAgendamentoController(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
        ctx.sessao().setMedicoSelecionado(null);
        ctx.sessao().setPacienteLogado(null);
        ctx.sessao().setConsultaSelecionada(null);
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
        ctx.sessao().setMedicoSelecionado(null);

        assertThrows(IllegalStateException.class, () -> {
            controller.initialize();
        }, "BUG BACKEND: initialize() deveria lançar IllegalStateException se ctx.sessao().getMedicoSelecionado() for null, mas estoura NullPointerException.");
    }

    @Test
    public void ct272_FALHA_BACKEND_concluirEstouraNullPointerQuandoPacienteLogadoForNulo() {
        ctx.sessao().setPacienteLogado(null);
        ctx.sessao().setMedicoSelecionado(new Medico());

        assertThrows(IllegalStateException.class, () -> {
            Method concluir = ConcluirAgendamentoController.class.getDeclaredMethod("concluir");
            concluir.setAccessible(true);
            try {
                concluir.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: concluir() deveria validar se ctx.sessao().getPacienteLogado() != null antes de processar o agendamento.");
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
