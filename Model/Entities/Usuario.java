package Model.Entities;
import java.util.Date;
import java.text.SimpleDateFormat;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.DataType;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.time.Period;
import java.time.ZoneId;
import java.time.LocalDate;

public abstract class Usuario
{
    @DatabaseField(generatedId = true)
    protected int id;
    
    @DatabaseField
    protected String nome;
    
    @DatabaseField
    protected String CPF;
    
    @DatabaseField(dataType=DataType.DATE)
    protected Date birthday;  
    
    @DatabaseField
    protected String endereco;
    
    @DatabaseField
    protected String sexo;
    
    @DatabaseField
    protected String senha;
        /** SHA-226 hash generation */
    private static String gerarHash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 indisponível.", e);
        }
    }

    public void setSenha(String senha) {
        if (senha == null || senha.trim().isEmpty()) {
            throw new IllegalArgumentException("Senha é obrigatória.");
        }
        this.senha = gerarHash(senha);
    }

    public boolean verificarSenha(String tentativa) {
        return tentativa != null && senha != null && senha.equals(gerarHash(tentativa));//senha errada retorna false
    }
    
    protected int idadeMinima() { 
        return 0; //padrão: sem idade mínima
    }   

    public int getId() { 
        return id; }
    public void setId(int id) { 
        this.id = id; 
    }

    public String getnome() { 
        return nome; 
    }
        
     public void setnome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        String n = nome.trim().replaceAll("\\s+", " ");
        if (!n.matches("[\\p{L}' -]+")) {
            throw new IllegalArgumentException("Nome deve conter apenas letras.");
        }
        this.nome = n;
    }

    public Date getBirthday() { 
        return birthday;
    }
        public void setBirthday(Date birthday) {
        if (birthday == null) {
            throw new IllegalArgumentException("Data de nascimento é obrigatória.");
        }
        LocalDate nasc = birthday.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        if (nasc.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento não pode estar no futuro.");
        }
        int idade = Period.between(nasc, LocalDate.now()).getYears();
        if (idade > 130) { //evita idades absurdas que não existem na humanidad
            throw new IllegalArgumentException("Data de nascimento inválida.");
        }
        if (idade < idadeMinima()) {
            throw new IllegalArgumentException("Idade mínima para este perfil: " + idadeMinima() + " anos.");
        }
        this.birthday = birthday;
    }

    public int getIdade() {
        LocalDate nasc = birthday.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Period.between(nasc, LocalDate.now()).getYears();
    }

    public String printBirthday() {
        return new SimpleDateFormat("dd/MM/yyyy").format(birthday);
    }

    public String getendereco() {
        return endereco;
    }
    public void setendereco(String endereco) { 
        this.endereco = endereco; 
    }

    public String getsexo() { 
        return sexo;
    }
    public void setsexo(String sexo) { 
        this.sexo = sexo;
    }

    @Override  
    public String toString() { 
        return getClass().getSimpleName() + ": " + nome;//torna o nome do objeto legível para escolha na interface. Ex: "Médico: Carlos Marques"
    
    }
    
    
    
        /** Tira pontos e traço e confere os dígitos verificadores. Devolve só os 11 números. */
    public static String normalizarCPF(String cpf) {
        if (cpf == null) {
            throw new IllegalArgumentException("CPF é obrigatório.");
        }
        String d = cpf.replaceAll("[^0-9]", "");      // mantém só os números
        if (d.length() != 11) {
            throw new IllegalArgumentException("CPF deve ter 11 dígitos.");
        }
        if (d.chars().distinct().count() == 1) {        // não pode haver todos os dígitos iguais
            throw new IllegalArgumentException("CPF inválido.");
        }
        for (int pos = 9; pos <= 10; pos++) {           // pos 9 = 1º dígito verificador, pos 10 = 2º
            int soma = 0;
            for (int i = 0; i < pos; i++) {
                soma += (d.charAt(i) - '0') * (pos + 1 - i);
            }
            int dv = (soma * 10) % 11;
            if (dv == 10) {
                dv = 0;
            }
            if (dv != d.charAt(pos) - '0') {
                throw new IllegalArgumentException("CPF inválido.");
            }
        }
        return d;
    }
    
        public String getCPF() {
        return CPF;
    }

    public void setCPF(String cpf) {
        this.CPF = normalizarCPF(cpf);
    }

   
}
