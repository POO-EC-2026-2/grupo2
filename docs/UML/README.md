# Modelagem UML — Sistema Prosaude

Esta pasta concentra toda a documentação UML do sistema hospitalar **Prosaude** (agendamento de consultas e gestão de agendas médicas), elaborada em **PlantUML** conforme o padrão da disciplina.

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
| **2. Diagramas de Sequência** | [sequencia/README.md](sequencia/README.md) | Fluxos temporais de autenticação/cadastro, disponibilidade médica, consulta de horários/agendamento, cancelamento, pré-atendimento/anotações e cadastro geral da diretoria. |
| **3. Diagramas de Classes** | [classes/README.md](classes/README.md) | Modelo conceitual de **Análise** (incluindo módulos planejados) e modelo de **Implementação** fiel às 10 classes Java atuais (`src/` e `Model/`). |

---

## Alinhamento entre Modelagem e Código

- **Implementado no código Java (`src/` e `Model/`):**
  - **Entidades:** `Usuario` (abstrata), `Paciente`, `Medico`, `DisponibilidadeMedico`, `Consulta`.
  - **Persistência (ORMLite + SQLite):** `Database`, `PacienteRepository`, `DisponibilidadeRepository`, `ConsultaRepository`.
  - **Regras de Negócio:** `AgendamentoService`.
- **Mapeado a partir das telas JavaFX (`frontend-2`) e planejamento (`PR #5`):**
  - Fluxo de autenticação por perfil (`UC01`), `PreAtendimento` e `AnotacaoConsulta` vinculados à `Consulta`, e cadastro geral da `Diretoria` (`MedicoRepository` e interface administrativa).

---

## Pilares de POO Evidenciados

- **Abstração e Herança:** `Usuario` define a base comum para `Paciente` e `Medico` (e `Diretoria` no modelo de análise).
- **Encapsulamento:** regras de validação de horário, duração e período encapsuladas em `DisponibilidadeMedico`, e controle de estado (`AGENDADA` / `CANCELADA`) em `Consulta`.
- **Separação de Camadas:** `AgendamentoService` isola regras de negócio dos repositórios (`*Repository`) e da conexão SQLite (`Database`).
