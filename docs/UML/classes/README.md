# Diagramas de Classes — Sistema Prosaude

Seguindo o padrão da disciplina (`modelagem-orm`), esta pasta apresenta a modelagem estrutural em dois níveis complementares, alinhados aos pacotes reais do projeto (`model.entidades`, `model.persistencia`, `model.servico` e `controller`):

1. **Diagrama de Classes de Análise:** visão conceitual do domínio (`Usuario`, `Paciente` com enfermidade/admissão/retorno, `Medico`, `Diretor` com cargo, `DisponibilidadeMedico` e `Consulta` com pré e pós-consulta) e seus relacionamentos.
2. **Diagrama de Classes de Implementação:** retrato fiel do código Java em `src/`, refletindo a arquitetura em pacotes, a injeção de `Contexto`/`Navegador` e todas as camadas do sistema.

---

## 1. Diagrama de Classes de Análise

![Diagrama de Classes de Análise](classes-analise.png)

Código-fonte PlantUML: [classes-analise.puml](classes-analise.puml)

---

## 2. Diagrama de Classes de Implementação

![Diagrama de Classes de Implementação](classes-implementacao.png)

Código-fonte PlantUML: [classes-implementacao.puml](classes-implementacao.puml)

### Conceitos de POO e Arquitetura Evidenciados
- **Herança e Polimorfismo (`Usuario`):** `Paciente`, `Medico` e `Diretor` herdam validações de nome, CPF (`normalizarCPF`), data de nascimento, sexo (`Masculino`/`Feminino`/`Outro`) e senha com SHA-256 (`alterarSenha`, `verificarSenha`); tanto `Medico` quanto `Diretor` sobrescrevem `idadeMinima()` retornando `18`.
- **Repositório Genérico e Especialização (`UsuarioRepository<T extends Usuario>`):** permite que `PacienteRepository`, `MedicoRepository` e `DiretorRepository` herdem o CRUD ORMLite/SQLite garantindo CPF único no `create` e no `update`; `MedicoRepository` estende a validação com `loadFromCrm`, bloqueando CRM+UF duplicados.
- **Injeção de Dependências e Desacoplamento (`Contexto`, `Sessao`, `Navegador`, `ControladorBase`):** elimina o estado global estático de `App`, permitindo que os controladores JavaFX recebam `Contexto` via construtor (`FXMLLoader.setControllerFactory`) e facilitando testes unitários com `NavegadorDeTeste`.
- **Template Method e Herança nos Controllers (`LoginController`, `DadosPacienteController`, `ConsultasPacienteController`, `ConsultaAgendadaController`):** `LoginController` centraliza autenticação (`entrar()`, `criarConta()`) para os 3 perfis; `DadosPacienteController` compartilha os dados do paciente; `ConsultasPacienteController` estrutura as listagens filtradas; `ConsultaAgendadaController` serve de base para `VerificarConsultaController`.
- **Encapsulamento e Transações (`Consulta`, `AgendamentoService`):** `Consulta` valida pré-consulta (`registrarPreConsulta`) e pós-consulta (`registrarPosConsulta`), enquanto `AgendamentoService` orquestra disponibilidade, conflitos e execução atômica de `agendarComPreConsulta` via `TransactionManager.callInTransaction`.
- **Utilitários e Telas Auxiliares:** `Formato`, `PaginaInicialController`, `CadastroDialog`, `PreConsultaDialog` e `EmConstrucaoController` (placeholder das telas de leitos e fila de espera sem back-end).
- **Ligação por ID no Banco:** `DisponibilidadeMedico` e `Consulta` mantêm `medicoId: int` e `pacienteId: int` para relacionamento no SQLite.
