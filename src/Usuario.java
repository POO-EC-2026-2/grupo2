import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.DataType;

/**
 * Dados comuns a todos os usuários do sistema (paciente, médico e diretoria).
 * Os setters validam os dados; o ORMLite grava/lê direto nos campos.
 */
public abstract class Usuario
{
    @DatabaseField(generatedId = true)
    protected int id;

    @DatabaseField(canBeNull = false)
    protected String nome;

    @DatabaseField(index = true)
    protected String CPF;

    @DatabaseField(dataType = DataType.DATE)
    protected Date birthday;

    @DatabaseField
    protected String endereco;

    @DatabaseField
    protected String sexo;

    /** hash SHA-256 da senha (nunca a senha em texto puro) */
    @DatabaseField
    protected String senha;

    /** Idade mínima aceita no cadastro (sobrescrita em Medico). */
    protected int idadeMinima() { return 0; }

    // ------------------------------------------------------------------ id

    public int getId() { return id; }

    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID deve ser positivo");
        this.id = id;
    }

    // ------------------------------------------------------------------ nome

    public String getnome() { return nome; }

    public void setnome(String nome) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome é obrigatório");
        String n = nome.trim();
        // letras (com acento), espaços, ponto, hífen e apóstrofo; deve começar com letra
        if (!n.matches("\\p{L}[\\p{L} .'-]*"))
            throw new IllegalArgumentException("Nome deve conter apenas letras");
        this.nome = n;
    }

    // ------------------------------------------------------------------ CPF

    public String getCPF() { return CPF; }

    /** Aceita com ou sem pontuação; guarda só os 11 dígitos. */
    public void setCPF(String cpf) {
        this.CPF = normalizarCPF(cpf);
    }

    /** Valida o CPF (formato e dígitos verificadores) e devolve só os dígitos. */
    public static String normalizarCPF(String cpf) {
        if (cpf == null || cpf.isBlank())
            throw new IllegalArgumentException("CPF é obrigatório");
        String c = cpf.trim();
        if (!c.matches("\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}"))
            throw new IllegalArgumentException("CPF deve ter 11 dígitos");
        c = c.replaceAll("\\D", "");
        if (c.chars().distinct().count() == 1)
            throw new IllegalArgumentException("CPF inválido: não pode ter todos os dígitos iguais");
        for (int pos = 9; pos <= 10; pos++) {
            int soma = 0;
            for (int i = 0; i < pos; i++)
                soma += (c.charAt(i) - '0') * (pos + 1 - i);
            int dv = (soma * 10) % 11 % 10;
            if (dv != c.charAt(pos) - '0')
                throw new IllegalArgumentException("CPF inválido: os dígitos verificadores não conferem.\n"
                        + "Use um CPF real ou gere um CPF de teste em um gerador de CPF.");
        }
        return c;
    }

    // ------------------------------------------------------------------ nascimento

    public Date getBirthday() { return birthday; }

    public void setBirthday(Date birthday) {
        if (birthday == null)
            throw new IllegalArgumentException("Data de nascimento é obrigatória");
        LocalDate nasc = birthday.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate hoje = LocalDate.now();
        if (nasc.isAfter(hoje))
            throw new IllegalArgumentException("Data de nascimento não pode estar no futuro");
        int anos = Period.between(nasc, hoje).getYears();
        if (anos > 130)
            throw new IllegalArgumentException("Data de nascimento inválida");
        if (anos < idadeMinima())
            throw new IllegalArgumentException("Idade mínima: " + idadeMinima() + " anos");
        this.birthday = birthday;
    }

    /** Idade em anos (ou -1 se não houver data de nascimento). */
    public int getIdade() {
        if (birthday == null) return -1;
        LocalDate nasc = birthday.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Period.between(nasc, LocalDate.now()).getYears();
    }

    public String printBirthday() {
        if (birthday == null) return "";
        return new SimpleDateFormat("dd/MM/yyyy").format(birthday);
    }

    // ------------------------------------------------------------------ endereço / sexo

    public String getendereco() { return endereco; }

    public void setendereco(String endereco) {
        if (endereco == null || endereco.isBlank())
            throw new IllegalArgumentException("Endereço é obrigatório");
        this.endereco = endereco.trim();
    }

    public String getsexo() { return sexo; }

    public void setsexo(String sexo) {
        if (sexo == null || sexo.isBlank())
            throw new IllegalArgumentException("Sexo é obrigatório");
        if (!sexo.trim().matches("\\p{L}[\\p{L} ]*"))
            throw new IllegalArgumentException("Sexo inválido");
        this.sexo = sexo.trim();
    }

    // ------------------------------------------------------------------ senha

    public void setSenha(String senha) {
        if (senha == null || senha.length() < 4)
            throw new IllegalArgumentException("A senha deve ter pelo menos 4 caracteres");
        this.senha = hash(senha);
    }

    public boolean verificarSenha(String tentativa) {
        return senha != null && tentativa != null && senha.equals(hash(tentativa));
    }

    private static String hash(String texto) {
        try {
            byte[] b = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String toString() { return nome; }
}
