package controller;

import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

public class ConsultaAgendadaControllerTest {
    private Database database;
    private Contexto ctx;
    private ConsultaAgendadaController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new ConsultaAgendadaController(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
        ctx.sessao().setConsultaSelecionada(null);
        ctx.sessao().setPacienteLogado(null);
    }

    @Test
    public void ct333_deveInstanciarConsultaAgendadaControllerSemErro() {
        assertNotNull(controller,
                "ConsultaAgendadaController deve possuir construtor padrão.");
    }

    @Test
    public void ct334_deveRetornarSemErroQuandoConsultaSelecionadaForNulaEmInitialize() {
        ctx.sessao().setConsultaSelecionada(null);

        assertDoesNotThrow(() -> controller.initialize(),
                "Quando ctx.sessao().getConsultaSelecionada() for null, initialize() deve retornar antecipadamente sem NullPointerException.");
    }

    @Test
    public void ct335_devePossuirTodosOsComponentesFxmlDeExibicaoDaConsulta() throws NoSuchFieldException {
        Field unidade = ConsultaAgendadaController.class.getDeclaredField("labelUnidade");
        Field medico = ConsultaAgendadaController.class.getDeclaredField("labelMedico");
        Field especialidade = ConsultaAgendadaController.class.getDeclaredField("labelEspecialidade");
        Field data = ConsultaAgendadaController.class.getDeclaredField("campoData");

        assertNotNull(unidade);
        assertNotNull(medico);
        assertNotNull(especialidade);
        assertNotNull(data);
    }



}
