package controller;

import model.entidades.*;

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



}
