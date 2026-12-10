# Diagramas de Sequência — Sistema Prosaude

Esta pasta reúne os diagramas de sequência dos fluxos principais do sistema **Prosaude**, todos alinhados aos métodos implementados nos pacotes `model.entidades`, `model.persistencia`, `model.servico` e `controller`.

---

## Visão Geral

| Arquivo | Fluxo Representado | Ator(es) | Situação |
| :--- | :--- | :--- | :--- |
| [seq-autenticacao-cadastro.puml](seq-autenticacao-cadastro.puml) | Autenticação (`UC01`), edição cadastral (`UC02`) e troca de senha (`UC13`) | `Paciente`, `Medico`, `Diretoria` | Implementado em Java (`UC13` no domínio, UI pendente) |
| [seq-disponibilidade.puml](seq-disponibilidade.puml) | Cadastro de disponibilidade semanal do médico (`UC08`) | `Medico` | Implementado em Java |
| [seq-agendamento.puml](seq-agendamento.puml) | Listagem de horários livres e agendamento de consulta (`UC03`, `UC04`) | `Paciente` | Implementado em Java |
| [seq-cancelamento.puml](seq-cancelamento.puml) | Cancelamento de consulta agendada (`UC07`) | `Paciente`, `Medico` | Implementado em Java |
| [seq-pre-atendimento-anotacoes.puml](seq-pre-atendimento-anotacoes.puml) | Pré-consulta em transação e pós-consulta do médico (`UC05`, `UC10`) | `Paciente`, `Medico` | Implementado em Java |
| [seq-diretoria-cadastros.puml](seq-diretoria-cadastros.puml) | Cadastro geral e agendamento assistido pela diretoria (`UC04`, `UC11`, `UC12`) | `Diretoria` | Implementado em Java |

---

## 1. Autenticação, Dados Cadastrais e Troca de Senha (`UC01`, `UC02` e `UC13`)

Mostra o fluxo polimórfico de login por CPF + senha SHA-256 (`LoginController` → `buscar(cpf)` → `UsuarioRepository<T>.loadByCPF` → `Usuario.verificarSenha`), registro na `Sessao`, autocadastro de paciente (`criarConta()` → `CadastroDialog.abrir(ctx, PACIENTE)`), atualização cadastral em `DadosPacienteController` (com validação de CPF único no `update`) e alteração de senha em `Usuario.alterarSenha(...)`.

![Sequência - Autenticação, Dados Cadastrais e Troca de Senha](seq-autenticacao-cadastro.png)

---

## 2. Cadastrar Disponibilidade do Médico (`UC08`)

Valida regras de horário/duração e ausência de sobreposição antes de persistir o bloco semanal em `DisponibilidadeMedico`.

![Sequência - Cadastrar Disponibilidade](seq-disponibilidade.png)

---

## 3. Consultar Horários e Agendar Consulta (`UC03` e `UC04`)

Calcula os horários livres cruzando a agenda semanal do médico com as consultas `AGENDADA` já existentes e persiste a nova consulta validando conflitos tanto na agenda do médico quanto nas consultas do paciente (`loadDoPaciente`), com execução transacional via `agendarComPreConsulta(...)`.

![Sequência - Consultar Horários e Agendar Consulta](seq-agendamento.png)

---

## 4. Cancelar Consulta (`UC07`)

Altera o estado da consulta para `CANCELADA` e atualiza o registro no banco SQLite (validando a existência da consulta em `ConsultaRepository.update`), liberando o horário para novos agendamentos.

![Sequência - Cancelar Consulta](seq-cancelamento.png)

---

## 5. Pré-Consulta e Pós-Consulta (`UC05` e `UC10`)

Fluxo completo entre `PreConsultaDialog`, `VerificarConsultaController`, `MedicoHomeController`, `AgendamentoService` (`agendarComPreConsulta` protegido por `TransactionManager.callInTransaction` com rollback automático em caso de falha, `atualizarPreConsulta` e `registrarPosConsulta`) e `Consulta`.

![Sequência - Pré-Consulta e Pós-Consulta](seq-pre-atendimento-anotacoes.png)

---

## 6. Cadastro Geral e Agendamento pela Diretoria (`UC04`, `UC11` e `UC12`)

Fluxo administrativo de cadastro de médicos/pacientes via `DiretoriaHomeController` + `CadastroDialog` (incluindo verificação de unicidade de CRM+UF em `MedicoRepository.loadFromCrm` e de CPF em `loadByCPF`) e agendamento assistido para paciente com criação rápida de paciente e preenchimento de `PreConsultaDialog`.

![Sequência - Cadastro Geral e Agendamento pela Diretoria](seq-diretoria-cadastros.png)
