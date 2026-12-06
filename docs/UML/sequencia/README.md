# Diagramas de Sequência — Sistema Prosaude

Esta pasta reúne os diagramas de sequência dos principais fluxos do sistema, divididos entre os fluxos já implementados em Java (`AgendamentoService` + repositórios ORMLite/SQLite) e os fluxos previstos nas telas JavaFX (`frontend-2`) e no planejamento do grupo (`PR #5`).

---

## Visão Geral

| Arquivo | Fluxo Representado | Ator(es) | Situação |
| :--- | :--- | :--- | :--- |
| [seq-autenticacao-cadastro.puml](seq-autenticacao-cadastro.puml) | Autenticação por perfil (`UC01`) e consulta/edição cadastral (`UC02`) | `Paciente`, `Medico`, `Diretoria` | `UC01` Planejado / `UC02` em `PacienteRepository` |
| [seq-disponibilidade.puml](seq-disponibilidade.puml) | Cadastro de disponibilidade semanal do médico (`UC08`) | `Medico` | Implementado em Java |
| [seq-agendamento.puml](seq-agendamento.puml) | Listagem de horários livres e agendamento de consulta (`UC03`, `UC04`) | `Paciente` | Implementado em Java |
| [seq-cancelamento.puml](seq-cancelamento.puml) | Cancelamento de consulta agendada (`UC07`) | `Paciente`, `Medico` | Implementado em Java |
| [seq-pre-atendimento-anotacoes.puml](seq-pre-atendimento-anotacoes.puml) | Pré-atendimento do paciente e anotações médicas (`UC05`, `UC10`) | `Paciente`, `Medico` | Telas FXML / Planejado |
| [seq-diretoria-cadastros.puml](seq-diretoria-cadastros.puml) | Cadastro geral de médicos e listagem de pacientes (`UC11`, `UC12`) | `Diretoria` | Telas FXML / Parcial (`PacienteRepository`) |

---

## 1. Autenticação e Dados Cadastrais do Paciente (`UC01` e `UC02`)

Cobre o login por perfil (`UC01`) e a leitura/atualização de dados do paciente via `PacienteRepository` (`UC02`).

![Sequência - Autenticação e Dados Cadastrais](seq-autenticacao-cadastro.png)

---

## 2. Cadastrar Disponibilidade do Médico (`UC08`)

Valida regras de horário/duração e ausência de sobreposição antes de persistir o bloco semanal em `DisponibilidadeMedico`.

![Sequência - Cadastrar Disponibilidade](seq-disponibilidade.png)

---

## 3. Consultar Horários e Agendar Consulta (`UC03` e `UC04`)

Calcula os horários livres cruzando a agenda semanal do médico com as consultas `AGENDADA` já existentes e persiste a nova consulta com validação contra conflitos.

![Sequência - Consultar Horários e Agendar Consulta](seq-agendamento.png)

---

## 4. Cancelar Consulta (`UC07`)

Altera o estado da consulta para `CANCELADA` e atualiza o registro no banco SQLite, liberando o horário para novos agendamentos.

![Sequência - Cancelar Consulta](seq-cancelamento.png)

---

## 5. Pré-Atendimento e Anotações da Consulta (`UC05` e `UC10`)

Fluxo integrado entre paciente e médico para registro prévio de sintomas/medicamentos e anotações clínicas na consulta.

![Sequência - Pré-Atendimento e Anotações](seq-pre-atendimento-anotacoes.png)

---

## 6. Cadastro Geral pela Diretoria (`UC11` e `UC12`)

Fluxo administrativo de cadastro/listagem de médicos e consulta geral de pacientes cadastrados.

![Sequência - Cadastro Geral pela Diretoria](seq-diretoria-cadastros.png)
