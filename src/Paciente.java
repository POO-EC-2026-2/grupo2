import com.j256.ormlite.table.DatabaseTable;

/**
 * Paciente do hospital. Todos os campos e validações vêm de Usuario.
 */
@DatabaseTable(tableName = "Paciente")
public class Paciente extends Usuario
{
    /** construtor vazio exigido pelo ORMLite */
    public Paciente() { }
}
