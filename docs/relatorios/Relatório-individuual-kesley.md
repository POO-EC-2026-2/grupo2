# Relatório Individual de Produção — Etapa 1

**Disciplina:** Programação Orientada a Objetos (POO)  
**Projeto:** Pro Saúde — Sistema de Gestão e Assistência Hospitalar (SUS) (Grupo 2)  
**Integrante:**   Kesley Gabriel Ferreira Melo.
**Função no Projeto:** Garantia de Qualidade (QA) e Testes Automatizados  
**Repositório / Branch de Trabalho:** `kesleygabriel-ops/grupo2` — branch `test/testes-qa`



---

## 1\. Resumo da Produção Individual

Nesta primeira etapa do projeto **Pro Saúde**, atuei na frente de **Qualidade de Software (QA)**, sendo responsável pelo planejamento, escrita e validação dos testes unitários e de integração das classes de domínio, persistência e regras de negócio do sistema hospitalar.

## Para manter o fluxo de trabalho organizado e não gerar conflitos no código principal enquanto a equipe finalizava outras demandas acadêmicas, desenvolvi e validei toda a suíte de testes de forma isolada em um *fork* próprio, utilizando a *branch* dedicada `test/testes-qa`. A integração definitiva (*merge*) desses testes ao repositório principal já ocorreu, mas ainda falta o back-end resolver os bugs que foram identificados.

## 2\. Artefatos e Códigos Produzidos

Foram desenvolvidas, compiladas e executadas **9 classes de teste em Java** (validadas no ambiente BlueJ com integração ao banco de dados SQLite `hospital.db`), cobrindo desde a estrutura básica das classes até a persistência e regras críticas de agendamento:

### 2.1 Testes de Entidades e Modelos (Regras de Domínio)

* **`PacienteTest.java`**

  * **O que foi testado:** Instanciação de pacientes, herança dos atributos da classe base `Usuario` (`id`, `nome`, `cpf`, `senha`), encapsulamento via *getters* e *setters*, e armazenamento do Cartão do SUS e telefone.
  * **Implicação no sistema:** Garante que o cadastro do cidadão mantenha os dados obrigatórios íntegros em memória, impedindo falhas de identificação no atendimento do SUS.
* **`MedicoTest.java`**

  * **O que foi testado:** Criação de instâncias de `Medico`, herança de `Usuario`, validação do registro profissional (CRM) e vínculo com a especialidade médica.
  * **Implicação no sistema:** Assegura que apenas profissionais devidamente estruturados com CRM e especialidade possam ser associados a agendas e consultas médicas.
* **`ConsultaTest.java`**

  * **O que foi testado:** Construção de objetos `Consulta`, associação correta entre `pacienteId` e `medicoId`, formatação de data/hora e transição dos estados da consulta (ex.: agendada, cancelada, concluída).
  * **Implicação no sistema:** Evita consultas órfãs (sem médico ou paciente vinculado) e garante que o ciclo de vida de cada atendimento seja rastreado com precisão.
* **`DisponibilidadeMedicoTest.java`**

  * **O que foi testado:** Criação de faixas de horário livre para médicos, verificação booleana de disponibilidade (`isDisponivel`) e alternância de estado entre livre e ocupado.
  * **Implicação no sistema:** Controla com exatidão quais horários podem ser exibidos ao paciente, bloqueando imediatamente slots já preenchidos.

### 2.2 Testes de Banco de Dados e Repositórios (Persistência SQLite)

* **`DatabaseTest.java`**

  * **O que foi testado:** Estabelecimento e encerramento de conexão JDBC com o arquivo `hospital.db` e execução dos comandos DDL para criação automática das tabelas.
  * **Implicação no sistema:** Garante que a infraestrutura de banco de dados inicialize sem erros em qualquer máquina, evitando falhas críticas de conexão na abertura do sistema.
