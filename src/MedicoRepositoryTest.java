package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Calendar;
import java.util.List;

public class MedicoRepositoryTest {

    private Database database;
    private MedicoRepository repo;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        repo = new MedicoRepository(database);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    private Medico criarMedicoValido(String nome, String cpf, String crm, String uf, String especialidade) {
        Medico m = new Medico();
        Calendar nasc = Calendar.getInstance();
        nasc.set(1982, Calendar.MAY, 20);

        m.setnome(nome);
        m.setCPF(cpf);
        m.setBirthday(nasc.getTime());
        m.setsexo("M");
        m.setendereco("Av. T-63, 1200, Goiânia");
        m.setCRM(crm);
        m.setufcrm(uf);
        m.setEspecialidade(especialidade);
        m.setSenha("med123");
        return m;
    }

    @Test
    public void ct96_devePersistirERecuperarTodosOsCamposEspecificosDoMedicoNoSqlite() {
        Medico m = criarMedicoValido("Dr. Marcos Vinícius", "52998224725", "123.456", "go", "Cardiologia");
        Medico salvo = repo.create(m);

        assertTrue(salvo.getId() > 0, "O ID deve ser gerado automaticamente pelo SQLite.");

        Medico recuperado = repo.loadFromId(salvo.getId());
        assertNotNull(recuperado, "O médico salvo deve ser encontrado pelo ID.");
        assertEquals("Dr. Marcos Vinícius", recuperado.getnome());
        assertEquals("52998224725", recuperado.getCPF());
        assertEquals("123456", recuperado.getCRM(), "CRM deve persistir normalizado no banco.");
        assertEquals("GO", recuperado.getufcrm(), "UF do CRM deve persistir em maiúsculas.");
        assertEquals("Cardiologia", recuperado.getEspecialidade(), "Especialidade deve persistir no banco.");
        assertTrue(recuperado.verificarSenha("med123"), "O hash da senha deve validar após leitura do banco.");
    }

    @Test
    public void ct97_deveBuscarMedicoPorCpfComOuSemPontuacao() {
        repo.create(criarMedicoValido("Dra. Helena Rocha", "52998224725", "99887", "SP", "Pediatria"));

        assertNotNull(repo.loadByCPF("52998224725"), "Deve encontrar médico pelo CPF sem pontuação.");
        assertNotNull(repo.loadByCPF("529.982.247-25"), "Deve encontrar médico pelo CPF formatado.");
        assertNull(repo.loadByCPF("11144477735"), "CPF não cadastrado deve retornar null.");
        assertNull(repo.loadByCPF(null), "CPF nulo deve retornar null sem exceção.");
    }

    @Test
    public void ct98_naoDevePermitirCadastrarMedicosComCpfDuplicado() {
        repo.create(criarMedicoValido("Dra. Helena Rocha", "52998224725", "11111", "SP", "Pediatria"));

        Medico duplicado = criarMedicoValido("Dr. Paulo Mendes", "529.982.247-25", "22222", "RJ", "Ortopedia");
        assertThrows(IllegalArgumentException.class, () -> repo.create(duplicado),
                "Não deve permitir cadastrar dois médicos com o mesmo CPF.");
    }

    @Test
    public void ct99_deveAtualizarDadosDoMedicoEExcluirCorretamente() {
        Medico m = repo.create(criarMedicoValido("Dr. André Lima", "52998224725", "33445", "GO", "Clínica Geral"));

        m.setEspecialidade("Endocrinologia");
        m.setCRM("99001");
        repo.update(m);

        Medico atualizado = repo.loadFromId(m.getId());
        assertEquals("Endocrinologia", atualizado.getEspecialidade());
        assertEquals("99001", atualizado.getCRM());

        repo.delete(atualizado);
        assertNull(repo.loadFromId(m.getId()), "Médico excluído não deve mais ser encontrado.");
        assertEquals(0, repo.count());
    }

    @Test
    public void ct100_naoDeveAceitarOperacoesComMedicoNuloOuIdsInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> repo.create(null));
        assertThrows(IllegalArgumentException.class, () -> repo.update(null));
        assertThrows(IllegalArgumentException.class, () -> repo.delete(null));
        assertThrows(IllegalArgumentException.class, () -> repo.loadFromId(0));
        assertThrows(IllegalArgumentException.class, () -> repo.loadFromId(-10));
    }

    @Test
    public void ct101_deveListarTodosOsMedicosCadastradosERetornarVazioQuandoSemRegistros() {
        assertTrue(repo.loadAll().isEmpty(), "Banco vazio deve retornar lista vazia.");

        repo.create(criarMedicoValido("Dra. Helena", "52998224725", "11111", "SP", "Pediatria"));
        repo.create(criarMedicoValido("Dr. Paulo", "11144477735", "22222", "GO", "Neurologia"));

        List<Medico> todos = repo.loadAll();
        assertEquals(2, todos.size(), "Deve retornar exatamente os 2 médicos cadastrados.");
    }

    @Test
    public void ct102_FALHA_updatePermiteDuplicarCpfDeOutroMedicoNoBanco() {
        Medico m1 = repo.create(criarMedicoValido("Dra. Helena", "52998224725", "11111", "SP", "Pediatria"));
        Medico m2 = repo.create(criarMedicoValido("Dr. Paulo", "11144477735", "22222", "GO", "Neurologia"));

        // FALHA REAL DO CÓDIGO: UsuarioRepository.update() não verifica duplicidade de CPF como o create() faz!
        m2.setCPF(m1.getCPF());
        assertThrows(IllegalArgumentException.class, () -> repo.update(m2),
                "FALHA ENCONTRADA: update() permitiu alterar o CPF de m2 para o mesmo CPF de m1.");
    }

    @Test
    public void ct103_FALHA_deleteSilenciaQuandoMedicoNaoExisteNoBanco() {
        Medico naoSalvo = criarMedicoValido("Dr. Fantasma", "52998224725", "55555", "MG", "Dermatologia");

        // FALHA REAL DO CÓDIGO: UsuarioRepository.delete() não lança erro quando 0 registros são afetados (id=0)!
        assertThrows(IllegalArgumentException.class, () -> repo.delete(naoSalvo),
                "FALHA ENCONTRADA: delete() silenciou a exclusão de um médico que nunca foi persistido no banco.");
    }
}

