package controller;

import model.servico.*;
import model.persistencia.*;
import model.entidades.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Calendar;

public class AppTest {
    private Contexto ctx;
    private Database database;

    @BeforeEach
    public void setUp() {
        database = new Database(":memory:");
        ctx = new Contexto(database, new NavegadorDeTeste());
    }

    @AfterEach
    public void tearDown() {
        ctx.sessao().setPacienteLogado(null);
        ctx.sessao().setMedicoLogado(null);
        ctx.sessao().setDiretorLogado(null);
        ctx.sessao().setMedicoSelecionado(null);
        ctx.sessao().setConsultaSelecionada(null);
        database.close();
    }

    @Test
    public void ct209_deveFormatarDataHoraComZerosAEsquerdaEmDiasMesesHorasEMinutos() {
        LocalDateTime dt = LocalDateTime.of(2026, 4, 7, 8, 5);

        assertEquals("07/04/2026 08:05", Formato.dataHora(dt),
                "Formato.dataHora deve preencher com zero à esquerda dias, meses, horas e minutos menores que 10.");
    }

    @Test
    public void ct210_deveFormatarDataHoraNoUltimoMinutoDoAnoCorretamente() {
        LocalDateTime dt = LocalDateTime.of(2026, 12, 31, 23, 59);

        assertEquals("31/12/2026 23:59", Formato.dataHora(dt),
                "Formato.dataHora deve formatar corretamente o último minuto do ano (31/12/2026 23:59).");
    }

    @Test
    public void ct211_deveFormatarDataHoraNaMeiaNoiteDoPrimeiroDiaDoAno() {
        LocalDateTime dt = LocalDateTime.of(2027, 1, 1, 0, 0);

        assertEquals("01/01/2027 00:00", Formato.dataHora(dt),
                "Formato.dataHora deve formatar meia-noite como 00:00.");
    }

    @Test
    public void ct212_deveRetornarStringVaziaQuandoDataHoraForNulaEmFormatar() {
        assertDoesNotThrow(() -> Formato.dataHora(null),
                "Formato.dataHora(null) não pode lançar NullPointerException.");
        assertEquals("", Formato.dataHora(null),
                "Formato.dataHora(null) deve retornar string vazia.");
    }

    @Test
    public void ct213_deveRetornarNullAoBuscarMedicoPorIdNegativoOuZero() {
        assertNull(ctx.medico(-99999), "ID negativo extremo deve retornar null.");
        assertNull(ctx.medico(-1), "ID -1 deve retornar null.");
        assertNull(ctx.medico(0), "ID 0 deve retornar null.");
    }

    @Test
    public void ct214_deveRetornarNullAoBuscarMedicoPorIdInexistenteNoBanco() {
        assertNull(ctx.medico(1), "ID 1 em banco vazio deve retornar null.");
        assertNull(ctx.medico(99999), "ID inexistente deve retornar null.");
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
        ctx.medicos().create(m);

        Medico encontrado = ctx.medico(m.getId());
        assertNotNull(encontrado, "Deve localizar o médico cadastrado pelo seu ID.");
        assertEquals("Dra. Beatriz Nogueira", encontrado.getnome());
        assertEquals("Dermatologia", encontrado.getEspecialidade());
    }

    @Test
    public void ct216_deveManterConstanteDaUnidadeHospitalarPreenchida() {
        assertNotNull(Contexto.UNIDADE, "O nome da unidade hospitalar não pode ser nulo.");
        assertFalse(Contexto.UNIDADE.isBlank(), "O nome da unidade hospitalar não pode ser em branco.");
        assertEquals("Hospital Grupo 2", Contexto.UNIDADE);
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

        ctx.sessao().setPacienteLogado(p);
        ctx.sessao().setMedicoLogado(m);
        ctx.sessao().setDiretorLogado(d);
        ctx.sessao().setMedicoSelecionado(m);
        ctx.sessao().setConsultaSelecionada(c);

        assertSame(p, ctx.sessao().getPacienteLogado());
        assertSame(m, ctx.sessao().getMedicoLogado());
        assertSame(d, ctx.sessao().getDiretorLogado());
        assertSame(m, ctx.sessao().getMedicoSelecionado());
        assertSame(c, ctx.sessao().getConsultaSelecionada());
    }

