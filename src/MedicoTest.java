package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Calendar;

public class MedicoTest {

    @Test
    public void ct50_naoDeveAceitarMedicoComIdNegativoOuZero() {
        Medico m = new Medico();
        assertThrows(IllegalArgumentException.class, () -> m.setId(-10), "ID do médico não pode ser negativo.");
        assertThrows(IllegalArgumentException.class, () -> m.setId(0), "ID do médico não pode ser zero.");
    }

    @Test
    public void ct51_naoDeveAceitarMedicoComCpfInvalidoOuNulo() {
        Medico m = new Medico();
        assertThrows(IllegalArgumentException.class, () -> m.setCPF("000.000.000-00"));
        assertThrows(IllegalArgumentException.class, () -> m.setCPF("abc"));
        assertThrows(IllegalArgumentException.class, () -> m.setCPF(null));
    }

    @Test
    public void ct52_naoDeveAceitarMedicoMenorDeIdadeOuComDataFutura() {
        Medico m = new Medico();

        Calendar futuro = Calendar.getInstance();
        futuro.add(Calendar.YEAR, 1);
        assertThrows(IllegalArgumentException.class, () -> m.setBirthday(futuro.getTime()), "Data futura bloqueada.");

        Calendar crianca = Calendar.getInstance();
        crianca.add(Calendar.YEAR, -10);
        assertThrows(IllegalArgumentException.class, () -> m.setBirthday(crianca.getTime()),
                "Um médico não pode ter 10 anos de idade.");
    }

    @Test
    public void ct53_naoDeveAceitarCrmNegativoVazioOuComLetras() {
        Medico m = new Medico();

        assertThrows(IllegalArgumentException.class, () -> m.setCRM(null), "CRM não pode ser nulo.");
        assertThrows(IllegalArgumentException.class, () -> m.setCRM(""), "CRM não pode ser vazio.");
        assertThrows(IllegalArgumentException.class, () -> m.setCRM("-12345"), "CRM não pode ser número negativo.");
        assertThrows(IllegalArgumentException.class, () -> m.setCRM("ABCDE"), "CRM não pode conter apenas letras.");
    }

    @Test
    public void ct54_naoDeveAceitarUfCrmInexistente() {
        Medico m = new Medico();

        assertThrows(IllegalArgumentException.class, () -> m.setufcrm(null), "UF não pode ser nula.");
        assertThrows(IllegalArgumentException.class, () -> m.setufcrm(""), "UF não pode ser vazia.");
        assertThrows(IllegalArgumentException.class, () -> m.setufcrm("XX"), "UF 'XX' não existe no Brasil.");
        assertThrows(IllegalArgumentException.class, () -> m.setufcrm("12"), "UF não pode ser numérica.");
    }

    @Test
    public void ct55_naoDeveAceitarMedicoComNomeInvalido() {
        Medico m = new Medico();
        assertThrows(IllegalArgumentException.class, () -> m.setnome(null));
        assertThrows(IllegalArgumentException.class, () -> m.setnome("   "));
        assertThrows(IllegalArgumentException.class, () -> m.setnome("Dr. 999"));
    }

    @Test
    public void ct56_deveCadastrarMedicoTotalmenteValido() {
        Medico m = new Medico();
        Calendar nasc = Calendar.getInstance();
        nasc.set(1985, Calendar.MARCH, 10);

        m.setId(1);
        m.setnome("Dr. Roberto Almeida");
        m.setCPF("52998224725");
        m.setBirthday(nasc.getTime());
        m.setCRM("19842");
        m.setufcrm("GO");
        m.setsexo("M");
        m.setendereco("Av. T-63, Goiânia");

        assertEquals("19842", m.getCRM());
        assertEquals("GO", m.getufcrm());
    }

    @Test
    public void ct90_deveRespeitarLimiteExatoDe18AnosNaDataDeNascimentoDoMedico() {
        Medico m = new Medico();

        // Exatamente 18 anos hoje -> deve ser aceito (valor limite inferior válido)
        java.time.LocalDate hoje18 = java.time.LocalDate.now().minusYears(18);
        java.util.Date data18Anos = java.util.Date.from(
                hoje18.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        assertDoesNotThrow(() -> m.setBirthday(data18Anos),
                "Médico que completa exatamente 18 anos hoje deve ser aceito.");

        // 17 anos e 364 dias (falta 1 dia para 18 anos) -> deve ser bloqueado
        java.time.LocalDate menorPorUmDia = hoje18.plusDays(1);
        java.util.Date dataMenor = java.util.Date.from(
                menorPorUmDia.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        assertThrows(IllegalArgumentException.class, () -> m.setBirthday(dataMenor),
                "Médico com 17 anos e 364 dias deve ser bloqueado pela regra de maioridade mínima.");
    }

    @Test
    public void ct91_deveNormalizarCrmComPontosEEspacosEAceitarAteDezDigitos() {
        Medico m = new Medico();

        m.setCRM("123.456");
        assertEquals("123456", m.getCRM(), "CRM com pontos deve ser salvo apenas com dígitos.");

        m.setCRM("  98 765  ");
        assertEquals("98765", m.getCRM(), "CRM com espaços laterais e internos deve ser normalizado.");

        m.setCRM("1234567890");
        assertEquals("1234567890", m.getCRM(), "CRM com exatamente 10 dígitos deve ser aceito no limite máximo.");
    }

    @Test
    public void ct92_naoDeveAceitarCrmZeradoComMaisDeDezDigitosOuComUfJunta() {
        Medico m = new Medico();

        assertThrows(IllegalArgumentException.class, () -> m.setCRM("0"),
                "CRM igual a zero deve ser bloqueado.");
        assertThrows(IllegalArgumentException.class, () -> m.setCRM("000.000"),
                "CRM composto apenas por zeros deve ser bloqueado.");
        assertThrows(IllegalArgumentException.class, () -> m.setCRM("12345678901"),
                "CRM com 11 dígitos (acima do limite de 10) deve ser bloqueado.");
        assertThrows(IllegalArgumentException.class, () -> m.setCRM("12345-GO"),
                "CRM contendo a sigla da UF junto aos números deve ser bloqueado.");
    }

    @Test
    public void ct93_deveAceitarENormalizarTodasAs27UfsBrasileiras() {
        Medico m = new Medico();

        for (String uf : Medico.UFS) {
            m.setufcrm("  " + uf.toLowerCase() + "  ");
            assertEquals(uf, m.getufcrm(),
                    "Deve aceitar e converter para maiúsculas a UF válida: " + uf);
        }
    }

    @Test
    public void ct94_naoDeveAceitarEspecialidadeNulaOuEmBranco() {
        Medico m = new Medico();

        assertEquals("", m.getEspecialidade(),
                "Especialidade não definida deve retornar string vazia sem NullPointerException.");

        assertThrows(IllegalArgumentException.class, () -> m.setEspecialidade(null),
                "Especialidade nula deve lançar IllegalArgumentException.");
        assertThrows(IllegalArgumentException.class, () -> m.setEspecialidade(""),
                "Especialidade vazia deve lançar IllegalArgumentException.");
        assertThrows(IllegalArgumentException.class, () -> m.setEspecialidade("   "),
                "Especialidade apenas com espaços deve lançar IllegalArgumentException.");
    }

    @Test
    public void ct95_deveSalvarEspecialidadeComTrimMantendoAcentos() {
        Medico m = new Medico();
        m.setEspecialidade("  Ginecologia e Obstetrícia  ");

        assertEquals("Ginecologia e Obstetrícia", m.getEspecialidade(),
                "Deve remover espaços laterais mantendo acentuação da especialidade.");
            }
        }