* **`PacienteRepositoryTest.java`**

  * **O que foi testado:** Operações de persistência SQL (`INSERT`, `SELECT` e `UPDATE`) para gravação e recuperação de pacientes no banco `hospital.db`.
  * **Implicação no sistema:** Assegura que os dados cadastrados pelos pacientes sejam salvos permanentemente e recuperados sem perda ou corrupção de informação.
* **`ConsultaRepositoryTest.java`**

  * **O que foi testado:** Persistência de novas consultas agendadas, listagem por paciente ou médico e atualização de status diretamente nas tabelas relacionais.
  * **Implicação no sistema:** Garante a confiabilidade do histórico médico e da agenda ativa, assegurando que consultas marcadas ou canceladas reflitam imediatamente no banco.
* **`DisponibilidadeRepositoryTest.java`**

  * **O que foi testado:** Gravação de horários ofertados pelos médicos, busca por disponibilidade e atualização persistente do status de ocupação no SQLite.
  * **Implicação no sistema:** Sincroniza a agenda médica com o banco de dados, impedindo que um horário já reservado volte a aparecer como disponível após reiniciar o sistema.

### 2.3 Testes de Regras de Negócio (Integração)

* **`AgendamentoServiceTest.java`**

  * **O que foi testado:** Fluxo completo de ponta a ponta de agendamento e cancelamento de consultas, integrando validação de disponibilidade, bloqueio de horários duplicados ou inexistentes e liberação automática da vaga após cancelamento.
  * **Implicação no sistema:** Protege a regra de negócio central do **Pro Saúde** contra conflitos de horário (*overbooking*), garantindo consistência total entre a consulta marcada e a agenda do médico.

\---



## 3\. Detalhamento Técnico dos Testes, Ferramentas e Impacto no Sistema

Para assegurar a confiabilidade, integridade dos dados e estabilidade das regras de negócio do **Pro Saúde**, a suíte de testes automatizados foi estruturada em três níveis de validação (Unitário, Persistência e Integração), cobrindo tanto o **fluxo feliz** (operações válidas) quanto **cenários de exceção e borda** (entradas inválidas e conflitos de agenda).

### 3.1 Detalhamento dos Testes Realizados e Suas Implicações

* **Validação de Domínio e Herança (`PacienteTest`, `MedicoTest`, `ConsultaTest`, `DisponibilidadeMedicoTest`):**

  * **O que foi testado:** Instanciação correta de objetos, herança de atributos da superclasse `Usuario` (`id`, `nome`, `cpf`, `senha`), validação de campos específicos (`cartaoSus`, `telefone`, `crm`, `especialidade`) e transições de estado de disponibilidade e status da consulta.
  * **Implicação no sistema:** Garante que nenhuma entidade seja criada em estado inconsistente na memória e assegura o cumprimento dos princípios de encapsulamento e herança da Programação Orientada a Objetos antes mesmo de os dados chegarem ao banco.
* **Validação de Infraestrutura e Persistência SQLite (`DatabaseTest`, `PacienteRepositoryTest`, `ConsultaRepositoryTest`, `DisponibilidadeRepositoryTest`):**

  * **O que foi testado:** Abertura e fechamento seguro de conexões com o banco `hospital.db`, criação automática do esquema de tabelas, inserção (`INSERT`), consulta (`SELECT`) e atualização (`UPDATE`) de registros nos repositórios.
  * **Implicação no sistema:** Previne falhas de perda de dados, erros de sintaxe SQL e corrupção de registros no banco local, garantindo que cadastros de pacientes, médicos e consultas permaneçam íntegros entre diferentes execuções do programa.
* **Validação de Regras de Negócio e Concorrência de Agenda (`AgendamentoServiceTest`):**

  * **O que foi testado:** Fluxo completo de marcação e cancelamento de consultas médicas, verificação prévia de disponibilidade do profissional, tentativa de agendamento em horários já ocupados ou inexistentes e liberação automática de horário após cancelamento.
  * **Implicação no sistema:** Impede o **agendamento duplicado (*overbooking*)** de um mesmo médico no mesmo horário e garante a consistência transacional entre a tabela de consultas e a agenda de disponibilidade, evitando conflitos críticos no atendimento hospitalar do SUS.

