# Relatório Individual — Etapa 1

**Disciplina:** Programação Orientada a Objetos (POO)  
**Projeto:** Prosaude — Sistema Hospitalar (Grupo 2)  
**Integrante:** Saymon  
**Responsabilidade:** Documentação e Modelagem UML  
**Branch de Trabalho:** `saymon-uml`

---

## 1. Resumo do que foi feito

Nesta etapa do projeto **Prosaude**, fiquei responsável pela documentação inicial do trabalho e pela criação de toda a **modelagem UML** do sistema na pasta `docs/UML/`, utilizando **PlantUML** (`.puml` e `.png`) e documentação em Markdown.

Para não atrapalhar o trabalho do restante do grupo no código e nas telas, fiz tudo na branch separada `saymon-uml`. Depois que o back-end e as telas JavaFX foram integrados na `main` (`PR #11`), revisei toda a UML comparando com o código Java real para corrigir diferenças e deixar os diagramas completos.

---

## 2. Entregas Realizadas

### 2.1 Documentação Inicial (`docs/projeto/`)
* Organizei o material inicial do projeto no arquivo `projeto_poo_conteudo_organizado-inicial.pdf`.
* Criei o primeiro rascunho da hierarquia de usuários (`diagrama-classes-usuario.md`), que depois evoluiu para a estrutura final em `docs/UML/`.

### 2.2 Casos de Uso (`docs/UML/casos-de-uso/`)
* **Arquivos:** `casos-de-uso.puml`, `casos-de-uso.png` e `README.md`.
* Mapeei os **3 atores do sistema** (`Paciente`, `Medico` e `Diretoria`) e os **12 casos de uso (`UC01` a `UC12`)**, explicando cada funcionalidade (fluxo normal, alternativas e onde está implementada no código):
  * `UC01` — Autenticar no Sistema (login e criação de conta de paciente)
  * `UC02` — Gerenciar Dados Cadastrais
  * `UC03` — Consultar Horários Disponíveis
  * `UC04` — Agendar Consulta (Paciente e Diretoria)
  * `UC05` — Preencher Pré-Atendimento
  * `UC06` — Visualizar Consultas
  * `UC07` — Cancelar Consulta (Paciente e Médico)
  * `UC08` — Gerenciar Disponibilidade
  * `UC09` — Consultar Agenda e Pacientes
  * `UC10` — Registrar Anotações da Consulta (pós-consulta)
  * `UC11` e `UC12` — Cadastrar e Listar Médicos / Pacientes

### 2.3 Diagramas de Sequência (`docs/UML/sequencia/`)
* **Arquivos:** `README.md` e **6 diagramas** (`.puml` e `.png`) mostrando o passo a passo entre usuário, telas/controllers, regras de agendamento e banco SQLite:
  * `seq-autenticacao-cadastro`: login por CPF e senha (SHA-256), criação de conta de paciente e atualização de dados cadastrais.
  * `seq-disponibilidade`: cadastro de horários livres do médico com validação contra sobreposição.
  * `seq-agendamento`: listagem de horários livres e marcação da consulta com verificação de conflito de horário do médico e do paciente.
  * `seq-cancelamento`: cancelamento de consulta e liberação do horário.
  * `seq-pre-atendimento-anotacoes`: preenchimento e edição do formulário de pré-consulta pelo paciente e registro de anotações/diagnóstico/prescrição pelo médico.
  * `seq-diretoria-cadastros`: cadastro geral de médicos e pacientes e agendamento de consulta feito pela diretoria.

### 2.4 Diagramas de Classes (`docs/UML/classes/`)
* **Arquivos:** `README.md`, `classes-analise.puml/.png` e `classes-implementacao.puml/.png`.
* **Diagrama de Análise:** visão conceitual das classes do sistema (`Usuario`, `Paciente`, `Medico`, `Diretor`, `DisponibilidadeMedico` e `Consulta`) e suas ligações.
* **Diagrama de Implementação:** representação fiel das classes em `src/`, separadas por camada:
  * **View / Controllers (JavaFX):** `App`, telas iniciais, login (`LoginController` e subclasses), fluxos de paciente (`DadosPacienteController`, `SelecionarMedicoController`, `ConcluirAgendamentoController`, `ConsultaAgendadaController`, `VerificarConsultaController`, `ConsultasPacienteController` e subclasses), `MedicoHomeController`, `DiretoriaHomeController`, `EmConstrucaoController` e diálogos (`CadastroDialog`, `PreConsultaDialog`).
  * **Service:** `AgendamentoService`.
  * **Entidades:** `Usuario`, `Paciente`, `Medico`, `Diretor`, `DisponibilidadeMedico` e `Consulta`.
  * **Persistência e Repositórios:** `Database`, `UsuarioRepository<T>` e os repositórios específicos de cada entidade.

### 2.5 Índice Geral (`docs/UML/README.md`)
* Criação de um índice central explicando a organização das pastas e facilitando o acesso a todos os diagramas e documentos.

---

## 3. Conferência com o Código

* Todos os diagramas foram escritos em **PlantUML** seguindo os dois níveis pedidos na disciplina (**Análise** e **Implementação**) e exportados para `.png`.
* Após a integração das telas JavaFX com o back-end (`PR #11`), conferi cada diagrama com os arquivos de `src/` e `src/view/` para corrigir nomes de métodos, parâmetros, associações (como o agendamento pela diretoria e a edição da pré-consulta) e incluir todos os controllers adicionados.

---

## 4. Commits Realizados (`saymon-uml`)

* **`23cbe2f`** — `documentação inicial e teste de comit` (adição do arquivo `projeto_poo_conteudo_organizado-inicial.pdf`)
* **`162d714`** — `uml das classes de usuario` (esboço inicial em `diagrama-classes-usuario.md`)
* **`9278d52`** — `adiçã ode casos de uso dos 3 atores principais, paciente, medico e diretoria` (Casos de Uso `UC01`–`UC12`)
* **`c40d9d2`** — `diagramas de sequencia das ações principais disponiveis para cada usuario` (5 diagramas iniciais de sequência)
* **`fb83934`** — `adição dos diagramas de classes do projeto e de sequencia que faltaram no comit anterior` (Diagramas de Classes de Análise/Implementação + sequência de autenticação/cadastro)
* **`1af7027`** — `adição de indice do uml` (`docs/UML/README.md`)
* **`b75377b`** — `alinhamento, correção e detalhamento de toda uml` (revisão e atualização completa da UML para bater com o código do `PR #11`)

---

## 5. Resultado

Toda a modelagem UML e a documentação em `docs/UML/` foram finalizadas, revisadas diretamente com base no código e nas telas do projeto e organizadas na branch `saymon-uml` para integração na `main`.
