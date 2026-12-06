package model.entidades;

import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "Paciente")
public class Paciente extends Usuario
{
    public Paciente() { }
}
