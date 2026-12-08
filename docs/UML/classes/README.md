# Diagramas de Classes — Sistema Prosaude

Seguindo o padrão da disciplina (`modelagem-orm`), esta pasta apresenta a modelagem estrutural em dois níveis complementares, atualizados conforme a integração completa do sistema (`PR #11`):

1. **Diagrama de Classes de Análise:** visão conceitual do domínio (`Usuario`, `Paciente`, `Medico`, `Diretor`, `DisponibilidadeMedico`, `Consulta` com pré e pós-consulta) e seus relacionamentos.
2. **Diagrama de Classes de Implementação:** retrato fiel do código Java em `src/`, organizado nas camadas de **Entidades**, **Persistência & Repositórios**, **Service** e **View / Controllers (JavaFX)**.

---

## 1. Diagrama de Classes de Análise

![Diagrama de Classes de Análise](classes-analise.png)

Código-fonte PlantUML: [classes-analise.puml](classes-analise.puml)

---

## 2. Diagrama de Classes de Implementação

![Diagrama de Classes de Implementação](classes-implementacao.png)

Código-fonte PlantUML: [classes-implementacao.puml](classes-implementacao.puml)

### Conceitos de POO e Arquitetura Evidenciados
- **Herança e Polimorfismo (`Usuario`):** `Paciente`, `Medico` e `Diretor` herdam validações de nome, CPF (`normalizarCPF`), data de nascimento e senha (SHA-256) de `Usuario`; `Medico` sobrescreve `idadeMinima()` retornando `18`.
- **Repositório Genérico (`UsuarioRepository<T extends Usuario>`):** elimina duplicação de código permitindo que `PacienteRepository`, `MedicoRepository` e `DiretorRepository` herdem todo o CRUD ORMLite/SQLite (`create`, `update`, `delete`, `loadFromId`, `loadByCPF`, `loadAll`, `count`).
- **Template Method e Herança nos Controllers (`LoginController`, `DadosPacienteController`, `ConsultasPacienteController`, `ConsultaAgendadaController`):** `LoginController` centraliza o fluxo de autenticação (`entrar()`, `criarConta()`) para os 3 perfis; `DadosPacienteController` compartilha o quadro de dados cadastrais com `SelecionarMedicoController` e `ConcluirAgendamentoController`; `ConsultasPacienteController` estrutura as listagens filtradas por `ConsultasAgendadasController` e `ConsultasAntigasController`; `ConsultaAgendadaController` serve de base para `VerificarConsultaController`.
- **Encapsulamento de Regras de Negócio:** `Consulta` valida pré-consulta (`registrarPreConsulta`) e pós-consulta (`registrarPosConsulta`), enquanto `AgendamentoService` orquestra disponibilidade, conflitos de horário e persistência.
- **Telas Auxiliares e de Transição:** `PaginaInicialController`, `CadastroDialog`, `PreConsultaDialog` e `EmConstrucaoController` (placeholder das telas de leitos e fila de espera sem backend).
- **Ligação por ID no Banco:** `DisponibilidadeMedico` e `Consulta` mantêm `medicoId: int` e `pacienteId: int` para relacionamento no SQLite.
