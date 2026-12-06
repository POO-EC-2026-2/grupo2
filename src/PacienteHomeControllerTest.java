package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class PacienteHomeControllerTest {

    private PacienteHomeController controller;

    @BeforeEach
    public void setUp() {
        controller = new PacienteHomeController();
    }

    @AfterEach
    public void tearDown() {
        App.pacienteLogado = null;
    }

    @Test
    public void ct318_deveInstanciarPacienteHomeControllerSemErro() {
        assertNotNull(controller,
                "PacienteHomeController deve ser instanciável pelo FXMLLoader.");
    }

    @Test
    public void ct319_devePossuirTodosOsHandlersDoMenuDoPaciente() throws NoSuchMethodException {
        Method agendar = PacienteHomeController.class.getDeclaredMethod("agendarConsulta");
        Method agendadas = PacienteHomeController.class.getDeclaredMethod("consultasAgendadas");
        Method anteriores = PacienteHomeController.class.getDeclaredMethod("consultasAnteriores");
        Method voltar = PacienteHomeController.class.getDeclaredMethod("voltar");

        assertNotNull(agendar, "Deve existir o handler agendarConsulta().");
        assertNotNull(agendadas, "Deve existir o handler consultasAgendadas().");
        assertNotNull(anteriores, "Deve existir o handler consultasAnteriores().");
        assertNotNull(voltar, "Deve existir o handler voltar().");
    }

    @Test
    public void ct320_deveGarantirQueAsTelasFxmlDoPacienteExistemNoClassPath() {
        assertNotNull(PacienteHomeController.class.getResource("/view/PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml"),
                "Tela de seleção de médico deve existir.");
        assertNotNull(PacienteHomeController.class.getResource("/view/PACIENTE/verconsultasagendadas PACIENTE.fxml"),
                "Tela de consultas agendadas deve existir.");
        assertNotNull(PacienteHomeController.class.getResource("/view/PACIENTE/verconsultasantigas PACIENTE.fxml"),
                "Tela de consultas anteriores deve existir.");
    }

    @Test
    public void ct321_FALHA_BACKEND_agendarConsultaNaoValidaSePacienteEstaLogadoAntesDeNavegar() {
        App.pacienteLogado = null;

        // BUG PARA O BACKEND: Não valida se App.pacienteLogado != null antes de abrir tela de agendamento!
        assertThrows(IllegalStateException.class, () -> {
            Method m = PacienteHomeController.class.getDeclaredMethod("agendarConsulta");
            m.setAccessible(true);
            try {
                m.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: agendarConsulta() deveria bloquear navegação com IllegalStateException quando App.pacienteLogado for null.");
    }

    @Test
    public void ct322_FALHA_BACKEND_consultasAgendadasNaoValidaSessaoAtivaDoPaciente() {
        App.pacienteLogado = null;

        assertThrows(IllegalStateException.class, () -> {
            Method m = PacienteHomeController.class.getDeclaredMethod("consultasAgendadas");
            m.setAccessible(true);
            try {
                m.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: consultasAgendadas() deveria exigir App.pacienteLogado != null antes de trocar de tela.");
    }
}
