package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LoginPacienteControllerTest {
    private Database database;
    private LoginPacienteController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        App.pacientes = new PacienteRepository(database);
        controller = new LoginPacienteController();
    }

    @AfterEach
    public void tearDown() {
        App.pacientes = null;
        App.pacienteLogado = null;
        database.close();
    }

    @Test
    public void ct134_deveBuscarPacientePorCpfComOuSemPontuacao() {
        Paciente p = new Paciente();
        p.setnome("Lucas Mendes");
        p.setCPF("52998224725");
        p.setSenha("1234");
        App.pacientes.create(p);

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
}
