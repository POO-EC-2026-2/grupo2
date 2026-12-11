
# Relatório Individual de Produção — Etapa 2

* **Integrante:** Kesley Gabriel (`kesleygabriel-ops`)
* **Cargo na Equipe:** Garantia de Qualidade (QA — Quality Assurance)
* **Projeto:** Prosaúde — Sistema Hospitalar para Agendamento de Consultas
* **Repositório:** https://github.com/POO-EC-2026-2/grupo2

---

## 1. Visão Geral da Atuação no Projeto e na Etapa 2

Na Etapa 2, com o objetivo de levar o sistema **Prosaúde** até **100% de conclusão funcional, estabilidade e confiabilidade**, atuei de forma abrangente na **Garantia de Qualidade (QA)**, indo muito além da simples execução de testes manuais. Meu trabalho envolveu o planejamento da estratégia de verificação, a construção completa da infraestrutura de testes automatizados do projeto, a auditoria profunda de regras de negócio e persistência, a simulação de fluxos de interface gráfica e o suporte técnico direto aos desenvolvedores para a correção de falhas críticas antes da entrega final.

Em um sistema hospitalar de agendamento de consultas, qualquer falha lógica — como permitir que dois pacientes agendem o mesmo médico no mesmo horário, perder o vínculo entre consulta e prontuário de pré-atendimento, ou salvar registros inconsistentes no banco de dados — compromete toda a operação clínica. Para blindar o sistema contra esses cenários, estruturei uma suíte completa de **testes unitários, de integração e de auditoria de estresse** utilizando **JUnit 5**, cobrindo integralmente **todas as camadas da arquitetura MVC** (`model/entidades`, `model/persistencia`, `model/servico` e `controller`).

### Principais Frentes de Atuação e Entregas Realizadas
* **Arquitetura Completa de Testes Automatizados:** Criação de **37 classes de teste (`*Test.java`)** do zero, organizadas espelhando exatamente a estrutura de pacotes do projeto e integradas ao ambiente **BlueJ** (`package.bluej`) para que qualquer integrante ou avaliador possa executar a suíte com um clique.
* **Cobertura Abrangente de Cenários (362 Casos de Teste):** Elaboração de **362 métodos de teste em JUnit 5** validando tanto os fluxos principais ("caminho feliz") quanto entradas inválidas, parâmetros nulos, exceções esperadas, limites de horário e regras de autorização por perfil (`Paciente`, `Medico` e `Diretor`).
* **Auditoria Ativa e Caça a Falhas no Backend:** Desenvolvimento de suítes especializadas em estressar a lógica de negócio e a integridade do banco **SQLite/ORMLite** (`MaisBugsDoBackendTest` e `IntegracaoEIntegridadeBackendTest`), o que permitiu descobrir e documentar **42 defeitos reais** que passariam despercebidos em testes superficiais.
* **Testes Desacoplados de Interface Gráfica (JavaFX):** Implementação de testes para **21 controladores de tela** utilizando dublês de navegação (`NavegadorDeTeste`), validando transições de rotas `.fxml`, gerenciamento de sessão (`Sessao` e `Contexto`) e regras de formulário sem travar a execução em ambiente *headless* (sem janela gráfica aberta).
* **Documentação Técnica e Rastreabilidade:** Registro estruturado de todos os **42 defeitos encontrados** (com causa raiz e impacto) para orientar os ajustes finais da equipe, além da organização de **37 commits semânticos** consolidados no **Pull Request #17**: https://github.com/POO-EC-2026-2/grupo2/pull/17

> *Observação sobre a limpeza final do repositório:* Alguns testes exploratórios e de auditoria pontual cumpriram seu papel durante a fase de detecção de falhas e foram posteriormente consolidados ou removidos na organização final da branch `main`, permanecendo integralmente registrados e auditáveis nos commits listados abaixo.

---

## 2. Detalhamento Didático por Camada Arquitetural e Commits

### 2.1. Camada de Domínio / Entidades (`src/model/entidades`)
* **O que esta camada faz:** Representa os objetos centrais do mundo real no sistema (`Usuario`, `Paciente`, `Medico`, `Diretor`, `Consulta` e `DisponibilidadeMedico`).
* **O que foi validado:** Testei os construtores, métodos getters e setters, regras de encapsulamento, estados iniciais e herança entre `Usuario` e seus perfis especializados. Isso garante que nenhum objeto seja instanciado em estado inválido antes mesmo de chegar ao banco de dados.

