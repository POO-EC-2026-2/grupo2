package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LoginPacienteControllerTest {
    private Contexto ctx;
    private Database database;
    private LoginPacienteController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new LoginPacienteController(ctx);
    }

    @AfterEach
    public void tearDown() {
        ctx.sessao().setPacienteLogado(null);
        database.close();
    }

    @Test
    public void ct134_deveBuscarPacientePorCpfComOuSemPontuacao() {
        Paciente p = new Paciente();
        p.setnome("Lucas Mendes");
        p.setCPF("52998224725");
        p.setSenha("1234");
        ctx.pacientes().create(p);

        assertNotNull(controller.buscar("52998224725"),
                "Deve localizar paciente pelo CPF sem pontuação.");
        assertNotNull(controller.buscar("529.982.247-25"),
                "Deve localizar paciente pelo CPF formatado.");
        assertNull(controller.buscar("11144477735"),
                "Deve retornar null quando o CPF não estiver cadastrado.");
    }

    @Test
    public void ct135_devePermitirAutocadastroDePaciente() {
        assertEquals(CadastroDialog.PACIENTE, controller.tipoCadastro(),
                "A tela de login do paciente deve permitir autocadastro de Paciente.");
    }

    @Test
    public void deveGuardarPacienteNaSessaoEAbrirInicioAoEntrar() {
        NavegadorDeTeste nav = new NavegadorDeTeste();
        Contexto contexto = new Contexto(database, nav);
        Paciente p = new Paciente();
        p.setnome("Lucas Mendes");

        new LoginPacienteController(contexto).abrirInicio(p);

        assertSame(p, contexto.sessao().getPacienteLogado());
        assertEquals(java.util.List.of("PACIENTE/paginainicial PACIENTE.fxml"), nav.telas);
    }
}
