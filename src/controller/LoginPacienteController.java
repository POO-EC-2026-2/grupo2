package controller;

import model.entidades.*;
public class LoginPacienteController extends LoginController
{
    public LoginPacienteController(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected Usuario buscar(String cpf) { return ctx.pacientes().loadByCPF(cpf); }

    @Override
    protected String tipoCadastro() { return CadastroDialog.PACIENTE; }

    @Override
    protected void abrirInicio(Usuario usuario) {
        sessao().setPacienteLogado((Paciente) usuario);
        navegador().trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
