# Relatório Final - Carlos Eduardo Soares de Oliveira

**Projeto:** Prosaúde - Sistema Hospitalar para Agendamento de Consultas

**Cargo:** Líder

**GitHub:** [carloseduardo-22](https://github.com/carloseduardo-22)

---

## 1. Atribuição de cargo e tarefas

### 1.1 Tarefas atribuídas

As tarefas estão registradas como issues no milestone **Etapas 1 e 2** e acompanhadas no quadro kanban [Prosaúde](https://github.com/users/carloseduardo-22/projects/1).

| Issue | Tarefa | Pull requests | Status |
|---|---|---|---|
| #29 | Planejamento, escopo e README | #5, #14 | Concluída |
| #30 | Estrutura de pastas, pacotes e versionamento | #8, #9, #18 | Concluída |
| #36 | Integração das telas com o backend | #12, #21 | Concluída |
| #37 | Revisão final e correções | #27, #28 | Concluída |
| #38 | Relatórios individuais (tarefa de toda a equipe) | #11 | Concluída |

### 1.2 Responsabilidades do cargo

- Planejamento geral do projeto e definição do escopo.
- Organização das tarefas, prazos e entregas da equipe.
- Revisão e aceitação das pull requests dos integrantes.
- Documentação do projeto e preparação da entrega.

### 1.3 O que foi exercido na prática

- Definição do escopo, com a retirada do controle de salas e leitos para concentrar o esforço no agendamento de consultas.
- Organização das sprints e condução das reuniões da equipe.
- Revisão e merge das pull requests dos demais integrantes, com resolução de conflitos entre as branches de frontend e backend.
- Registro das tarefas como issues, com responsável, milestone e quadro kanban.
- Suporte técnico aos integrantes, principalmente na configuração do BlueJ, das bibliotecas (ORMLite e SQLite) e do Git.

---

## 2. Contribuição de acordo com a atribuição

### 2.1 Resumo

Na branch `main` constam 45 commits de autoria própria (sem contar merges), com cerca de 7.400 linhas adicionadas e 2.400 removidas, além de 22 merges de pull requests da equipe.

### 2.2 Planejamento e documentação

- README com introdução, plano, requisitos funcionais e não funcionais, divisão de tarefas, modelagem, arquitetura, instruções de execução e testes.
- Tabela de tarefas na Seção 3 do README, ligada às issues e às pull requests.

### 2.3 Arquitetura e código

- **Integração das telas com o backend:** ligação de todos os controllers JavaFX aos repositórios e ao `AgendamentoService`, com o fluxo completo de agendamento, pré-consulta e pós-consulta.
- **Organização em camadas:** separação do código nos pacotes `model` (entidades, persistência e serviço) e `controller`, no padrão MVC.
- **Remoção do estado global:** criação das classes `Contexto`, `Sessao`, `Navegador` e `ControladorBase`. Cada controller passou a receber suas dependências pelo construtor, o que permitiu testá-los com banco em memória.
- **Agendamento em transação:** a consulta e a pré-consulta são gravadas juntas; se a pré-consulta for inválida, nada fica salvo.

### 2.4 Revisão e qualidade

- Integração das telas finais do frontend com a `main`, resolvendo o conflito com as validações do backend.
- Correção de bugs de tela: texto sobreposto na escolha de horário, campos de data cortados, botões fora do painel e foco do teclado preso em elementos decorativos.
- Correção de bugs de persistência: alterações gravadas duas vezes, falhas do banco exibidas como sucesso e cancelamento de consultas já atendidas.
- Limpeza da suíte de testes: remoção de 39 testes obsoletos, duplicados ou com expectativas incorretas. Dos 276 testes restantes, 238 passam e 38 documentam defeitos conhecidos.

### 2.5 Commits mais relevantes

| # | Commit | Descrição |
|---|---|---|
| 1 | [f284a59](https://github.com/POO-EC-2026-2/grupo2/commit/f284a59bc4685d24dc77c3452ef1854fc3244c16) | Liga as telas JavaFX ao backend, com agendamento, pré e pós-consulta (54 arquivos, +2.872 linhas) |
| 2 | [79c8f3e](https://github.com/POO-EC-2026-2/grupo2/commit/79c8f3ebebd08920b0f9bd3930266191aa36e3e9) | Remove o estado global e grava o agendamento com pré-consulta em transação (48 arquivos) |
| 3 | [4fc38b7](https://github.com/POO-EC-2026-2/grupo2/commit/4fc38b7279787386f618ff86144900e2d7a8c417) | Organiza o código nos pacotes `model` e `controller` (87 arquivos) |
| 4 | [428ae9c](https://github.com/POO-EC-2026-2/grupo2/commit/428ae9cfc9b211d3eaf10fcdb4e34759b08c9096) | Documenta no README a UML, a arquitetura, a execução e os testes (+323 linhas) |
| 5 | [06858d3](https://github.com/POO-EC-2026-2/grupo2/commit/06858d30217824a3045e34cc44d064f53977e019) | Integra as telas finais e corrige layout, agendamento e persistência |
| 6 | [e459450](https://github.com/POO-EC-2026-2/grupo2/commit/e459450d895ee14d5c98f60092949760e54c1acd) | Remove testes obsoletos, duplicados e com expectativas incorretas |

---

## 3. Conclusões

O cargo de Líder envolveu tanto a coordenação da equipe quanto a participação direta no código. Na parte de gestão, o trabalho consistiu em definir o escopo, organizar as tarefas e integrar as entregas de cada integrante. A decisão de retirar o controle de salas e leitos permitiu concentrar o esforço nas funcionalidades principais de agendamento.

Na parte técnica, a integração das telas com o backend e a reorganização da arquitetura foram as contribuições de maior impacto. A remoção do estado global tornou o código testável e mais fácil de manter. A revisão final corrigiu defeitos visíveis ao usuário e deixou a suíte de testes refletindo apenas problemas reais.

Entre as dificuldades, destacam-se os conflitos entre branches desenvolvidas em paralelo e a configuração do ambiente no BlueJ. Como aprendizado, fica a importância de registrar as tarefas desde o início, integrar o trabalho com frequência e manter testes alinhados ao código atual.