**Commits desta camada:**
* **Usuario (`UsuarioTest.java`):** Validação de dados cadastrais básicos (nome, CPF, e-mail, senha) e identificação de perfil — https://github.com/POO-EC-2026-2/grupo2/commit/22e80e7
* **Paciente (`PacienteTest.java`):** Verificação da herança de `Usuario`, atributos específicos do paciente e associação com suas consultas — https://github.com/POO-EC-2026-2/grupo2/commit/fa65556
* **Medico (`MedicoTest.java`):** Testes de especialidade médica, registro profissional (CRM) e vinculação da grade de atendimento — https://github.com/POO-EC-2026-2/grupo2/commit/181a14c
* **Diretor (`DiretorTest.java`):** Validação do perfil administrativo e das permissões de gestão da clínica — https://github.com/POO-EC-2026-2/grupo2/commit/c908c70
* **Consulta (`ConsultaTest.java`):** Testes do ciclo de vida do atendimento (agendada, concluída, cancelada), datas, horários e registro de anotações de pré-consulta — https://github.com/POO-EC-2026-2/grupo2/commit/58c0c4f
* **DisponibilidadeMedico (`DisponibilidadeMedicoTest.java`):** Validação de dias da semana, faixas de horário de atendimento e bloqueios de agenda — https://github.com/POO-EC-2026-2/grupo2/commit/c176cff

---

### 2.2. Camada de Persistência e Banco de Dados (`src/model/persistencia`)
* **O que esta camada faz:** Gerencia a comunicação com o banco de dados **SQLite** por meio do framework **ORMLite**, executando operações de criação, leitura, atualização e remoção (CRUD).
* **O que foi validado:** Implementei testes de integração em ambiente controlado para assegurar que as tabelas são criadas automaticamente sem erros, que consultas por filtros (como CPF, CRM ou status) retornam os registros exatos e que o banco impede cadastros duplicados.

**Commits desta camada:**
* **Database (`DatabaseTest.java`):** Testes de abertura de conexão, inicialização do esquema SQLite e criação automática de todas as tabelas — https://github.com/POO-EC-2026-2/grupo2/commit/961443e
* **UsuarioRepository (`UsuarioRepositoryTest.java`):** Testes de busca por login/CPF, atualização cadastral e bloqueio de usuários duplicados — https://github.com/POO-EC-2026-2/grupo2/commit/6ca0ad7
* **PacienteRepository (`PacienteRepositoryTest.java`):** Persistência, listagem e recuperação de registros de pacientes — https://github.com/POO-EC-2026-2/grupo2/commit/5c85675
* **MedicoRepository (`MedicoRepositoryTest.java`):** Cadastro, busca e filtragem de médicos por especialidade — https://github.com/POO-EC-2026-2/grupo2/commit/c779db8
* **DiretorRepository (`DiretorRepositoryTest.java`):** Persistência e recuperação de contas administrativas da diretoria — https://github.com/POO-EC-2026-2/grupo2/commit/955f2d8
* **ConsultaRepository (`ConsultaRepositoryTest.java`):** Filtragem de consultas por paciente, por médico, por status e histórico de atendimentos — https://github.com/POO-EC-2026-2/grupo2/commit/f897b31
* **DisponibilidadeRepository (`DisponibilidadeRepositoryTest.java`):** Persistência e consulta das grades de horários disponíveis por profissional — https://github.com/POO-EC-2026-2/grupo2/commit/c4f6f43

---

### 2.3. Camada de Serviços, Regras de Negócio e Auditoria (`src/model/servico`)
* **O que esta camada faz:** Concentra a inteligência do sistema (`AgendamentoService`), coordenando a validação de horários, regras de cancelamento e fluxos de pré-atendimento.
* **O que foi validado:** Esta foi a frente mais crítica do projeto. Além de testar o fluxo feliz de agendamento, criei suítes agressivas de auditoria para simular uso incorreto (entradas nulas, datas passadas, tentativa de marcar dois pacientes no mesmo horário e cancelamentos inválidos), revelando 42 falhas que foram corrigidas antes da entrega final.

**Commits desta camada:**
* **AgendamentoService (`AgendamentoServiceTest.java`):** Testes completos das regras de marcação, cancelamento, anotações de pré-consulta e detecção de conflitos de horário — https://github.com/POO-EC-2026-2/grupo2/commit/5a1a0be
* **Auditoria de Falhas (`MaisBugsDoBackendTest.java`):** Suíte dedicada a explorar casos de borda, parâmetros nulos, strings vazias e estados inconsistentes no backend — https://github.com/POO-EC-2026-2/grupo2/commit/f55e041
* **Integridade Referencial (`IntegracaoEIntegridadeBackendTest.java`):** Validação de fluxos completos ponta a ponta entre serviços e repositórios, assegurando consistência entre pacientes, médicos, disponibilidades e consultas — https://github.com/POO-EC-2026-2/grupo2/commit/9ea83ad

---

### 2.4. Camada de Controle e Fluxos JavaFX (`src/controller`)
* **O que esta camada faz:** Faz a ponte entre as telas gráficas (`.fxml`) e o backend Java, gerenciando eventos de botões, troca de telas (`Navegador`) e dados do usuário logado (`Sessao` e `Contexto`).
* **O que foi validado:** Para testar **21 controladores JavaFX** sem depender de abertura manual de janelas gráficas, utilizei o dublê de teste `NavegadorDeTeste`. Isso permitiu verificar automaticamente se cada botão redireciona para a tela correta, se a sessão do usuário é preservada ou encerrada no logout e se os formulários tratam entradas inválidas.

