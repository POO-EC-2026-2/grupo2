import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.table.TableUtils;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultaRepository
{
    private Dao<Consulta, Integer> dao;

    public ConsultaRepository(Database database) {
        try {
            dao = DaoManager.createDao(database.getConnection(), Consulta.class);
            TableUtils.createTableIfNotExists(database.getConnection(), Consulta.class);
            adicionarColunasNovas();
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public Consulta create(Consulta c) throws SQLException {
        if (c == null) throw new IllegalArgumentException("Consulta não pode ser nula");
        dao.create(c);
        return c;
    }

    public void update(Consulta c) throws SQLException {
        if (c == null) throw new IllegalArgumentException("Consulta não pode ser nula");
        dao.update(c);
    }

    public Consulta loadFromId(int id) {
        exigirPositivo(id);
        try {
            return dao.queryForId(id);
        } catch (SQLException e) {
            System.out.println(e);
            return null;
        }
    }

    /** Consultas ativas do médico com início entre [de, ate] (datas inclusivas). */
    public List<Consulta> loadAtivasDoMedico(int medicoId, LocalDate de, LocalDate ate) {
        exigirPositivo(medicoId);
        if (de == null || ate == null || ate.isBefore(de))
            throw new IllegalArgumentException("Período inválido");
        try {
            return dao.queryBuilder().orderBy("dataHora", true).where()
                      .eq("medicoId", medicoId).and()
                      .eq("status", Consulta.AGENDADA).and()
                      .ge("dataHora", de.atStartOfDay().toString()).and()
                      .lt("dataHora", ate.plusDays(1).atStartOfDay().toString())
                      .query();
        } catch (SQLException e) {
            System.out.println(e);
            return new ArrayList<Consulta>();
        }
    }

    public List<Consulta> loadDoPaciente(int pacienteId) {
        exigirPositivo(pacienteId);
        try {
            return dao.queryBuilder().orderBy("dataHora", true).where()
                      .eq("pacienteId", pacienteId).query();
        } catch (SQLException e) {
            System.out.println(e);
            return new ArrayList<Consulta>();
        }
    }

    public List<Consulta> loadDoMedico(int medicoId) {
        exigirPositivo(medicoId);
        try {
            return dao.queryBuilder().orderBy("dataHora", true).where()
                      .eq("medicoId", medicoId).query();
        } catch (SQLException e) {
            System.out.println(e);
            return new ArrayList<Consulta>();
        }
    }

    private static void exigirPositivo(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID deve ser positivo");
    }

    /**
     * Bancos criados antes da pré/pós-consulta não têm essas colunas e o
     * createTableIfNotExists não altera tabela existente: adiciona o que faltar.
     */
    private void adicionarColunasNovas() throws SQLException {
        java.util.Set<String> existentes = new java.util.HashSet<>();
        for (String[] linha : dao.queryRaw("PRAGMA table_info(Consulta)").getResults())
            existentes.add(linha[1]);
        String[] novas = { "sintomas", "inicioSintomas", "medicamentosEmUso", "alergias",
                "observacoesPaciente", "anotacoesMedico", "diagnostico", "prescricao" };
        for (String coluna : novas)
            if (!existentes.contains(coluna))
                dao.executeRaw("ALTER TABLE Consulta ADD COLUMN " + coluna + " VARCHAR");
    }
}
