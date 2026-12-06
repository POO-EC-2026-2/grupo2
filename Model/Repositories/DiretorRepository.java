package Model.Repositories;

import Model.Entities.Diretor;
import Model.Persistence.Database;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.table.TableUtils;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class DiretorRepository
{
    private static Database database;
    private static Dao<Diretor, Integer> dao;
    private List<Diretor> loadedDiretores;
    private Diretor loadedDiretor;

    public DiretorRepository(Database database) {
        DiretorRepository.setDatabase(database);
        loadedDiretores = new ArrayList<Diretor>();
    }

    public static void setDatabase(Database database) {
        DiretorRepository.database = database;
        try {
            dao = DaoManager.createDao(database.getConnection(), Diretor.class);
            TableUtils.createTableIfNotExists(database.getConnection(), Diretor.class);
        }
        catch(SQLException e) {
            System.out.println(e);
        }
    }

    public Diretor create(Diretor diretor) {
        int nrows = 0;
        try {
            nrows = dao.create(diretor);
            if ( nrows == 0 )
                throw new SQLException("Error: object not saved");
            this.loadedDiretor = diretor;
            loadedDiretores.add(diretor);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return diretor;
    }

    public void update(Diretor diretor) {
        try {
            dao.update(diretor);
            this.loadedDiretor = diretor;
            System.out.println("Diretor atualizado com sucesso!");
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public void delete(Diretor diretor) {
        try {
            dao.delete(diretor);
            this.loadedDiretor = null;
            System.out.println("Diretor excluído com sucesso!");
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public Diretor loadFromId(int id) {
        try {
            this.loadedDiretor = dao.queryForId(id);
            if (this.loadedDiretor != null)
                this.loadedDiretores.add(this.loadedDiretor);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return this.loadedDiretor;
    }

    public List<Diretor> loadAll() {
        try {
            this.loadedDiretores = dao.queryForAll();
            if (this.loadedDiretores.size() != 0)
                this.loadedDiretor = this.loadedDiretores.get(0);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return this.loadedDiretores;
    }

    public Diretor getLoadedDiretor() {
        return this.loadedDiretor;
    }

    public List<Diretor> getLoadedDiretores() {
        return this.loadedDiretores;
    }
}
