package src;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Calendar;

public class AppTest {

    private Database database;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        App.pacientes = new PacienteRepository(database);
        App.medicos = new MedicoRepository(database);
        App.diretores = new DiretorRepository(database);
        App.agendamento = new AgendamentoService(database);
    }

    @AfterEach
    public void tearDown() {
        App.pacienteLogado = null;
        App.medicoLogado = null;
        App.diretorLogado = null;
        App.medicoSelecionado = null;
        App.consultaSelecionada = null;
        App.pacientes = null;
        App.medicos = null;
        App.diretores = null;
        App.agendamento = null;
        database.close();
    }

    @Test
    public void ct209_deveFormatarDataHoraComZerosAEsquerdaEmDiasMesesHorasEMinutos() {
        LocalDateTime dt = LocalDateTime.of(2026, 4, 7, 8, 5);

        assertEquals("07/04/2026 08:05", App.formatar(dt),
                "App.formatar deve preencher com zero à esquerda dias, meses, horas e minutos menores que 10.");
    }

    @Test
    public void ct210_deveFormatarDataHoraNoUltimoMinutoDoAnoCorretamente() {
        LocalDateTime dt = LocalDateTime.of(2026, 12, 31, 23, 59);

        assertEquals("31/12/2026 23:59", App.formatar(dt),
                "App.formatar deve formatar corretamente o último minuto do ano (31/12/2026 23:59).");
    }

    @Test
    public void ct211_deveFormatarDataHoraNaMeiaNoiteDoPrimeiroDiaDoAno() {
        LocalDateTime dt = LocalDateTime.of(2027, 1, 1, 0, 0);

        assertEquals("01/01/2027 00:00", App.formatar(dt),
                "App.formatar deve formatar meia-noite como 00:00.");
    }

    @Test
    public void ct212_deveRetornarStringVaziaQuandoDataHoraForNulaEmFormatar() {
        assertDoesNotThrow(() -> App.formatar(null),
                "App.formatar(null) não pode lançar NullPointerException.");
        assertEquals("", App.formatar(null),
                "App.formatar(null) deve retornar string vazia.");
    }

    @Test
    public void ct213_deveRetornarNullAoBuscarMedicoPorIdNegativoOuZero() {
        assertNull(App.medico(-99999), "ID negativo extremo deve retornar null.");
        assertNull(App.medico(-1), "ID -1 deve retornar null.");
        assertNull(App.medico(0), "ID 0 deve retornar null.");
    }

    @Test
    public void ct214_deveRetornarNullAoBuscarMedicoPorIdInexistenteNoBanco() {
        assertNull(App.medico(1), "ID 1 em banco vazio deve retornar null.");
        assertNull(App.medico(99999), "ID inexistente deve retornar null.");
    }

    @Test
    public void ct215_deveEncontrarMedicoCadastradoPeloIdCorreto() {
        Medico m = new Medico();
        Calendar nasc = Calendar.getInstance();
        nasc.set(1985, Calendar.JULY, 20);
        m.setnome("Dra. Beatriz Nogueira");
        m.setCPF("52998224725");
        m.setBirthday(nasc.getTime());
        m.setsexo("F");
        m.setendereco("Setor Marista, Goiânia");
        m.setCRM("77889");
        m.setufcrm("GO");
        m.setEspecialidade("Dermatologia");
        App.medicos.create(m);

        Medico encontrado = App.medico(m.getId());
        assertNotNull(encontrado, "Deve localizar o médico cadastrado pelo seu ID.");
        assertEquals("Dra. Beatriz Nogueira", encontrado.getnome());
        assertEquals("Dermatologia", encontrado.getEspecialidade());
    }

    @Test
    public void ct216_deveManterConstanteDaUnidadeHospitalarPreenchida() {
        assertNotNull(App.UNIDADE, "O nome da unidade hospitalar não pode ser nulo.");
        assertFalse(App.UNIDADE.isBlank(), "O nome da unidade hospitalar não pode ser em branco.");
        assertEquals("Hospital Grupo 2", App.UNIDADE);
    }

    @Test
    public void ct217_deveTerCpfPadraoDaDiretoriaMatematicamenteValido() {
        assertNotNull(App.CPF_DIRETORIA_PADRAO);
        assertDoesNotThrow(() -> Usuario.normalizarCPF(App.CPF_DIRETORIA_PADRAO),
                "O CPF padrão da diretoria deve passar pela validação matemática de dígitos verificadores.");
        assertEquals("11144477735", App.CPF_DIRETORIA_PADRAO);
    }

    @Test
    public void ct218_devePermitirArmazenarELimparVariaveisDeSessaoGlobal() {
        Paciente p = new Paciente();
        p.setnome("Paciente Sessão");
        Medico m = new Medico();
        m.setnome("Médico Sessão");
        Diretor d = new Diretor();
        d.setnome("Diretor Sessão");
        Consulta c = new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30);

        App.pacienteLogado = p;
        App.medicoLogado = m;
        App.diretorLogado = d;
        App.medicoSelecionado = m;
        App.consultaSelecionada = c;

        assertSame(p, App.pacienteLogado);
        assertSame(m, App.medicoLogado);
        assertSame(d, App.diretorLogado);
        assertSame(m, App.medicoSelecionado);
        assertSame(c, App.consultaSelecionada);
    }

    @Test
    public void ct219_FALHA_appMedicoEstouraNullPointerQuandoRepositorioMedicosForNulo() {
        App.medicos = null;

        // FALHA REAL DO CÓDIGO: App.medico(1) verifica apenas id > 0, mas não checa se App.medicos != null!
        assertNull(App.medico(1),
                "FALHA ENCONTRADA: App.medico(1) estoura NullPointerException quando App.medicos não está inicializado.");
    }

    @Test
    public void ct220_FALHA_senhaPadraoDaDiretoriaEhFracaETrivial() {
        // FALHA REAL DE SEGURANÇA: A senha padrão da diretoria ("admin") possui apenas 5 caracteres triviais
        assertTrue(App.SENHA_DIRETORIA_PADRAO.length() >= 8,
                "FALHA ENCONTRADA: A senha padrão da diretoria ('admin') tem menos de 8 caracteres e é vulnerável.");
    }

    @Test
    public void ct221_FALHA_getPalcoRetornaNullSemInicializacaoDeInterfaceMasNaoLancaAvisoControlado() {
        assertNull(App.getPalco(),
                "Antes do start() do JavaFX, getPalco() retorna null.");
    }
}
