package model.entidades;

import java.util.Date;
import java.text.SimpleDateFormat;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.DataType;

@DatabaseTable(tableName = "Paciente")
public class Paciente extends Usuario
{   
    @DatabaseField
    private String enfermidade;
    
    @DatabaseField
    private Date admissao;
    
    @DatabaseField
    private Date retorno;

        public String getEnfermidade() {
        return enfermidade;
    }

    public void setEnfermidade(String enfermidade) {
        if (enfermidade == null || enfermidade.trim().isEmpty()) {
            this.enfermidade = null;
        } else {
            this.enfermidade = enfermidade.trim();
        }
    }

    public Date getAdmissao() {
        return admissao;
    }

    public void setAdmissao(Date admissao) {
        if (admissao != null && admissao.after(new Date())) {
            throw new IllegalArgumentException("Data de admissão não pode estar no futuro.");
        }
        if (admissao != null && retorno != null && retorno.before(admissao)) {
            throw new IllegalArgumentException("Data de admissão não pode ser posterior ao retorno.");
        }
        this.admissao = admissao;
    }

    public Date getRetorno() {
        return retorno;
    }

    public void setRetorno(Date retorno) {
        if (retorno != null && admissao != null && retorno.before(admissao)) {
            throw new IllegalArgumentException("Data de retorno não pode ser anterior à admissão.");
        }
        this.retorno = retorno;
    }
    
}

