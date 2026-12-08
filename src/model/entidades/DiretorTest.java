package model.entidades;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Calendar;

public class DiretorTest {
    @Test
    public void ct104_naoDeveAceitarDiretorComIdNegativoOuZero() {
        Diretor d = new Diretor();

        assertThrows(IllegalArgumentException.class, () -> {
            d.setId(-1);
        }, "Não deve aceitar ID negativo (-1).");

        assertThrows(IllegalArgumentException.class, () -> {
            d.setId(-99999);
        }, "Não deve aceitar ID negativo extremo.");

        assertThrows(IllegalArgumentException.class, () -> {
            d.setId(0);
        }, "Não deve aceitar ID igual a zero.");
    }

    @Test
    public void ct105_naoDeveAceitarDiretorComNomeNuloVazioComNumerosOuSqlInjection() {
        Diretor d = new Diretor();

        assertThrows(IllegalArgumentException.class, () -> d.setnome(null), "Nome não pode ser null.");
        assertThrows(IllegalArgumentException.class, () -> d.setnome(""), "Nome não pode ser vazio.");
        assertThrows(IllegalArgumentException.class, () -> d.setnome("   "), "Nome não pode ser apenas espaços.");
        assertThrows(IllegalArgumentException.class, () -> d.setnome("Diretor 12345"), "Nome não pode conter números.");
        assertThrows(IllegalArgumentException.class, () -> d.setnome("'; DROP TABLE Diretor; --"), "Deve bloquear SQL Injection no nome.");
        assertThrows(IllegalArgumentException.class, () -> d.setnome("<script>alert('xss')</script>"), "Deve bloquear script XSS no nome.");
        assertThrows(IllegalArgumentException.class, () -> d.setnome("@@@###$$$"), "Deve bloquear símbolos especiais no nome.");
    }

    @Test
    public void ct106_naoDeveAceitarDiretorComCpfComLetrasSimbolosNegativoOuTamanhoIrreal() {
        Diretor d = new Diretor();

        assertThrows(IllegalArgumentException.class, () -> d.setCPF(null), "CPF não pode ser null.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF(""), "CPF não pode ser vazio.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("   "), "CPF não pode ser em branco.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("123.abc.456-00"), "CPF não pode conter letras.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("529@982#247$25"), "CPF não pode conter símbolos inválidos.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("-5299822472"), "CPF não pode ter sinal negativo.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("123"), "CPF muito curto (3 dígitos) deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("529982247259999"), "CPF com mais de 11 dígitos deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("'; DROP TABLE Diretor;"), "CPF com SQL Injection deve ser rejeitado.");
    }

    @Test
    public void ct107_naoDeveAceitarDiretorComCpfZeradoDigitosRepetidosOuDigitoVerificadorFalso() {
        Diretor d = new Diretor();

        assertThrows(IllegalArgumentException.class, () -> d.setCPF("000.000.000-00"), "CPF zerado deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("11111111111"), "CPF com dígitos repetidos deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("999.999.999-99"), "CPF 999... deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("12345678900"), "CPF com dígitos verificadores falsos deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> d.setCPF("111.444.777-36"), "CPF com último dígito adulterado deve ser rejeitado.");
    }

    @Test
    public void ct108_naoDeveAceitarDataDeNascimentoNulaNoFuturoOuIdadeIrreal() {
        Diretor d = new Diretor();

        assertThrows(IllegalArgumentException.class, () -> d.setBirthday(null),
                "Data de nascimento não pode ser nula.");

        Calendar amanha = Calendar.getInstance();
        amanha.add(Calendar.DAY_OF_MONTH, 1);
        assertThrows(IllegalArgumentException.class, () -> d.setBirthday(amanha.getTime()),
                "Não deve aceitar data de nascimento no futuro (amanhã).");

        Calendar ano2099 = Calendar.getInstance();
        ano2099.set(2099, Calendar.JANUARY, 1);
        assertThrows(IllegalArgumentException.class, () -> d.setBirthday(ano2099.getTime()),
                "Não deve aceitar data de nascimento em ano futuro irreal (2099).");

        Calendar idadeIrreal = Calendar.getInstance();
        idadeIrreal.set(1850, Calendar.JANUARY, 1);
        assertThrows(IllegalArgumentException.class, () -> d.setBirthday(idadeIrreal.getTime()),
                "Não deve aceitar pessoa com mais de 130 anos (nascida em 1850).");
    }

