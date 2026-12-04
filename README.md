# Prosaude

**Projeto:** Sistema Hospitalar para Agendamento de Consultas

## Equipe

| Cargo | Integrante | GitHub |
|---|---|---|
| Líder | Carlos Eduardo Soares de Oliveira | [carloseduardo-22](https://github.com/carloseduardo-22) |
| Arquiteto de software | Saymon Gabryel Silva | [saymon4tec-arch](https://github.com/saymon4tec-arch) |
| Backend | Pedro Augusto de Jesus Castro | [pedro-astronomy](https://github.com/pedro-astronomy) |
| Frontend | Bruna Baracho Sousa | [brunabaracho-lab](https://github.com/brunabaracho-lab) |
| Engenheiro de QA | Kesley Gabriel Ferreira Melo | [kesleygabriel-ops](https://github.com/kesleygabriel-ops) |

---

## Seção 1 - Introdução

### 1.1 Contexto

Hospitais lidam diariamente com filas de atendimento e com a coordenação de médicos, pacientes e agendas. Na ausência de um sistema centralizado, o agendamento de consultas tende a depender de contatos manuais, o que gera retrabalho, conflitos de horário e demora para o paciente conseguir atendimento.

### 1.2 Descrição do problema

- Pacientes têm dificuldade para verificar horários disponíveis e marcar ou desmarcar consultas.
- Médicos precisam acompanhar a própria agenda e os pacientes agendados sem depender de controles paralelos.
- A administração precisa de uma visão centralizada dos agendamentos e dos profissionais disponíveis.
- Informações do paciente (cadastro, histórico de consultas e ficha de pré-atendimento) ficam dispersas.

### 1.3 Justificativa

Um sistema único para agendamento de consultas organiza a comunicação entre pacientes, equipe assistencial e administração, reduz conflitos de horário e contribui para a redução de filas.

### 1.4 Escopo

**Incluído:**
- Cadastro, autenticação e perfis de acesso (Administração, Médico, Paciente).
- Gestão de agenda de médicos e agendamento, consulta e cancelamento de consultas.
- Ficha de pré-atendimento e ficha de pós-atendimento vinculadas à consulta.
- Consulta de dados cadastrais e histórico de consultas do paciente.

### 1.5 Público-alvo

- **Pacientes:** usuários que marcam e acompanham as próprias consultas.
- **Equipe assistencial (médicos e profissionais):** usuários que gerenciam a própria agenda e acompanham os pacientes agendados.
- **Administração:** usuários que coordenam médicos e acompanham os agendamentos.

---

## Seção 2 - Plano

### 2.1 Objetivo geral

Desenvolver um sistema de agendamento de consultas para um hospital, com cadastro, autenticação, perfis de acesso distintos e controle das agendas médicas, aplicando os conceitos de Programação Orientada a Objetos.

### 2.2 Objetivos específicos

1. Implementar cadastro e autenticação de usuários com três perfis: Administração, Médico e Paciente.
2. Implementar o controle de permissões, garantindo que cada perfil acesse somente as informações pertinentes.
3. Permitir que médicos cadastrem e administrem a própria agenda, incluindo bloqueio de dias e horários.
4. Permitir que pacientes visualizem horários disponíveis, marquem, consultem e cancelem consultas.
5. Registrar fichas de pré-atendimento e pós-atendimento vinculadas a cada consulta.
6. Permitir que a administração consulte e coordene médicos e agendamentos.
7. Validar as regras de negócio (conflito de horário, permissões e estados da consulta) por meio de testes automatizados.

### 2.3 Requisitos funcionais (resumo)

| ID | Requisito | Perfil |
|---|---|---|
| RF01 | Cadastrar e autenticar usuário | Todos |
| RF02 | Visualizar e editar dados próprios, conforme permissão | Paciente, Médico |
| RF03 | Cadastrar e gerenciar dados de médicos | Administração |
| RF04 | Consultar médicos e suas especialidades | Administração, Paciente |
| RF05 | Gerenciar agenda própria (horários e bloqueios) | Médico |
| RF06 | Consultar horários disponíveis por médico e data | Paciente |
| RF07 | Marcar consulta | Paciente |
| RF08 | Consultar e cancelar consultas agendadas | Paciente, Médico, Administração |
| RF09 | Preencher ficha de pré-atendimento | Paciente |
| RF10 | Preencher ficha de pós-atendimento | Médico |
| RF11 | Consultar pacientes agendados e seus dados pertinentes | Médico |
| RF12 | Consultar agendamentos gerais e coordenar médicos | Administração |
| RF13 | Consultar histórico de consultas do paciente | Paciente, Médico |

### 2.5 Requisitos não funcionais

- **RNF01 - Segurança:** acesso a dados protegido por autenticação e controle de perfis.
- **RNF02 - Integridade:** não permitir dois agendamentos no mesmo horário para o mesmo médico.
- **RNF03 - Usabilidade:** fluxos de agendamento em poucos passos, com confirmação explícita das ações.
- **RNF04 - Manutenibilidade:** código organizado em camadas (modelo, serviço, persistência e interface).

---

## Seção 3 - Divisão de tarefas

### 3.1 Responsabilidades por cargo

| Cargo | Responsável | Responsabilidades principais |
|---|---|---|
| Líder | Carlos Eduardo | Planejamento, controle de prazos, organização das issues e sprints, revisão geral e apresentação |
| Arquiteto de software | Saymon Gabryel | Arquitetura em camadas, modelagem de classes e diagramas, padrões de projeto e revisão técnica de código |
| Backend | Pedro Augusto | Entidades, regras de negócio, persistência, autenticação e controle de acesso |
| Frontend | Bruna Baracho | Telas de login, cadastro, agenda, marcação de consultas e fichas |
| Engenheiro de QA | Kesley Gabriel | Plano de testes, casos de teste, testes unitários e de integração, validação das regras de negócio |

---

## Seção 4 - Modelagem inicial

### 4.1 Atores

- **Paciente:** marca, consulta e cancela as próprias consultas; preenche a ficha de pré-atendimento.
- **Médico (equipe assistencial):** gerencia a própria agenda; consulta pacientes agendados; preenche a ficha de pós-atendimento.
- **Administração:** consulta médicos e agendamentos gerais; coordena médicos.

### 4.2 Diagrama de casos de uso

```mermaid
flowchart LR
    P([Paciente])
    M([Médico])
    A([Administração])

    subgraph Sistema de Agendamento
        UC1((Autenticar))
        UC2((Consultar horários disponíveis))
        UC3((Marcar consulta))
        UC4((Cancelar consulta))
        UC5((Consultar histórico de consultas))
        UC6((Preencher ficha de pré-atendimento))
        UC7((Gerenciar agenda))
        UC8((Consultar pacientes agendados))
        UC9((Preencher ficha de pós-atendimento))
        UC10((Consultar médicos))
        UC11((Coordenar agendamentos))
    end

    P --- UC1
    P --- UC2
    P --- UC3
    P --- UC4
    P --- UC5
    P --- UC6
    M --- UC1
    M --- UC7
    M --- UC8
    M --- UC9
    M --- UC4
    A --- UC1
    A --- UC10
    A --- UC11
```

**Descrição resumida dos casos de uso principais**

| Caso de uso | Ator | Descrição |
|---|---|---|
| UC01 - Marcar consulta | Paciente | Escolhe médico, data e horário disponível e confirma o agendamento |
| UC02 - Cancelar consulta | Paciente, Médico | Cancela uma consulta agendada, liberando o horário |
| UC03 - Gerenciar agenda | Médico | Define horários de atendimento e bloqueia dias ou horários |
| UC04 - Preencher ficha de pré-atendimento | Paciente | Informa dados prévios para a consulta |
| UC05 - Preencher ficha de pós-atendimento | Médico | Registra as informações após o atendimento |
| UC06 - Coordenar agendamentos | Administração | Consulta e organiza agendamentos e a atuação dos médicos |

### 4.3 Diagrama de classes

```
```

### 4.4 Diagrama de sequência - Marcar consulta

```mermaid
sequenceDiagram
    actor P as Paciente
    participant UI as Interface
    participant S as Sistema
    participant AG as Agenda
    participant C as Consulta

    P->>UI: Faz login
    UI->>S: autenticar(credenciais)
    S-->>UI: Acesso concedido
    P->>UI: Escolhe médico e data
    UI->>S: consultarHorarios(medico, data)
    S->>AG: verificarDisponibilidade(data)
    AG-->>S: Lista de horários livres
    S-->>UI: Horários disponíveis
    P->>UI: Seleciona horário
    UI->>S: marcarConsulta(horario)
    S->>AG: verificar horário livre
    alt Horário livre
        AG->>AG: bloquearHorario(horario)
        S->>C: criar(paciente, medico, horario)
        C-->>S: Consulta AGENDADA
        S-->>UI: Confirmação
        UI-->>P: Consulta marcada
    else Horário ocupado
        S-->>UI: Erro de conflito
        UI-->>P: Escolha outro horário
    end
```

### 4.5 Diagrama de sequência - Preencher ficha de pré-atendimento

```mermaid
sequenceDiagram
    actor P as Paciente
    participant UI as Interface
    participant S as Sistema
    participant C as Consulta

    P->>UI: Abre consulta agendada
    UI->>S: buscarConsulta(id)
    S->>C: obterConsulta(id)
    C-->>S: Dados da consulta
    S-->>UI: Detalhes da consulta
    P->>UI: Preenche ficha de pré-atendimento
    UI->>S: salvarPreAtendimento(id, ficha)
    S->>C: associarFicha(ficha)
    C-->>S: Ficha salva
    S-->>UI: Confirmação
    UI-->>P: Ficha registrada
```

### 4.6 Fluxos principais de utilização

**Paciente - Marcar ou verificar consulta**

1. Abrir o sistema e fazer login.
2. Acessar a área de consultas.
3. Escolher entre marcar uma consulta ou verificar as já agendadas.
4. Aplicar filtros (médico, especialidade, data).
5. Selecionar o horário ou a consulta.
6. Confirmar a ação.
7. Conferir o resultado e voltar ao início.

**Médico - Agenda e atendimento**

1. Abrir o sistema e fazer login.
2. Acessar a agenda.
3. Selecionar uma data.
4. Visualizar os pacientes agendados.
5. Bloquear horário, consultar paciente ou preencher ficha de pós-atendimento.
6. Confirmar e conferir o resultado.

**Administração - Coordenação de médicos e agendamentos**

1. Abrir o sistema e fazer login.
2. Acessar a lista de médicos ou de agendamentos.
3. Selecionar um médico ou consulta.
4. Visualizar as informações.
5. Executar a coordenação desejada.
6. Confirmar e conferir o resultado.

