package controller;

import model.entidades.*;
public class LoginMedicoController extends LoginController
{
    @Override
    protected Usuario buscar(String cpf) { return App.medicos.loadByCPF(cpf); }

    @Override
    protected void abrirInicio(Usuario usuario) {
        App.medicoLogado = (Medico) usuario;
        App.trocarTela("paginicial MÉDICO.fxml");
    }
}
