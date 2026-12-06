package Model.Repositories;

import Model.Entities.Medico;
import Model.Persistence.Database;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.table.TableUtils;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class MedicoRepository
{
    private static Database database;
    private static Dao<Medico, Integer> dao;
    private List<Medico> loadedMedicos;
    private Medico loadedMedico;

    public MedicoRepository(Database database) {
        MedicoRepository.setDatabase(database);
        loadedMedicos = new ArrayList<Medico>();
    }

    public static void setDatabase(Database database) {
        MedicoRepository.database = database;
        try {
            dao = DaoManager.createDao(database.getConnection(), Medico.class);
            TableUtils.createTableIfNotExists(database.getConnection(), Medico.class);
        }
        catch(SQLException e) {
            System.out.println(e);
        }
    }

    public Medico create(Medico medico) {
        int nrows = 0;
        try {
            nrows = dao.create(medico);
            if ( nrows == 0 )
                throw new SQLException("Error: object not saved");
            this.loadedMedico = medico;
            loadedMedicos.add(medico);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return medico;
    }

    public void update(Medico medico) {
        try {
            dao.update(medico);
            this.loadedMedico = medico;
            System.out.println("Médico atualizado com sucesso!");
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public void delete(Medico medico) {
        try {
            dao.delete(medico);
            this.loadedMedico = null;
            System.out.println("Médico excluído com sucesso!");
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public Medico loadFromId(int id) {
        try {
            this.loadedMedico = dao.queryForId(id);
            if (this.loadedMedico != null)
                this.loadedMedicos.add(this.loadedMedico);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return this.loadedMedico;
    }

    public List<Medico> loadAll() {
        try {
            this.loadedMedicos = dao.queryForAll();
            if (this.loadedMedicos.size() != 0)
                this.loadedMedico = this.loadedMedicos.get(0);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return this.loadedMedicos;
    }

    /** Busca um médico pelo CRM e pela UF do CRM (retorna null se não achar). */
    public Medico loadFromCrm(String crm, String ufcrm) {
        try {
            List<Medico> resultado = dao.queryBuilder()
                .where().eq("crm", crm).and().eq("ufcrm", ufcrm)
                .query();
            this.loadedMedico = resultado.isEmpty() ? null : resultado.get(0);
        } catch (SQLException e) {
            System.out.println(e);
        }
        return this.loadedMedico;
    }

    public Medico getLoadedMedico() {
        return this.loadedMedico;
    }

    public List<Medico> getLoadedMedicos() {
        return this.loadedMedicos;
    }
}
