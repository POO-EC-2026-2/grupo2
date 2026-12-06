package model.persistencia;

import model.entidades.*;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.table.TableUtils;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DisponibilidadeRepository
{
    private Dao<DisponibilidadeMedico, Integer> dao;

    public DisponibilidadeRepository(Database database) {
        try {
            dao = DaoManager.createDao(database.getConnection(), DisponibilidadeMedico.class);
            TableUtils.createTableIfNotExists(database.getConnection(), DisponibilidadeMedico.class);
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public DisponibilidadeMedico create(DisponibilidadeMedico d) {
        if (d == null) throw new IllegalArgumentException("Disponibilidade não pode ser nula");
        try {
            dao.create(d);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar disponibilidade", e);
        }
        return d;
    }

    public void delete(DisponibilidadeMedico d) {
        if (d == null) throw new IllegalArgumentException("Disponibilidade não pode ser nula");
        try {
            dao.delete(d);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir disponibilidade", e);
        }
    }

    public List<DisponibilidadeMedico> loadByMedico(int medicoId) {
        if (medicoId <= 0) throw new IllegalArgumentException("ID do médico deve ser positivo");
        try {
            return dao.queryForEq("medicoId", medicoId);
        } catch (SQLException e) {
            System.out.println(e);
            return new ArrayList<DisponibilidadeMedico>();
        }
    }
}
