import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class DatabaseTest {

    private Database database;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    @Test
    public void ct21_deveLancarExcecaoQuandoNomeDoBancoForNulo() {
        Database dbInvalido = new Database(null);

        assertThrows(SQLException.class, () -> {
            dbInvalido.getConnection();
        }, "Deveria lançar SQLException quando o nome do banco é null.");
    }

    @Test
    public void ct22_devePersistirEBuscarConsultasPorPacienteEMedico() throws SQLException {
        ConsultaRepository repo = new ConsultaRepository(database);
        LocalDateTime amanha = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        Consulta c1 = new Consulta(10, 50, amanha, 30);

        Consulta salva = repo.create(c1);
        Consulta buscadaPorId = repo.loadFromId(salva.getId());
        List<Consulta> doPaciente = repo.loadDoPaciente(50);
        List<Consulta> doMedico = repo.loadDoMedico(10);

        assertNotNull(buscadaPorId, "A consulta deveria ser encontrada pelo ID.");
        assertEquals(1, doPaciente.size(), "O paciente 50 deve ter 1 consulta.");
        assertEquals(1, doMedico.size(), "O médico 10 deve ter 1 consulta.");
    }

    @Test
    public void ct23_deveRemoverDisponibilidadeDoBancoComSucesso() {
        DisponibilidadeRepository dispRepo = new DisponibilidadeRepository(database);
        DisponibilidadeMedico disp = new DisponibilidadeMedico(
                10, DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(11, 0), 30, LocalDate.now(), LocalDate.now().plusDays(7));
        dispRepo.create(disp);
        assertEquals(1, dispRepo.loadByMedico(10).size());

        dispRepo.delete(disp);

        assertTrue(dispRepo.loadByMedico(10).isEmpty(), "A disponibilidade deveria ter sido excluída do banco.");
    }

    @Test
    public void ct24_deveRetornarNullAoBuscarConsultaInexistente() throws SQLException {
        ConsultaRepository repo = new ConsultaRepository(database);
        Consulta resultado = repo.loadFromId(9999);
        assertNull(resultado, "Buscar um ID que não existe deve retornar null sem lançar exceção.");
    }

    @Test
    public void ct25_deveAtualizarStatusDaConsultaNoBanco() throws SQLException {
        ConsultaRepository repo = new ConsultaRepository(database);
        Consulta c = repo.create(new Consulta(10, 50, LocalDateTime.now().plusDays(1), 30));

        c.cancelar();
        repo.update(c);

        Consulta atualizada = repo.loadFromId(c.getId());
        assertEquals(Consulta.CANCELADA, atualizada.getStatus(), "O status CANCELADA deve persistir após update.");
        assertTrue(repo.loadAtivasDoMedico(10, LocalDate.now(), LocalDate.now().plusDays(5)).isEmpty(),
                "Consultas canceladas não devem aparecer em loadAtivasDoMedico.");
    }

    @Test
    public void ct26_naoDeveAceitarNomeDeBancoVazioOuEmBranco() {
        assertThrows(SQLException.class, () -> {
            Database dbVazio = new Database("");
            dbVazio.getConnection();
        }, "Não deve aceitar nome de banco vazio.");

        assertThrows(SQLException.class, () -> {
            Database dbEspacos = new Database("   ");
            dbEspacos.getConnection();
        }, "Não deve aceitar nome de banco apenas com espaços.");
    }

    @Test
    public void ct27_deveTratarFechamentoDuploDoBancoSemErro() {
        assertDoesNotThrow(() -> {
            database.close();
            database.close();
        }, "Chamar close() duas vezes no banco não deve quebrar a aplicação.");
    }
}
