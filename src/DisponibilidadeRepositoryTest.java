import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public class DisponibilidadeRepositoryTest {

    private Database database;
    private DisponibilidadeRepository repo;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        repo = new DisponibilidadeRepository(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    @Test
    public void ct57_deveSalvarEListarDisponibilidadesApenasDoMedicoSolicitado() {
        repo.create(new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, null, null));
        repo.create(new DisponibilidadeMedico(1, DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), LocalTime.of(16, 0), 30, null, null));
        repo.create(new DisponibilidadeMedico(2, DayOfWeek.FRIDAY, LocalTime.of(9, 0), LocalTime.of(11, 0), 30, null, null));

        List<DisponibilidadeMedico> listaMedico1 = repo.loadByMedico(1);
        List<DisponibilidadeMedico> listaMedico2 = repo.loadByMedico(2);

        assertEquals(2, listaMedico1.size(), "Médico 1 deve ter exatamente 2 disponibilidades.");
        assertEquals(1, listaMedico2.size(), "Médico 2 deve ter exatamente 1 disponibilidade.");
    }

    @Test
    public void ct58_deveRetornarListaVaziaQuandoMedicoNaoPossuiAgenda() {
        List<DisponibilidadeMedico> lista = repo.loadByMedico(999);
        assertNotNull(lista);
        assertTrue(lista.isEmpty(), "Médico sem cadastro deve retornar lista vazia.");
    }

    @Test
    public void ct59_deveExcluirDisponibilidadeEspecificaSemAfetarOutras() {
        DisponibilidadeMedico d1 = repo.create(new DisponibilidadeMedico(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, null, null));
        DisponibilidadeMedico d2 = repo.create(new DisponibilidadeMedico(1, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, null, null));

        repo.delete(d1);

        List<DisponibilidadeMedico> restantes = repo.loadByMedico(1);
        assertEquals(1, restantes.size());
        assertEquals(d2.getId(), restantes.get(0).getId());
    }

    @Test
    public void ct60_naoDevePermitirSalvarOuDeletarDisponibilidadeNula() {
        assertThrows(IllegalArgumentException.class, () -> {
            repo.create(null);
        }, "Repositório não deve aceitar salvar disponibilidade null.");

        assertThrows(IllegalArgumentException.class, () -> {
            repo.delete(null);
        }, "Repositório não deve aceitar deletar disponibilidade null.");
    }

    @Test
    public void ct61_naoDeveAceitarBuscaPorMedicoIdNegativoOuZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            repo.loadByMedico(-1);
        }, "Busca no banco por medicoId negativo deve ser bloqueada.");

        assertThrows(IllegalArgumentException.class, () -> {
            repo.loadByMedico(0);
        }, "Busca no banco por medicoId zero deve ser bloqueada.");
    }

    @Test
    public void ct62_naoDevePersistirDisponibilidadeComDuracaoNegativaNoBanco() {
        assertThrows(Exception.class, () -> {
            DisponibilidadeMedico invalida = new DisponibilidadeMedico(
                    1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), -30, null, null);
            repo.create(invalida);
        }, "O sistema não deve criar nem salvar turno com duração negativa.");
    }
}
