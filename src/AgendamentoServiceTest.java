package src;
import java.sql.SQLException;
import java.util.Calendar;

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
        database = new Database(":memory:");
        service = new AgendamentoService(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    private LocalDate proximaSegundaFeira() {
        return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }

    @Test
    public void ct01_deveCadastrarDisponibilidadeComSucesso() {
        LocalDate inicioValidade = proximaSegundaFeira();
        LocalDate fimValidade = inicioValidade.plusMonths(1);

        DisponibilidadeMedico disp = service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, inicioValidade, fimValidade);

        assertNotNull(disp, "A disponibilidade deve ser retornada.");
        assertTrue(disp.getId() > 0, "O ID deve ser gerado pelo banco.");
        assertEquals(1, service.listarDisponibilidades(1).size(), "Deve haver 1 disponibilidade cadastrada.");
    }

    @Test
    public void ct02_naoDevePermitirDisponibilidadeSobreposta() {
        LocalDate inicioValidade = proximaSegundaFeira();
        LocalDate fimValidade = inicioValidade.plusMonths(1);
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, inicioValidade, fimValidade);

        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(
                    1, DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(14, 0), 30, inicioValidade, fimValidade);
        }, "Não deveria permitir cadastrar horários sobrepostos no mesmo dia e período.");
    }

    @Test
    public void ct03_naoDeveCriarDisponibilidadeComHorarioOuDuracaoInvalida() {
        LocalDate hoje = LocalDate.now();

        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(1, DayOfWeek.TUESDAY, LocalTime.of(14, 0), LocalTime.of(12, 0), 30, hoje, hoje.plusDays(10));
        }, "Não deve permitir hora fim anterior à hora início.");

        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(1, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 0, hoje, hoje.plusDays(10));
        }, "Não deve permitir duração zero.");
    }

    @Test
    public void ct04_deveListarSlotsDisponiveisCorretamente() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        Map<LocalDate, List<LocalTime>> livres = service.listarHorariosDisponiveis(1, segunda, segunda);

        assertTrue(livres.containsKey(segunda), "Deve retornar horários para a segunda-feira.");
        List<LocalTime> horarios = livres.get(segunda);
        assertEquals(4, horarios.size(), "Devem existir exatamente 4 horários livres (08:00, 08:30, 09:00, 09:30).");
        assertEquals(LocalTime.of(8, 0), horarios.get(0));
        assertEquals(LocalTime.of(9, 30), horarios.get(3));
    }

    @Test
    public void ct05_deveAgendarConsultaERemoverHorarioDaListaDeLivres() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        LocalDateTime horarioDesejado = LocalDateTime.of(segunda, LocalTime.of(8, 30));

        Consulta consulta = service.agendar(1, 100, horarioDesejado);

        assertNotNull(consulta);
        assertEquals(Consulta.AGENDADA, consulta.getStatus());
        assertEquals(100, consulta.getPacienteId());

        List<LocalTime> livresRestantes = service.listarHorariosDisponiveis(1, segunda, segunda).get(segunda);
        assertEquals(3, livresRestantes.size());
        assertFalse(livresRestantes.contains(LocalTime.of(8, 30)), "O horário agendado não pode mais aparecer livre.");
    }

    @Test
    public void ct06_naoDevePermitirAgendamentoDuploNoMesmoHorario() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        LocalDateTime horario = LocalDateTime.of(segunda, LocalTime.of(9, 0));

        service.agendar(1, 100, horario);

        assertThrows(IllegalStateException.class, () -> {
            service.agendar(1, 200, horario);
        }, "O sistema deve bloquear dois pacientes no mesmo horário.");
    }

    @Test
    public void ct07_naoDevePermitirAgendamentoForaDaGradeDeSlots() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        LocalDateTime horarioInvalido = LocalDateTime.of(segunda, LocalTime.of(8, 15));
        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, horarioInvalido);
        }, "Não deve permitir agendar fora do início exato de um slot.");
    }

    @Test
    public void ct08_deveCancelarConsultaELiberarHorarioNovamente() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0), 30, segunda, segunda);
        LocalDateTime horario = LocalDateTime.of(segunda, LocalTime.of(8, 0));
        Consulta consulta = service.agendar(1, 100, horario);

        service.cancelar(consulta);

        assertEquals(Consulta.CANCELADA, consulta.getStatus());
        assertFalse(consulta.isAtiva());

        List<LocalTime> livres = service.listarHorariosDisponiveis(1, segunda, segunda).get(segunda);
        assertTrue(livres.contains(LocalTime.of(8, 0)), "Após cancelamento, o horário deve voltar a ficar livre.");
    }

    @Test
    public void ct09_naoDevePermitirAgendarNoPassado() {
        LocalDate ontem = LocalDate.now().minusDays(1);
        DayOfWeek diaOntem = ontem.getDayOfWeek();
        service.adicionarDisponibilidade(1, diaOntem, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, ontem, ontem.plusDays(7));

        LocalDateTime horarioPassado = LocalDateTime.of(ontem, LocalTime.of(9, 0));

        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, horarioPassado);
        }, "Não deve permitir agendar consultas em datas ou horários que já passaram.");
    }

    @Test
    public void ct10_naoDeveAgendarForaDoPeriodoDeValidadeDaAgenda() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        LocalDateTime segundaSeguinte = LocalDateTime.of(segunda.plusDays(7), LocalTime.of(8, 0));

        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, segundaSeguinte);
        }, "Não deve permitir agendar fora do intervalo validoDe/validoAte.");
    }

    @Test
    public void ct11_devePermitirAgendaSemDataLimiteDeValidade() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0), 30, null, null);

        LocalDateTime daquiUmAno = LocalDateTime.of(segunda.plusWeeks(52), LocalTime.of(8, 0));
        Consulta consulta = service.agendar(1, 100, daquiUmAno);

        assertNotNull(consulta, "Agenda com validade nula deve aceitar agendamentos futuros normalmente.");
    }

    @Test
    public void ct12_deveRemoverDisponibilidadePeloService() {
        LocalDate segunda = proximaSegundaFeira();
        DisponibilidadeMedico disp = service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        service.removerDisponibilidade(disp);

        assertTrue(service.listarDisponibilidades(1).isEmpty(), "A lista de disponibilidades do médico deve ficar vazia após remoção.");
    }

    @Test
    public void ct13_deveListarConsultasDoPacienteEDoMedicoCorretamente() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));
        service.agendar(1, 200, LocalDateTime.of(segunda, LocalTime.of(8, 30)));

        assertEquals(1, service.consultasDoPaciente(100).size(), "Paciente 100 deve ter 1 consulta.");
        assertEquals(2, service.consultasDoMedico(1).size(), "Médico 1 deve ter 2 consultas.");
    }

    @Test
    public void ct14_naoDevePermitirCadastrarDisponibilidadeComMedicoIdNegativoOuZero() {
        LocalDate segunda = proximaSegundaFeira();

        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(-1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, segunda, segunda);
        }, "Não deve aceitar medicoId negativo.");

        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(0, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, segunda, segunda);
        }, "Não deve aceitar medicoId igual a zero.");
    }

    @Test
    public void ct15_naoDevePermitirDuracaoNegativaOuMaiorQueOTurno() {
        LocalDate segunda = proximaSegundaFeira();

assertThrows(IllegalArgumentException.class, () -> {
service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), -30, segunda, segunda);
}, "Não deve aceitar duração negativa (-30 min).");
assertThrows(IllegalArgumentException.class, () -> {
service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0), 120, segunda, segunda);
}, "Não deve permitir duração da consulta maior que o turno total do médico.");
}
@Test
public void ct16_naoDevePermitirAgendarComIdsNegativosOuZero() {
LocalDate segunda = proximaSegundaFeira();
service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, segunda, segunda);
LocalDateTime horario = LocalDateTime.of(segunda, LocalTime.of(8, 0));
assertThrows(IllegalArgumentException.class, () -> {
service.agendar(-1, 100, horario);
}, "Não deve agendar para medicoId negativo.");
assertThrows(IllegalArgumentException.class, () -> {
service.agendar(1, -50, horario);
}, "Não deve agendar para pacienteId negativo.");
assertThrows(IllegalArgumentException.class, () -> {
service.agendar(1, 0, horario);
}, "Não deve agendar para pacienteId zero.");
}
@Test
public void ct17_naoDevePermitirAgendarComDataHoraNula() {
assertThrows(IllegalArgumentException.class, () -> {
service.agendar(1, 100, null);
}, "Agendar com dataHora null deve lançar IllegalArgumentException.");
}
@Test
public void ct18_naoDevePermitirCancelarConsultaNulaOuJaCancelada() {
assertThrows(IllegalArgumentException.class, () -> {
service.cancelar(null);
}, "Cancelar consulta null não pode lançar NullPointerException genérico.");
LocalDate segunda = proximaSegundaFeira();
service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
Consulta c = service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));
service.cancelar(c);
assertThrows(IllegalStateException.class, () -> {
service.cancelar(c);
}, "Não deve permitir cancelar duas vezes a mesma consulta.");
}
@Test
public void ct19_naoDeveListarHorariosQuandoDataFimForMenorQueDataInicio() {
LocalDate segunda = proximaSegundaFeira();
LocalDate ontem = segunda.minusDays(1);
assertThrows(IllegalArgumentException.class, () -> {
service.listarHorariosDisponiveis(1, segunda, ontem);
}, "Intervalo de busca invertido (ate < de) deve ser bloqueado.");
}
@Test
public void ct20_naoDevePermitirRemoverDisponibilidadeNula() {
assertThrows(IllegalArgumentException.class, () -> {
service.removerDisponibilidade(null);
}, "Remover disponibilidade null deve ser tratado.");
}
    @Test
    public void ct21_turnoAteQuaseMeiaNoiteNaoDeveTravarNemPassarDoFim() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(22, 0), LocalTime.of(23, 59), 30, segunda, segunda);

        Map<LocalDate, List<LocalTime>> livres = assertTimeoutPreemptively(java.time.Duration.ofSeconds(5),
                () -> service.listarHorariosDisponiveis(1, segunda, segunda));

        assertEquals(List.of(LocalTime.of(22, 0), LocalTime.of(22, 30), LocalTime.of(23, 0)), livres.get(segunda),
                "23:30 não cabe no turno (terminaria 00:00, depois das 23:59).");
    }
    @Test
    public void ct22_deveAgendarJaComPreConsultaSalvaNoBanco() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        service.agendarComPreConsulta(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)),
                "Dor de cabeça e febre", "Há 3 dias", "Dipirona", "", null);

        Consulta salva = service.consultasDoPaciente(100).get(0);
        assertTrue(salva.temPreConsulta());
        assertEquals("Dor de cabeça e febre", salva.getSintomas());
        assertEquals("Há 3 dias", salva.getInicioSintomas());
        assertEquals("Dipirona", salva.getMedicamentosEmUso());
        assertEquals("", salva.getAlergias(), "Campo opcional em branco deve virar vazio.");
    }

    @Test
    public void ct23_naoDeveAgendarSemSintomasOuInicioDosSintomas() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        LocalDateTime horario = LocalDateTime.of(segunda, LocalTime.of(8, 0));

        assertThrows(IllegalArgumentException.class,
                () -> service.agendarComPreConsulta(1, 100, horario, "  ", "Ontem", null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.agendarComPreConsulta(1, 100, horario, "Tosse", null, null, null, null));
        assertTrue(service.consultasDoPaciente(100).isEmpty(), "Sem pré-formulário válido nada deve ser agendado.");
    }

    @Test
    public void ct24_medicoDeveRegistrarPosConsulta() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        Consulta c = service.agendarComPreConsulta(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)),
                "Tosse", "Semana passada", null, null, null);

        assertThrows(IllegalArgumentException.class, () -> service.registrarPosConsulta(c, " ", null, null),
                "Anotações são obrigatórias.");

        service.registrarPosConsulta(c, "Pulmões limpos, garganta inflamada", "Faringite", "Repouso e hidratação");

        Consulta salva = service.consultasDoMedico(1).get(0);
        assertTrue(salva.temPosConsulta());
        assertEquals("Faringite", salva.getDiagnostico());
        assertEquals("Tosse", salva.getSintomas(), "Pós-consulta não pode apagar o pré-formulário.");
    }

    @Test
    public void ct25_naoDeveRegistrarPosConsultaEmConsultaCancelada() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        Consulta c = service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));
        service.cancelar(c);

        assertThrows(IllegalStateException.class, () -> service.registrarPosConsulta(c, "Anotação", null, null));
    }
        @Test
    public void ct135_naoDevePermitirMesmoPacienteAgendarComDoisMedicosEmHorariosSobrepostos() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        service.adicionarDisponibilidade(2, DayOfWeek.MONDAY, LocalTime.of(8, 15), LocalTime.of(10, 30), 45, segunda, segunda);

        // Paciente 100 agenda das 08:00 às 08:30 com o Médico 1
        service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));

        // Tenta agendar das 08:15 às 09:00 com o Médico 2 (conflito de horário para o mesmo paciente)
        assertThrows(IllegalStateException.class, () -> {
            service.agendar(2, 100, LocalDateTime.of(segunda, LocalTime.of(8, 15)));
        }, "Um paciente não pode estar em duas consultas simultâneas com médicos diferentes.");
    }

    @Test
    public void ct136_naoDeveAceitarHorarioComSegundosOuNanossegundosDiferentesDeZero() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0, 1)));
        }, "Horário com 1 segundo deve ser bloqueado por estar fora da grade exata.");

        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 30, 0, 100)));
        }, "Horário com nanossegundos deve ser bloqueado.");
    }

    @Test
    public void ct137_naoDevePermitirAgendarEmDiaDaSemanaQueOMedicoNaoAtende() {
        LocalDate segunda = proximaSegundaFeira();
        LocalDate quarta = segunda.plusDays(2);
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, segunda, segunda.plusDays(7));

        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, LocalDateTime.of(quarta, LocalTime.of(8, 0)));
        }, "Não deve permitir agendar na quarta-feira quando o médico só atende às segundas.");
    }

    @Test
    public void ct138_deveAtualizarPreConsultaEPersistirNoBancoENaoPermitirEmCancelada() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        Consulta c = service.agendarComPreConsulta(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)),
                "Febre leve", "Ontem", null, null, null);

        service.atualizarPreConsulta(c, "Febre alta e tosse", "Há 2 dias", "Dipirona", "Penicilina", "Urgente");

        Consulta salva = service.consultasDoPaciente(100).get(0);
        assertEquals("Febre alta e tosse", salva.getSintomas());
        assertEquals("Penicilina", salva.getAlergias());

        service.cancelar(salva);
        assertThrows(IllegalStateException.class, () -> {
            service.atualizarPreConsulta(salva, "Novo sintoma", "Hoje", null, null, null);
        }, "Não deve permitir editar pré-formulário de consulta já cancelada.");
    }

    @Test
    public void ct139_naoDeveAceitarParametrosNulosEmListarAtualizarOuPosConsulta() {
        LocalDate hoje = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> service.listarHorariosDisponiveis(1, null, hoje));
        assertThrows(IllegalArgumentException.class, () -> service.listarHorariosDisponiveis(1, hoje, null));
        assertThrows(IllegalArgumentException.class, () -> service.atualizarPreConsulta(null, "Dor", "Hoje", null, null, null));
        assertThrows(IllegalArgumentException.class, () -> service.registrarPosConsulta(null, "Anotação", null, null));
    }

    @Test
    public void ct140_FALHA_permiteCancelarConsultaQueJaOcorreuNoPassado() throws java.sql.SQLException {
        ConsultaRepository repo = new ConsultaRepository(database);
        Consulta passada = repo.create(new Consulta(1, 100, LocalDateTime.now().minusDays(10), 30));

        // FALHA REAL DO CÓDIGO: Permite cancelar retroativamente uma consulta que já aconteceu!
        assertThrows(IllegalStateException.class, () -> service.cancelar(passada),
                "FALHA ENCONTRADA: AgendamentoService.cancelar() permitiu cancelar uma consulta passada (há 10 dias).");
    }

    @Test
    public void ct141_FALHA_permiteCancelarConsultaQueJaPossuiPosConsultaRegistrada() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        Consulta c = service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));
        service.registrarPosConsulta(c, "Paciente atendido", "Gripe", "Repouso");

        // FALHA REAL DO CÓDIGO: Mesmo com prontuário médico preenchido, permite cancelar a consulta!
        assertThrows(IllegalStateException.class, () -> service.cancelar(c),
                "FALHA ENCONTRADA: Consulta que já recebeu pós-consulta médica não deveria poder ser cancelada.");
    }

    @Test
    public void ct142_FALHA_permiteRemoverDisponibilidadeComConsultasAtivasAgendadas() {
        LocalDate segunda = proximaSegundaFeira();
        DisponibilidadeMedico turno = service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 30)));

        // FALHA REAL DO CÓDIGO: Permite apagar o turno mesmo havendo paciente agendado nele!
        assertThrows(IllegalStateException.class, () -> service.removerDisponibilidade(turno),
                "FALHA ENCONTRADA: Sistema permitiu excluir disponibilidade que possui consulta ativa agendada.");
    }

    @Test
    public void ct143_FALHA_permiteAgendarConsultaParaMedicoOuPacienteInexistenteNoBanco() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(9999, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        // FALHA REAL DO CÓDIGO: Gera consultas órfãs vinculadas a IDs que não existem no banco!
        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(9999, 8888, LocalDateTime.of(segunda, LocalTime.of(8, 0)));
        }, "FALHA ENCONTRADA: Sistema permitiu agendar consulta para médico (9999) e paciente (8888) inexistentes.");
    }


