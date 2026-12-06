package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Calendar;
import java.util.List;

public class DiretorRepositoryTest {

    private Database database;
    private DiretorRepository repo;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        repo = new DiretorRepository(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    private Diretor criarDiretorCompleto(String nome, String cpf) {
        Diretor d = new Diretor();
        Calendar cal = Calendar.getInstance();
        cal.set(1980, Calendar.APRIL, 10);
        d.setnome(nome);
        d.setCPF(cpf);
        d.setBirthday(cal.getTime());
        d.setsexo("M");
        d.setendereco("Rua 9, Setor Marista");
        d.setSenha("admin123");
        return d;
    }

    @Test
    public void ct114_deveSalvarListarEContarDiretoresNoBanco() {
        assertEquals(0, repo.count(), "Banco recém-criado deve iniciar com 0 diretores.");
        assertTrue(repo.loadAll().isEmpty(), "Lista inicial deve estar vazia.");

        Diretor d = criarDiretorCompleto("Marcos Antônio", "11144477735");
        repo.create(d);

        assertEquals(1, repo.count(), "Deve contabilizar 1 diretor após inserção.");
        List<Diretor> todos = repo.loadAll();
        assertEquals(1, todos.size());
        assertEquals("Marcos Antônio", todos.get(0).getnome());
        assertTrue(todos.get(0).verificarSenha("admin123"), "Senha em hash deve validar após leitura do SQLite.");
    }

    @Test
    public void ct115_deveBuscarDiretorPorCpfComESemMascara() {
        repo.create(criarDiretorCompleto("Helena Castro", "11144477735"));

        assertNotNull(repo.loadByCPF("11144477735"), "Deve encontrar diretor pelo CPF sem pontuação.");
        assertNotNull(repo.loadByCPF("111.444.777-35"), "Deve encontrar diretor pelo CPF com pontuação.");
        assertNull(repo.loadByCPF("52998224725"), "CPF não cadastrado deve retornar null.");
        assertNull(repo.loadByCPF(null), "CPF nulo deve retornar null sem lançar exceção.");
    }

    @Test
    public void ct116_naoDevePermitirCadastrarDiretoresComCpfDuplicado() {
        repo.create(criarDiretorCompleto("Diretor Primeiro", "11144477735"));

        Diretor duplicado = criarDiretorCompleto("Diretor Segundo", "111.444.777-35");
        assertThrows(IllegalArgumentException.class, () -> repo.create(duplicado),
                "Não deve permitir persistir dois diretores com o mesmo CPF.");
    }

    @Test
    public void ct117_deveAtualizarDadosDoDiretorNoBanco() {
        Diretor d = repo.create(criarDiretorCompleto("Diretor Antigo", "11144477735"));

        d.setnome("Diretor Novo");
        d.setendereco("Novo Endereço, 500");
        repo.update(d);

        Diretor atualizado = repo.loadFromId(d.getId());
        assertNotNull(atualizado);
        assertEquals("Diretor Novo", atualizado.getnome());
        assertEquals("Novo Endereço, 500", atualizado.getendereco());
    }

    @Test
    public void ct118_deveExcluirDiretorDoBanco() {
        Diretor d = repo.create(criarDiretorCompleto("Diretor Para Excluir", "11144477735"));

        repo.delete(d);

        assertNull(repo.loadFromId(d.getId()), "Diretor excluído não deve mais ser encontrado pelo ID.");
        assertNull(repo.loadByCPF("11144477735"), "Diretor excluído não deve mais ser encontrado pelo CPF.");
        assertEquals(0, repo.count());
    }

    @Test
    public void ct119_naoDeveSalvarAtualizarOuDeletarDiretorNulo() {
        assertThrows(IllegalArgumentException.class, () -> repo.create(null), "Não deve criar diretor null.");
        assertThrows(IllegalArgumentException.class, () -> repo.update(null), "Não deve atualizar diretor null.");
        assertThrows(IllegalArgumentException.class, () -> repo.delete(null), "Não deve deletar diretor null.");
    }

    @Test
    public void ct120_naoDeveBuscarDiretorPorIdNegativoOuZero() {
        assertThrows(IllegalArgumentException.class, () -> repo.loadFromId(-1), "Busca por ID negativo deve lançar exceção.");
        assertThrows(IllegalArgumentException.class, () -> repo.loadFromId(-999), "Busca por ID negativo extremo deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> repo.loadFromId(0), "Busca por ID zero deve lançar exceção.");
    }

    @Test
    public void ct121_naoDeveSalvarDiretorVazioSemDadosObrigatorios() {
        Diretor vazio = new Diretor();
        assertThrows(Exception.class, () -> repo.create(vazio),
                "Não deve persistir no banco um diretor totalmente vazio.");
    }

    @Test
    public void ct122_FALHA_updatePermiteDuplicarCpfDeOutroDiretorOuSalvarSemNome() {
        Diretor d1 = repo.create(criarDiretorCompleto("Diretor Um", "11144477735"));
        Diretor d2 = repo.create(criarDiretorCompleto("Diretor Dois", "52998224725"));

        // FALHA REAL #1: update() permite sobrescrever CPF para um já existente em outro diretor
        d2.setCPF(d1.getCPF());
        assertThrows(IllegalArgumentException.class, () -> repo.update(d2),
                "FALHA ENCONTRADA: update() permitiu duplicar o CPF de outro diretor no banco.");

        // FALHA REAL #2: update() permite salvar objeto com nome nulo
        Diretor semNome = new Diretor();
        semNome.setId(d1.getId());
        assertThrows(IllegalArgumentException.class, () -> repo.update(semNome),
                "FALHA ENCONTRADA: update() permitiu atualizar diretor sem nome obrigatório.");
    }
}