### 3.2 Ferramentas e Boas Práticas de Engenharia Aplicadas

* **Controle de Versão Isolado (Git \& GitHub):** Desenvolvimento e execução dos testes conduzidos inicialmente em *fork* próprio e *branch* dedicada (`test/testes-qa`), permitindo reportar os *bugs* encontrados ao responsável pelo back-end de forma organizada.
* **Ambiente de Execução e Depuração (BlueJ \& VS Code):** Execução sistemática das baterias de teste no BlueJ com inspeção direta das tabelas geradas no SQLite (`hospital.db`), garantindo zero erros de compilação e validação real em tempo de execução.



\---



## 4\. Rastreabilidade e Commits Produzidos

Conforme solicitado nos critérios de avaliação, seguem as referências e os hashes exatos dos **12 commits** realizados por mim na frente de QA:

* **Link do Repositório / Branch de Testes:** https://github.com/kesleygabriel-ops/grupo2/tree/test/testes-qa
* **Histórico Completo de Commits:** https://github.com/kesleygabriel-ops/grupo2/commits/test/testes-qa

### Commits Realizados (12 Commits — Suíte de Testes QA CT01 a CT75)

* **`69d37bd`** — `test: adiciona testes unitarios para AgendamentoService` (Estruturação inicial dos testes de agendamento)
* **`4ce5d27`** — `test: adiciona testes unitarios para Database` (Estruturação inicial dos testes de banco de dados)
* **`da508b0`** — `test(AgendamentoService): adiciona CT01-CT20 | PASS: fluxo agendamento/cancelamento (13) | FAIL: IDs/duracoes negativas e nulos (7)`
* **`cbc83e9`** — `test(Database): adiciona CT21-CT27 | PASS: conexao, persistencia e close duplo (6) | FAIL: nome de banco vazio/em branco (1)`
* **`04af765`** — `test(Consulta): adiciona CT28-CT33 | PASS: calculo fim, cancelamento e toString (3) | FAIL: IDs/duracao negativos e dataHora nula (3)`
* **`804a4d6`** — `test(DisponibilidadeMedico): adiciona CT34-CT41 | PASS: getters e periodo nulo (2) | FAIL: valeNaData, datas invertidas e valores negativos (6)`
* **`1f9eb43`** — `test(Paciente): adiciona CT42-CT49 | PASS: cadastro valido (1) | FAIL: CPF invalido, datas absurdas, ID negativo e NullPointer (7)`
* **`daa1dd5`** — `test(Medico): adiciona CT50-CT56 | PASS: cadastro valido (1) | FAIL: CRM/UF invalidos, menor de idade, CPF e ID negativo (6)`
* **`9916770`** — `test(DisponibilidadeRepository): adiciona CT57-CT62 | PASS: CRUD por medico (3) | FAIL: parametros nulos, ID negativo e duracao negativa (3)`
* **`58787cc`** — `test(ConsultaRepository): adiciona CT63-CT68 | PASS: filtros ativos e isolamento (3) | FAIL: objetos nulos, IDs negativos e datas invertidas (3)`
* **`111f625`** — `test(PacienteRepository): adiciona CT69-CT75 | PASS: CRUD basico e lista vazia (4) | FAIL: paciente nulo/vazio e busca por ID negativo (3)`
* **`a597cbf`** — `Merge branch 'main' into test/testes-qa` (Sincronização da suíte de testes com a branch principal)



## 5\. Próximos Passos (Etapa 2)

* Acompanhar a correção dos *bugs* apontados pelos testes no código do back-end e reexecutar toda a suíte para validar as correções.
* Expandir os testes de integração para cobrir os controladores das telas JavaFX (`.fxml`) dos perfis de **Paciente**, **Médico** e **Diretoria**.


