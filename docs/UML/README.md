# Modelagem UML — Sistema Prosaude

Esta pasta concentra toda a documentação UML do sistema hospitalar **Prosaude** (agendamento de consultas, gestão de agendas médicas e cadastro geral), elaborada em **PlantUML** conforme o padrão da disciplina e alinhada à arquitetura atual em pacotes (`model.entidades`, `model.persistencia`, `model.servico` e `controller`).

---

## Estrutura da Documentação UML

```text
docs/UML/
├── README.md                              ← Este índice geral
├── casos-de-uso/                          ← Atores, Diagrama de Casos de Uso e Descrições Textuais (UC01–UC13)
│   ├── README.md
│   ├── casos-de-uso.puml
│   └── casos-de-uso.png
├── sequencia/                             ← Diagramas de Sequência dos fluxos principais
│   ├── README.md
│   ├── seq-autenticacao-cadastro.puml / .png
│   ├── seq-disponibilidade.puml / .png
│   ├── seq-agendamento.puml / .png
│   ├── seq-cancelamento.puml / .png
│   ├── seq-pre-atendimento-anotacoes.puml / .png
│   └── seq-diretoria-cadastros.puml / .png
└── classes/                               ← Diagramas de Classes (Análise e Implementação)
    ├── README.md
    ├── classes-analise.puml / .png
    └── classes-implementacao.puml / .png
```

---

## Navegação Rápida

| Categoria | Documento Principal | O que Contempla |
| :--- | :--- | :--- |
| **1. Casos de Uso** | [casos-de-uso/README.md](casos-de-uso/README.md) | Atores (`Paciente`, `Medico`, `Diretoria`), diagrama completo e descrições textuais de `UC01` a `UC13` (incluindo troca de senha). |
| **2. Diagramas de Sequência** | [sequencia/README.md](sequencia/README.md) | Fluxos temporais de autenticação/cadastro/troca de senha, disponibilidade médica, consulta de horários/agendamento, cancelamento, pré/pós-consulta em transação e cadastro geral/agendamento pela diretoria. |
| **3. Diagramas de Classes** | [classes/README.md](classes/README.md) | Modelo conceitual de **Análise** e modelo de **Implementação** completo refletindo os pacotes `model` e `controller`. |

---

## Pilares de POO Evidenciados

- **Abstração, Herança e Polimorfismo:** `Usuario` (com `idadeMinima()` sobrescrito em `Medico` e `Diretor`), `UsuarioRepository<T extends Usuario>` (`MedicoRepository` sobrescrevendo `create`/`update` para unicidade de CRM+UF) e hierarquias de controllers (`ControladorBase`, `LoginController`, `DadosPacienteController`, `ConsultasPacienteController`, `ConsultaAgendadaController`).
- **Encapsulamento:** validações de CPF, idade, sexo, senha (SHA-256 e `alterarSenha`), cargo, enfermidade/datas, horários e regras de pré/pós-consulta protegidas dentro das entidades e repositórios.
- **Injeção de Dependências e Desacoplamento (`MVC + Repository + Service`):** `App` instancia `Contexto` (`Sessao`, `Navegador`, `AgendamentoService` com transações ORMLite via `TransactionManager`, e repositórios SQLite sobre `Database`) e injeta nos controladores JavaFX sem estado global estático.
