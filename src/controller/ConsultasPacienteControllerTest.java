package controller;

import model.entidades.*;
import model.persistencia.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

public class ConsultasPacienteControllerTest {
    private static class ConsultasPacienteConcreto extends ConsultasPacienteController {
        ConsultasPacienteConcreto(Contexto ctx) {
            super(ctx);
        }

        @Override
        protected boolean mostrar(Consulta c, LocalDateTime agora) {
            return c != null && c.isAtiva();
        }

        @Override
        protected String textoVazio() {
            return "Nenhuma consulta encontrada.";
        }
    }

    private Database database;
    private ConsultasPacienteController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        controller = new ConsultasPacienteConcreto(new Contexto(database, new NavegadorDeTeste()));
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    @Test
    public void ct192_deveFormatarDataDaConsultaNoPadraoDaAplicacao() {
        Consulta c = new Consulta(1, 2, LocalDateTime.of(2026, 11, 20, 15, 45), 30);

        assertEquals("20/11/2026 15:45", controller.textoData(c),
                "textoData deve formatar a data/hora da consulta no padrão dd/MM/yyyy HH:mm.");
    }

    @Test
    public void ct193_deveFormatarDataComZerosAEsquerdaEmDiasEMesesMenoresQueDez() {
        Consulta c = new Consulta(1, 2, LocalDateTime.of(2026, 3, 5, 8, 5), 30);

        assertEquals("05/03/2026 08:05", controller.textoData(c),
                "Dias, meses, horas e minutos menores que 10 devem manter zero à esquerda.");
    }

    @Test
    public void ct194_deveRespeitarContratoDeMostrarETextoVazioNaSubclasse() {
        LocalDateTime agora = LocalDateTime.now();
        Consulta ativa = new Consulta(1, 2, agora.plusDays(1), 30);
        Consulta cancelada = new Consulta(1, 2, agora.plusDays(1), 30);
        cancelada.cancelar();

        assertTrue(controller.mostrar(ativa, agora));
        assertFalse(controller.mostrar(cancelada, agora));
        assertEquals("Nenhuma consulta encontrada.", controller.textoVazio());
    }

    @Test
    public void ct195_FALHA_textoDataEstouraNullPointerExceptionQuandoConsultaForNula() {
        assertThrows(IllegalArgumentException.class, () -> controller.textoData(null),
                "FALHA ENCONTRADA: textoData(null) deveria lançar IllegalArgumentException em vez de NullPointerException.");
    }
}
