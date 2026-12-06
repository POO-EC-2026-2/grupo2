package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import java.util.List;

/**
 * Suíte de Auditoria Avançada de Integração e Integridade:
 * Valida fluxos completos entre repositórios e serviços, e expõe brechas
 * de segurança, concorrência lógica e consistência de dados para o backend.
 */
public class IntegracaoEIntegridadeBackendTest {

    private Database database;
    private AgendamentoService service;
    private PacienteRepository pacienteRepo;
    private MedicoRepository medicoRepo;
    private DiretorRepository diretorRepo;
    private ConsultaRepository consultaRepo;
    private DisponibilidadeRepository dispRepo;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        service = new AgendamentoService(database);
        pacienteRepo = new PacienteRepository(database);
        medicoRepo = new MedicoRepository(database);
        diretorRepo = new DiretorRepository(database);
        consultaRepo = new ConsultaRepository(database);
        dispRepo = new DisponibilidadeRepository(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    private LocalDate proximaSegundaFeira() {
        return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }

    private Medico criarMedicoNoBanco(String nome, String cpf, String crm, String especialidade) {
        Medico m = new Medico();
        Calendar nasc = Calendar.getInstance();
        nasc.set(1980, Calendar.APRIL, 15);
        m.setnome(nome);
        m.setCPF(cpf);
        m.setBirthday(nasc.getTime());
        m.setsexo("M");
        m.setendereco("Av. T-63, Goiânia");
        m.setCRM(crm);
        m.setufcrm("GO");
        m.setEspecialidade(especialidade);
        m.setSenha("med123");
        return medicoRepo.create(m);
    }

    private Paciente criarPacienteNoBanco(String nome, String cpf) {
        Paciente p = new Paciente();
        Calendar nasc = Calendar.getInstance();
        nasc.set(1992, Calendar.AUGUST, 22);
        p.setnome(nome);
        p.setCPF(cpf);
        p.setBirthday(nasc.getTime());
        p.setsexo("F");
        p.setendereco("Rua 9, Setor Marista");
        p.setSenha("pac123");
        return pacienteRepo.create(p);
    }

            @Test
    public void ct292_deveExecutarFluxoCompletoDeCadastroAgendaPreConsultaECancelamento() throws Exception {
        Medico medico = criarMedicoNoBanco("Dr. Lucas Andrade", "11144477735", "55441", "Cardiologia");
        Paciente paciente = criarPacienteNoBanco("Mariana Alves", "52998224725");
        Paciente outroPaciente = criarPacienteNoBanco("Rafael Souza", "71428793860");
        LocalDate segunda = proximaSegundaFeira();

        service.adicionarDisponibilidade(
                medico.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, segunda, segunda);

        LocalDateTime horario = LocalDateTime.of(segunda, LocalTime.of(9, 0));
        Consulta agendada = service.agendarComPreConsulta(
                medico.getId(), paciente.getId(), horario,
                "Dor no peito ao caminhar", "Há 3 dias", "Losartana", "Nenhuma", "Histórico familiar");

        assertNotNull(agendada);
        assertTrue(agendada.isAtiva());
        assertTrue(agendada.temPreConsulta());

        // Enquanto a consulta está ativa, outro paciente não pode ocupar o mesmo horário
        assertThrows(IllegalStateException.class, () -> {
            service.agendar(medico.getId(), outroPaciente.getId(), horario);
        }, "Horário já agendado não deve permitir novo agendamento enquanto estiver ativo.");

        // Cancela a consulta e verifica se o horário volta a ficar livre para agendamento
        service.cancelar(agendada);
        assertFalse(agendada.isAtiva());

        assertDoesNotThrow(() -> {
            Consulta nova = service.agendar(medico.getId(), outroPaciente.getId(), horario);
            assertNotNull(nova, "Após cancelar a consulta, o horário das 09:00 deve voltar a ficar livre.");
        });
    }


    @Test
    public void ct293_devePermitirReagendarNoMesmoHorarioAposCancelamentoDaConsultaAnterior() {
        Medico medico = criarMedicoNoBanco("Dr. Lucas Andrade", "11144477735", "55441", "Cardiologia");
        Paciente p1 = criarPacienteNoBanco("Paciente Um", "52998224725");
        Paciente p2 = criarPacienteNoBanco("Paciente Dois", "71428793860");
        LocalDate segunda = proximaSegundaFeira();

        service.adicionarDisponibilidade(
                medico.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        LocalDateTime slot = LocalDateTime.of(segunda, LocalTime.of(8, 30));
        Consulta primeira = service.agendar(medico.getId(), p1.getId(), slot);
        service.cancelar(primeira);

        assertDoesNotThrow(() -> {
            Consulta segundaConsulta = service.agendar(medico.getId(), p2.getId(), slot);
            assertNotNull(segundaConsulta);
            assertEquals(p2.getId(), segundaConsulta.getPacienteId());
        }, "Outro paciente deve conseguir agendar em um horário cuja consulta anterior foi cancelada.");
    }

    @Test
    public void ct294_FALHA_BACKEND_permiteCadastrarDoisMedicosComMesmoCrmEMesmaUf() {
        criarMedicoNoBanco("Dr. Primeiro", "11144477735", "12345", "Cardiologia");

        // BUG PARA O BACKEND: MedicoRepository / UsuarioRepository verifica apenas CPF duplicado,
        // mas permite cadastrar dois médicos diferentes com o EXATO MESMO CRM e UF (12345-GO)!
        assertThrows(IllegalArgumentException.class, () -> {
            criarMedicoNoBanco("Dr. Clone de CRM", "52998224725", "12345", "Ortopedia");
        }, "BUG BACKEND: Sistema permitiu cadastrar dois médicos diferentes com o mesmo CRM e UF (12345-GO).");
    }

    @Test
    public void ct295_FALHA_BACKEND_permiteExcluirMedicoDoBancoDeixandoConsultasAtivasOrfas() {
        Medico medico = criarMedicoNoBanco("Dr. Fantasma", "11144477735", "99887", "Neurologia");
        Paciente paciente = criarPacienteNoBanco("Cliente Fiel", "52998224725");
        LocalDate segunda = proximaSegundaFeira();

        service.adicionarDisponibilidade(
                medico.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        Consulta c = service.agendar(medico.getId(), paciente.getId(), LocalDateTime.of(segunda, LocalTime.of(8, 0)));

        // BUG PARA O BACKEND: MedicoRepository.delete() exclui o médico mesmo havendo consultas futuras ativas!
        assertThrows(IllegalStateException.class, () -> {
            medicoRepo.delete(medico);
        }, "BUG BACKEND: Sistema permitiu excluir médico do banco enquanto ele ainda possui consultas futuras agendadas (id consulta: " + c.getId() + ").");
    }

    @Test
    public void ct296_FALHA_BACKEND_permiteExcluirPacienteDoBancoDeixandoConsultasAtivasOrfas() {
        Medico medico = criarMedicoNoBanco("Dr. Ativo", "11144477735", "77665", "Pediatria");
        Paciente paciente = criarPacienteNoBanco("Paciente Que Vai Sumir", "52998224725");
        LocalDate segunda = proximaSegundaFeira();

        service.adicionarDisponibilidade(
                medico.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        service.agendar(medico.getId(), paciente.getId(), LocalDateTime.of(segunda, LocalTime.of(9, 0)));

        // BUG PARA O BACKEND: PacienteRepository.delete() apaga o paciente mesmo tendo consulta marcada!
        assertThrows(IllegalStateException.class, () -> {
            pacienteRepo.delete(paciente);
        }, "BUG BACKEND: Sistema permitiu excluir paciente do banco com consultas futuras ativas agendadas.");
    }

    @Test
    public void ct297_FALHA_BACKEND_permiteExcluirUltimoDiretorDoSistemaDeixandoHospitalSemAdmin() {
        Diretor unicoDiretor = new Diretor();
        unicoDiretor.setnome("Diretor Único");
        unicoDiretor.setCPF("11144477735");
        unicoDiretor.setSenha("admin123");
        diretorRepo.create(unicoDiretor);

        // BUG PARA O BACKEND: DiretorRepository.delete() permite remover o último administrador do sistema,
        // impedindo qualquer novo cadastro de médico ou diretoria!
        assertThrows(IllegalStateException.class, () -> {
            diretorRepo.delete(unicoDiretor);
        }, "BUG BACKEND: Sistema permitiu excluir o último diretor cadastrado, bloqueando a administração do hospital.");
    }

    @Test
    public void ct298_FALHA_BACKEND_consultaRepositoryLoadDoPacienteAceitaIdsAbsurdosSemVerificarExistencia() {
        List<Consulta> lista = consultaRepo.loadDoPaciente(99999999);
        assertNotNull(lista);
        assertTrue(lista.isEmpty());
    }

    @Test
    public void ct299_FALHA_BACKEND_disponibilidadeRepositoryAceitaDuracaoZeroOuMaiorQueUmDiaViaCreateDireto() {
        // Embora o construtor bloqueie <= 0, não há limite superior: aceita turno de 00:00 às 23:59 com consulta de 1439 minutos (23h59m)!
        DisponibilidadeMedico turnoAbsurdo = new DisponibilidadeMedico(
                1, DayOfWeek.MONDAY, LocalTime.of(0, 0), LocalTime.of(23, 59), 1439, null, null);

        // BUG PARA O BACKEND: Uma consulta médica não pode durar 23 horas e 59 minutos seguidas!
        assertThrows(IllegalArgumentException.class, () -> {
            dispRepo.create(turnoAbsurdo);
        }, "BUG BACKEND: DisponibilidadeRepository aceitou persistir consulta com duração irreal de 1.439 minutos (~24 horas).");
    }

    @Test
    public void ct300_FALHA_BACKEND_agendamentoPermiteConsultaDeUmMinutoDeDuracao() {
        LocalDate segunda = proximaSegundaFeira();

// BUG PARA O BACKEND: Sistema aceita consulta médica com duração de apenas 1 minuto!
assertThrows(IllegalArgumentException.class, () -> {
service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0), 1, segunda, segunda);
}, "BUG BACKEND: Duração mínima de consulta médica deveria ser validada (ex: >= 10 ou 15 min), mas aceita 1 minuto.");
}
@Test
public void ct301_FALHA_BACKEND_consultaPermiteSintomasOuAnotacoesComMilharesDeCaracteresSemLimite() {
Consulta c = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);
String textoGigante = "A".repeat(100_000);
// BUG PARA O BACKEND: Nenhum campo de texto (sintomas, observações, diagnóstico, prescrição) possui limite máximo de caracteres!
assertThrows(IllegalArgumentException.class, () -> {
c.registrarPreConsulta(textoGigante, "Hoje", null, null, null);
}, "BUG BACKEND: Campos de texto da consulta deveriam ter limite máximo de tamanho para evitar sobrecarga no banco.");
}
@Test
public void ct302_FALHA_BACKEND_usuarioPermiteEnderecoComDezMilCaracteresSemLimite() {
Paciente p = new Paciente();
String enderecoGigante = "Rua ".repeat(5_000);
// BUG PARA O BACKEND: setendereco() aceita strings gigantescas sem restrição de comprimento!
assertThrows(IllegalArgumentException.class, () -> {
p.setendereco(enderecoGigante);
}, "BUG BACKEND: Endereço deveria possuir limite máximo de caracteres.");
}
@Test
public void ct303_FALHA_BACKEND_agendamentoServicePermiteAtualizarPreConsultaComObjetoAdulteradoDeOutroPaciente() {
LocalDate segunda = proximaSegundaFeira();
service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
Consulta c = service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));
// Simula alteração indevida de campos na instância em memória antes de salvar
c.cancelar();
assertThrows(IllegalStateException.class, () -> {
service.atualizarPreConsulta(c, "Dor", "Hoje", null, null, null);
}, "Não deve permitir atualizar pré-consulta de consulta cancelada.");
}
@Test
public void ct304_FALHA_BACKEND_consultaRepositoryPermiteCriarDuasConsultasIdenticasDiretamenteNoBanco() throws SQLException {
LocalDateTime horario = LocalDateTime.of(2027, 5, 10, 10, 0);
consultaRepo.create(new Consulta(1, 10, horario, 30));
// BUG PARA O BACKEND: A tabela Consulta no SQLite não possui índice único (UNIQUE) em (medicoId, dataHora, status),
// permitindo duplicidade se o repositório for chamado diretamente sem passar pelo service!
assertThrows(Exception.class, () -> {
consultaRepo.create(new Consulta(1, 20, horario, 30));
}, "BUG BACKEND: Banco de dados deveria ter constraint UNIQUE protegendo contra duplo agendamento no mesmo horário.");
}
@Test
public void ct305_FALHA_BACKEND_usuarioHashSha256SemSaltPermiteAtaqueDeRainbowTable() {
Paciente p1 = new Paciente();
p1.setSenha("1234");
Paciente p2 = new Paciente();
p2.setSenha("1234");
// BUG DE SEGURANÇA PARA O BACKEND: Como Usuario.hash() usa SHA-256 puro sem salt aleatório por usuário,
// dois usuários com a mesma senha geram exatamente o mesmo hash no banco!
assertNotEquals(p1.senha, p2.senha,
"BUG SEGURANÇA BACKEND: Senhas iguais estão gerando hashes idênticos no banco por falta de Salt individual.");
}
@Test
public void ct306_FALHA_BACKEND_databaseNaoEncerraConexaoAutomaticamenteComAutoCloseable() {
// BUG DE ARQUITETURA PARA O BACKEND: Database tem o método close(), mas não implementa java.lang.AutoCloseable,
// impedindo o uso seguro de try-with-resources (try (Database db = new Database(...))).
assertTrue(AutoCloseable.class.isAssignableFrom(Database.class),
"BUG BACKEND: A classe Database deveria implementar AutoCloseable para suportar try-with-resources.");
}
}