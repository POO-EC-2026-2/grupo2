package Model.Entities;
import java.util.Date;
import java.text.SimpleDateFormat;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.DataType;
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
    
    protected int idadeMinima() { 
        return 0; 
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
        this.nome = nome;
    }

    public String getCPF() { 
        return CPF;
    }
    public void setCPF(String cpf) { 
        this.CPF = cpf;
    }

    public Date getBirthday() { 
        return birthday;
    }
    public void setBirthday(Date birthday) { 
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
    
    
    
    

}
