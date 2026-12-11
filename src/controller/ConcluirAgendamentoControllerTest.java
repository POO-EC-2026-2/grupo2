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

public class ConcluirAgendamentoControllerTest {
    private Database database;
    private Contexto ctx;
    private ConcluirAgendamentoController controller;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
        controller = new ConcluirAgendamentoController(ctx);
    }

    @AfterEach
    public void tearDown() {
        database.close();
        ctx.sessao().setMedicoSelecionado(null);
        ctx.sessao().setPacienteLogado(null);
        ctx.sessao().setConsultaSelecionada(null);
    }

    @Test
    public void ct267_deveInstanciarConcluirAgendamentoControllerSemErro() {
        assertNotNull(controller,
                "ConcluirAgendamentoController deve possuir construtor público padrão.");
    }



    @Test
    public void ct270_deveGarantirExistenciaDosArquivosFxmlDeDestino() {
        assertNotNull(ConcluirAgendamentoController.class.getResource("/view/PACIENTE/consultaagendada PACIENTE.fxml"),
                "A tela de confirmação de consulta agendada deve existir em /view/PACIENTE/.");
        assertNotNull(ConcluirAgendamentoController.class.getResource("/view/PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml"),
                "A tela anterior de seleção de médico deve existir em /view/PACIENTE/.");
    }



}
