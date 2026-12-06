package controller;

import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

public class ConsultasAgendadasControllerTest {
    private ConsultasAgendadasController controller;

    @BeforeEach
    public void setUp() {
        controller = new ConsultasAgendadasController();
    }

    @Test
    public void ct122_deveMostrarApenasConsultasAtivasEFuturas() {
        LocalDateTime agora = LocalDateTime.of(2026, 12, 10, 10, 0);

        Consulta futuraAtiva = new Consulta(1, 10, agora.plusMinutes(1), 30);
        Consulta futuraCancelada = new Consulta(1, 10, agora.plusHours(2), 30);
        futuraCancelada.cancelar();
        Consulta noMesmoInstante = new Consulta(1, 10, agora, 30);
        Consulta passadaAtiva = new Consulta(1, 10, agora.minusMinutes(1), 30);

        assertTrue(controller.mostrar(futuraAtiva, agora),
                "Consulta ativa com horário futuro deve ser exibida na tela de consultas agendadas.");
        assertFalse(controller.mostrar(futuraCancelada, agora),
                "Consulta futura já cancelada não deve aparecer como agendada.");
        assertFalse(controller.mostrar(noMesmoInstante, agora),
                "Consulta exatamente no instante atual (!isAfter) não deve aparecer como futura.");
        assertFalse(controller.mostrar(passadaAtiva, agora),
                "Consulta com horário já passado não deve aparecer na lista de agendadas.");
    }

    @Test
    public void ct123_deveFormatarTextoDataSemSufixoDeCancelada() {
        LocalDateTime dataHora = LocalDateTime.of(2026, 12, 25, 9, 15);
        Consulta futuraAtiva = new Consulta(1, 10, dataHora, 30);

        assertEquals("25/12/2026 09:15", controller.textoData(futuraAtiva),
                "Consultas agendadas devem exibir apenas data e hora formatadas no padrão dd/MM/yyyy HH:mm.");
    }

    @Test
    public void ct124_deveRetornarMensagemDeListaVaziaCorreta() {
        assertEquals("Você não tem consultas agendadas.", controller.textoVazio(),
                "A mensagem exibida quando não há consultas futuras agendadas deve estar correta.");
    }
}
