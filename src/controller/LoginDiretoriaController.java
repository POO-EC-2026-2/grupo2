package controller;

import model.entidades.*;
public class LoginDiretoriaController extends LoginController
{
    public LoginDiretoriaController(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected Usuario buscar(String cpf) { return ctx.diretores().loadByCPF(cpf); }

    @Override
    protected void abrirInicio(Usuario usuario) {
        sessao().setDiretorLogado((Diretor) usuario);
        navegador().trocarTela("DIRETORIA/pginicial DIRETORIA.fxml");
    }
}
