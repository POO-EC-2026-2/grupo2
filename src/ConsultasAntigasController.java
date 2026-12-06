import java.time.LocalDateTime;

/** Consultas que já passaram ou foram canceladas
 *  (view/PACIENTE/verconsultasantigas PACIENTE.fxml). */
public class ConsultasAntigasController extends ConsultasPacienteController
{
    @Override
    protected boolean mostrar(Consulta c, LocalDateTime agora) {
        return !c.isAtiva() || !c.getDataHora().isAfter(agora);
    }

    @Override
    protected String textoVazio() { return "Nenhuma consulta anterior."; }

    @Override
    protected String textoData(Consulta c) {
        return super.textoData(c) + (c.isAtiva() ? "" : " (cancelada)");
    }
}
