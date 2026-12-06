import java.time.LocalDateTime;
import com.j256.ormlite.table.DatabaseTable;
import com.j256.ormlite.field.DatabaseField;

/**
 * Consulta marcada por um paciente com um médico.
 */
@DatabaseTable(tableName = "Consulta")
public class Consulta
{
    public static final String AGENDADA = "AGENDADA";
    public static final String CANCELADA = "CANCELADA";

    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false, index = true)
    private int medicoId;

    @DatabaseField(canBeNull = false, index = true)
    private int pacienteId;

    /** "yyyy-MM-ddTHH:mm" (ISO) - ordena corretamente como texto */
    @DatabaseField(canBeNull = false, index = true)
    private String dataHora;

    @DatabaseField(canBeNull = false)
    private int duracaoMinutos;

    @DatabaseField(canBeNull = false)
    private String status;

    // ---------------- pré-consulta (preenchida pelo paciente ao agendar)
    @DatabaseField private String sintomas;
    @DatabaseField private String inicioSintomas;
    @DatabaseField private String medicamentosEmUso;
    @DatabaseField private String alergias;
    @DatabaseField private String observacoesPaciente;

    // ---------------- pós-consulta (preenchida pelo médico)
    @DatabaseField private String anotacoesMedico;
    @DatabaseField private String diagnostico;
    @DatabaseField private String prescricao;

    /** construtor vazio exigido pelo ORMLite */
    public Consulta() { }

    public Consulta(int medicoId, int pacienteId, LocalDateTime dataHora, int duracaoMinutos) {
        if (medicoId <= 0 || pacienteId <= 0)
            throw new IllegalArgumentException("IDs de médico e paciente devem ser positivos");
        if (dataHora == null)
            throw new IllegalArgumentException("Data e hora da consulta são obrigatórias");
        if (duracaoMinutos <= 0)
            throw new IllegalArgumentException("Duração da consulta deve ser positiva");
        this.medicoId = medicoId;
        this.pacienteId = pacienteId;
        this.dataHora = dataHora.toString();
        this.duracaoMinutos = duracaoMinutos;
        this.status = AGENDADA;
    }

    public int getId() { return id; }
    public int getMedicoId() { return medicoId; }
    public int getPacienteId() { return pacienteId; }
    public LocalDateTime getDataHora() { return LocalDateTime.parse(dataHora); }
    public LocalDateTime getFim() { return getDataHora().plusMinutes(duracaoMinutos); }
    public int getDuracaoMinutos() { return duracaoMinutos; }
    public String getStatus() { return status; }
    public boolean isAtiva() { return AGENDADA.equals(status); }
    public void cancelar() {
        if (!isAtiva())
            throw new IllegalStateException("A consulta já está cancelada");
        this.status = CANCELADA;
    }

    // ------------------------------------------------------------ pré-consulta

    /**
     * Registra o pré-formulário do paciente. Sintomas e quando começaram são
     * obrigatórios; os demais campos podem ficar em branco.
     */
    public void registrarPreConsulta(String sintomas, String inicioSintomas, String medicamentosEmUso,
                                     String alergias, String observacoes) {
        if (sintomas == null || sintomas.isBlank())
            throw new IllegalArgumentException("Descreva os sintomas");
        if (inicioSintomas == null || inicioSintomas.isBlank())
            throw new IllegalArgumentException("Informe quando os sintomas começaram");
        this.sintomas = sintomas.trim();
        this.inicioSintomas = inicioSintomas.trim();
        this.medicamentosEmUso = limpar(medicamentosEmUso);
        this.alergias = limpar(alergias);
        this.observacoesPaciente = limpar(observacoes);
    }

    public boolean temPreConsulta() { return sintomas != null; }
    public String getSintomas() { return texto(sintomas); }
    public String getInicioSintomas() { return texto(inicioSintomas); }
    public String getMedicamentosEmUso() { return texto(medicamentosEmUso); }
    public String getAlergias() { return texto(alergias); }
    public String getObservacoesPaciente() { return texto(observacoesPaciente); }

    // ------------------------------------------------------------ pós-consulta

    /** Registra as anotações do médico (anotações obrigatórias; diagnóstico e prescrição opcionais). */
    public void registrarPosConsulta(String anotacoes, String diagnostico, String prescricao) {
        if (!isAtiva())
            throw new IllegalStateException("Consulta cancelada não pode receber pós-consulta");
        if (anotacoes == null || anotacoes.isBlank())
            throw new IllegalArgumentException("Escreva as anotações da consulta");
        this.anotacoesMedico = anotacoes.trim();
        this.diagnostico = limpar(diagnostico);
        this.prescricao = limpar(prescricao);
    }

    public boolean temPosConsulta() { return anotacoesMedico != null; }
    public String getAnotacoesMedico() { return texto(anotacoesMedico); }
    public String getDiagnostico() { return texto(diagnostico); }
    public String getPrescricao() { return texto(prescricao); }

    private static String limpar(String s) { return s == null || s.isBlank() ? null : s.trim(); }
    private static String texto(String s) { return s == null ? "" : s; }

    @Override
    public String toString() {
        return "Consulta #" + id + " em " + dataHora.replace('T', ' ') + " [" + status + "]";
    }
}
