package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class DiretoriaHomeControllerTest {

    private DiretoriaHomeController controller;

    @BeforeEach
    public void setUp() {
        controller = new DiretoriaHomeController();
    }

    @AfterEach
    public void tearDown() {
        App.medicos = null;
        App.pacientes = null;
        App.diretores = null;
        App.diretorLogado = null;
    }

    private void invocarInitialize() throws Throwable {
        Method init = DiretoriaHomeController.class.getDeclaredMethod("initialize");
        init.setAccessible(true);
        try {
            init.invoke(controller);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    @Test
    public void ct323_deveInstanciarDiretoriaHomeControllerSemErro() {
        assertNotNull(controller,
                "DiretoriaHomeController deve ser instanciável pelo FXMLLoader.");
    }

    @Test
    public void ct324_devePossuirCamposFxmlDeContadoresTotais() throws NoSuchFieldException {
        Field medicos = DiretoriaHomeController.class.getDeclaredField("labelMedicos");
        Field pacientes = DiretoriaHomeController.class.getDeclaredField("labelPacientes");
        Field diretores = DiretoriaHomeController.class.getDeclaredField("labelDiretores");

        assertNotNull(medicos, "Deve existir o campo labelMedicos.");
        assertNotNull(pacientes, "Deve existir o campo labelPacientes.");
        assertNotNull(diretores, "Deve existir o campo labelDiretores.");
    }

    @Test
    public void ct325_devePossuirHandlersDeCadastroGeralPacienteMedicoESair() throws NoSuchMethodException {
        Method cadastroGeral = DiretoriaHomeController.class.getDeclaredMethod("cadastroGeral");
        Method cadastrarPaciente = DiretoriaHomeController.class.getDeclaredMethod("cadastrarPaciente");
        Method cadastrarMedico = DiretoriaHomeController.class.getDeclaredMethod("cadastrarMedico");
        Method sair = DiretoriaHomeController.class.getDeclaredMethod("sair");

        assertNotNull(cadastroGeral);
        assertNotNull(cadastrarPaciente);
        assertNotNull(cadastrarMedico);
        assertNotNull(sair);
    }

    @Test
    public void ct326_FALHA_BACKEND_initializeEstouraNullPointerQuandoRepositoriosNaoForemIniciados() {
        App.medicos = null;
        App.pacientes = null;
        App.diretores = null;

        // BUG PARA O BACKEND: initialize() chama App.medicos.count() sem validar se os repositórios estão ativos!
        assertThrows(IllegalStateException.class, () -> {
            invocarInitialize();
        }, "BUG BACKEND: initialize() deveria lançar IllegalStateException se os repositórios forem null, mas estoura NullPointerException.");
    }

    @Test
    public void ct327_FALHA_BACKEND_initializeEstouraNullPointerQuandoLabelsFxmlForemNulos() {
        Database db = new Database(":memory:");
        try {
            App.medicos = new MedicoRepository(db);
            App.pacientes = new PacienteRepository(db);
            App.diretores = new DiretorRepository(db);

            // BUG PARA O BACKEND: Mesmo com banco conectado, chama labelMedicos.setText() sem checar se labelMedicos != null!
            assertThrows(IllegalStateException.class, () -> {
                invocarInitialize();
            }, "BUG BACKEND: initialize() deveria validar componentes FXML antes de atualizar contadores.");
        } finally {
            db.close();
        }
    }

    @Test
    public void ct328_FALHA_BACKEND_cadastrarMedicoNaoValidaSeDiretorEstaAutenticado() {
        App.diretorLogado = null;

        // BUG DE SEGURANÇA PARA O BACKEND: Permite abrir tela de cadastro de médico sem verificar App.diretorLogado != null!
        assertThrows(IllegalStateException.class, () -> {
            Method m = DiretoriaHomeController.class.getDeclaredMethod("cadastrarMedico");
            m.setAccessible(true);
            try {
                m.invoke(controller);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
                throw e;
            }
        }, "BUG SEGURANÇA BACKEND: Cadastro de médico deveria exigir sessão ativa da diretoria (App.diretorLogado != null).");
    }
}
