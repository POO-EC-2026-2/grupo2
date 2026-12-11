package model.persistencia;

import model.entidades.Usuario;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.table.TableUtils;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class UsuarioRepository<T extends Usuario>
{
    protected Database database;
    protected Dao<T, Integer> dao;
    protected List<T> loaded;
    protected T loadedOne;
    
    

    public UsuarioRepository(Database database, Class<T> tipo) {
        this.database = database;
        this.loaded = new ArrayList<T>();
        try {
            dao = DaoManager.createDao(database.getConnection(), tipo);
            TableUtils.createTableIfNotExists(database.getConnection(), tipo);
        }
        catch(SQLException e) {
            System.out.println(e);
        }
    }

    protected void adicionarColuna(String coluna, String tipoSql) {
        try {
            String tabela = dao.getTableName();
            for (String[] linha : dao.queryRaw("PRAGMA table_info(" + tabela + ")").getResults())
                if (linha[1].equals(coluna)) return;
            dao.executeRaw("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + tipoSql);
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public T create(T usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        if (usuario.getnome() == null) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        if (usuario.getCPF() != null && loadByCPF(usuario.getCPF()) != null) {
            throw new IllegalArgumentException("Já existe um cadastro com este CPF.");
        }
        int nrows = 0;
        try {
            nrows = dao.create(usuario);
            if ( nrows == 0 )
                throw new SQLException("Error: object not saved");
            this.loadedOne = usuario;
            loaded.add(usuario);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível salvar o cadastro.", e);
        }
        return usuario;
    }

    public void update(T usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        
                if (usuario.getnome() == null) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        
        T outro = loadByCPF(usuario.getCPF());
        if (outro != null && outro.getId() != usuario.getId()) {
            throw new IllegalArgumentException("Já existe um cadastro com este CPF.");
        }
        try {
            int linhas = dao.update(usuario);
            if (linhas == 0) {
                throw new IllegalArgumentException("Registro não existe no banco.");
            }
            this.loadedOne = usuario;
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível salvar as alterações.", e);
        }
    }

    public void delete(T usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        try {
        int linhas = dao.delete(usuario);
            if (linhas == 0) {
                throw new IllegalArgumentException("Registro não existe no banco.");
            }
            this.loadedOne = null;
            System.out.println("Registro excluído com sucesso!");
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public T loadFromId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID deve ser positivo.");
        }
        try {
            this.loadedOne = dao.queryForId(id);
            if (this.loadedOne != null)
                this.loaded.add(this.loadedOne);
        } catch (SQLException e) {
            System.out.println(e);
            return null;
        }
        return this.loadedOne;
    }

    public List<T> loadAll() {
        try {
            this.loaded = dao.queryForAll();
            if (this.loaded.size() != 0)
                this.loadedOne = this.loaded.get(0);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return this.loaded;
    }

    public T loadByCPF(String cpf) {
        String cpfLimpo;
        try {
            cpfLimpo = Usuario.normalizarCPF(cpf);
        } catch (IllegalArgumentException e) {
            return null;
        }
        try {
            List<T> resultado = dao.queryForEq("CPF", cpfLimpo);
            if (resultado.isEmpty()) {
                return null;
            }
            this.loadedOne = resultado.get(0);
            return this.loadedOne;
        } catch (SQLException e) {
            System.out.println(e);
            return null;
        }
    }

    public T getLoadedOne() {
        return this.loadedOne;
    }

    public List<T> getLoaded() {
        return this.loaded;
    }

    public long count() {
        try {
            return dao.countOf();
        } catch (SQLException e) {
            System.out.println(e);
            return 0;
        }
    }
}
