package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.util.Optional;

public class CadastroDialogTest {
    private Database database;
    private Contexto ctx;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
    }

    @AfterEach
    public void tearDown() {
        database.close();
    }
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
        Method abrir = CadastroDialog.class.getDeclaredMethod("abrir", Contexto.class, String.class);
        assertNotNull(abrir, "Deve existir o método estático abrir(String tipoFixo).");
        assertEquals(Optional.class, abrir.getReturnType(),
                "O método abrir(String) deve retornar Optional<Usuario>.");
    }

    @Test
    public void ct289_FALHA_BACKEND_abrirAceitaTipoFixoInvalidoSemValidacaoDeContrato() {
        assertThrows(IllegalArgumentException.class, () -> {
            CadastroDialog.abrir(ctx, "TipoInexistente123");
        }, "BUG BACKEND: CadastroDialog.abrir() deveria rejeitar tipoFixo diferente de null, PACIENTE ou MEDICO.");
    }

    @Test
    public void ct290_FALHA_BACKEND_abrirAceitaTipoFixoEmBrancoSemValidacao() {
        assertThrows(IllegalArgumentException.class, () -> {
            CadastroDialog.abrir(ctx, "   ");
        }, "BUG BACKEND: CadastroDialog.abrir() deveria lançar IllegalArgumentException para tipoFixo em branco.");
    }

    @Test
    public void ct291_abrirDeveExigirContexto() {
        assertThrows(IllegalArgumentException.class, () -> CadastroDialog.abrir(null, CadastroDialog.PACIENTE));
    }
}
