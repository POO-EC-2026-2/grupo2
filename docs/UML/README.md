# Modelagem UML — Sistema Prosaude

Esta pasta concentra toda a documentação UML do sistema hospitalar **Prosaude** (agendamento de consultas, gestão de agendas médicas e cadastro geral), elaborada em **PlantUML** conforme o padrão da disciplina e alinhada à integração completa do sistema (`PR #11`).

---

## Estrutura da Documentação UML

```text
docs/UML/
├── README.md                              ← Este índice geral
├── casos-de-uso/                          ← Atores, Diagrama de Casos de Uso e Descrições Textuais (UC01–UC12)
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
| **1. Casos de Uso** | [casos-de-uso/README.md](casos-de-uso/README.md) | Atores (`Paciente`, `Medico`, `Diretoria`), diagrama completo e descrições textuais de `UC01` a `UC12`. |
| **2. Diagramas de Sequência** | [sequencia/README.md](sequencia/README.md) | Fluxos temporais de autenticação/cadastro, disponibilidade médica, consulta de horários/agendamento, cancelamento, pré/pós-consulta e cadastro geral/agendamento pela diretoria. |
| **3. Diagramas de Classes** | [classes/README.md](classes/README.md) | Modelo conceitual de **Análise** e modelo de **Implementação** completo em 4 camadas (`Entidades`, `Persistência & Repositórios`, `Service` e `View / Controllers`). |

---

## Pilares de POO Evidenciados

- **Abstração, Herança e Polimorfismo:** `Usuario` (com `idadeMinima()` sobrescrito em `Medico`), `UsuarioRepository<T extends Usuario>` e `LoginController` (especializado por perfil).
- **Encapsulamento:** validações de CPF, idade, senha (SHA-256), horários e regras de pré/pós-consulta protegidas dentro das próprias classes de domínio.
- **Arquitetura em Camadas (MVC + Repository + Service):** `App` e os Controllers JavaFX acionam `AgendamentoService` e os repositórios ORMLite/SQLite (`Database`).