    @Test
    public void ct109_FALHA_diretorAceitaCadastroDeCriancaOuRecemNascidoSemIdadeMinima() {
        Diretor d = new Diretor();
        Calendar bebe = Calendar.getInstance();
        bebe.add(Calendar.YEAR, -5);

        assertThrows(IllegalArgumentException.class, () -> d.setBirthday(bebe.getTime()),
                "FALHA ENCONTRADA: Um diretor de hospital não deveria poder ter apenas 5 anos de idade.");
    }

    @Test
    public void ct110_naoDeveAceitarSexoOuEnderecoNuloVazioOuComNumeros() {
        Diretor d = new Diretor();

        assertThrows(IllegalArgumentException.class, () -> d.setsexo(null), "Sexo não pode ser nulo.");
        assertThrows(IllegalArgumentException.class, () -> d.setsexo(""), "Sexo não pode ser vazio.");
        assertThrows(IllegalArgumentException.class, () -> d.setsexo("   "), "Sexo não pode ser em branco.");
        assertThrows(IllegalArgumentException.class, () -> d.setsexo("12345"), "Sexo não pode ser numérico.");
        assertThrows(IllegalArgumentException.class, () -> d.setsexo("@#$%"), "Sexo não pode conter símbolos.");

        assertThrows(IllegalArgumentException.class, () -> d.setendereco(null), "Endereço não pode ser nulo.");
        assertThrows(IllegalArgumentException.class, () -> d.setendereco(""), "Endereço não pode ser vazio.");
        assertThrows(IllegalArgumentException.class, () -> d.setendereco("   "), "Endereço não pode ser apenas espaços.");
    }

    @Test
    public void ct111_naoDeveAceitarSenhaNulaCurtaOuCompostaApenasPorEspacos() {
        Diretor d = new Diretor();

        assertThrows(IllegalArgumentException.class, () -> d.setSenha(null), "Senha não pode ser nula.");
        assertThrows(IllegalArgumentException.class, () -> d.setSenha(""), "Senha não pode ser vazia.");
        assertThrows(IllegalArgumentException.class, () -> d.setSenha("123"), "Senha com menos de 4 caracteres deve falhar.");

        assertThrows(IllegalArgumentException.class, () -> d.setSenha("    "),
                "FALHA ENCONTRADA: Senha composta apenas por espaços em branco deveria ser rejeitada.");
    }

    @Test
    public void ct112_naoDeveLancarNullPointerAoChamarPrintBirthdaySemData() {
        Diretor d = new Diretor();
        assertDoesNotThrow(() -> d.printBirthday(),
                "printBirthday() sem data definida não pode lançar NullPointerException.");
        assertEquals("", d.printBirthday());
    }

    @Test
    public void ct113_deveCadastrarDiretorTotalmenteValido() {
        Diretor d = new Diretor();
        Calendar cal = Calendar.getInstance();
        cal.set(1978, Calendar.NOVEMBER, 20);

        d.setId(1);
        d.setnome("Dr. Ricardo Vasconcelos");
        d.setCPF("111.444.777-35");
        d.setBirthday(cal.getTime());
        d.setendereco("Av. República do Líbano, Setor Oeste, Goiânia");
        d.setsexo("M");
        d.setSenha("senhaForte2026");

        assertEquals("Dr. Ricardo Vasconcelos", d.getnome());
        assertEquals("11144477735", d.getCPF());
        assertEquals("20/11/1978", d.printBirthday());
        assertTrue(d.verificarSenha("senhaForte2026"));
        assertFalse(d.verificarSenha("errada"));
    }

    @Test
    public void deveGuardarCargoEValidar() {
        Diretor d = new Diretor();
        d.setCargo("  Diretor Clínico ");
        assertEquals("Diretor Clínico", d.getCargo());
        assertThrows(IllegalArgumentException.class, () -> d.setCargo(null));
        assertThrows(IllegalArgumentException.class, () -> d.setCargo("  "));
    }
}
