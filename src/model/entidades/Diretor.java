package model.entidades;

import java.text.SimpleDateFormat;
import java.util.Date;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;

@DatabaseTable(tableName = "Diretor")
public class Diretor extends Usuario
{
    @DatabaseField
    private String cargo;
    @Override
     protected int idadeMinima() { 
    return 18;
    }
    /**GET Method Propertie cargo*/
    public String getCargo(){
        return this.cargo;
    }//end method getCargo

    /**SET Method Propertie cargo*/
    public void setCargo(String cargo){
        if (cargo == null || cargo.trim().isEmpty()) {
            throw new IllegalArgumentException("Cargo é obrigatório.");
        }
        this.cargo = cargo.trim();
    }//end method setCargo

//End GetterSetterExtension Source Code

}//End class
