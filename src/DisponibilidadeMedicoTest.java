package src;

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
        @Test
    public void ct130_naoDeveCriarDisponibilidadeComMedicoIdNegativoExtremoOuDuracaoMaiorQueTurno() {
        LocalDate hoje = LocalDate.now();

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(-99999, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, hoje, hoje);
        }, "ID de médico negativo extremo deve ser rejeitado.");

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(8, 30), 60, hoje, hoje);
        }, "Duração de 60 minutos em um turno de apenas 30 minutos deve ser bloqueada.");

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), -999, hoje, hoje);
        }, "Duração negativa extrema deve ser bloqueada.");
    }

    @Test
    public void ct131_naoDeveCriarDisponibilidadeComHoraFimNulaOuPeriodoInvertidoPorUmDia() {
        LocalDate dia = LocalDate.of(2026, 12, 10);

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), null, 30, dia, dia);
        }, "Hora final nula deve ser bloqueada.");

        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, dia, dia.minusDays(1));
        }, "validoAte 1 dia antes de validoDe deve ser rejeitado.");
    }

    @Test
    public void ct132_deveGerarToStringFormatadoComDiaHorarioEDuracao() {
        DisponibilidadeMedico disp = new DisponibilidadeMedico(
                1, DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), LocalTime.of(18, 0), 45, null, null);

        String texto = disp.toString();
        assertNotNull(texto);
        assertTrue(texto.contains("WEDNESDAY"), "toString deve conter o dia da semana.");
        assertTrue(texto.contains("14:00"), "toString deve conter a hora inicial.");
        assertTrue(texto.contains("18:00"), "toString deve conter a hora final.");
        assertTrue(texto.contains("45 min"), "toString deve conter a duração em minutos.");
    }

    @Test
    public void ct133_FALHA_valeNaDataEstouraNullPointerExceptionQuandoDataForNula() {
        DisponibilidadeMedico disp = new DisponibilidadeMedico(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, null, null);

        // FALHA REAL DO CÓDIGO: valeNaData(null) não valida null e estoura NullPointerException!
        assertThrows(IllegalArgumentException.class, () -> disp.valeNaData(null),
                "FALHA ENCONTRADA: valeNaData(null) deveria lançar IllegalArgumentException, mas estoura NullPointerException.");
    }

    @Test
    public void ct134_FALHA_disponibilidadeAceitaPeriodoDeValidadeInteiroNoPassado() {
        LocalDate inicio1999 = LocalDate.of(1999, 1, 4);
        LocalDate fim1999 = LocalDate.of(1999, 1, 25);

        // FALHA REAL DO CÓDIGO: Permite criar disponibilidade cuja validade já expirou há décadas!
        assertThrows(IllegalArgumentException.class, () -> {
            new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, inicio1999, fim1999);
        }, "FALHA ENCONTRADA: Não deveria permitir cadastrar disponibilidade com validade inteira no passado (1999).");
    }

}
