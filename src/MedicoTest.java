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
}
