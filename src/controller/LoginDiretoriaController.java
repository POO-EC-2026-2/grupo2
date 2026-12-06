package controller;

import model.entidades.*;
public class LoginDiretoriaController extends LoginController
{
    @Override
    protected Usuario buscar(String cpf) { return App.diretores.loadByCPF(cpf); }

    @Override
    protected void abrirInicio(Usuario usuario) {
        App.diretorLogado = (Diretor) usuario;
        App.trocarTela("pginicial DIRETORIA.fxml");
    }
}
