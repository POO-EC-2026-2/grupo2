package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LoginDiretoriaControllerTest {
    private Contexto ctx;
    private Database database;
    private LoginDiretoriaController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new LoginDiretoriaController(ctx);
    }

    @AfterEach
    public void tearDown() {
        ctx.sessao().setDiretorLogado(null);
        database.close();
    }

    @Test
    public void ct125_deveBuscarDiretorPorCpfComOuSemPontuacaoERetornarNullSeInexistente() {
        Diretor d = new Diretor();
        d.setnome("Diretoria Geral");
        d.setCPF("11144477735");
        d.setSenha("admin123");
        ctx.diretores().create(d);

        Usuario encontradoSemMascara = controller.buscar("11144477735");
        Usuario encontradoComMascara = controller.buscar("111.444.777-35");
        Usuario inexistente = controller.buscar("52998224725");

        assertNotNull(encontradoSemMascara, "Deve localizar o diretor pelo CPF sem pontuação.");
        assertNotNull(encontradoComMascara, "Deve localizar o diretor pelo CPF formatado.");
        assertEquals("Diretoria Geral", encontradoComMascara.getnome());
        assertNull(inexistente, "Deve retornar null quando o CPF não pertence a nenhum diretor.");
    }

    @Test
    public void ct126_naoDevePermitirAutocadastroNaTelaDeLoginDaDiretoria() {
        assertNull(controller.tipoCadastro(),
                "A tela de login da diretoria não deve permitir autocadastro (tipoCadastro deve ser null).");
    }
}
