package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Calendar;

public class LoginMedicoControllerTest {
    private Database database;
    private LoginMedicoController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        App.medicos = new MedicoRepository(database);
        App.pacientes = new PacienteRepository(database);
        App.diretores = new DiretorRepository(database);
        controller = new LoginMedicoController();
    }

    @AfterEach
    public void tearDown() {
        App.medicos = null;
        App.pacientes = null;
        App.diretores = null;
        App.medicoLogado = null;
        database.close();
    }

    private Medico criarMedicoValido(String nome, String cpf, String senha) {
        Medico m = new Medico();
        Calendar nasc = Calendar.getInstance();
        nasc.set(1980, Calendar.JUNE, 15);
        m.setnome(nome);
        m.setCPF(cpf);
        m.setBirthday(nasc.getTime());
        m.setsexo("M");
        m.setendereco("Av. Goiás, 500, Goiânia");
        m.setCRM("44556");
        m.setufcrm("GO");
        m.setEspecialidade("Ortopedia");
        m.setSenha(senha);
        return App.medicos.create(m);
    }

    @Test
    public void ct174_deveBuscarMedicoPorCpfComPontuacaoSemPontuacaoEComEspacos() {
        criarMedicoValido("Dr. Henrique Costa", "11144477735", "med123");

        Usuario semMascara = controller.buscar("11144477735");
        Usuario comMascara = controller.buscar("111.444.777-35");
        Usuario comEspacos = controller.buscar("  111.444.777-35  ");

        assertNotNull(semMascara, "Deve localizar o médico pelo CPF apenas numérico.");
        assertNotNull(comMascara, "Deve localizar o médico pelo CPF com máscara.");
        assertNotNull(comEspacos, "Deve localizar o médico mesmo com espaços laterais no CPF.");
        assertEquals("Dr. Henrique Costa", comMascara.getnome());
        assertTrue(comMascara.verificarSenha("med123"), "A senha do médico retornado deve validar corretamente.");
    }

    @Test
    public void ct175_deveRetornarNullParaCpfInexistenteNuloVazioOuComSqlInjection() {
        criarMedicoValido("Dr. Henrique Costa", "11144477735", "med123");

        assertNull(controller.buscar("52998224725"), "CPF não cadastrado deve retornar null.");
        assertNull(controller.buscar(null), "CPF nulo deve retornar null sem lançar exceção.");
        assertNull(controller.buscar(""), "CPF vazio deve retornar null sem lançar exceção.");
        assertNull(controller.buscar("   "), "CPF em branco deve retornar null sem lançar exceção.");
        assertNull(controller.buscar("'; DROP TABLE Medico; --"),
                "Tentativa de SQL Injection no campo de CPF deve ser neutralizada e retornar null.");
    }

    @Test
    public void ct176_naoDeveAutenticarPacienteOuDiretorNaTelaDeLoginDoMedico() {
        Paciente p = new Paciente();
        p.setnome("Paciente Comum");
        p.setCPF("52998224725");
        App.pacientes.create(p);

        Diretor d = new Diretor();
        d.setnome("Diretor Geral");
        d.setCPF("11144477735");
        App.diretores.create(d);

        assertNull(controller.buscar("52998224725"),
                "Paciente cadastrado não pode ser autenticado na tela de login de médicos.");
        assertNull(controller.buscar("11144477735"),
                "Diretor cadastrado não pode ser autenticado na tela de login de médicos.");
    }

    @Test
    public void ct177_naoDevePermitirAutocadastroNaTelaDeLoginDoMedico() {
        assertNull(controller.tipoCadastro(),
                "Médico não deve possuir autocadastro habilitado (cadastro deve ser restrito à diretoria).");
    }

    @Test
    public void ct178_deveRetornarInstanciaDeMedicoAoBuscarNoRepositorio() {
        criarMedicoValido("Dra. Camila Mendes", "52998224725", "senha456");

        Usuario encontrado = controller.buscar("52998224725");
        assertTrue(encontrado instanceof Medico,
                "O objeto retornado pela busca de LoginMedicoController deve ser uma instância de Medico.");
        assertEquals("Ortopedia", ((Medico) encontrado).getEspecialidade());
    }
}
