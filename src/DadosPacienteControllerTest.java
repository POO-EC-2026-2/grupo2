package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class DadosPacienteControllerTest {

    @Test
    public void ct179_deveFormatarCpfDeOnzeDigitosNumericosComMascaraPadrao() {
        assertEquals("529.982.247-25", DadosPacienteController.formatarCPF("52998224725"),
                "Deve formatar 11 dígitos numéricos no padrão XXX.XXX.XXX-XX.");
        assertEquals("111.444.777-35", DadosPacienteController.formatarCPF("11144477735"),
                "Deve formatar corretamente outro CPF válido de 11 dígitos.");
    }

    @Test
    public void ct180_deveTratarCpfNuloOuVazioSemLancarNullPointerException() {
        assertEquals("", DadosPacienteController.formatarCPF(null),
                "CPF nulo deve retornar string vazia sem lançar NullPointerException.");
        assertEquals("", DadosPacienteController.formatarCPF(""),
                "CPF vazio deve retornar string vazia.");
    }

    @Test
    public void ct181_deveDevolverSemMascaraQuandoCpfTiverTamanhoDiferenteDeOnze() {
        assertEquals("123", DadosPacienteController.formatarCPF("123"),
                "CPF curto (3 caracteres) deve ser retornado sem alteração.");
        assertEquals("1234567890", DadosPacienteController.formatarCPF("1234567890"),
                "CPF com 10 caracteres deve ser retornado sem alteração.");
        assertEquals("123456789012", DadosPacienteController.formatarCPF("123456789012"),
                "CPF com 12 caracteres deve ser retornado sem alteração.");
    }

    @Test
    public void ct182_FALHA_formatarCpfAplicaMascaraEmStringNaoNumericaDeOnzeCaracteres() {
        // FALHA REAL DO CÓDIGO: formatarCPF verifica apenas c.length() == 11 sem validar se são dígitos!
        // Se receber "abcdefghijk", retorna "abc.def.ghi-jk" como se fosse um CPF válido.
        assertEquals("abcdefghijk", DadosPacienteController.formatarCPF("abcdefghijk"),
                "FALHA ENCONTRADA: formatarCPF() aplicou máscara de CPF em uma string composta apenas por letras.");
    }

    @Test
    public void ct183_FALHA_formatarCpfAplicaMascaraDuplaSeReceberCpfJaFormatadoComOnzeCaracteresOuSimbolos() {
        // FALHA REAL DO CÓDIGO: Se receber "123-456-789" (11 chars com hífens), formata como "123.-45.6-7-89"
        assertEquals("123-456-789", DadosPacienteController.formatarCPF("123-456-789"),
                "FALHA ENCONTRADA: formatarCPF() não verifica se os 11 caracteres são exclusivamente numéricos.");
    }
}
