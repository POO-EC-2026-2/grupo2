import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Date;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

/**
 * Quadro "dados do paciente" (Nome, CPF, Sexo, Data de nascimento, Idade,
 * botões Alterar/Salvar) que se repete em várias telas do paciente.
 * As telas que têm esse quadro estendem esta classe.
 *
 * Usada sozinha em view/PACIENTE/paginagendamento PACIENTE.fxml.
 */
public class DadosPacienteController
{
    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    @FXML protected TextField campoNome;
    @FXML protected TextField campoCPF;
    @FXML protected TextField campoSexo;
    @FXML protected TextField campoNascimento;
    @FXML protected TextField campoIdade;

    @FXML
    public void initialize() {
        preencherDados();
        editar(false);
    }

    private void preencherDados() {
        Paciente p = App.pacienteLogado;
        if (p == null) return;
        campoNome.setText(texto(p.getnome()));
        campoCPF.setText(formatarCPF(p.getCPF()));
        campoSexo.setText(texto(p.getsexo()));
        campoNascimento.setText(p.printBirthday());
        campoIdade.setText(p.getIdade() >= 0 ? String.valueOf(p.getIdade()) : "");
    }

    /** CPF e idade nunca são editáveis (idade é calculada). */
    private void editar(boolean sim) {
        campoNome.setEditable(sim);
        campoSexo.setEditable(sim);
        campoNascimento.setEditable(sim);
        campoCPF.setEditable(false);
        campoIdade.setEditable(false);
    }

    @FXML
    protected void alterar() {
        editar(true);
        campoNome.requestFocus();
    }

    @FXML
    protected void salvar() {
        Paciente p = App.pacienteLogado;
        if (p == null) return;
        try {
            Date nascimento;
            try {
                LocalDate d = LocalDate.parse(campoNascimento.getText().trim(), DATA);
                nascimento = Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Data de nascimento deve estar no formato dd/mm/aaaa");
            }
            // valida tudo antes de mexer no objeto da sessão
            Paciente teste = new Paciente();
            teste.setnome(campoNome.getText());
            teste.setsexo(campoSexo.getText());
            teste.setBirthday(nascimento);

            p.setnome(campoNome.getText());
            p.setsexo(campoSexo.getText());
            p.setBirthday(nascimento);
            App.pacientes.update(p);
            App.info("Dados atualizados.");
        } catch (IllegalArgumentException e) {
            App.erro(e.getMessage());
            return;
        } catch (RuntimeException e) {
            App.erro("Erro ao salvar: " + e.getMessage());
            App.pacienteLogado = App.pacientes.loadFromId(p.getId());
        }
        preencherDados();
        editar(false);
    }

    @FXML
    protected void voltar() {
        App.trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }

    private static String texto(String s) { return s == null ? "" : s; }

    static String formatarCPF(String c) {
        if (c == null || c.length() != 11) return texto(c);
        return c.substring(0, 3) + "." + c.substring(3, 6) + "." + c.substring(6, 9) + "-" + c.substring(9);
    }
}
