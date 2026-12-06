package controller;

import model.entidades.*;
public class LoginPacienteController extends LoginController
{
    @Override
    protected Usuario buscar(String cpf) { return App.pacientes.loadByCPF(cpf); }

    @Override
    protected String tipoCadastro() { return CadastroDialog.PACIENTE; }

    @Override
    protected void abrirInicio(Usuario usuario) {
        App.pacienteLogado = (Paciente) usuario;
        App.trocarTela("PACIENTE/paginainicial PACIENTE.fxml");
    }
}
