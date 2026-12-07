package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

public class ConsultasAntigasControllerTest {
    private Database database;
    private Contexto ctx;
    private ConsultasAntigasController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new ConsultasAntigasController(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    @Test
    public void ct307_deveMostrarConsultasPassadasOuNoMesmoInstanteEOcultarFuturasAtivas() {
        LocalDateTime agora = LocalDateTime.of(2026, 12, 10, 10, 0);

        Consulta passadaPorUmSegundo = new Consulta(1, 10, agora.minusSeconds(1), 30);
        Consulta noMesmoInstante = new Consulta(1, 10, agora, 30);
        Consulta futuraPorUmSegundo = new Consulta(1, 10, agora.plusSeconds(1), 30);

        assertTrue(controller.mostrar(passadaPorUmSegundo, agora),
                "Consulta que passou há 1 segundo deve aparecer nas consultas antigas.");
        assertTrue(controller.mostrar(noMesmoInstante, agora),
                "Consulta exatamente no instante atual (!isAfter) deve aparecer nas consultas antigas.");
        assertFalse(controller.mostrar(futuraPorUmSegundo, agora),
                "Consulta 1 segundo no futuro não deve aparecer como antiga.");
    }

    @Test
    public void ct308_deveMostrarConsultaCanceladaMesmoQuandoDataForFutura() {
        LocalDateTime agora = LocalDateTime.of(2026, 12, 10, 10, 0);
        Consulta futuraCancelada = new Consulta(1, 10, agora.plusMonths(6), 30);
        futuraCancelada.cancelar();

        assertTrue(controller.mostrar(futuraCancelada, agora),
                "Consulta cancelada deve aparecer no histórico mesmo que a data agendada fosse futura.");
    }

    @Test
    public void ct309_deveFormatarTextoDataComSufixoCanceladaApenasQuandoInativa() {
        LocalDateTime dt = LocalDateTime.of(2026, 12, 10, 14, 30);
        Consulta ativa = new Consulta(1, 10, dt, 30);
        Consulta cancelada = new Consulta(1, 10, dt, 30);
        cancelada.cancelar();

        assertEquals("10/12/2026 14:30", controller.textoData(ativa),
                "Consulta ativa não deve conter sufixo de cancelamento.");
        assertEquals("10/12/2026 14:30 (cancelada)", controller.textoData(cancelada),
                "Consulta cancelada deve exibir ' (cancelada)' após a data e hora.");
    }

    @Test
    public void ct310_deveRetornarMensagemDeListaVaziaCorreta() {
        assertEquals("Nenhuma consulta anterior.", controller.textoVazio(),
                "O texto de placeholder para lista vazia deve estar exato.");
    }

    @Test
    public void ct311_FALHA_BACKEND_mostrarEstouraNullPointerQuandoConsultaOuDataForNula() {
        LocalDateTime agora = LocalDateTime.now();
        Consulta c = new Consulta(1, 10, agora.minusDays(1), 30);

        assertThrows(IllegalArgumentException.class, () -> controller.mostrar(null, agora),
                "BUG BACKEND: mostrar(null, agora) deveria lançar IllegalArgumentException em vez de NullPointerException.");

        assertThrows(IllegalArgumentException.class, () -> controller.mostrar(c, null),
                "BUG BACKEND: mostrar(c, null) deveria lançar IllegalArgumentException em vez de NullPointerException.");
    }

    @Test
    public void ct312_FALHA_BACKEND_textoDataEstouraNullPointerQuandoConsultaForNula() {
        assertThrows(IllegalArgumentException.class, () -> controller.textoData(null),
                "BUG BACKEND: textoData(null) deveria lançar IllegalArgumentException em vez de NullPointerException.");
    }
}
