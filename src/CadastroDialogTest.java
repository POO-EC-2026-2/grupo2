package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.util.Optional;

public class CadastroDialogTest {

    @Test
    public void ct286_deveInstanciarCadastroDialogSemErro() {
        CadastroDialog dialog = new CadastroDialog();
        assertNotNull(dialog, "CadastroDialog deve possuir construtor padrão.");
    }

    @Test
    public void ct287_deveManterConstantesDeTipoDeUsuarioCorretas() {
        assertEquals("Paciente", CadastroDialog.PACIENTE,
                "A constante PACIENTE deve corresponder exatamente ao texto exibido no ComboBox.");
        assertEquals("Médico", CadastroDialog.MEDICO,
                "A constante MEDICO deve corresponder exatamente ao texto exibido no ComboBox.");
        assertNotEquals(CadastroDialog.PACIENTE, CadastroDialog.MEDICO,
                "As constantes de tipo de usuário devem ser distintas.");
    }

    @Test
    public void ct288_devePossuirMetodoEstaticoAbrirRetornandoOptionalDeUsuario() throws NoSuchMethodException {
        Method abrir = CadastroDialog.class.getDeclaredMethod("abrir", String.class);
        assertNotNull(abrir, "Deve existir o método estático abrir(String tipoFixo).");
        assertEquals(Optional.class, abrir.getReturnType(),
                "O método abrir(String) deve retornar Optional<Usuario>.");
    }

    @Test
    public void ct289_FALHA_BACKEND_abrirAceitaTipoFixoInvalidoSemValidacaoDeContrato() {
        // BUG PARA O BACKEND: CadastroDialog.abrir("Diretor") ou abrir("Hacker") não valida se tipoFixo
        // é null, PACIENTE ou MEDICO, travando o ComboBox com um valor inválido!
        assertThrows(IllegalArgumentException.class, () -> {
            CadastroDialog.abrir("TipoInexistente123");
        }, "BUG BACKEND: CadastroDialog.abrir() deveria rejeitar tipoFixo diferente de null, PACIENTE ou MEDICO.");
    }

    @Test
    public void ct290_FALHA_BACKEND_abrirAceitaTipoFixoEmBrancoSemValidacao() {
        // BUG PARA O BACKEND: Passar "   " em tipoFixo não é tratado como null nem rejeitado!
        assertThrows(IllegalArgumentException.class, () -> {
            CadastroDialog.abrir("   ");
        }, "BUG BACKEND: CadastroDialog.abrir() deveria lançar IllegalArgumentException para tipoFixo em branco.");
    }

    @Test
    public void ct291_FALHA_BACKEND_abrirTentaCriarComponentesJavaFxMesmoSemRepositoriosInicializados() {
        App.pacientes = null;
        App.medicos = null;

        // BUG PARA O BACKEND: Não verifica se App.pacientes e App.medicos estão conectados ao banco antes de abrir o formulário!
        assertThrows(IllegalStateException.class, () -> {
            CadastroDialog.abrir(CadastroDialog.PACIENTE);
        }, "BUG BACKEND: CadastroDialog.abrir() deveria validar se os repositórios de banco estão ativos antes de abrir.");
    }
}
