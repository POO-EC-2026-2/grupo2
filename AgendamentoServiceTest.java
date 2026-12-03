import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

public class AgendamentoServiceTest {

    private Database database;
    private AgendamentoService service;

    @BeforeEach
    public void setUp() {
        // Usa SQLite em memória: banco 100% limpo e rápido a cada teste
        database = new Database(":memory:");
        service = new AgendamentoService(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    // Método auxiliar para pegar sempre a próxima segunda-feira futura
    private LocalDate proximaSegundaFeira() {
        return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }

    @Test
    public void ct01_deveCadastrarDisponibilidadeComSucesso() {
        // ARRANGE
        LocalDate inicioValidade = proximaSegundaFeira();
        LocalDate fimValidade = inicioValidade.plusMonths(1);

        // ACT
        DisponibilidadeMedico disp = service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, inicioValidade, fimValidade);

        // ASSERT
        assertNotNull(disp, "A disponibilidade deve ser retornada.");
        assertTrue(disp.getId() > 0, "O ID deve ser gerado pelo banco.");
        assertEquals(1, service.listarDisponibilidades(1).size(), "Deve haver 1 disponibilidade cadastrada.");
    }

    @Test
    public void ct02_naoDevePermitirDisponibilidadeSobreposta() {
        // ARRANGE
        LocalDate inicioValidade = proximaSegundaFeira();
        LocalDate fimValidade = inicioValidade.plusMonths(1);
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, inicioValidade, fimValidade);

        // ACT & ASSERT: Tenta cadastrar das 10:00 às 14:00 (conflita das 10h às 12h)
        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(
                    1, DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(14, 0), 30, inicioValidade, fimValidade);
        }, "Não deveria permitir cadastrar horários sobrepostos no mesmo dia e período.");
    }

    @Test
    public void ct03_naoDeveCriarDisponibilidadeComHorarioOuDuracaoInvalida() {
        LocalDate hoje = LocalDate.now();

        // Hora fim antes da hora início
        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(1, DayOfWeek.TUESDAY, LocalTime.of(14, 0), LocalTime.of(12, 0), 30, hoje, hoje.plusDays(10));
        });

        // Duração zero ou negativa
        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(1, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 0, hoje, hoje.plusDays(10));
        });
    }

    @Test
    public void ct04_deveListarSlotsDisponiveisCorretamente() {
        // ARRANGE: Bloco de 2 horas (08:00 às 10:00) com consultas de 30 min = 4 slots
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        // ACT
        Map<LocalDate, List<LocalTime>> livres = service.listarHorariosDisponiveis(1, segunda, segunda);

        // ASSERT
        assertTrue(livres.containsKey(segunda), "Deve retornar horários para a segunda-feira.");
        List<LocalTime> horarios = livres.get(segunda);
        assertEquals(4, horarios.size(), "Devem existir exatamente 4 horários livres (08:00, 08:30, 09:00, 09:30).");
        assertEquals(LocalTime.of(8, 0), horarios.get(0));
        assertEquals(LocalTime.of(9, 30), horarios.get(3));
    }

    @Test
    public void ct05_deveAgendarConsultaERemoverHorarioDaListaDeLivres() {
        // ARRANGE
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        LocalDateTime horarioDesejado = LocalDateTime.of(segunda, LocalTime.of(8, 30));

        // ACT
        Consulta consulta = service.agendar(1, 100, horarioDesejado);

        // ASSERT
        assertNotNull(consulta);
        assertEquals(Consulta.AGENDADA, consulta.getStatus());
        assertEquals(100, consulta.getPacienteId());

        // Verifica se o horário 08:30 sumiu dos horários livres
        List<LocalTime> livresRestantes = service.listarHorariosDisponiveis(1, segunda, segunda).get(segunda);
        assertEquals(3, livresRestantes.size());
        assertFalse(livresRestantes.contains(LocalTime.of(8, 30)), "O horário agendado não pode mais aparecer livre.");
    }

    @Test
    public void ct06_naoDevePermitirAgendamentoDuploNoMesmoHorario() {
        // ARRANGE
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        LocalDateTime horario = LocalDateTime.of(segunda, LocalTime.of(9, 0));

        // Paciente 100 agenda com sucesso
        service.agendar(1, 100, horario);

        // ACT & ASSERT: Paciente 200 tenta agendar no mesmo horário
        assertThrows(IllegalStateException.class, () -> {
            service.agendar(1, 200, horario);
        }, "O sistema deve bloquear dois pacientes no mesmo horário.");
    }

    @Test
    public void ct07_naoDevePermitirAgendamentoForaDaGradeDeSlots() {
        // ARRANGE: Slots de 30 min começando às 08:00 (08:00, 08:30, 09:00...)
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        // ACT & ASSERT: Tenta agendar às 08:15 (horário quebrado fora do slot)
        LocalDateTime horarioInvalido = LocalDateTime.of(segunda, LocalTime.of(8, 15));
        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, horarioInvalido);
        }, "Não deve permitir agendar fora do início exato de um slot.");
    }

    @Test
    public void ct08_deveCancelarConsultaELiberarHorarioNovamente() {
        // ARRANGE
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0), 30, segunda, segunda);
        LocalDateTime horario = LocalDateTime.of(segunda, LocalTime.of(8, 0));
        Consulta consulta = service.agendar(1, 100, horario);

        // ACT
        service.cancelar(consulta);

        // ASSERT
        assertEquals(Consulta.CANCELADA, consulta.getStatus());
        assertFalse(consulta.isAtiva());

        // O horário 08:00 deve voltar a ficar disponível para outro paciente
        List<LocalTime> livres = service.listarHorariosDisponiveis(1, segunda, segunda).get(segunda);
        assertTrue(livres.contains(LocalTime.of(8, 0)), "Após cancelamento, o horário deve voltar a ficar livre.");
    }
}
