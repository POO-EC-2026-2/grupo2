package controller;

import model.persistencia.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class DiretoriaHomeControllerTest {
    private Database database;
    private Contexto ctx;
    private DiretoriaHomeController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new DiretoriaHomeController(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
        ctx.sessao().setDiretorLogado(null);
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
    public void ct326_naoDeveCriarControllerSemContexto() {
        assertThrows(IllegalArgumentException.class, () -> new DiretoriaHomeController(null));
    }


}
