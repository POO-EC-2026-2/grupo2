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

public class MaisBugsDoBackendTest {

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

    @Test
    public void ct231_BUG_BACKEND_usuarioAceitaNomeComApenasUmaLetraOuPontuacaoIsolada() {
        Paciente p = new Paciente();

        // BUG PARA O BACKEND: Regex "\\p{L}[\\p{L} .'-]*" aceita nome com 1 letra ("A") ou "A...."!
        assertThrows(IllegalArgumentException.class, () -> p.setnome("A"),
                "BUG BACKEND: Nome com apenas 1 caractere ('A') não deveria ser aceito como nome completo.");
        assertThrows(IllegalArgumentException.class, () -> p.setnome("A........"),
                "BUG BACKEND: Nome composto por uma letra e vários pontos deveria ser bloqueado.");
    }

    @Test
    public void ct232_BUG_BACKEND_usuarioAceitaEnderecoComApenasUmCaractereOuNumerosIsolados() {
        Paciente p = new Paciente();

        // BUG PARA O BACKEND: setendereco() checa apenas isBlank(), aceitando "." ou "1" como endereço válido!
        assertThrows(IllegalArgumentException.class, () -> p.setendereco("."),
                "BUG BACKEND: Endereço com 1 caractere ('.') não deveria ser aceito.");
        assertThrows(IllegalArgumentException.class, () -> p.setendereco("1"),
                "BUG BACKEND: Endereço com apenas '1' não deveria ser aceito.");
    }

    @Test
    public void ct233_BUG_BACKEND_usuarioAceitaSexoIrrealForaDeMasculinoFemininoOutro() {
        Paciente p = new Paciente();

        // BUG PARA O BACKEND: setsexo() aceita qualquer palavra com letras, como "Banana" ou "Aviao"!
        assertThrows(IllegalArgumentException.class, () -> p.setsexo("Banana"),
                "BUG BACKEND: Sexo deveria validar opções válidas (M, F, Masculino, Feminino, Outro) e rejeitar 'Banana'.");
    }

    @Test
    public void ct234_BUG_BACKEND_medicoAceitaEspecialidadeComNumerosOuCaracteresEspeciais() {
        Medico m = new Medico();

        // BUG PARA O BACKEND: setEspecialidade() checa apenas isBlank(), aceitando "12345" ou "@@@" como especialidade médica!
        assertThrows(IllegalArgumentException.class, () -> m.setEspecialidade("12345"),
                "BUG BACKEND: Especialidade médica não pode ser apenas números ('12345').");
        assertThrows(IllegalArgumentException.class, () -> m.setEspecialidade("'; DROP TABLE Medico;"),
                "BUG BACKEND: Especialidade médica deveria bloquear caracteres de SQL Injection.");
    }

    @Test
    public void ct235_BUG_BACKEND_medicoAceitaIdadeIrrealDe125AnosClinicamenteAtivo() {
        Medico m = new Medico();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -125);

        // BUG PARA O BACKEND: Medico herda limite de 130 anos de Usuario, permitindo médico de 125 anos!
        assertThrows(IllegalArgumentException.class, () -> m.setBirthday(cal.getTime()),
                "BUG BACKEND: Não deveria permitir cadastrar médico ativo com 125 anos de idade.");
    }

    @Test
    public void ct236_BUG_BACKEND_agendamentoPermiteTurnoComDuracaoQueNaoDivideOHorario() {
        LocalDate segunda = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        // BUG PARA O BACKEND: Turno de 08:00 às 08:50 (50 min) com consultas de 30 min deixa 20 min perdidos sem validar!
        assertThrows(IllegalArgumentException.class, () -> {
            service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(8, 50), 30, segunda, segunda);
        }, "BUG BACKEND: Duração da consulta deveria ser divisora exata do intervalo do turno ou validar sobra.");
    }

    @Test
    public void ct237_BUG_BACKEND_agendamentoPermiteMarcarConsultaComAntecedenciaDe100AnosNoFuturo() {
        LocalDate ano2126 = LocalDate.of(2126, 12, 7).with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, ano2126, ano2126);

        // BUG PARA O BACKEND: Sistema permite agendar consulta para daqui a 100 anos (ano 2126)!
        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(1, 100, LocalDateTime.of(ano2126, LocalTime.of(8, 0)));
        }, "BUG BACKEND: Não deveria permitir agendar consulta com 100 anos de antecedência.");
    }

    @Test
    public void ct238_BUG_BACKEND_consultaPermiteRegistrarPosConsultaAntesDaHoraDaConsultaAcontecer() {
        LocalDate segunda = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        // Consulta marcada para semana que vem (ainda nem aconteceu!)
        Consulta futura = service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));

        // BUG PARA O BACKEND: Médico consegue preencher prontuário/pós-consulta de uma consulta futura que ainda não ocorreu!
        assertThrows(IllegalStateException.class, () -> {
            service.registrarPosConsulta(futura, "Paciente atendido no futuro", "Diagnóstico", "Prescrição");
        }, "BUG BACKEND: Não deveria permitir registrar pós-consulta antes do horário agendado da consulta.");
    }

    @Test
    public void ct239_BUG_BACKEND_consultaPermiteSobrescreverPosConsultaJaFinalizadaSemBloqueio() {
        LocalDate segunda = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        Consulta c = service.agendar(1, 100, LocalDateTime.of(segunda, LocalTime.of(8, 0)));

        c.registrarPosConsulta("Primeiro diagnóstico", "Gripe", "Repouso");

        // BUG PARA O BACKEND: Qualquer chamada subsequente apaga e sobrescreve o prontuário médico anterior sem restrição!
        assertThrows(IllegalStateException.class, () -> {
            c.registrarPosConsulta("Diagnóstico adulterado", "Outra doença", "Outro remédio");
        }, "BUG BACKEND: Pós-consulta já registrada não deveria ser sobrescrita livremente.");
    }

    @Test
    public void ct240_BUG_BACKEND_pacientePodeSeCadastrarComoMedicoComMesmoCpfSemBloqueioCruzado() {
        Paciente p = new Paciente();
        p.setnome("João da Silva");
        p.setCPF("52998224725");
        pacienteRepo.create(p);

        Medico m = new Medico();
        Calendar nasc = Calendar.getInstance();
        nasc.set(1985, Calendar.JANUARY, 10);
        m.setnome("Dr. João da Silva");
        m.setCPF("52998224725");
        m.setBirthday(nasc.getTime());
        m.setCRM("12345");
        m.setufcrm("GO");
        m.setEspecialidade("Clínica Geral");
        medicoRepo.create(m);

        // Se o mesmo usuário é paciente e médico com mesmo CPF, ele consegue agendar consulta PARA SI MESMO!
        LocalDate segunda = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        service.adicionarDisponibilidade(m.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);

        // BUG PARA O BACKEND: Médico consegue agendar consulta dele mesmo como paciente!
        assertThrows(IllegalArgumentException.class, () -> {
            service.agendar(m.getId(), p.getId(), LocalDateTime.of(segunda, LocalTime.of(8, 0)));
        }, "BUG BACKEND: Um médico não deveria poder agendar consulta para si mesmo como paciente.");
    }
}