**Núcleo e Telas Gerais:**
* `AppTest.java` (inicialização da aplicação e utilitários de formatação) — https://github.com/POO-EC-2026-2/grupo2/commit/0a072e9
* `PaginaInicialControllerTest.java` (redirecionamento da tela inicial para os perfis de acesso) — https://github.com/POO-EC-2026-2/grupo2/commit/df1e9ef
* `EmConstrucaoControllerTest.java` (comportamento e retorno das telas auxiliares) — https://github.com/POO-EC-2026-2/grupo2/commit/da7365a

**Autenticação e Cadastro:**
* `LoginControllerTest.java` (validação geral de credenciais e controle de sessão) — https://github.com/POO-EC-2026-2/grupo2/commit/cd6f43d
* `LoginPacienteControllerTest.java` (fluxo de autenticação do paciente) — https://github.com/POO-EC-2026-2/grupo2/commit/172d697
* `LoginMedicoControllerTest.java` (fluxo de autenticação do médico) — https://github.com/POO-EC-2026-2/grupo2/commit/e8d7874
* `LoginDiretoriaControllerTest.java` (fluxo de autenticação da diretoria) — https://github.com/POO-EC-2026-2/grupo2/commit/c988fe8
* `CadastroDialogTest.java` (validação de campos e criação de novos cadastros) — https://github.com/POO-EC-2026-2/grupo2/commit/8c8c920

**Fluxos do Paciente:**
* `PacienteHomeControllerTest.java` (navegação principal do painel do paciente) — https://github.com/POO-EC-2026-2/grupo2/commit/5ac6464
* `DadosPacienteControllerTest.java` (exibição e atualização dos dados cadastrais do paciente) — https://github.com/POO-EC-2026-2/grupo2/commit/78ee8ee
* `SelecionarMedicoControllerTest.java` (filtragem e seleção de médico/especialidade) — https://github.com/POO-EC-2026-2/grupo2/commit/8d4fb30
* `ConcluirAgendamentoControllerTest.java` (escolha de horário e confirmação da consulta) — https://github.com/POO-EC-2026-2/grupo2/commit/d1dde8e
* `ConsultaAgendadaControllerTest.java` (exibição do comprovante/resumo após agendamento) — https://github.com/POO-EC-2026-2/grupo2/commit/c0bff1a
* `ConsultasAgendadasControllerTest.java` (listagem de consultas futuras do paciente) — https://github.com/POO-EC-2026-2/grupo2/commit/5ea4982
* `ConsultasAntigasControllerTest.java` (listagem do histórico de consultas realizadas) — https://github.com/POO-EC-2026-2/grupo2/commit/39066be
* `ConsultasPacienteControllerTest.java` (gerenciamento geral das consultas do paciente) — https://github.com/POO-EC-2026-2/grupo2/commit/cdae9f5
* `VerificarConsultaControllerTest.java` (visualização de detalhes e ação de cancelamento) — https://github.com/POO-EC-2026-2/grupo2/commit/4e3616c

**Fluxos do Médico e da Diretoria:**
* `MedicoHomeControllerTest.java` (gestão de horários disponíveis e lista de atendimentos do médico) — https://github.com/POO-EC-2026-2/grupo2/commit/cfdcfba
* `PreConsultaDialogTest.java` (registro e validação das anotações clínicas de pré-consulta) — https://github.com/POO-EC-2026-2/grupo2/commit/9d1e45e
* `DiretoriaHomeControllerTest.java` (cadastro e administração de médicos e pacientes pela diretoria) — https://github.com/POO-EC-2026-2/grupo2/commit/cf26069

---

### 2.5. Pull Request Consolidado e Integração com BlueJ
* **Pull Request #17 (Suíte Completa de Testes e Relatório de Auditoria):** Consolidação oficial dos 37 commits de testes automatizados (362 casos de teste em JUnit 5), atualização dos metadados de pacotes (`package.bluej`) para execução integrada no ambiente **BlueJ** e entrega do relatório técnico com os 42 defeitos identificados no backend — https://github.com/POO-EC-2026-2/grupo2/pull/17

---

## 3. Atendimento aos Critérios de Avaliação

* **Volume:** Produção de **37 classes de teste automatizado (`*Test.java`)**, totalizando **362 casos de teste** e **37 commits semânticos** que cobrem integralmente todas as camadas do projeto (`model` e `controller`).
* **Profundidade Técnica:** Aplicação prática de testes unitários isolados, testes de integração com persistência real em **SQLite/ORMLite**, simulação de navegação de interface JavaFX sem acoplamento gráfico (`NavegadorDeTeste`) e organização de pacotes no **BlueJ**.
* **Precisão:** Atuação preventiva na garantia de qualidade do software, identificando **42 defeitos reais** (conflitos de agenda, falhas de validação e integridade referencial) e assegurando que o sistema atingisse 100% de estabilidade na entrega final.
* **Criatividade:** Criação de suítes especializadas em auditoria ativa de falhas (`MaisBugsDoBackendTest` e `IntegracaoEIntegridadeBackendTest`) para estressar regras de negócio críticas e proteger a integridade dos dados clínicos.
