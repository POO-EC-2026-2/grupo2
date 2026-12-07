package controller;

import model.entidades.*;
import java.time.LocalDateTime;

public class ConsultasAntigasController extends ConsultasPacienteController
{
    public ConsultasAntigasController(Contexto ctx) {
        super(ctx);
    }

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
