package src;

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
        @Test
    public void ct123_naoDeveCriarConsultaComIdsNegativosExtremosOuDuracaoIrreal() {
        LocalDateTime amanha = LocalDateTime.now().plusDays(1);

        assertThrows(IllegalArgumentException.class, () -> new Consulta(-99999, 10, amanha, 30),
                "ID de médico negativo extremo deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> new Consulta(1, -99999, amanha, 30),
                "ID de paciente negativo extremo deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> new Consulta(1, 10, amanha, -120),
                "Duração negativa deve ser rejeitada.");
    }

    @Test
    public void ct124_FALHA_consultaAceitaDuracaoAbsurdaDeVariosDiasSemLimite() {
        LocalDateTime amanha = LocalDateTime.now().plusDays(1);

        // FALHA REAL DO CÓDIGO: Aceita uma consulta de 10.000 minutos (~7 dias seguidos)!
        assertThrows(IllegalArgumentException.class, () -> new Consulta(1, 10, amanha, 10000),
                "FALHA ENCONTRADA: Consulta aceitou duração irreal de 10.000 minutos.");
    }

    @Test
    public void ct125_FALHA_consultaPermiteSerCriadaDiretamenteComDataNoPassado() {
        LocalDateTime anoPassado = LocalDateTime.of(2020, 1, 1, 10, 0);

        // FALHA REAL DO CÓDIGO: Construtor de Consulta aceita datas no passado sem validação!
        assertThrows(IllegalArgumentException.class, () -> new Consulta(1, 10, anoPassado, 30),
                "FALHA ENCONTRADA: Construtor de Consulta permitiu criar consulta em data passada (2020).");
    }

    @Test
    public void ct126_naoDeveAceitarPreConsultaComSintomasOuInicioNulosVaziosOuEmBranco() {
        Consulta c = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);

        assertThrows(IllegalArgumentException.class,
                () -> c.registrarPreConsulta(null, "Hoje", null, null, null),
                "Sintomas nulos devem lançar exceção.");
        assertThrows(IllegalArgumentException.class,
                () -> c.registrarPreConsulta("", "Hoje", null, null, null),
                "Sintomas vazios devem lançar exceção.");
        assertThrows(IllegalArgumentException.class,
                () -> c.registrarPreConsulta("   ", "Hoje", null, null, null),
                "Sintomas em branco devem lançar exceção.");
        assertThrows(IllegalArgumentException.class,
                () -> c.registrarPreConsulta("Febre", null, null, null, null),
                "Início dos sintomas nulo deve lançar exceção.");
        assertThrows(IllegalArgumentException.class,
                () -> c.registrarPreConsulta("Febre", "   ", null, null, null),
                "Início dos sintomas em branco deve lançar exceção.");
    }

    @Test
    public void ct127_deveRegistrarPreConsultaEHigienizarEspacosNosCamposOpcionais() {
        Consulta c = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);
        assertFalse(c.temPreConsulta());

        c.registrarPreConsulta("  Dor de cabeça  ", "  Há 3 dias  ", "   ", null, "  Nenhuma obs  ");

        assertTrue(c.temPreConsulta());
        assertEquals("Dor de cabeça", c.getSintomas());
        assertEquals("Há 3 dias", c.getInicioSintomas());
        assertEquals("", c.getMedicamentosEmUso());
        assertEquals("", c.getAlergias());
        assertEquals("Nenhuma obs", c.getObservacoesPaciente());
    }

    @Test
    public void ct128_naoDevePermitirPosConsultaSemAnotacoesOuEmConsultaCancelada() {
        Consulta c = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);

        assertThrows(IllegalArgumentException.class,
                () -> c.registrarPosConsulta(null, "Diagnóstico", "Prescrição"),
                "Anotações nulas devem ser bloqueadas.");
        assertThrows(IllegalArgumentException.class,
                () -> c.registrarPosConsulta("   ", "Diagnóstico", "Prescrição"),
                "Anotações em branco devem ser bloqueadas.");

        c.cancelar();
        assertThrows(IllegalStateException.class,
                () -> c.registrarPosConsulta("Anotação válida", "Diagnóstico", "Prescrição"),
                "Consulta cancelada não pode receber registro de pós-consulta.");
    }

    @Test
    public void ct129_naoDevePermitirCancelarConsultaDuasVezes() {
        Consulta c = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);
        c.cancelar();

        assertThrows(IllegalStateException.class, () -> c.cancelar(),
                "Cancelar consulta já cancelada deve lançar IllegalStateException.");
    }

}
