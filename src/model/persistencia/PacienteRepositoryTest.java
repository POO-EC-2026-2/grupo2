package model.persistencia;

import model.servico.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import java.util.List;

public class PacienteRepositoryTest {
    private Database database;
    private PacienteRepository repo;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        repo = new PacienteRepository(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    private Paciente criarPacienteValido(String nome, String cpf) {
        Paciente p = new Paciente();
        Calendar cal = Calendar.getInstance();
        cal.set(1994, Calendar.SEPTEMBER, 15);
        p.setnome(nome);
        p.setCPF(cpf);
        p.setBirthday(cal.getTime());
        p.setsexo("F");
        p.setendereco("Rua 15, Setor Oeste");
        p.setSenha("pac123");
        return p;
    }

    @Test
    public void ct63_devePersistirBuscarAtualizarEExcluirPacienteValido() {
        Paciente p = repo.create(criarPacienteValido("Camila Ferreira", "52998224725"));
        assertTrue(p.getId() > 0, "O ID deve ser gerado pelo SQLite.");
        assertEquals(1, repo.count());

        Paciente encontrado = repo.loadByCPF("529.982.247-25");
        assertNotNull(encontrado);
        assertEquals("Camila Ferreira", encontrado.getnome());

        encontrado.setendereco("Novo Endereço, 999");
        repo.update(encontrado);
        assertEquals("Novo Endereço, 999", repo.loadFromId(p.getId()).getendereco());

        repo.delete(encontrado);
        assertNull(repo.loadFromId(p.getId()));
        assertEquals(0, repo.count());
    }

    @Test
    public void ct64_naoDevePermitirCadastrarPacientesComCpfDuplicado() {
        repo.create(criarPacienteValido("Paciente Um", "52998224725"));

        Paciente duplicado = criarPacienteValido("Paciente Dois", "529.982.247-25");
        assertThrows(IllegalArgumentException.class, () -> {
            repo.create(duplicado);
        }, "Não deve permitir cadastrar dois pacientes com o mesmo CPF.");
    }

    @Test
    public void ct65_deveListarTodosOsPacientesCadastrados() {
        assertTrue(repo.loadAll().isEmpty());

        repo.create(criarPacienteValido("Paciente A", "52998224725"));
        repo.create(criarPacienteValido("Paciente B", "11144477735"));

        List<Paciente> todos = repo.loadAll();
        assertEquals(2, todos.size(), "Deve retornar exatamente os 2 pacientes cadastrados.");
    }

    @Test
    public void ct66_naoDeveAceitarOperacoesComPacienteNuloOuIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> repo.create(null));
        assertThrows(IllegalArgumentException.class, () -> repo.update(null));
        assertThrows(IllegalArgumentException.class, () -> repo.delete(null));
        assertThrows(IllegalArgumentException.class, () -> repo.loadFromId(0));
        assertThrows(IllegalArgumentException.class, () -> repo.loadFromId(-1));
        assertNull(repo.loadByCPF(null));
    }

    @Test
    public void ct67_deveValidarSenhaHashAposLeituraDoBanco() {
        Paciente p = repo.create(criarPacienteValido("Lucas Andrade", "52998224725"));
        Paciente doBanco = repo.loadFromId(p.getId());

        assertTrue(doBanco.verificarSenha("pac123"), "Senha deve validar após persistência no SQLite.");
        assertFalse(doBanco.verificarSenha("errada"), "Senha incorreta deve ser recusada.");
    }

    @Test
    public void ct358_FALHA_BACKEND_updatePermiteDuplicarCpfDeOutroPacienteNoBanco() {
        Paciente p1 = repo.create(criarPacienteValido("Paciente Um", "52998224725"));
        Paciente p2 = repo.create(criarPacienteValido("Paciente Dois", "11144477735"));

        p2.setCPF(p1.getCPF());
        assertThrows(IllegalArgumentException.class, () -> {
            repo.update(p2);
        }, "BUG BACKEND: PacienteRepository.update() permitiu duplicar o CPF de outro paciente já cadastrado.");
    }

    @Test
    public void ct359_FALHA_BACKEND_updatePermiteSalvarPacienteComNomeNuloViolandoObrigatoriedade() {
        Paciente p1 = repo.create(criarPacienteValido("Paciente Um", "52998224725"));

        Paciente semNome = new Paciente();
        semNome.setId(p1.getId());

        assertThrows(IllegalArgumentException.class, () -> {
            repo.update(semNome);
        }, "BUG BACKEND: PacienteRepository.update() permitiu atualizar paciente deixando nome nulo.");
    }

    @Test
    public void ct360_FALHA_BACKEND_deletePermiteExcluirPacienteComConsultasFuturasAtivas() {
        Paciente p = repo.create(criarPacienteValido("Paciente Com Consulta", "52998224725"));
        AgendamentoService service = new AgendamentoService(database);
        LocalDate segunda = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        service.adicionarDisponibilidade(1, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), 30, segunda, segunda);
        service.agendar(1, p.getId(), LocalDateTime.of(segunda, LocalTime.of(8, 0)));

        assertThrows(IllegalStateException.class, () -> {
            repo.delete(p);
        }, "BUG BACKEND: PacienteRepository.delete() permitiu excluir paciente que possui consultas futuras agendadas.");
    }

    @Test
    public void ct361_FALHA_BACKEND_deleteSilenciaQuandoPacienteNaoExisteNoBanco() {
        Paciente fantasma = criarPacienteValido("Paciente Fantasma", "52998224725");

        assertThrows(IllegalArgumentException.class, () -> {
            repo.delete(fantasma);
        }, "BUG BACKEND: PacienteRepository.delete() silenciou a exclusão de um paciente inexistente (id=0).");
    }

    @Test
    public void ct362_FALHA_BACKEND_permiteSalvarPacienteComEnderecoGigantescoDeCemMilCaracteres() {
        Paciente p = criarPacienteValido("Paciente Texto Gigante", "52998224725");
        p.setendereco("X".repeat(100_000));

        assertThrows(IllegalArgumentException.class, () -> {
            repo.create(p);
        }, "BUG BACKEND: Sistema aceitou persistir endereço com 100.000 caracteres sem limite máximo.");
    }
}
