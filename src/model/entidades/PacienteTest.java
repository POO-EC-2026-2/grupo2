package model.entidades;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Calendar;

public class PacienteTest {
    @Test
    public void ct42_naoDeveAceitarIdOuIdadeNegativaOuZero() {
        Paciente p = new Paciente();

        assertThrows(IllegalArgumentException.class, () -> {
            p.setId(-1);
        }, "Não deve aceitar ID/idade negativo (-1).");

        assertThrows(IllegalArgumentException.class, () -> {
            p.setId(0);
        }, "Não deve aceitar ID/idade igual a zero.");
    }

    @Test
    public void ct43_naoDeveAceitarNomeNuloVazioOuComNumeros() {
        Paciente p = new Paciente();

        assertThrows(IllegalArgumentException.class, () -> p.setnome(null), "Nome não pode ser null.");
        assertThrows(IllegalArgumentException.class, () -> p.setnome(""), "Nome não pode ser vazio.");
        assertThrows(IllegalArgumentException.class, () -> p.setnome("   "), "Nome não pode ser apenas espaços.");
        assertThrows(IllegalArgumentException.class, () -> p.setnome("Maria 12345"), "Nome não pode conter números.");
        assertThrows(IllegalArgumentException.class, () -> p.setnome("'; DROP TABLE Paciente; --"), "Deve bloquear caracteres de SQL Injection.");
    }

    @Test
    public void ct44_naoDeveAceitarCpfComFormatoOuDigitosInvalidos() {
        Paciente p = new Paciente();

        assertThrows(IllegalArgumentException.class, () -> p.setCPF(null), "CPF null.");
        assertThrows(IllegalArgumentException.class, () -> p.setCPF(""), "CPF vazio.");
        assertThrows(IllegalArgumentException.class, () -> p.setCPF("123.abc.456-00"), "CPF com letras.");
        assertThrows(IllegalArgumentException.class, () -> p.setCPF("11111111111"), "CPF com dígitos repetidos.");
        assertThrows(IllegalArgumentException.class, () -> p.setCPF("000.000.000-00"), "CPF zerado.");
        assertThrows(IllegalArgumentException.class, () -> p.setCPF("12345678900"), "CPF com dígito verificador matemático inválido.");
        assertThrows(IllegalArgumentException.class, () -> p.setCPF("123456789012345"), "CPF maior que 11 dígitos.");
        assertThrows(IllegalArgumentException.class, () -> p.setCPF("-1234567890"), "CPF com sinal negativo.");
    }

    @Test
    public void ct45_naoDeveAceitarDataDeNascimentoNulaOuNoFuturo() {
        Paciente p = new Paciente();

        assertThrows(IllegalArgumentException.class, () -> {
            p.setBirthday(null);
        }, "Data de nascimento não pode ser nula.");

        Calendar amanha = Calendar.getInstance();
        amanha.add(Calendar.DAY_OF_MONTH, 1);
        assertThrows(IllegalArgumentException.class, () -> {
            p.setBirthday(amanha.getTime());
        }, "Não deve aceitar data de nascimento nem 1 dia no futuro.");
    }

    @Test
    public void ct46_naoDeveAceitarDataDeNascimentoAbsurdamenteAntiga() {
        Paciente p = new Paciente();
        Calendar cal = Calendar.getInstance();
        cal.set(1880, Calendar.JANUARY, 1);

        assertThrows(IllegalArgumentException.class, () -> {
            p.setBirthday(cal.getTime());
        }, "Não deve aceitar paciente com mais de 130 anos.");
    }

    @Test
    public void ct47_naoDeveLancarNullPointerAoChamarPrintBirthdaySemData() {
        Paciente p = new Paciente();
        assertDoesNotThrow(() -> {
            p.printBirthday();
        }, "Chamar printBirthday() com birthday nulo não pode quebrar o sistema com NullPointerException.");
    }

    @Test
    public void ct48_naoDeveAceitarSexoOuEnderecoInvalido() {
        Paciente p = new Paciente();

        assertThrows(IllegalArgumentException.class, () -> p.setsexo(null), "Sexo não pode ser nulo.");
        assertThrows(IllegalArgumentException.class, () -> p.setsexo(""), "Sexo não pode ser vazio.");
        assertThrows(IllegalArgumentException.class, () -> p.setsexo("123"), "Sexo não pode ser numérico.");

        assertThrows(IllegalArgumentException.class, () -> p.setendereco(null), "Endereço não pode ser nulo.");
        assertThrows(IllegalArgumentException.class, () -> p.setendereco("   "), "Endereço não pode ser em branco.");
    }

    @Test
    public void ct49_deveAceitarPacienteCompletamenteValido() {
        Paciente p = new Paciente();
        Calendar cal = Calendar.getInstance();
        cal.set(1998, Calendar.AUGUST, 15);

        p.setId(10);
        p.setnome("Ana Paula Souza");
        p.setCPF("52998224725");
        p.setBirthday(cal.getTime());
        p.setendereco("Rua 10, Setor Oeste, Goiânia");
        p.setsexo("F");

        assertEquals("Ana Paula Souza", p.getnome());
        assertEquals("15/08/1998", p.printBirthday());
    }

    @Test
    public void deveGuardarDadosClinicosEValidarDatas() {
        Paciente p = new Paciente();
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -10);
        java.util.Date admissao = c.getTime();
        c.add(Calendar.DAY_OF_MONTH, 20);
        java.util.Date retorno = c.getTime();

        p.setEnfermidade("  Diabetes  ");
        p.setAdmissao(admissao);
        p.setRetorno(retorno);
        assertEquals("Diabetes", p.getEnfermidade());
        assertEquals(admissao, p.getAdmissao());
        assertEquals(retorno, p.getRetorno());

        assertThrows(IllegalArgumentException.class, () -> p.setAdmissao(retorno));
        c.add(Calendar.DAY_OF_MONTH, -30);
        java.util.Date antes = c.getTime();
        assertThrows(IllegalArgumentException.class, () -> p.setRetorno(antes));
    }
}
