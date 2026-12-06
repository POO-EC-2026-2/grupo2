package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

public class UsuarioTest {

    // Subclasse concreta mínima para permitir testar a classe abstrata Usuario
    private static class UsuarioConcreto extends Usuario {
    }

    private static Date dataNascimentoParaIdadeExata(int anos, int diasAdicionais) {
        LocalDate data = LocalDate.now().minusYears(anos).plusDays(diasAdicionais);
        return Date.from(data.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    @Test
    public void ct76_naoDeveAceitarIdNegativoOuZeroNaClasseBase() {
        Usuario u = new UsuarioConcreto();

        assertThrows(IllegalArgumentException.class, () -> {
            u.setId(-1);
        }, "ID negativo não deve ser aceito em Usuario.");

        assertThrows(IllegalArgumentException.class, () -> {
            u.setId(0);
        }, "ID igual a zero não deve ser aceito em Usuario.");
    }

    @Test
    public void ct77_naoDeveAceitarNomeNuloVazioOuComNumeros() {
        Usuario u = new UsuarioConcreto();

        assertThrows(IllegalArgumentException.class, () -> u.setnome(null), "Nome nulo deve ser bloqueado.");
        assertThrows(IllegalArgumentException.class, () -> u.setnome(""), "Nome vazio deve ser bloqueado.");
        assertThrows(IllegalArgumentException.class, () -> u.setnome("   "), "Nome em branco deve ser bloqueado.");
        assertThrows(IllegalArgumentException.class, () -> u.setnome("Carlos 123"), "Nome com números deve ser bloqueado.");
    }

    @Test
    public void ct78_deveBloquearTentativasDeSqlInjectionEXssNoNome() {
        Usuario u = new UsuarioConcreto();

        assertThrows(IllegalArgumentException.class, () -> {
            u.setnome("'; DROP TABLE Usuario; --");
        }, "Deve bloquear tentativa de SQL Injection no nome.");

        assertThrows(IllegalArgumentException.class, () -> {
            u.setnome("Ana <script>alert(1)</script>");
        }, "Deve bloquear tags HTML/XSS no nome.");

        assertThrows(IllegalArgumentException.class, () -> {
            u.setnome("-João");
        }, "Nome não pode iniciar com hífen.");

        assertThrows(IllegalArgumentException.class, () -> {
            u.setnome(".Maria");
        }, "Nome não pode iniciar com ponto.");
    }

    @Test
    public void ct79_devePreservarNomesCompostosComAcentosHifenApostrofoEPonto() {
        Usuario u = new UsuarioConcreto();
        u.setnome("  Joana D'Arc Silva-Pereira Jr.  ");

        assertEquals("Joana D'Arc Silva-Pereira Jr.", u.getnome(),
                "Deve aplicar trim e manter acentos, apóstrofo, hífen e ponto.");
        assertEquals("Joana D'Arc Silva-Pereira Jr.", u.toString(),
                "O método toString() deve retornar exatamente o nome formatado.");
    }

    @Test
    public void ct80_naoDeveAceitarCpfNuloVazioOuComFormatoInvalido() {
        Usuario u = new UsuarioConcreto();

        assertThrows(IllegalArgumentException.class, () -> u.setCPF(null), "CPF nulo deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setCPF(""), "CPF vazio deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setCPF("   "), "CPF em branco deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setCPF("1234567890"), "CPF com 10 dígitos deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setCPF("123456789012"), "CPF com 12 dígitos deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setCPF("abc.def.ghi-jk"), "CPF com letras deve falhar.");
    }

    @Test
    public void ct81_naoDeveAceitarCpfComTodosDigitosIguaisOuDigitoVerificadorAdulterado() {
        assertThrows(IllegalArgumentException.class, () -> Usuario.normalizarCPF("000.000.000-00"),
                "CPF zerado deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> Usuario.normalizarCPF("11111111111"),
                "CPF com todos dígitos repetidos deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> Usuario.normalizarCPF("529.982.247-26"),
                "CPF com segundo dígito verificador adulterado deve ser rejeitado.");
        assertThrows(IllegalArgumentException.class, () -> Usuario.normalizarCPF("529.982.247-35"),
                "CPF com primeiro dígito verificador adulterado deve ser rejeitado.");
    }

    @Test
    public void ct82_deveNormalizarCpfComMascaraEEspacosParaApenasOnzeDigitos() {
        Usuario u = new UsuarioConcreto();
        u.setCPF("  529.982.247-25  ");

        assertEquals("52998224725", u.getCPF(),
                "O CPF deve ser armazenado sem pontos, traços ou espaços.");
    }

    @Test
    public void ct83_naoDeveAceitarDataDeNascimentoNulaOuNoFuturo() {
        Usuario u = new UsuarioConcreto();

        assertThrows(IllegalArgumentException.class, () -> u.setBirthday(null),
                "Data de nascimento nula deve ser rejeitada.");

        Calendar amanha = Calendar.getInstance();
        amanha.add(Calendar.DAY_OF_MONTH, 1);
        assertThrows(IllegalArgumentException.class, () -> u.setBirthday(amanha.getTime()),
                "Data de nascimento 1 dia no futuro deve ser rejeitada.");
    }

    @Test
    public void ct84_deveRespeitarLimiteExatoDe130AnosDeIdade() {
        Usuario u = new UsuarioConcreto();

        assertDoesNotThrow(() -> u.setBirthday(dataNascimentoParaIdadeExata(130, 0)),
                "Usuário com exatamente 130 anos deve ser aceito no valor limite superior.");

        assertThrows(IllegalArgumentException.class, () -> u.setBirthday(dataNascimentoParaIdadeExata(131, 0)),
                "Usuário com 131 anos deve ser bloqueado.");
    }

    @Test
    public void ct85_deveCalcularIdadeCorretamenteERetornarMenosUmSemDataDefinida() {
        Usuario u = new UsuarioConcreto();

        assertEquals(-1, u.getIdade(), "Usuário sem data de nascimento deve retornar idade -1.");
        assertEquals("", u.printBirthday(), "printBirthday() sem data definida deve retornar string vazia.");

        u.setBirthday(dataNascimentoParaIdadeExata(25, 0));
        assertEquals(25, u.getIdade(), "getIdade() deve retornar 25 anos completos.");
    }

    @Test
    public void ct86_naoDeveAceitarEnderecoOuSexoInvalido() {
        Usuario u = new UsuarioConcreto();

        assertThrows(IllegalArgumentException.class, () -> u.setendereco(null), "Endereço nulo deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setendereco("   "), "Endereço em branco deve falhar.");

        assertThrows(IllegalArgumentException.class, () -> u.setsexo(null), "Sexo nulo deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setsexo(""), "Sexo vazio deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setsexo("123"), "Sexo numérico deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setsexo("@#$"), "Sexo com símbolos deve falhar.");
    }

    @Test
    public void ct87_naoDeveAceitarSenhaNulaVaziaOuMenorQueQuatroCaracteres() {
        Usuario u = new UsuarioConcreto();

        assertThrows(IllegalArgumentException.class, () -> u.setSenha(null), "Senha nula deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setSenha(""), "Senha vazia deve falhar.");
        assertThrows(IllegalArgumentException.class, () -> u.setSenha("123"), "Senha com 3 caracteres deve falhar.");
    }

    @Test
    public void ct88_FALHA_naoDeveAceitarSenhaCompostaApenasPorEspacosEmBranco() {
        Usuario u = new UsuarioConcreto();

        // FALHA REAL NO CÓDIGO: setSenha("    ") checa apenas length() < 4 e esquece de validar isBlank()!
        assertThrows(IllegalArgumentException.class, () -> u.setSenha("    "),
                "FALHA ENCONTRADA: Usuario.setSenha() aceitou senha composta apenas por espaços em branco.");
    }

    @Test
    public void ct89_deveArmazenarHashSha256EVerificarSenhaComCaseSensitive() {
        Usuario u = new UsuarioConcreto();

        // Sem senha definida ainda
        assertFalse(u.verificarSenha("abcd"), "Usuário sem senha cadastrada deve retornar false.");

        // Limite mínimo de 4 caracteres
        u.setSenha("abcd");
        assertNotEquals("abcd", u.senha, "A senha nunca deve ser armazenada em texto puro.");
        assertEquals(64, u.senha.length(), "O hash SHA-256 deve possuir exatamente 64 caracteres hexadecimais.");
        assertTrue(u.verificarSenha("abcd"), "Deve validar a senha exata.");
        assertFalse(u.verificarSenha("ABCD"), "A verificação de senha deve ser sensível a maiúsculas/minúsculas.");
        assertFalse(u.verificarSenha("abcde"), "Senha com caractere extra deve retornar false.");
        assertFalse(u.verificarSenha(null), "Tentativa nula deve retornar false sem NullPointerException.");
    }
}
