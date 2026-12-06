import java.sql.SQLException;
import com.j256.ormlite.jdbc.JdbcConnectionSource;

/**
 * Conexão com o banco SQLite (um arquivo, ou ":memory:" nos testes).
 */
public class Database
{
    private final String databaseName;
    private JdbcConnectionSource connection = null;

    public Database(String databaseName) {
        this.databaseName = databaseName;
    }

    public JdbcConnectionSource getConnection() throws SQLException {
        if (databaseName == null || databaseName.isBlank())
            throw new SQLException("Nome do banco não informado");
        if (connection == null) {
            // em caso de erro a exceção sobe para quem chamou
            // (antes o programa inteiro era encerrado com System.exit)
            connection = new JdbcConnectionSource("jdbc:sqlite:" + databaseName);
        }
        return connection;
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (Exception e) {
                System.err.println(e);
            }
            connection = null;
        }
    }
}
