package controller;

import model.servico.*;
import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class MedicoHomeControllerTest {
    private Database database;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        App.agendamento = new AgendamentoService(database);
    }

    @AfterEach
    public void tearDown() {
        App.agendamento = null;
        App.medicoLogado = null;
        database.close();
    }

    private LocalTime invocarHora(String texto, String nome) throws Exception {
        Method m = MedicoHomeController.class.getDeclaredMethod("hora", String.class, String.class);
        m.setAccessible(true);
        try {
            return (LocalTime) m.invoke(null, texto, nome);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception) throw (Exception) e.getCause();
            throw e;
        }
    }

    private String invocarDescrever(DisponibilidadeMedico d) throws Exception {
        Method m = MedicoHomeController.class.getDeclaredMethod("descrever", DisponibilidadeMedico.class);
        m.setAccessible(true);
        try {
            return (String) m.invoke(null, d);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception) throw (Exception) e.getCause();
            throw e;
        }
    }

    private Consulta invocarProximaConsulta(Medico medico) throws Exception {
        Method m = MedicoHomeController.class.getDeclaredMethod("proximaConsulta", Medico.class);
        m.setAccessible(true);
        try {
            return (Consulta) m.invoke(null, medico);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception) throw (Exception) e.getCause();
            throw e;
        }
    }

    @Test
    public void ct222_BUG_BACKEND_horaEstouraNullPointerExceptionQuandoTextoForNulo() {
        assertThrows(IllegalArgumentException.class, () -> {
            invocarHora(null, "início");
        }, "BUG BACKEND: hora(null) deveria lançar IllegalArgumentException, mas estoura NullPointerException.");
    }

    @Test
    public void ct223_BUG_BACKEND_descreverEstouraNullPointerExceptionQuandoDisponibilidadeForNula() {
        assertThrows(IllegalArgumentException.class, () -> {
            invocarDescrever(null);
        }, "BUG BACKEND: descrever(null) deveria lançar IllegalArgumentException, mas estoura NullPointerException.");
    }

    @Test
    public void ct224_BUG_BACKEND_proximaConsultaEstouraNullPointerQuandoMedicoForNulo() {
        assertThrows(IllegalArgumentException.class, () -> {
            invocarProximaConsulta(null);
        }, "BUG BACKEND: proximaConsulta(null) estoura NullPointerException em vez de validar médico nulo.");
    }

    @Test
    public void ct225_BUG_BACKEND_proximaConsultaEstouraNullPointerQuandoAgendamentoNaoFoiInicializado() {
        App.agendamento = null;
        Medico m = new Medico();
        m.setId(1);

        assertThrows(IllegalStateException.class, () -> {
            invocarProximaConsulta(m);
        }, "BUG BACKEND: proximaConsulta() deveria lançar IllegalStateException se App.agendamento for null.");
    }

    @Test
    public void ct226_deveConverterHoraComQuatroECincoCaracteres() throws Exception {
        assertEquals(LocalTime.of(8, 0), invocarHora("8:00", "início"));
        assertEquals(LocalTime.of(17, 45), invocarHora("17:45", "fim"));
    }

    @Test
    public void ct227_naoDeveAceitarHorasComSegundosOuFormatoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> invocarHora("25:00", "início"));
        assertThrows(IllegalArgumentException.class, () -> invocarHora("-08:00", "início"));
        assertThrows(IllegalArgumentException.class, () -> invocarHora("99:99", "fim"));
    }
}
