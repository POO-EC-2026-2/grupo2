package model.entidades;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "Diretor")
public class Diretor extends Usuario
{
    @DatabaseField
    private String cargo;

    public Diretor() { }

    public String getCargo() { return cargo; }

    public void setCargo(String cargo) {
        if (cargo == null || cargo.isBlank())
            throw new IllegalArgumentException("Cargo é obrigatório");
        this.cargo = cargo.trim();
    }
}
