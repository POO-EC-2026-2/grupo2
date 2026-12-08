package model.persistencia;

import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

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
    public void ct58_deveSalvarDisponibilidadeDoMedicoComSucesso() {
        DisponibilidadeMedico d = new DisponibilidadeMedico(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, null, null);

        assertDoesNotThrow(() -> {
            repo.create(d);
        }, "Deve persistir disponibilidade válida do médico sem lançar exceção.");
        assertTrue(d.getId() > 0, "O ID da disponibilidade deve ser gerado pelo banco.");
    }

    @Test
    public void ct59_deveExcluirDisponibilidadeDoBancoSemErro() {
        DisponibilidadeMedico d = new DisponibilidadeMedico(
                1, DayOfWeek.TUESDAY, LocalTime.of(14, 0), LocalTime.of(18, 0), 30, null, null);
        repo.create(d);

        assertDoesNotThrow(() -> {
            repo.delete(d);
        }, "Deve excluir disponibilidade persistida sem lançar exceção.");
    }

    @Test
    public void ct60_naoDeveAceitarDisponibilidadeNulaNoCreateOuDelete() {
        assertThrows(IllegalArgumentException.class, () -> repo.create(null),
                "Não deve permitir salvar disponibilidade nula.");
        assertThrows(IllegalArgumentException.class, () -> repo.delete(null),
                "Não deve permitir excluir disponibilidade nula.");
    }

    @Test
    public void ct62_naoDevePersistirDisponibilidadeComDuracaoNegativaNoBanco() {
        assertThrows(Exception.class, () -> {
            DisponibilidadeMedico invalida = new DisponibilidadeMedico(
                    1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), -30, null, null);
            repo.create(invalida);
        }, "O sistema não deve criar nem salvar turno com duração negativa.");
    }

    @Test
    public void ct349_devePersistirDisponibilidadesComESemPeriodoDeValidade() {
        DisponibilidadeMedico recorrente = new DisponibilidadeMedico(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, null, null);
        DisponibilidadeMedico temporaria = new DisponibilidadeMedico(
                1, DayOfWeek.FRIDAY, LocalTime.of(14, 0), LocalTime.of(18, 0), 20,
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 31));

        assertDoesNotThrow(() -> {
            repo.create(recorrente);
            repo.create(temporaria);
        }, "Deve salvar disponibilidades recorrentes e com período de validade.");
        assertTrue(recorrente.getId() > 0);
        assertTrue(temporaria.getId() > 0);
    }

    @Test
    public void ct351_FALHA_BACKEND_permiteSalvarTurnosIdenticosDuplicadosQuandoChamadoDiretamente() {
        DisponibilidadeMedico d1 = new DisponibilidadeMedico(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, null, null);
        DisponibilidadeMedico d2 = new DisponibilidadeMedico(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, null, null);

        repo.create(d1);

        assertThrows(Exception.class, () -> {
            repo.create(d2);
        }, "BUG BACKEND: DisponibilidadeRepository permitiu salvar dois turnos idênticos duplicados no banco.");
    }

    @Test
    public void ct352_FALHA_BACKEND_permiteSalvarConsultaComDuracaoIrrealDeQuaseVinteEQuatroHoras() {
        DisponibilidadeMedico turnoAbsurdo = new DisponibilidadeMedico(
                1, DayOfWeek.TUESDAY, LocalTime.of(0, 0), LocalTime.of(23, 59), 1439, null, null);

        assertThrows(IllegalArgumentException.class, () -> {
            repo.create(turnoAbsurdo);
        }, "BUG BACKEND: Sistema aceitou duração irreal de 1.439 minutos para uma única consulta.");
    }

    @Test
    public void ct353_FALHA_BACKEND_permiteSalvarConsultaComDuracaoDeApenasUmMinuto() {
        DisponibilidadeMedico turnoUmMinuto = new DisponibilidadeMedico(
                1, DayOfWeek.WEDNESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0), 1, null, null);

        assertThrows(IllegalArgumentException.class, () -> {
            repo.create(turnoUmMinuto);
        }, "BUG BACKEND: Duração mínima de consulta deveria ser validada, mas aceita 1 minuto.");
    }

    @Test
    public void ct354_FALHA_BACKEND_deleteSilenciaQuandoDisponibilidadeNuncaFoiSalvaNoBanco() {
        DisponibilidadeMedico naoSalva = new DisponibilidadeMedico(
                1, DayOfWeek.THURSDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, null, null);

        assertThrows(IllegalArgumentException.class, () -> {
            repo.delete(naoSalva);
        }, "BUG BACKEND: DisponibilidadeRepository.delete() silenciou exclusão de registro inexistente (id=0).");
    }

    @Test
    public void ct355_FALHA_BACKEND_permiteSalvarDisponibilidadeParaMedicoInexistenteNoBanco() {
        DisponibilidadeMedico orfa = new DisponibilidadeMedico(
                99999, DayOfWeek.FRIDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, null, null);

        assertThrows(Exception.class, () -> {
            repo.create(orfa);
        }, "BUG BACKEND: DisponibilidadeRepository permitiu salvar turno para médico inexistente (id=99999).");
    }
}
