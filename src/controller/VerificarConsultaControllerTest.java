package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

public class VerificarConsultaControllerTest {
    private Database database;
    private Contexto ctx;
    private VerificarConsultaController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new VerificarConsultaController(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
        ctx.sessao().setConsultaSelecionada(null);
    }

    @Test
    public void ct274_deveInstanciarVerificarConsultaControllerEHerdarDeConsultaAgendadaController() {
        assertNotNull(controller, "VerificarConsultaController deve ser instanciável pelo FXMLLoader.");
        assertTrue(controller instanceof ConsultaAgendadaController,
                "VerificarConsultaController deve estender ConsultaAgendadaController.");
    }

    @Test
    public void ct275_devePossuirHandlersDePreFormularioECancelamentoDeConsulta() throws NoSuchMethodException {
        Method preForm = VerificarConsultaController.class.getDeclaredMethod("preFormulario");
        Method cancelar = VerificarConsultaController.class.getDeclaredMethod("cancelarConsulta");

        assertNotNull(preForm, "Deve existir o handler preFormulario() para editar os sintomas.");
        assertNotNull(cancelar, "Deve existir o handler cancelarConsulta() para cancelar o agendamento.");
    }

    @Test
    public void ct276_deveGarantirExistenciaDoArquivoFxmlDeVerificarOuCancelarConsulta() {
        assertNotNull(VerificarConsultaController.class.getResource("/view/PACIENTE/verificarconsultaagendada(ou cancelar ) PACIENTE.fxml"),
                "O FXML de verificar/cancelar consulta deve existir em /view/PACIENTE/.");
    }

    @Test
    public void ct277_FALHA_BACKEND_preFormularioEstouraNullPointerQuandoConsultaSelecionadaForNula() {
        ctx.sessao().setConsultaSelecionada(null);

        assertThrows(IllegalStateException.class, () -> {
            Method preForm = VerificarConsultaController.class.getDeclaredMethod("preFormulario");
            preForm.setAccessible(true);
            try {
                preForm.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: preFormulario() deveria lançar IllegalStateException quando ctx.sessao().getConsultaSelecionada() for null.");
    }

    @Test
    public void ct278_FALHA_BACKEND_cancelarConsultaNaoValidaConsultaNulaAntesDeExibirConfirmacao() {
        ctx.sessao().setConsultaSelecionada(null);

        assertThrows(IllegalStateException.class, () -> {
            Method cancelar = VerificarConsultaController.class.getDeclaredMethod("cancelarConsulta");
            cancelar.setAccessible(true);
            try {
                cancelar.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: cancelarConsulta() deveria validar consulta selecionada não nula antes de abrir alerta.");
    }

    @Test
    public void ct279_FALHA_BACKEND_cancelarConsultaPermiteTentarCancelarConsultaJaCanceladaNaTela() {
        Consulta cancelada = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);
        cancelada.cancelar();
        ctx.sessao().setConsultaSelecionada(cancelada);

        assertThrows(IllegalStateException.class, () -> {
            Method cancelar = VerificarConsultaController.class.getDeclaredMethod("cancelarConsulta");
            cancelar.setAccessible(true);
            try {
                cancelar.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG BACKEND: Deveria impedir abertura de cancelamento para consulta que já está cancelada.");
    }
}
