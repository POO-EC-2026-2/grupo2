package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ConsultaRepositoryTest {

    private Database database;
    private ConsultaRepository repo;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        repo = new ConsultaRepository(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    @Test
    public void ct63_deveFiltrarApenasConsultasAtivasNoPeriodoDoMedico() throws SQLException {
        LocalDate hoje = LocalDate.now();
        LocalDateTime dentroDoPeriodo = hoje.plusDays(2).atTime(10, 0);
        LocalDateTime foraDoPeriodo = hoje.plusDays(15).atTime(10, 0);

        Consulta ativaNoPeriodo = repo.create(new Consulta(1, 10, dentroDoPeriodo, 30));
        Consulta canceladaNoPeriodo = repo.create(new Consulta(1, 11, dentroDoPeriodo.plusHours(1), 30));
        canceladaNoPeriodo.cancelar();
        repo.update(canceladaNoPeriodo);

        repo.create(new Consulta(1, 12, foraDoPeriodo, 30));

        List<Consulta> ativas = repo.loadAtivasDoMedico(1, hoje, hoje.plusDays(5));

        assertEquals(1, ativas.size(), "Deve retornar apenas 1 consulta ativa dentro do intervalo de datas.");
        assertEquals(ativaNoPeriodo.getId(), ativas.get(0).getId());
    }

    @Test
    public void ct64_deveIsolarConsultasEntrePacientesDiferentes() throws SQLException {
        LocalDateTime data = LocalDateTime.now().plusDays(1);
        repo.create(new Consulta(1, 50, data, 30));
        repo.create(new Consulta(1, 50, data.plusHours(1), 30));
        repo.create(new Consulta(1, 60, data.plusHours(2), 30));

        assertEquals(2, repo.loadDoPaciente(50).size());
        assertEquals(1, repo.loadDoPaciente(60).size());
    }

    @Test
    public void ct65_deveRetornarListaVaziaParaPacienteOuMedicoSemConsultas() throws SQLException {
        assertTrue(repo.loadDoPaciente(888).isEmpty());
        assertTrue(repo.loadDoMedico(888).isEmpty());
    }

    @Test
    public void ct66_naoDevePermitirSalvarOuAtualizarConsultaNula() {
        assertThrows(Exception.class, () -> {
            repo.create(null);
        }, "Não deve permitir criar consulta null no banco.");

        assertThrows(Exception.class, () -> {
            repo.update(null);
        }, "Não deve permitir atualizar consulta null no banco.");
    }

    @Test
    public void ct67_naoDeveAceitarConsultasPorIdsNegativosOuZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            repo.loadFromId(-1);
        }, "ID primário negativo deve lançar IllegalArgumentException.");

        assertThrows(IllegalArgumentException.class, () -> {
            repo.loadDoPaciente(-10);
        }, "ID de paciente negativo deve lançar IllegalArgumentException.");

        assertThrows(IllegalArgumentException.class, () -> {
            repo.loadDoMedico(0);
        }, "ID de médico zero deve lançar IllegalArgumentException.");
    }

    @Test
    public void ct68_naoDeveAceitarPeriodoInvertidoEmLoadAtivasDoMedico() {
        LocalDate hoje = LocalDate.now();
        LocalDate ontem = hoje.minusDays(1);

        assertThrows(IllegalArgumentException.class, () -> {
            repo.loadAtivasDoMedico(1, hoje, ontem);
        }, "Data final menor que data inicial deve ser rejeitada no repositório.");
    }
        @Test
    public void ct144_deveRetornarConsultasOrdenadasCronologicamenteMesmoInseridasForaDeOrdem() throws SQLException {
        LocalDateTime dia3 = LocalDateTime.of(2027, 1, 20, 14, 0);
        LocalDateTime dia1 = LocalDateTime.of(2027, 1, 10, 9, 0);
        LocalDateTime dia2 = LocalDateTime.of(2027, 1, 15, 11, 30);

        repo.create(new Consulta(1, 50, dia3, 30));
        repo.create(new Consulta(1, 50, dia1, 30));
        repo.create(new Consulta(1, 50, dia2, 30));

        List<Consulta> doPaciente = repo.loadDoPaciente(50);
        assertEquals(3, doPaciente.size());
        assertEquals(dia1, doPaciente.get(0).getDataHora(), "Primeira consulta retornada deve ser a mais antiga.");
        assertEquals(dia2, doPaciente.get(1).getDataHora());
        assertEquals(dia3, doPaciente.get(2).getDataHora(), "Última consulta retornada deve ser a mais recente.");

        List<Consulta> doMedico = repo.loadDoMedico(1);
        assertEquals(dia1, doMedico.get(0).getDataHora(), "Consultas do médico também devem vir ordenadas.");
    }

    @Test
    public void ct145_deveRespeitarLimitesInclusivosDeDataEmLoadAtivasDoMedico() throws SQLException {
        LocalDate inicio = LocalDate.of(2027, 2, 10);
        LocalDate fim = LocalDate.of(2027, 2, 12);

        Consulta noInicioExato = repo.create(new Consulta(1, 10, inicio.atTime(0, 0), 30));
        Consulta noFimExato = repo.create(new Consulta(1, 11, fim.atTime(23, 30), 30));
        // 00:00 do dia seguinte NÃO deve ser incluído
        repo.create(new Consulta(1, 12, fim.plusDays(1).atTime(0, 0), 30));

        List<Consulta> ativas = repo.loadAtivasDoMedico(1, inicio, fim);
        assertEquals(2, ativas.size(), "Deve incluir limites exatos de [de, ate] e excluir 00:00 do dia seguinte.");
        assertEquals(noInicioExato.getId(), ativas.get(0).getId());
        assertEquals(noFimExato.getId(), ativas.get(1).getId());
    }

    @Test
    public void ct146_devePersistirERecuperarTodosOsOitoCamposDePreEPosConsultaNoSqlite() throws SQLException {
        Consulta c = new Consulta(1, 50, LocalDateTime.of(2027, 2, 15, 10, 0), 30);
        c.registrarPreConsulta("Enxaqueca", "Há 5 dias", "Sumatriptana", "Sulfa", "Sensibilidade à luz");
        c.registrarPosConsulta("Exame neurológico normal", "Enxaqueca sem aura", "Manter medicação e repouso");

        Consulta salva = repo.create(c);
        Consulta carregada = repo.loadFromId(salva.getId());

        assertNotNull(carregada);
        assertTrue(carregada.temPreConsulta());
        assertTrue(carregada.temPosConsulta());
        assertEquals("Enxaqueca", carregada.getSintomas());
        assertEquals("Há 5 dias", carregada.getInicioSintomas());
        assertEquals("Sumatriptana", carregada.getMedicamentosEmUso());
        assertEquals("Sulfa", carregada.getAlergias());
        assertEquals("Sensibilidade à luz", carregada.getObservacoesPaciente());
        assertEquals("Exame neurológico normal", carregada.getAnotacoesMedico());
        assertEquals("Enxaqueca sem aura", carregada.getDiagnostico());
        assertEquals("Manter medicação e repouso", carregada.getPrescricao());
    }

    @Test
    public void ct147_naoDeveAceitarDataInicialOuFinalNulaEmLoadAtivasDoMedico() {
        LocalDate hoje = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> repo.loadAtivasDoMedico(1, null, hoje),
                "Data inicial nula deve ser bloqueada.");
        assertThrows(IllegalArgumentException.class, () -> repo.loadAtivasDoMedico(1, hoje, null),
                "Data final nula deve ser bloqueada.");
    }

    @Test
    public void ct148_FALHA_updateSilenciaQuandoConsultaNaoExisteNoBanco() {
        Consulta naoPersistida = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);

        // FALHA REAL DO CÓDIGO: update() de objeto com id=0 retorna 0 linhas afetadas sem lançar exceção!
        assertThrows(IllegalArgumentException.class, () -> repo.update(naoPersistida),
                "FALHA ENCONTRADA: ConsultaRepository.update() silenciou a atualização de consulta inexistente (id=0).");
    }

}
