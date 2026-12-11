package model.persistencia;

import model.entidades.Medico;
import java.sql.SQLException;
import java.util.List;

public class MedicoRepository extends UsuarioRepository<Medico>
{
    public MedicoRepository(Database database) {
        super(database, Medico.class);
    }

    /** Busca um médico pelo CRM e pela UF do CRM */
    public Medico loadFromCrm(String crm, String ufcrm) {
        try {
            List<Medico> resultado = dao.queryBuilder()
                .where().eq("crm", crm).and().eq("ufcrm", ufcrm)
                .query();
            this.loadedOne = resultado.isEmpty() ? null : resultado.get(0);
        } catch (SQLException e) {
            System.out.println(e);
            return null;
        }
        return this.loadedOne;
    }
    /** Evita que se registre mais de um médico com o mesmo CRM e UFCRM*/
        @Override
    public Medico create(Medico medico) {
        if (medico != null && loadFromCrm(medico.getCRM(), medico.getufcrm()) != null) {
            throw new IllegalArgumentException("Já existe um médico com este CRM nesta UF.");
        }
        return super.create(medico);   
    }

    @Override
    public void update(Medico medico) {
        if (medico != null) {
            Medico outro = loadFromCrm(medico.getCRM(), medico.getufcrm());
            if (outro != null && outro.getId() != medico.getId()) {
                throw new IllegalArgumentException("Já existe um médico com este CRM nesta UF.");
            }
        }
        super.update(medico);
    }
}
