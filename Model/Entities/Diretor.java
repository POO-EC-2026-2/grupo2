package Model.Entities;

import java.text.SimpleDateFormat;
import java.util.Date;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;

@DatabaseTable(tableName = "Diretor")
public class Diretor extends Usuario
{
    @DatabaseField
    private String cargo;

    public String printBirthday() {
        SimpleDateFormat dateFor = new SimpleDateFormat("dd/MM/yyyy");
        return dateFor.format(birthday);
    }

//Start GetterSetterExtension Source Code

    /**GET Method Propertie id*/
    public int getidade(){
        return this.idade;
    }//end method getidade

    /**SET Method Propertie id*/
    public void setId(int id){
        this.idade = id;
    }//end method setId

    /**GET Method Propertie nome*/
    public String getnome(){
        return this.nome;
    }//end method getnome

    /**SET Method Propertie nome*/
    public void setnome(String nome){
        this.nome = nome;
    }//end method setnome

    /**GET Method Propertie CPF*/
    public String getCPF(){
        return this.CPF;
    }//end method getCPF

    /**SET Method Propertie CPF*/
    public void setCPF(String CPF){
        this.CPF = CPF;
    }//end method setCPF

    /**GET Method Propertie birthday*/
    public Date getBirthday(){
        return this.birthday;
    }//end method getBirthday

    /**SET Method Propertie birthday*/
    public void setBirthday(Date birthday){
        this.birthday = birthday;
    }//end method setBirthday

    public void setendereco(String endereco){
        this.endereco = endereco;
    }

    public String getendereco(){
        return this.endereco;
    }

    public void setsexo(String sexo){
        this.sexo = sexo;
    }

    public String getsexo(){
        return this.sexo;
    }

    /**GET Method Propertie cargo*/
    public String getCargo(){
        return this.cargo;
    }//end method getCargo

    /**SET Method Propertie cargo*/
    public void setCargo(String cargo){
        this.cargo = cargo;
    }//end method setCargo

//End GetterSetterExtension Source Code

}//End class
