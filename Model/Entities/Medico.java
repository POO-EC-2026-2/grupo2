package Model.Entities;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;

@DatabaseTable(tableName = "Medico")
public class Medico extends Usuario
{
    
    @DatabaseField
    private String especialidade;
    
    @DatabaseField
    private String crm;
    
    @DatabaseField
    private String ufcrm;
    
    @Override
    protected int idadeMinima() { 
        return 18; 
    }   
    
    public void setCRM(String crm){
        this.crm=crm;
    }
    public String getCRM(){
        return crm;
    }
    
    public String getEspecialidade(){
        return especialidade;
    }
    
    public void setEspecialidade(String especialidade){
        this.especialidade=especialidade;
    }
    
    public String getufcrm(){
        return ufcrm;
    }

    public void setufcrm(String ufcrm){
        this.ufcrm = ufcrm;
    }
    
}
