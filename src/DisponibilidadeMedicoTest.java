import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class DisponibilidadeMedicoTest {

    @Test
    public void ct34_deveCriarDisponibilidadeValidaEVerificarGetters() {
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);

        DisponibilidadeMedico disp = new DisponibilidadeMedico(
                10, DayOfWeek.FRIDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, inicio, fim);

        assertEquals(DayOfWeek.FRIDAY, disp.getDiaSemana());
        assertEquals(LocalTime.of(8, 0), disp.getHoraInicio());
        assertEquals(LocalTime.of(12, 0), disp.getHoraFim());
        assertEquals(30, disp.getDuracaoMinutos());
        assertEquals(inicio, disp.getValidoDe());
        assertEquals(fim, disp.getValidoAte());
    }

    @Test
    public void ct35_deveValidarSeDisponibilidadeValeNaDataInformada() {
        // todas as datas abaixo são quintas-feiras (valeNaData também confere o dia da semana)
        LocalDate inicio = LocalDate.of(2026, 12, 3);
        LocalDate fim = LocalDate.of(2026, 12, 17);

        DisponibilidadeMedico disp = new DisponibilidadeMedico(
                10, DayOfWeek.THURSDAY, LocalTime.of(9, 0), LocalTime.of(11, 0), 30, inicio, fim);

        assertTrue(disp.valeNaData(LocalDate.of(2026, 12, 3)), "Deve valer exatamente na data inicial.");
        assertTrue(disp.valeNaData(LocalDate.of(2026, 12, 10)), "Deve valer no meio do período.");
        assertTrue(disp.valeNaData(LocalDate.of(2026, 12, 17)), "Deve valer exatamente na data final.");
        assertFalse(disp.valeNaData(LocalDate.of(2026, 11, 26)), "Não deve valer antes da data inicial.");
        assertFalse(disp.valeNaData(LocalDate.of(2026, 12, 24)), "Não deve valer após a data final.");
        assertFalse(disp.valeNaData(LocalDate.of(2026, 12, 15)), "Não deve valer em outro dia da semana.");
    }

    @Test
    public void ct36_deveValerEmQualquerDataQuandoPeriodoForNulo() {
        DisponibilidadeMedico disp = new DisponibilidadeMedico(
                10, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, null, null);

        // 05/01/2026 e 30/12/2030 são segundas-feiras
        assertTrue(disp.valeNaData(LocalDate.of(2026, 1, 5)));
        assertTrue(disp.valeNaData(LocalDate.of(2030, 12, 30)));
    }

    @Test
    public void ct37_naoDevePermitirDataFinalAnteriorADataInicial() {
        LocalDate inicio = LocalDate.of(2026, 12, 20);
        LocalDate fim = LocalDate.of(2026, 12, 10);

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(10, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, inicio, fim);
        }, "Não deve permitir validoAte anterior a validoDe.");
    }

    @Test
    public void ct38_naoDeveCriarDisponibilidadeComMedicoIdNegativoOuZero() {
        LocalDate hoje = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(-1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, hoje, hoje);
        }, "Não deve permitir medicoId negativo.");

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(0, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, hoje, hoje);
        }, "Não deve permitir medicoId zero.");
    }

    @Test
    public void ct39_naoDeveCriarDisponibilidadeComDuracaoNegativaOuZero() {
        LocalDate hoje = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), -15, hoje, hoje);
        }, "Não deve permitir duração negativa (-15 min).");

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 0, hoje, hoje);
        }, "Não deve permitir duração zero.");
    }

    @Test
    public void ct40_naoDeveCriarDisponibilidadeComHoraFimAnteriorOuIgualAInicio() {
        LocalDate hoje = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(10, 0), 30, hoje, hoje);
        }, "Hora fim não pode ser antes da hora início.");

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(10, 0), 30, hoje, hoje);
        }, "Turno não pode começar e terminar no mesmo minuto.");
    }

    @Test
    public void ct41_naoDeveCriarDisponibilidadeComParametrosObrigatoriosNulos() {
        LocalDate hoje = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, null, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, hoje, hoje);
        }, "Dia da semana não pode ser null.");

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, null, LocalTime.of(12, 0), 30, hoje, hoje);
        }, "Hora início não pode ser null.");
    }
}
