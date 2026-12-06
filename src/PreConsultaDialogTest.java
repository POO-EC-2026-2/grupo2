package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

public class PreConsultaDialogTest {

    private boolean invocarAbrir(Consulta consulta) throws Throwable {
        Method abrir = PreConsultaDialog.class.getDeclaredMethod("abrir", Consulta.class);
        abrir.setAccessible(true);
        try {
            return (boolean) abrir.invoke(null, consulta);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    @Test
    public void ct280_deveInstanciarPreConsultaDialogSemErro() {
        PreConsultaDialog dialog = new PreConsultaDialog();
        assertNotNull(dialog, "PreConsultaDialog deve possuir construtor padrão.");
    }

    @Test
    public void ct281_devePossuirMetodoEstaticoAbrirComAssinaturaDeConsulta() throws NoSuchMethodException {
        Method abrir = PreConsultaDialog.class.getDeclaredMethod("abrir", Consulta.class);
        assertNotNull(abrir, "Deve existir o método estático abrir(Consulta).");
        assertEquals(boolean.class, abrir.getReturnType(),
                "O método abrir(Consulta) deve retornar boolean indicando se o paciente salvou o formulário.");
    }

    @Test
    public void ct282_deveGarantirQueConsultaSalvaOsCamposQueODialogoColeta() {
        Consulta c = new Consulta(1, 2, LocalDateTime.now().plusDays(2), 30);
        c.registrarPreConsulta("Tosse seca", "Há 3 dias", "Loratadina", "Dipirona", "Piora à noite");

        assertTrue(c.temPreConsulta());
        assertEquals("Tosse seca", c.getSintomas());
        assertEquals("Há 3 dias", c.getInicioSintomas());
        assertEquals("Loratadina", c.getMedicamentosEmUso());
        assertEquals("Dipirona", c.getAlergias());
        assertEquals("Piora à noite", c.getObservacoesPaciente());
    }

    @Test
    public void ct283_FALHA_BACKEND_abrirEstouraNullPointerQuandoConsultaForNula() {
        // BUG PARA O BACKEND: PreConsultaDialog.abrir(null) não valida if (consulta == null) logo na entrada!
        assertThrows(IllegalArgumentException.class, () -> {
            invocarAbrir(null);
        }, "BUG BACKEND: PreConsultaDialog.abrir(null) deveria lançar IllegalArgumentException antes de tentar montar componentes JavaFX.");
    }

    @Test
    public void ct284_FALHA_BACKEND_abrirPermiteAbrirFormularioParaConsultaJaCancelada() {
        Consulta cancelada = new Consulta(1, 2, LocalDateTime.now().plusDays(2), 30);
        cancelada.cancelar();

        // BUG PARA O BACKEND: Não bloqueia abertura do pré-formulário quando a consulta já está cancelada!
        assertThrows(IllegalStateException.class, () -> {
            invocarAbrir(cancelada);
        }, "BUG BACKEND: PreConsultaDialog.abrir() deveria rejeitar consulta já cancelada com IllegalStateException.");
    }

    @Test
    public void ct285_FALHA_BACKEND_abrirPermiteAbrirFormularioParaConsultaQueJaPassou() {
        Consulta passada = new Consulta(1, 2, LocalDateTime.now().minusDays(2), 30);

        // BUG PARA O BACKEND: Permite abrir pré-formulário de consulta passada que já ocorreu!
        assertThrows(IllegalStateException.class, () -> {
            invocarAbrir(passada);
        }, "BUG BACKEND: PreConsultaDialog.abrir() deveria rejeitar consulta passada com IllegalStateException.");
    }
}
