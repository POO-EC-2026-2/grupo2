package controller;

import model.entidades.*;
import model.persistencia.*;
import model.servico.*;

public class Contexto
{
    public static final String UNIDADE = "Hospital Grupo 2";

    private final PacienteRepository pacientes;
    private final MedicoRepository medicos;
    private final DiretorRepository diretores;
    private final AgendamentoService agendamento;
    private final Sessao sessao = new Sessao();
    private final Navegador navegador;

    public Contexto(Database database, Navegador navegador) {
        if (database == null) throw new IllegalArgumentException("Banco de dados é obrigatório");
        if (navegador == null) throw new IllegalArgumentException("Navegador é obrigatório");
        this.pacientes = new PacienteRepository(database);
        this.medicos = new MedicoRepository(database);
        this.diretores = new DiretorRepository(database);
        this.agendamento = new AgendamentoService(database);
        this.navegador = navegador;
    }

    public PacienteRepository pacientes() { return pacientes; }
    public MedicoRepository medicos() { return medicos; }
    public DiretorRepository diretores() { return diretores; }
    public AgendamentoService agendamento() { return agendamento; }
    public Sessao sessao() { return sessao; }
    public Navegador navegador() { return navegador; }

    public Medico medico(int id) {
        return id > 0 ? medicos.loadFromId(id) : null;
    }
}
