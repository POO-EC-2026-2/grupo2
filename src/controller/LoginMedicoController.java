package controller;

import model.entidades.*;
public class LoginMedicoController extends LoginController
{
    public LoginMedicoController(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected Usuario buscar(String cpf) { return ctx.medicos().loadByCPF(cpf); }

    @Override
    protected void abrirInicio(Usuario usuario) {
        sessao().setMedicoLogado((Medico) usuario);
        navegador().trocarTela("MEDICOS/paginicial MÉDICO.fxml");
    }
}
