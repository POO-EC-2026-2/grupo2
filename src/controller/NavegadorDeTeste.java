package controller;

import java.util.ArrayList;
import java.util.List;
import javafx.stage.Window;

public class NavegadorDeTeste implements Navegador
{
    public final List<String> telas = new ArrayList<>();
    public final List<String> erros = new ArrayList<>();
    public final List<String> infos = new ArrayList<>();
    public boolean respostaConfirmar = true;
    public int saidas;

    @Override public void trocarTela(String caminho) { telas.add(caminho); }
    @Override public void sair() { saidas++; }
    @Override public void erro(String mensagem) { erros.add(mensagem); }
    @Override public void info(String mensagem) { infos.add(mensagem); }
    @Override public boolean confirmar(String mensagem) { return respostaConfirmar; }
    @Override public Window getPalco() { return null; }
}
