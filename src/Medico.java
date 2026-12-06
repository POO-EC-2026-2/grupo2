import java.util.Arrays;
import java.util.List;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

/**
 * Médico do hospital: dados de Usuario + CRM, UF do CRM e especialidade.
 */
@DatabaseTable(tableName = "Medico")
public class Medico extends Usuario
{
    public static final List<String> UFS = Arrays.asList(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA",
            "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");

    @DatabaseField
    private String crm;

    @DatabaseField
    private String ufcrm;

    @DatabaseField
    private String especialidade;

    /** construtor vazio exigido pelo ORMLite */
    public Medico() { }

    /** Um médico precisa ter no mínimo 18 anos. */
    @Override
    protected int idadeMinima() { return 18; }

    public String getCRM() { return crm; }

    public void setCRM(String crm) {
        // aceita "123456", "123.456" ou "123 456"; a UF vai no campo próprio
        String c = crm == null ? "" : crm.trim().replaceAll("[.\\s]", "");
        if (!c.matches("\\d{1,10}") || Long.parseLong(c) == 0)
            throw new IllegalArgumentException("CRM inválido: digite só os números do CRM (até 10 dígitos), "
                    + "sem letras e sem a UF (a UF vai no campo \"UF do CRM\").");
        this.crm = c;
    }

    public String getufcrm() { return ufcrm; }

    public void setufcrm(String uf) {
        if (uf == null || !UFS.contains(uf.trim().toUpperCase()))
            throw new IllegalArgumentException("UF do CRM inválida");
        this.ufcrm = uf.trim().toUpperCase();
    }

    public String getEspecialidade() { return especialidade == null ? "" : especialidade; }

    public void setEspecialidade(String especialidade) {
        if (especialidade == null || especialidade.isBlank())
            throw new IllegalArgumentException("Especialidade é obrigatória");
        this.especialidade = especialidade.trim();
    }
}
