package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LoginControllerTest {
    private Database database;
    private Contexto ctx;
    private static class LoginControllerConcreto extends LoginController {
        private Usuario usuarioSimulado;
        private Usuario usuarioLogadoNoInicio;

        LoginControllerConcreto(Contexto ctx) {
            super(ctx);
        }

        @Override
        protected Usuario buscar(String cpf) {
            return usuarioSimulado;
        }

        @Override
        protected void abrirInicio(Usuario usuario) {
            this.usuarioLogadoNoInicio = usuario;
        }
    }

    private LoginControllerConcreto controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new LoginControllerConcreto(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }

    @Test
    public void ct196_deveRetornarNullPorPadraoQuandoAutocadastroNaoForSobrescrito() {
        assertNull(controller.tipoCadastro(),
                "A classe base LoginController deve retornar null em tipoCadastro() por padrão.");
    }

    @Test
    public void ct197_deveRetornarUsuarioQuandoCpfForEncontradoNaBusca() {
        Paciente p = new Paciente();
        p.setnome("Fernanda Lima");
        p.setCPF("52998224725");
        p.setSenha("senha123");
        controller.usuarioSimulado = p;

        Usuario encontrado = controller.buscar("52998224725");
        assertNotNull(encontrado, "Deve retornar o usuário localizado pela implementação concreta.");
        assertEquals("Fernanda Lima", encontrado.getnome());
    }

    @Test
    public void ct198_deveRetornarNullQuandoUsuarioNaoExistirNaBusca() {
        controller.usuarioSimulado = null;

        assertNull(controller.buscar("52998224725"),
                "Deve retornar null quando nenhum usuário corresponder ao CPF informado.");
    }

    @Test
    public void ct199_deveRepassarUsuarioAutenticadoParaAbrirInicio() {
        Diretor d = new Diretor();
        d.setnome("Diretor Teste");
        controller.abrirInicio(d);

        assertSame(d, controller.usuarioLogadoNoInicio,
                "abrirInicio deve receber exatamente a instância de usuário autenticada.");
    }

    @Test
    public void ct200_FALHA_abrirInicioNaoBloqueiaUsuarioNuloNaClasseBase() {
        assertThrows(IllegalArgumentException.class, () -> {
            controller.abrirInicio(null);
        }, "FALHA ENCONTRADA: abrirInicio(null) deveria lançar IllegalArgumentException para impedir sessão nula.");
    }
}
