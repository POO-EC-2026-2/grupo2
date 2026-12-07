package controller;

import javafx.stage.Window;

public interface Navegador
{
    void trocarTela(String caminho);

    void sair();

    void erro(String mensagem);

    void info(String mensagem);

    boolean confirmar(String mensagem);

    Window getPalco();
}