public class AgendamentoServiceAuditoriaTest {

    private Database database;
    private AgendamentoService service;
    private PacienteRepository pacienteRepo;
    private MedicoRepository medicoRepo;
    private ConsultaRepository consultaRepo;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        service = new AgendamentoService(database);
        pacienteRepo = new PacienteRepository(database);
        medicoRepo = new MedicoRepository(database);
        consultaRepo = new ConsultaRepository(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    private LocalDate proximaSegundaFeira() {
        return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }

    @Test
    public void ct339_naoDevePermitirMesmoPacienteAgendarComDoisMedicosEmHorariosSobrepostos() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        service.adicionarDisponibilidade(2, DayOfWeek.MONDAY, LocalTime.of(8, 15), LocalTime.of(10, 30), 45, segunda, segunda);

        service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));

        assertThrows(IllegalStateException.class, () -> {
            service.agendar(2, 100, LocalDateTime.of(segunda, LocalTime.of(8, 15)));
        }, "Um paciente não pode estar em duas consultas simultâneas com médicos diferentes.");
    }

    @Test
    public void ct340_naoDeveAceitarHorarioComSegundosOuNanossegundosDiferentesDeZero() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0, 1)));
        }, "Horário com 1 segundo deve ser bloqueado por estar fora da grade exata.");

        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 30, 0, 500)));
        }, "Horário com nanossegundos deve ser bloqueado.");
    }

    @Test
    public void ct341_FALHA_BACKEND_permiteCancelarConsultaQueJaOcorreuNoPassado() throws SQLException {
        Consulta passada = consultaRepo.create(new Consulta(1, 100, LocalDateTime.now().minusDays(10), 30));

        // BUG PARA O BACKEND: AgendamentoService.cancelar() não valida if (!consulta.getDataHora().isAfter(LocalDateTime.now()))!
        assertThrows(IllegalStateException.class, () -> {
            service.cancelar(passada);
        }, "BUG BACKEND: Sistema permitiu cancelar retroativamente uma consulta que ocorreu há 10 dias.");
    }

    @Test
    public void ct342_FALHA_BACKEND_permiteCancelarConsultaQueJaTevePosConsultaRegistrada() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        Consulta c = service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));
        service.registrarPosConsulta(c, "Atendimento realizado", "Virose", "Repouso");

        // BUG PARA O BACKEND: Mesmo após o médico registrar diagnóstico e prescrição, permite cancelar a consulta!
        assertThrows(IllegalStateException.class, () -> {
            service.cancelar(c);
        }, "BUG BACKEND: Consulta com prontuário/pós-consulta já registrado não poderia ser cancelada.");
    }

    @Test
    public void ct343_FALHA_BACKEND_permiteRemoverDisponibilidadeComConsultasAtivasAgendadas() {
        LocalDate segunda = proximaSegundaFeira();
        DisponibilidadeMedico turno = service.adicionarDisponibilidade(
                1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 30)));

        // BUG PARA O BACKEND: Apaga o turno mesmo havendo pacientes agendados nele!
        assertThrows(IllegalStateException.class, () -> {
            service.removerDisponibilidade(turno);
        }, "BUG BACKEND: Sistema permitiu excluir disponibilidade que possui consulta ativa agendada.");
    }

    @Test
    public void ct344_FALHA_BACKEND_permiteAgendarConsultaParaMedicoOuPacienteInexistenteNoBanco() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(9999, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        // BUG PARA O BACKEND: Gera consultas órfãs vinculadas a IDs que não existem no banco!
        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(9999, 8888, LocalDateTime.of(segunda, LocalTime.of(8, 0)));
        }, "BUG BACKEND: Sistema permitiu agendar consulta para médico (9999) e paciente (8888) inexistentes.");
    }

    @Test
    public void ct345_FALHA_BACKEND_permiteCadastrarDisponibilidadeComPeriodoDeValidadeNoPassado() {
        LocalDate inicio1999 = LocalDate.of(1999, 1, 4);
        LocalDate fim1999 = LocalDate.of(1999, 1, 25);

        // BUG PARA O BACKEND: Permite salvar agenda cuja validade inteira já expirou há décadas!
        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, inicio1999, fim1999);
        }, "BUG BACKEND: Não deveria permitir cadastrar disponibilidade com validade inteira no passado (1999).");
    }

    @Test
    public void ct346_FALHA_BACKEND_permiteMarcarConsultaComAntecedenciaDe100AnosNoFuturo() {
        LocalDate ano2126 = LocalDate.of(2126, 12, 7).with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, ano2126, ano2126);

        // BUG PARA O BACKEND: Sistema aceita agendamento com 100 anos de antecedência sem limite máximo!
        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, LocalDateTime.of(ano2126, LocalTime.of(8, 0)));
        }, "BUG BACKEND: Sistema deveria limitar antecedência máxima para agendamento de consultas.");
    }

    @Test
    public void ct347_FALHA_BACKEND_permiteRegistrarPosConsultaAntesDaHoraAgendada() {
        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        Consulta futura = service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));

        // BUG PARA O BACKEND: Permite preencher prontuário de uma consulta que ainda nem aconteceu!
        assertThrows(IllegalStateException.class, () -> {
            service.registrarPosConsulta(futura, "Atendimento futuro", "Diagnóstico", "Prescrição");
        }, "BUG BACKEND: Não deveria permitir registrar pós-consulta antes da data/hora agendada.");
    }

    @Test
    public void ct348_FALHA_BACKEND_medicoConsegueAgendarConsultaParaSiMesmoComoPaciente() {
        Paciente p = new Paciente();
        p.setnome("Dr. João Silva");
        p.setCPF("52998224725");
        pacienteRepo.create(p);

        Medico m = new Medico();
        Calendar nasc = Calendar.getInstance();
        nasc.set(1985, Calendar.JANUARY, 10);
        m.setnome("Dr. João Silva");
        m.setCPF("52998224725");
        m.setBirthday(nasc.getTime());
        m.setCRM("12345");
        m.setufcrm("GO");
        m.setEspecialidade("Clínica Geral");
        medicoRepo.create(m);

        LocalDate segunda = proximaSegundaFeira();
        service.adicionarDisponibilidade(m.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        // BUG PARA O BACKEND: Médico consegue agendar consulta para si mesmo (mesmo CPF)!
        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(m.getId(), p.getId(), LocalDateTime.of(segunda, LocalTime.of(8, 0)));
        }, "BUG BACKEND: Um médico não deveria poder agendar consulta para si mesmo como paciente.");
    }
}

}
