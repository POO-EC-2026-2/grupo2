import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.table.TableUtils;
import java.sql.SQLException;
import java.util.List;

/**
 * CRUD genérico para qualquer tipo de Usuario (Paciente, Medico, Diretor).
 * Erros de banco viram RuntimeException para não serem engolidos em silêncio.
 */
public class UsuarioRepository<T extends Usuario>
{
    protected final Dao<T, Integer> dao;

    public UsuarioRepository(Database database, Class<T> tipo) {
        try {
            dao = DaoManager.createDao(database.getConnection(), tipo);
            TableUtils.createTableIfNotExists(database.getConnection(), tipo);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao abrir tabela de " + tipo.getSimpleName(), e);
        }
    }

    public T create(T usuario) {
        if (usuario == null)
            throw new IllegalArgumentException("Usuário não pode ser nulo");
        if (usuario.getnome() == null)
            throw new IllegalArgumentException("Nome é obrigatório");
        if (usuario.getCPF() != null && loadByCPF(usuario.getCPF()) != null)
            throw new IllegalArgumentException("Já existe cadastro com este CPF");
        try {
            if (dao.create(usuario) == 0)
                throw new SQLException("Objeto não foi salvo");
            return usuario;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar", e);
        }
    }

    public void update(T usuario) {
        if (usuario == null)
            throw new IllegalArgumentException("Usuário não pode ser nulo");
        try {
            dao.update(usuario);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar", e);
        }
    }

    public void delete(T usuario) {
        if (usuario == null)
            throw new IllegalArgumentException("Usuário não pode ser nulo");
        try {
            dao.delete(usuario);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir", e);
        }
    }

    public T loadFromId(int id) {
        if (id <= 0)
            throw new IllegalArgumentException("ID deve ser positivo");
        try {
            return dao.queryForId(id);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar", e);
        }
    }

    /** Busca pelo CPF (com ou sem pontuação). Retorna null se não existir. */
    public T loadByCPF(String cpf) {
        if (cpf == null) return null;
        String digitos = cpf.replaceAll("\\D", "");
        try {
            List<T> r = dao.queryForEq("CPF", digitos);
            return r.isEmpty() ? null : r.get(0);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar", e);
        }
    }

    public List<T> loadAll() {
        try {
            return dao.queryForAll();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar", e);
        }
    }

    public long count() {
        try {
            return dao.countOf();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao contar", e);
        }
    }
}
