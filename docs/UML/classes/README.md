# Diagramas de Classes — Sistema Prosaude

Seguindo o padrão da disciplina (`modelagem-orm`), esta pasta apresenta a modelagem estrutural em dois níveis complementares:

1. **Diagrama de Classes de Análise:** visão conceitual do domínio completo (incluindo classes planejadas presentes nas telas `frontend-2` e no `PR #5`).
2. **Diagrama de Classes de Implementação:** retrato fiel do código Java existente hoje em `src/` e `Model/`, com visibilidade, tipos exatos, construtores, métodos e dependências entre camadas.

---

## 1. Diagrama de Classes de Análise

Representa as entidades conceituais, herança (`Usuario` → `Paciente`, `Medico`, `Diretoria`), associações com multiplicidades e composições da `Consulta` (`PreAtendimento` e `AnotacaoConsulta`).

![Diagrama de Classes de Análise](classes-analise.png)

Código-fonte PlantUML: [classes-analise.puml](classes-analise.puml)

---

## 2. Diagrama de Classes de Implementação

Representa exatamente as **10 classes Java** atualmente implementadas no repositório, organizadas nos pacotes lógicos previstos para o MVC (`Model.Entities`, `Model.Persistence`, `Model.Repositories` e `Service`).

![Diagrama de Classes de Implementação](classes-implementacao.png)

Código-fonte PlantUML: [classes-implementacao.puml](classes-implementacao.puml)

### Observações Técnicas de Coerência com o Código
- **Herança (`Usuario`):** `Paciente` e `Medico` estendem a classe abstrata `Usuario`.
- **Ligação por ID no código atual:** `DisponibilidadeMedico` e `Consulta` armazenam `medicoId: int` e `pacienteId: int` em vez de referências diretas de objeto.
- **Camada de Serviço e Repositórios:** `AgendamentoService` centraliza as regras de negócio e compõe `DisponibilidadeRepository` e `ConsultaRepository`, que dependem de `Database` (SQLite via ORMLite).
- **Pontos de evolução identificados na arquitetura:**
  - `Usuario` utiliza atualmente o campo `idade` como `@DatabaseField(generatedId = true)`.
  - `Medico` ainda não possui `@DatabaseTable` nem `MedicoRepository`.
  - `Consulta`, `DisponibilidadeMedico`, `ConsultaRepository`, `DisponibilidadeRepository` e `AgendamentoService` ainda residem apenas em `src/` (aguardando migração completa para `Model/` e `Service/`).
  - Em `Model/Repositories/PacienteRepository.java`, o import `Model.Persistencia.Database` precisa ser ajustado para `Model.Persistence.Database`.
