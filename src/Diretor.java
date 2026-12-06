import com.j256.ormlite.table.DatabaseTable;

/**
 * Usuário da diretoria (administra cadastros).
 */
@DatabaseTable(tableName = "Diretor")
public class Diretor extends Usuario
{
    /** construtor vazio exigido pelo ORMLite */
    public Diretor() { }
}
