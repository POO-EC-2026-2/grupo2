# Prosaúde

**Projeto:** Sistema Hospitalar para Agendamento de Consultas
**Disciplina:** Programação Orientada a Objetos — Grupo 2

Aplicação desktop em **Java + JavaFX**, com persistência em **SQLite** (via ORMLite), organizada no padrão **MVC** e desenvolvida no **BlueJ**.

## Equipe

| Cargo | Integrante | GitHub |
|---|---|---|
| Líder | Carlos Eduardo Soares de Oliveira | [carloseduardo-22](https://github.com/carloseduardo-22) |
| Arquiteto de software | Saymon Gabryel Silva | [saymon4tec-arch](https://github.com/saymon4tec-arch) |
| Backend | Pedro Augusto de Jesus Castro | [pedro-astronomy](https://github.com/pedro-astronomy) |
| Frontend | Bruna Baracho Sousa | [brunabaracho-lab](https://github.com/brunabaracho-lab) |
| Engenheiro de QA | Kesley Gabriel Ferreira Melo | [kesleygabriel-ops](https://github.com/kesleygabriel-ops) |

## Sumário

1. [Introdução](#seção-1---introdução)
2. [Plano e requisitos](#seção-2---plano)
3. [Divisão de tarefas](#seção-3---divisão-de-tarefas)
4. [Modelagem (UML)](#seção-4---modelagem-uml)
5. [Arquitetura e estrutura do código](#seção-5---arquitetura-e-estrutura-do-código)
6. [Como executar](#seção-6---como-executar)
7. [Testes](#seção-7---testes)
8. [Situação atual e próximos passos](#seção-8---situação-atual-e-próximos-passos)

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
- Cadastro, autenticação e perfis de acesso (Diretoria, Médico, Paciente).
- Gestão da agenda dos médicos e agendamento, consulta e cancelamento de consultas.
- Ficha de pré-atendimento (pré-consulta) e ficha de pós-atendimento (pós-consulta) vinculadas à consulta.
- Consulta de dados cadastrais e histórico de consultas do paciente.

**Fora do escopo desta versão:**
- Controle de leitos e fila de espera (as telas existem em `src/view/PACIENTE`, mas não têm funcionalidade e não estão acessíveis pelos menus).

### 1.5 Público-alvo

- **Pacientes:** usuários que marcam e acompanham as próprias consultas.
- **Equipe assistencial (médicos):** usuários que gerenciam a própria agenda e acompanham os pacientes agendados.
- **Diretoria (administração):** usuários que cadastram médicos e pacientes e agendam consultas.

---

## Seção 2 - Plano

### 2.1 Objetivo geral

Desenvolver um sistema de agendamento de consultas para um hospital, com cadastro, autenticação, perfis de acesso distintos e controle das agendas médicas, aplicando os conceitos de Programação Orientada a Objetos.

### 2.2 Objetivos específicos

1. Implementar cadastro e autenticação de usuários com três perfis: Diretoria, Médico e Paciente.
2. Garantir que cada perfil acesse somente as telas e informações pertinentes.
3. Permitir que médicos cadastrem e administrem a própria agenda (dias, horários, duração das consultas e período de validade).
4. Permitir que pacientes visualizem horários disponíveis, marquem, consultem e cancelem consultas.
5. Registrar fichas de pré-atendimento e pós-atendimento vinculadas a cada consulta.
6. Permitir que a diretoria cadastre médicos e pacientes e agende consultas para pacientes.
7. Validar as regras de negócio (conflito de horário, validações de dados e estados da consulta) por meio de testes automatizados.

### 2.3 Requisitos funcionais

| RF | Requisito | Perfil | Situação |
|---|---|---|---|
| RF01 | Cadastrar e autenticar usuário | Todos | Implementado (autocadastro apenas para Paciente; médicos são cadastrados pela Diretoria) |
| RF02 | Visualizar e editar dados próprios | Paciente, Médico | Parcial: o paciente edita nome, sexo e data de nascimento; o médico ainda não edita os próprios dados |
| RF03 | Cadastrar e gerenciar dados de médicos | Diretoria | Parcial: cadastro implementado; edição e exclusão ainda não |
| RF04 | Consultar médicos e suas especialidades | Diretoria, Paciente | Implementado |
| RF05 | Gerenciar agenda própria (horários e bloqueios) | Médico | Parcial: cadastro e remoção de horários com período de validade; bloqueio de um dia específico ainda não |
| RF06 | Consultar horários disponíveis por médico e data | Paciente, Diretoria | Implementado (próximos 30 dias) |
| RF07 | Marcar consulta | Paciente, Diretoria | Implementado |
| RF08 | Consultar e cancelar consultas agendadas | Paciente, Médico, Diretoria | Parcial: paciente e médico consultam e cancelam; a diretoria ainda não |
| RF09 | Preencher ficha de pré-atendimento | Paciente | Implementado (obrigatória ao agendar, editável depois) |
| RF10 | Preencher ficha de pós-atendimento | Médico | Implementado |
| RF11 | Consultar pacientes agendados e seus dados pertinentes | Médico | Implementado (agenda semanal com ficha do paciente) |
| RF12 | Consultar agendamentos gerais e coordenar médicos | Diretoria | Parcial: a diretoria agenda consultas, mas ainda não tem uma visão geral de todos os agendamentos |
| RF13 | Consultar histórico de consultas do paciente | Paciente, Médico | Implementado |

### 2.4 Requisitos não funcionais

- **RNF01 - Segurança:** acesso protegido por CPF e senha, com perfis separados; as senhas são armazenadas como hash SHA-256, nunca em texto puro.
- **RNF02 - Integridade:** não permite dois agendamentos no mesmo horário para o mesmo médico, nem duas consultas simultâneas para o mesmo paciente.
- **RNF03 - Usabilidade:** fluxos de agendamento em poucos passos, com confirmação explícita das ações e mensagens de erro claras.
- **RNF04 - Manutenibilidade:** código organizado em camadas (entidades, persistência, serviço e interface), seguindo o padrão MVC.

### 2.5 Principais regras de negócio

- **CPF:** validado pelos dígitos verificadores e único por perfil.
- **Médico:** precisa ter no mínimo 18 anos, CRM numérico e UF válida.
- **Agenda do médico:** dividida em blocos semanais (dia, início, fim e duração de cada consulta); blocos sobrepostos não são aceitos.
- **Horários oferecidos:** somente horários futuros, dentro da agenda do médico e ainda livres.
- **Pré-formulário:** a consulta só é gravada depois dele; sintomas e início dos sintomas são obrigatórios.
- **Pós-consulta:** exige anotações e não pode ser registrada em consulta cancelada.
- **Cancelamento:** uma consulta cancelada não pode ser cancelada de novo e libera o horário para outros pacientes.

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

### 3.2 Tarefas

Cada tarefa tem uma issue no GitHub, com responsável, ligada ao milestone **Etapas 1 e 2** e às pull requests que a concluíram. O andamento fica no quadro kanban [Prosaúde](https://github.com/users/carloseduardo-22/projects/1).

| Tarefa | Issue | Responsável | Pull requests | Concluída em |
|---|---|---|---|---|
| Planejamento, escopo e README | #29 | Carlos Eduardo | #5, #14 | 05/12/2026 |
| Estrutura de pastas, pacotes e versionamento | #30 | Carlos Eduardo | #8, #9, #18 | 06/12/2026 |
| Entidades e regras de negócio | #31 | Pedro Augusto | #3, #10, #15, #19 | 08/12/2026 |
| Validações e repositórios (CPF, CRM, troca de senha) | #32 | Pedro Augusto | #23, #24, #25, #26 | 10/12/2026 |
| Telas JavaFX | #33 | Bruna Baracho | #4, #22 | 11/12/2026 |
| Modelagem UML (casos de uso, classes e sequência) | #34 | Saymon Gabryel | #13 | 05/12/2026 |
| Testes automatizados e relatório de defeitos | #35 | Kesley Gabriel | #6, #7, #17 | 06/12/2026 |
| Integração das telas com o backend | #36 | Carlos Eduardo | #12, #21 | 07/12/2026 |
| Revisão final e correções | #37 | Carlos Eduardo | #27, #28 | 11/12/2026 |
| Relatórios individuais | #38 | Todos | #11 | 05/12/2026 |

Os relatórios individuais estão em [`docs/relatorios`](docs/relatorios).

---

## Seção 4 - Modelagem (UML)

A modelagem completa, feita em **PlantUML**, está em [`docs/UML`](docs/UML/README.md). Cada pasta tem o código-fonte (`.puml`), a imagem gerada (`.png`) e um README explicativo.

### 4.1 Atores

- **Paciente:** cria a própria conta; marca, consulta e cancela as próprias consultas; preenche a ficha de pré-atendimento.
- **Médico:** gerencia os horários de atendimento; consulta a agenda da semana e os pacientes agendados; preenche a ficha de pós-atendimento; cancela consultas.
- **Diretoria:** cadastra médicos e pacientes; agenda consultas para pacientes.

### 4.2 Casos de uso

Doze casos de uso (UC01 a UC12), com descrição textual de cada um (pré-condições, fluxo principal e alternativas) em [`docs/UML/casos-de-uso`](docs/UML/casos-de-uso/README.md).

![Diagrama de casos de uso](docs/UML/casos-de-uso/casos-de-uso.png)

| UC | Caso de uso | Ator(es) |
|---|---|---|
| UC01 | Autenticar no sistema | Paciente, Médico, Diretoria |
| UC02 | Gerenciar dados cadastrais | Paciente |
| UC03 | Consultar horários disponíveis | Paciente |
| UC04 | Agendar consulta | Paciente, Diretoria |
| UC05 | Preencher pré-atendimento | Paciente |
| UC06 | Visualizar consultas | Paciente |
| UC07 | Cancelar consulta | Paciente, Médico |
| UC08 | Gerenciar disponibilidade | Médico |
| UC09 | Consultar agenda e pacientes | Médico |
| UC10 | Registrar anotações da consulta (pós-atendimento) | Médico |
| UC11 | Cadastrar e listar médicos | Diretoria |
| UC12 | Cadastrar e listar pacientes | Diretoria |

### 4.3 Diagramas de classes

Dois níveis, detalhados em [`docs/UML/classes`](docs/UML/classes/README.md):

- **Análise:** visão conceitual do domínio. `Usuario` é a superclasse de `Paciente`, `Medico` e `Diretor`; o médico tem `DisponibilidadeMedico`; a `Consulta` liga paciente e médico e guarda o pré e o pós-atendimento.
- **Implementação:** retrato do código em `src/`, separado nas camadas Entidades, Persistência e Repositórios, Service e View/Controllers.

![Diagrama de classes de análise](docs/UML/classes/classes-analise.png)

O diagrama de implementação completo está em [`classes-implementacao.png`](docs/UML/classes/classes-implementacao.png).

### 4.4 Diagramas de sequência

Detalhados em [`docs/UML/sequencia`](docs/UML/sequencia/README.md):

| Diagrama | Fluxo |
|---|---|
| [Autenticação e cadastro](docs/UML/sequencia/seq-autenticacao-cadastro.png) | Login por perfil, autocadastro do paciente e edição dos dados (UC01, UC02) |
| [Disponibilidade](docs/UML/sequencia/seq-disponibilidade.png) | Médico cadastra os horários de atendimento (UC08) |
| [Agendamento](docs/UML/sequencia/seq-agendamento.png) | Consulta de horários livres e agendamento (UC03, UC04) |
| [Cancelamento](docs/UML/sequencia/seq-cancelamento.png) | Cancelamento de consulta (UC07) |
| [Pré e pós-atendimento](docs/UML/sequencia/seq-pre-atendimento-anotacoes.png) | Pré-consulta do paciente e pós-consulta do médico (UC05, UC10) |
| [Diretoria](docs/UML/sequencia/seq-diretoria-cadastros.png) | Cadastro geral e agendamento pela diretoria (UC04, UC11, UC12) |

![Diagrama de sequência - Agendamento](docs/UML/sequencia/seq-agendamento.png)

### 4.5 Fluxos principais de utilização

**Paciente - Marcar consulta**

1. Na tela inicial, escolher **Paciente** e entrar com CPF e senha (ou clicar em **Criar conta**).
2. Clicar em **Agendar consulta** e escolher o médico na lista.
3. Escolher um horário livre (próximos 30 dias).
4. Preencher o pré-formulário (sintomas, quando começaram, medicamentos, alergias e observações).
5. Conferir a confirmação. A consulta aparece em **Consultas agendadas**, onde também pode ser cancelada ou ter o pré-formulário editado.

**Médico - Agenda e atendimento**

1. Na tela inicial, escolher **Médico** e entrar com CPF e senha (a conta é criada pela diretoria).
2. Em **Meus horários**, cadastrar os dias e horários de atendimento.
3. Em **Consultar agenda**, ver as consultas da semana e navegar entre semanas.
4. Abrir uma consulta para ler o pré-formulário e o histórico do paciente e registrar o pós-consulta (anotações, diagnóstico e prescrição).

**Diretoria - Cadastros e agendamentos**

1. Na tela inicial, escolher **Diretoria** e entrar com CPF e senha.
2. Em **Cadastro geral**, cadastrar médicos (com CRM, UF e especialidade) e pacientes.
3. Em **Agendar consulta**, escolher paciente, médico e horário e preencher o pré-formulário com as informações do paciente.

---

## Seção 5 - Arquitetura e estrutura do código

### 5.1 Padrão MVC

| Camada | Classes | Responsabilidade |
|---|---|---|
| **Model - Entidades** | `Usuario`, `Paciente`, `Medico`, `Diretor`, `Consulta`, `DisponibilidadeMedico` | Dados e validações do domínio |
| **Model - Persistência** | `Database`, `UsuarioRepository<T>`, `PacienteRepository`, `MedicoRepository`, `DiretorRepository`, `ConsultaRepository`, `DisponibilidadeRepository` | Acesso ao banco SQLite com ORMLite |
| **Model - Serviço** | `AgendamentoService` | Regras de agendamento, horários livres, cancelamento, pré e pós-consulta |
| **View** | Arquivos `.fxml` em `src/view/` | Telas JavaFX |
| **Controller** | `App`, `Contexto`, `Sessao`, `Navegador`, `ControladorBase`, as classes `*Controller`, `CadastroDialog`, `PreConsultaDialog` | Ligam as telas ao Model e controlam a navegação |

A classe `App` é o ponto de entrada. Ela abre o banco, cria o `Contexto` e implementa `Navegador` (troca de telas e mensagens).

O `Contexto` reúne os repositórios, o `AgendamentoService`, a `Sessao` (quem está logado e o que foi selecionado) e o `Navegador`. Não há estado global: todo controller herda de `ControladorBase` e recebe o `Contexto` pelo construtor, entregue pela fábrica de controllers do `FXMLLoader`. Por isso, **todo controller novo precisa de um construtor público `NomeController(Contexto ctx)`**. Nos testes, o `Contexto` é montado com um banco `:memory:` e um `NavegadorDeTeste`, que registra telas e mensagens em vez de abrir janelas.

O agendamento com pré-consulta roda numa transação do banco: se a pré-consulta for inválida, a consulta não fica salva.

### 5.2 Conceitos de POO aplicados

- **Herança:** `Paciente`, `Medico` e `Diretor` herdam de `Usuario`; os três repositórios de usuários herdam de `UsuarioRepository<T>`; os controllers de login herdam de `LoginController`.
- **Polimorfismo:** `Medico` sobrescreve `idadeMinima()` (18 anos); cada `LoginController` sobrescreve onde buscar o usuário e qual tela abrir.
- **Encapsulamento:** os atributos são protegidos e as validações (CPF, datas, senha, horários) ficam dentro das próprias classes.
- **Abstração:** `Usuario`, `LoginController` e `ConsultasPacienteController` são classes abstratas.
- **Generics:** `UsuarioRepository<T extends Usuario>` reaproveita o CRUD para todos os tipos de usuário.

### 5.3 Estrutura de pastas

```text
grupo2/
├── README.md
├── docs/
│   ├── UML/            ← casos de uso, diagramas de classes e de sequência
│   ├── relatorios/     ← relatórios individuais
│   ├── projeto/        ← documento inicial do projeto (PDF)
│   └── notas/          ← anotações de apoio da equipe
└── src/                ← projeto BlueJ (abrir esta pasta no BlueJ)
    ├── model/
    │   ├── entidades/                 ← Usuario, Paciente, Medico, Diretor, Consulta, DisponibilidadeMedico
    │   ├── persistencia/              ← Database e repositórios
    │   └── servico/                   ← AgendamentoService
    ├── controller/                    ← App (ponto de entrada), controllers e diálogos
    └── view/                          ← telas FXML
        ├── paginainicial.fxml         ← escolha do perfil
        ├── loginPACIENTE.fxml, loginMÉDICO.fxml, loginDIRETORIA.fxml
        ├── paginicial MÉDICO.fxml, pginicial DIRETORIA.fxml
        └── PACIENTE/                  ← telas do paciente (agendamento, consultas)
```

---

## Seção 6 - Como executar

### 6.1 Requisitos

- [BlueJ](https://www.bluej.org/) 5.x, que já inclui o JDK 21 e o JavaFX.
- Bibliotecas, adicionadas em **Ferramentas → Preferências → Bibliotecas** do BlueJ:
  - `ormlite-core-6.1.jar`
  - `ormlite-jdbc-6.1.jar`
  - `sqlite-jdbc-3.46.0.0.jar`
  - `slf4j-api-2.0.13.jar` (sem ela o driver do SQLite não carrega)

### 6.2 Passo a passo

1. Clonar o repositório e abrir a pasta `src` no BlueJ (**Projeto → Abrir projeto**).
2. Dar duplo clique no pacote `controller` para abri-lo. Na raiz só aparecem as pastas `controller` e `model`; o **Compilar** compila apenas as classes do pacote aberto, então na raiz ele não faz nada.
3. Na janela do pacote `controller`, clicar em **Compilar** (as classes de `model` usadas também são compiladas). Sempre recompile depois de atualizar o código; sem isso o BlueJ roda as classes antigas.
4. Clicar com o botão direito na classe `App` e escolher **Run JavaFX Application**.

Na primeira execução é criado o arquivo `hospital.db` (ignorado pelo Git) e um usuário da diretoria:

| Perfil | CPF | Senha |
|---|---|---|
| Diretoria | 111.444.777-35 | `admin` |

Troque essa senha fora do ambiente de testes.

### 6.3 Roteiro rápido de teste

1. Entrar como **Diretoria** e cadastrar um médico em **Cadastro geral**.
2. Entrar como esse **Médico** e cadastrar horários em **Meus horários**.
3. Entrar como **Paciente**, clicar em **Criar conta**, agendar uma consulta e preencher o pré-formulário.
4. Entrar de novo como **Médico**, abrir a consulta em **Consultar agenda** e registrar o pós-consulta.

O CPF precisa ser válido (com os dígitos verificadores corretos). Para testes, use um gerador de CPF.

---

## Seção 7 - Testes

São 276 testes automatizados com **JUnit 5**, nos arquivos `*Test.java`, que ficam no mesmo pacote da classe testada. Os testes com `FALHA` ou `BUG` no nome documentam defeitos conhecidos do backend e falham de propósito até serem corrigidos. Eles usam um banco SQLite em memória, separado do `hospital.db`.

| Arquivo | O que testa |
|---|---|
| `PacienteTest`, `MedicoTest` | Validações de nome, CPF, datas, CRM e UF |
| `ConsultaTest`, `DisponibilidadeMedicoTest` | Regras das entidades de consulta e agenda |
| `PacienteRepositoryTest`, `ConsultaRepositoryTest`, `DisponibilidadeRepositoryTest`, `DatabaseTest` | Persistência no banco |
| `AgendamentoServiceTest` | Horários livres, agendamento, conflitos, cancelamento, pré e pós-consulta |

No BlueJ, clique com o botão direito numa classe de teste e escolha **Test All**, ou use **Ferramentas → Testes → Executar testes**.

---

## Seção 8 - Situação atual e próximos passos

**Implementado:** login por perfil, autocadastro de paciente, cadastro de médicos e pacientes pela diretoria, agenda de horários do médico, agendamento pelo paciente e pela diretoria, pré-consulta obrigatória, agenda semanal do médico, pós-consulta com histórico do paciente e cancelamento de consultas.

**Próximos passos:**
- Bloqueio de dias específicos na agenda do médico (folgas e feriados).
- Visão geral de agendamentos e edição/exclusão de cadastros pela diretoria.
- Edição dos dados do médico.
- Troca de senha pelo próprio usuário.
