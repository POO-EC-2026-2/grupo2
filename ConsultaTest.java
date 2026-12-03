import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

public class ConsultaTest {

    @Test
    public void ct28_deveCalcularHorarioDeTerminoCorretamente() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 14, 0);
        Consulta consulta = new Consulta(1, 2, inicio, 45);

        LocalDateTime fimEsperado = LocalDateTime.of(2026, 12, 10, 14, 45);
        assertEquals(fimEsperado, consulta.getFim(), "O término deve ser exatamente início + duração em minutos.");
    }

    @Test
    public void ct29_deveAlterarEstadoParaCanceladaEInativarConsulta() {
        Consulta consulta = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);

        assertEquals(Consulta.AGENDADA, consulta.getStatus());
        assertTrue(consulta.isAtiva(), "Consulta recém-criada deve estar ativa.");

        consulta.cancelar();

        assertEquals(Consulta.CANCELADA, consulta.getStatus());
        assertFalse(consulta.isAtiva(), "Consulta cancelada não deve ser considerada ativa.");
    }

    @Test
    public void ct30_deveGerarToStringFormatadoSemErro() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 9, 30);
        Consulta consulta = new Consulta(1, 2, inicio, 30);

        String texto = consulta.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("AGENDADA"), "O toString deve exibir o status atual.");
        assertTrue(texto.contains("09:30"), "O toString deve conter o horário formatado.");
    }

    @Test
    public void ct31_naoDeveCriarConsultaComIdsNegativosOuZero() {
        LocalDateTime amanha = LocalDateTime.now().plusDays(1);

        assertThrows(IllegalArgumentException.class, () -> {
            new Consulta(-1, 10, amanha, 30);
        }, "Consulta não pode ter medicoId negativo.");

        assertThrows(IllegalArgumentException.class, () -> {
            new Consulta(1, -5, amanha, 30);
        }, "Consulta não pode ter pacienteId negativo.");

        assertThrows(IllegalArgumentException.class, () -> {
            new Consulta(0, 0, amanha, 30);
        }, "Consulta não pode ter IDs iguais a zero.");
    }

    @Test
    public void ct32_naoDeveCriarConsultaComDuracaoNegativaOuZero() {
        LocalDateTime amanha = LocalDateTime.now().plusDays(1);

        assertThrows(IllegalArgumentException.class, () -> {
            new Consulta(1, 10, amanha, 0);
        }, "Consulta não pode durar 0 minutos.");

        assertThrows(IllegalArgumentException.class, () -> {
            new Consulta(1, 10, amanha, -45);
        }, "Consulta não pode ter duração negativa (-45 min).");
    }

    @Test
    public void ct33_naoDeveCriarConsultaComDataHoraNula() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Consulta(1, 10, null, 30);
        }, "Consulta não pode ser criada sem dataHora.");
    }
}
