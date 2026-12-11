package controller;

import model.persistencia.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class PacienteHomeControllerTest {
    private Database database;
    private Contexto ctx;
    private PacienteHomeController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new PacienteHomeController(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
        ctx.sessao().setPacienteLogado(null);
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


}