    @Test
    public void ct219_contextoDeveExigirBancoENavegador() {
        assertThrows(IllegalArgumentException.class, () -> new Contexto(null, new NavegadorDeTeste()));
        assertThrows(IllegalArgumentException.class, () -> new Contexto(database, null));
    }

    @Test
    public void deveLimparTodaASessao() {
        ctx.sessao().setPacienteLogado(new Paciente());
        ctx.sessao().setMedicoSelecionado(new Medico());
        ctx.sessao().setConsultaSelecionada(new Consulta(1, 2, LocalDateTime.now().plusDays(1), 30));

        ctx.sessao().limpar();

        assertNull(ctx.sessao().getPacienteLogado());
        assertNull(ctx.sessao().getMedicoSelecionado());
        assertNull(ctx.sessao().getConsultaSelecionada());
    }

    @Test
    public void deveCriarDiretoriaPadraoApenasUmaVez() {
        App.criarDiretoriaPadrao(ctx.diretores());
        App.criarDiretoriaPadrao(ctx.diretores());

        assertEquals(1, ctx.diretores().count());
        assertNotNull(ctx.diretores().loadByCPF(App.CPF_DIRETORIA_PADRAO));
    }

    @Test
    public void ct220_FALHA_senhaPadraoDaDiretoriaEhFracaETrivial() {
        assertTrue(App.SENHA_DIRETORIA_PADRAO.length() >= 8,
                "FALHA ENCONTRADA: A senha padrão da diretoria ('admin') tem menos de 8 caracteres e é vulnerável.");
    }

    @Test
    public void ct221_FALHA_getPalcoRetornaNullSemInicializacaoDeInterfaceMasNaoLancaAvisoControlado() {
        assertNull(ctx.navegador().getPalco(),
                "Antes do start() do JavaFX, getPalco() retorna null.");
    }

    @Test
    public void todoControllerDasTelasDeveTerConstrutorComContexto() throws Exception {
        String[] telas = {
            "paginainicial.fxml", "loginPACIENTE.fxml", "loginMÉDICO.fxml", "loginDIRETORIA.fxml",
            "paginicial MÉDICO.fxml", "pginicial DIRETORIA.fxml",
            "PACIENTE/paginainicial PACIENTE.fxml", "PACIENTE/paginaagendamento(selecionar medico) PACIENTE.fxml",
            "PACIENTE/concluiragendamento PACIENTE.fxml", "PACIENTE/consultaagendada PACIENTE.fxml",
            "PACIENTE/verconsultasagendadas PACIENTE.fxml", "PACIENTE/verconsultasantigas PACIENTE.fxml",
            "PACIENTE/verificarconsultaagendada(ou cancelar ) PACIENTE.fxml", "PACIENTE/paginagendamento PACIENTE.fxml",
            "PACIENTE/filaespera PACIENTE.fxml", "PACIENTE/leitos PACIENTE.fxml"
        };
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("fx:controller=\"([A-Za-z0-9_.]+)\"");
        for (String tela : telas) {
            java.io.InputStream in = App.class.getResourceAsStream("/view/" + tela);
            assertNotNull(in, "Tela não encontrada: " + tela);
            String xml = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            java.util.regex.Matcher m = p.matcher(xml);
            assertTrue(m.find(), "Tela sem fx:controller: " + tela);
            Class<?> tipo = Class.forName(m.group(1));
            assertNotNull(tipo.getConstructor(Contexto.class).newInstance(ctx), tela);
        }
    }
}
