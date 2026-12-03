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
    public void ct09_deveLancarExcecaoQuandoNomeDoBancoForNulo() {
        // ARRANGE
        Database dbInvalido = new Database(null);

        // ACT & ASSERT
        assertThrows(SQLException.class, () -> {
            dbInvalido.getConnection();
        }, "Deveria lançar SQLException quando o nome do banco é null.");
    }

    @Test
    public void ct10_devePersistirEBuscarConsultasPorPacienteEMedico() throws SQLException {
        // ARRANGE
        ConsultaRepository repo = new ConsultaRepository(database);
        LocalDateTime amanha = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        Consulta c1 = new Consulta(10, 50, amanha, 30);

        // ACT
        Consulta salva = repo.create(c1);
        Consulta buscadaPorId = repo.loadFromId(salva.getId());
        List<Consulta> doPaciente = repo.loadDoPaciente(50);
        List<Consulta> doMedico = repo.loadDoMedico(10);

        // ASSERT
        assertNotNull(buscadaPorId, "A consulta deveria ser encontrada pelo ID.");
        assertEquals(1, doPaciente.size(), "O paciente 50 deve ter 1 consulta.");
        assertEquals(1, doMedico.size(), "O médico 10 deve ter 1 consulta.");
    }

    @Test
    public void ct11_deveRemoverDisponibilidadeDoBancoComSucesso() {
        // ARRANGE
        DisponibilidadeRepository dispRepo = new DisponibilidadeRepository(database);
        DisponibilidadeMedico disp = new DisponibilidadeMedico(
                10, DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(11, 0), 30, LocalDate.now(), LocalDate.now().plusDays(7));
        dispRepo.create(disp);
        assertEquals(1, dispRepo.loadByMedico(10).size());

        // ACT
        dispRepo.delete(disp);

        // ASSERT
        assertTrue(dispRepo.loadByMedico(10).isEmpty(), "A disponibilidade deveria ter sido excluída do banco.");
    }
}

