package controller;

import javafx.fxml.FXML;

public class PaginaInicialController extends ControladorBase
{
    public PaginaInicialController(Contexto ctx) {
        super(ctx);
    }

    @FXML
    private void abrirPaciente() { navegador().trocarTela("loginPACIENTE.fxml"); }

    @FXML
    private void abrirMedico() { navegador().trocarTela("loginMÉDICO.fxml"); }

    @FXML
    private void abrirDiretoria() { navegador().trocarTela("loginDIRETORIA.fxml"); }
}
