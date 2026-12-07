package controller;

public abstract class ControladorBase
{
    protected final Contexto ctx;

    protected ControladorBase(Contexto ctx) {
        if (ctx == null) throw new IllegalArgumentException("Contexto é obrigatório");
        this.ctx = ctx;
    }

    protected Sessao sessao() { return ctx.sessao(); }

    protected Navegador navegador() { return ctx.navegador(); }
}
