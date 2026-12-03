import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Date;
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

    @Test
    public void ct69_deveSalvarEListarPacientesNoBanco() {
        Paciente p = new Paciente();
        p.setnome("Maria da Silva");
        p.setCPF("52998224725");
        p.setBirthday(new Date());
        p.setendereco("Rua 7, Centro");
        p.setsexo("F");

        repo.create(p);
        List<Paciente> todos = repo.loadAll();

        assertEquals(1, todos.size(), "Deve existir 1 paciente salvo no banco.");
        assertEquals("Maria da Silva", todos.get(0).getnome());
    }

    @Test
    public void ct70_deveAtualizarDadosDoPacienteNoBanco() {
        Paciente p = new Paciente();
        p.setId(1);
        p.setnome("Joao da Silveira");
        p.setendereco("Endereco Antigo");
        repo.create(p);

        p.setendereco("Endereco Novo, 500");
        repo.update(p);

        Paciente atualizado = repo.loadFromId(1);
        assertNotNull(atualizado);
        assertEquals("Endereco Novo, 500", atualizado.getendereco());
    }

    @Test
    public void ct71_deveExcluirPacienteDoBanco() {
        Paciente p = new Paciente();
        p.setId(2);
        p.setnome("Paciente Teste Exclusao");
        repo.create(p);

        repo.delete(p);

        assertNull(repo.loadFromId(2), "O paciente excluído não deve mais ser encontrado no banco.");
    }

    @Test
    public void ct72_naoDeveSalvarOuDeletarPacienteNulo() {
        assertThrows(IllegalArgumentException.class, () -> {
            repo.create(null);
        }, "Não deve salvar paciente null no banco.");

        assertThrows(IllegalArgumentException.class, () -> {
            repo.delete(null);
        }, "Não deve deletar paciente null no banco.");
    }

    @Test
    public void ct73_naoDeveBuscarPacientePorIdNegativoOuZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            repo.loadFromId(-5);
        }, "Busca por ID negativo deve lançar exceção.");

        assertThrows(IllegalArgumentException.class, () -> {
            repo.loadFromId(0);
        }, "Busca por ID zero deve lançar exceção.");
    }

    @Test
    public void ct74_naoDeveSalvarPacienteVazioSemDadosObrigatorios() {
        Paciente pacienteVazio = new Paciente();
        assertThrows(Exception.class, () -> {
            repo.create(pacienteVazio);
        }, "Não deve persistir no banco um paciente totalmente vazio (nome e CPF nulos).");
    }

    @Test
    public void ct75_deveRetornarListaVaziaQuandoBancoDePacientesEstiverVazio() {
        List<Paciente> lista = repo.loadAll();
        assertNotNull(lista);
        assertTrue(lista.isEmpty(), "Banco recém-criado deve retornar lista vazia.");
    }
}
