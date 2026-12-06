package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

public class UsuarioRepositoryTest {

    private Database database;
    private UsuarioRepository<Paciente> pacienteRepo;
    private UsuarioRepository<Diretor> diretorRepo;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        pacienteRepo = new UsuarioRepository<>(database, Paciente.class);
        diretorRepo = new UsuarioRepository<>(database, Diretor.class);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    @Test
    public void ct184_deveIsolarTabelasDiferentesQuandoMesmoCpfExisteEmPerfisDistintos() {
        String cpfCompartilhado = "52998224725";

        Paciente p = new Paciente();
        p.setnome("Ana Paciente");
        p.setCPF(cpfCompartilhado);
        pacienteRepo.create(p);

        Diretor d = new Diretor();
        d.setnome("Ana Diretora");
        d.setCPF(cpfCompartilhado);
        diretorRepo.create(d);

        assertEquals(1, pacienteRepo.count(), "Deve existir 1 paciente na tabela Paciente.");
        assertEquals(1, diretorRepo.count(), "Deve existir 1 diretor na tabela Diretor.");
        assertEquals("Ana Paciente", pacienteRepo.loadByCPF(cpfCompartilhado).getnome());
        assertEquals("Ana Diretora", diretorRepo.loadByCPF(cpfCompartilhado).getnome());
    }

    @Test
    public void ct185_naoDevePermitirCriarUsuarioSemNomeObrigatorio() {
        Paciente semNome = new Paciente();
        semNome.setCPF("52998224725");

        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.create(semNome),
                "create() deve bloquear usuário sem nome preenchido.");
    }

    @Test
    public void ct186_naoDevePermitirCriarUsuariosComCpfDuplicadoNaMesmaTabela() {
        Paciente p1 = new Paciente();
        p1.setnome("Carlos Primeiro");
        p1.setCPF("52998224725");
        pacienteRepo.create(p1);

        Paciente p2 = new Paciente();
        p2.setnome("Carlos Segundo");
        p2.setCPF("529.982.247-25");

        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.create(p2),
                "create() deve bloquear cadastro duplicado mesmo quando o CPF vem formatado.");
    }

    @Test
    public void ct187_devePermitirAtualizarUsuarioMantendoSeuProprioCpf() {
        Paciente p = new Paciente();
        p.setnome("Lucas Silva");
        p.setCPF("52998224725");
        p.setendereco("Rua 1, Centro");
        pacienteRepo.create(p);

        p.setendereco("Rua 2, Setor Sul");
        assertDoesNotThrow(() -> pacienteRepo.update(p),
                "Atualizar dados de um usuário mantendo seu próprio CPF deve funcionar normalmente.");
        assertEquals("Rua 2, Setor Sul", pacienteRepo.loadFromId(p.getId()).getendereco());
    }

    @Test
    public void ct188_naoDeveAceitarParametrosNulosOuIdsNegativosEZeros() {
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.create(null));
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.update(null));
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.delete(null));
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.loadFromId(0));
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.loadFromId(-1));
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.loadFromId(-9999));
        assertNull(pacienteRepo.loadByCPF(null));
    }

    @Test
    public void ct189_deveListarTodosEContarRegistrosCorretamente() {
        assertEquals(0, pacienteRepo.count());
        assertTrue(pacienteRepo.loadAll().isEmpty());

        Paciente p1 = new Paciente();
        p1.setnome("Paciente Um");
        p1.setCPF("52998224725");
        pacienteRepo.create(p1);

        Paciente p2 = new Paciente();
        p2.setnome("Paciente Dois");
        p2.setCPF("11144477735");
        pacienteRepo.create(p2);

        List<Paciente> todos = pacienteRepo.loadAll();
        assertEquals(2, todos.size());
        assertEquals(2, pacienteRepo.count());
    }

    @Test
    public void ct190_FALHA_updatePermiteDuplicarCpfDeOutroUsuarioOuSalvarComNomeNulo() {
        Paciente p1 = new Paciente();
        p1.setnome("Maria Silva");
        p1.setCPF("52998224725");
        pacienteRepo.create(p1);

        Paciente p2 = new Paciente();
        p2.setnome("João Souza");
        p2.setCPF("11144477735");
        pacienteRepo.create(p2);

        // FALHA REAL #1: update() não verifica se o novo CPF já pertence a outro usuário
        p2.setCPF("52998224725");
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.update(p2),
                "FALHA ENCONTRADA: UsuarioRepository.update() permitiu duplicar o CPF de outro usuário.");

        // FALHA REAL #2: update() não exige nome obrigatório como o create()
        Paciente semNome = new Paciente();
        semNome.setId(p1.getId());
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.update(semNome),
                "FALHA ENCONTRADA: UsuarioRepository.update() permitiu atualizar usuário deixando nome nulo.");
    }

    @Test
    public void ct191_FALHA_deleteSilenciaQuandoRegistroNaoExisteNoBanco() {
        Paciente naoPersistido = new Paciente();
        naoPersistido.setnome("Usuário Fantasma");
        naoPersistido.setCPF("52998224725");

        // FALHA REAL DO CÓDIGO: delete() de objeto com id=0 não lança erro nem avisa que 0 linhas mudaram!
        assertThrows(IllegalArgumentException.class, () -> pacienteRepo.delete(naoPersistido),
                "FALHA ENCONTRADA: UsuarioRepository.delete() silenciou a exclusão de um registro inexistente (id=0).");
    }
}
