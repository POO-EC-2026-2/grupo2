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
}
