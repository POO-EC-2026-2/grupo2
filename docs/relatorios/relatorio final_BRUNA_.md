# RELATÓRIO INDIVIDUAL FINAL DE PARTICIPAÇÃO NO PROJETO PROSAÚDE

**Projeto:** ProSaúde — Sistema Hospitalar para Agendamento de Consultas  
**Curso:** Engenharia da Computação — UFG  
**Disciplina:** Programação Orientada a Objetos  
**Integrante:** Bruna Baracho Sousa  
**Função principal:** Desenvolvimento Front-end e integração das interfaces  
**Repositório:** [Grupo 2 — ProSaúde no GitHub](https://github.com/POO-EC-2026-2/grupo2)  
**Branch de desenvolvimento:** `frontend-2` e `frontend-3`

---

## 1. Introdução

O projeto ProSaúde foi desenvolvido com o objetivo de criar um sistema hospitalar para organizar o agendamento de consultas e a interação entre pacientes, médicos e diretoria. A aplicação foi desenvolvida em Java, utilizando JavaFX para as interfaces gráficas e SQLite para a persistência dos dados, com organização baseada no padrão MVC.

Este relatório apresenta minha participação ao longo do desenvolvimento e, principalmente, as atividades realizadas na etapa final do projeto. Ele complementa o primeiro relatório individual, que registrou a etapa inicial de construção das interfaces visuais.

## 2. Atribuições e participação no projeto

Minha função principal no grupo foi o desenvolvimento Front-end. Inicialmente, fiquei responsável pela criação das interfaces gráficas do sistema, utilizando Scene Builder e JavaFX, e pela organização dos arquivos FXML na pasta `src/view`.

Durante o desenvolvimento, a proposta inicial do projeto foi adaptada de uma aplicação web para uma aplicação desktop executada no BlueJ. Mesmo com essa mudança, continuei responsável pela parte visual, trabalhando com JavaFX e Scene Builder.

Na etapa final, minha participação também envolveu ajustes na integração entre as telas e seus respectivos controllers. Assim, além de construir as interfaces, trabalhei na conexão de botões e ações com os métodos responsáveis pela navegação e pelas funcionalidades existentes.

## 3. Atividades realizadas

### 3.1 Desenvolvimento das interfaces gráficas

Desenvolvi e organizei as interfaces dos diferentes perfis de usuário — Paciente, Médico e Diretoria — utilizando JavaFX e arquivos FXML.

Entre as telas trabalhadas estão:

- Tela inicial de escolha do perfil e telas de login;
- Tela inicial do paciente;
- Telas de seleção de médico e agendamento;
- Telas de confirmação, consulta agendada, consultas futuras e histórico;
- Tela de dados cadastrais do paciente;
- Tela inicial do médico e telas relacionadas à agenda;
- Tela inicial da diretoria e acesso às opções de cadastro e agendamento.

A construção das interfaces considerou as funcionalidades previstas para cada perfil e buscou manter uma organização visual coerente ao longo do sistema.

### 3.2 Integração das telas e navegação

Na etapa final, realizei ajustes para que as interfaces fossem conectadas às funcionalidades disponíveis na aplicação. Essa etapa envolveu a conferência dos métodos associados aos eventos dos componentes FXML e dos caminhos utilizados para abrir outras telas.

Também foram realizados ajustes pontuais nos controllers existentes, evitando a criação desnecessária de novas classes e preservando a estrutura visual das telas.

Entre os trabalhos de integração realizados, destaco:

- Ajustes na navegação da área do paciente, incluindo o acesso à tela de dados cadastrais por meio da opção **Meus dados**;
- Ajustes na tela inicial do médico para apresentar informações do profissional conectado;
- Revisão das ações dos botões das telas, garantindo a correspondência entre os eventos declarados nos arquivos FXML e os métodos dos controllers;
- Ajustes no fluxo de consulta agendada, incluindo as ações de retorno, cancelamento e edição da pré-consulta;
- Revisão do fluxo de agendamento realizado pela diretoria, mantendo a abertura da ficha de pré-consulta antes da conclusão do agendamento.

Essas alterações foram feitas sobre os controllers e arquivos FXML já existentes, mantendo a identidade visual previamente desenvolvida.

### 3.3 Ajustes nos fluxos do sistema

Além da navegação entre telas, participei de ajustes nos fluxos de utilização para aproximar as interfaces do funcionamento esperado do sistema.

No fluxo do paciente, foram revisados os caminhos para selecionar um médico, consultar horários disponíveis, preencher a pré-consulta, visualizar consultas agendadas e acessar os dados cadastrais.

No fluxo do médico, foram ajustadas as conexões com a consulta da agenda e com o gerenciamento dos horários de atendimento. A interface também passou a utilizar informações do médico autenticado em elementos da tela inicial.

No fluxo da diretoria, foi ajustado o agendamento de consultas para que a ficha de pré-consulta continuasse fazendo parte do processo. Dessa forma, o agendamento não deveria ser concluído sem o preenchimento das informações exigidas pelo fluxo implementado.

### 3.4 Organização e colaboração com o GitHub

Durante o desenvolvimento, utilizei o GitHub para disponibilizar e organizar as alterações da parte Front-end. Na etapa final, trabalhei na branch `frontend-3`, separando os ajustes realizados nessa etapa e preparando as alterações para integração ao repositório principal por meio de pull request.

Também foi necessário analisar diferenças entre versões do projeto e resolver questões de integração entre arquivos visuais, controllers e código desenvolvido pelos demais integrantes.

Essa etapa contribuiu para minha experiência com versionamento, branches, commits, pull requests e colaboração em um repositório compartilhado.

**Alguns dos meus commits realizados durante o desenvolvimento:**

- [2eb17a3](https://github.com/POO-EC-2026-2/grupo2/commit/2eb17a3)
- [0b9199e](https://github.com/POO-EC-2026-2/grupo2/commit/0b9199e)
- [8704b87](https://github.com/POO-EC-2026-2/grupo2/commit/8704b87)
- [417fda2](https://github.com/POO-EC-2026-2/grupo2/commit/417fda2)
- [53cb45f](https://github.com/POO-EC-2026-2/grupo2/commit/53cb45f)

## 4. Funcionamento geral do sistema ao final do desenvolvimento

O sistema foi estruturado para atender a três perfis de usuário:

### 4.1 Paciente

O paciente pode criar uma conta, realizar login, consultar médicos, visualizar horários disponíveis, agendar consultas, preencher a ficha de pré-atendimento, consultar consultas agendadas e anteriores e cancelar uma consulta. Também existe uma tela para consultar e atualizar determinados dados cadastrais.

### 4.2 Médico

O médico acessa o sistema por meio de sua conta, gerencia os próprios horários de atendimento, consulta sua agenda semanal e visualiza informações relacionadas aos pacientes agendados. No fluxo de atendimento, pode consultar as informações da pré-consulta e registrar dados do pós-atendimento, como anotações, diagnóstico e prescrição.

### 4.3 Diretoria

A diretoria pode cadastrar médicos e pacientes e realizar agendamentos para pacientes, selecionando o profissional e um horário disponível. No fluxo de agendamento, são solicitadas as informações da pré-consulta.

Essas funcionalidades representam o funcionamento previsto e documentado no README principal do projeto. A implementação de cada requisito possui diferentes níveis de conclusão, conforme indicado na documentação técnica do repositório.

## 5. Tecnologias e ferramentas utilizadas

Durante o desenvolvimento, tive contato principalmente com:

- **Java:** linguagem utilizada na implementação da aplicação;
- **JavaFX:** tecnologia utilizada para a construção das interfaces desktop;
- **Scene Builder:** ferramenta utilizada para montar e editar visualmente as telas;
- **FXML:** formato utilizado para estruturar as interfaces;
- **BlueJ:** ambiente utilizado para abrir, compilar e executar o projeto;
- **Git e GitHub:** ferramentas utilizadas para versionamento e colaboração;
- **SQLite e ORMLite:** tecnologias utilizadas pelo projeto para persistência dos dados.

A aplicação foi organizada em camadas, separando entidades, persistência, serviços, interfaces e controllers, seguindo a estrutura MVC descrita na documentação do projeto.

## 6. Limitações e funcionalidades não concluídas

Apesar dos avanços, algumas funcionalidades previstas inicialmente não foram concluídas integralmente na versão documentada do projeto.

Entre os pontos que permaneceram como limitações ou possibilidades de continuidade estão:

- Controle funcional de leitos e fila de espera;
- Edição dos dados cadastrais do médico;
- Bloqueio de um dia específico na agenda do médico.

Também é importante diferenciar a construção das interfaces da implementação das regras de negócio: minha responsabilidade principal foi o Front-end e a integração das telas com os recursos existentes, não a implementação integral do Back-end ou da persistência.

## 7. Aprendizados e dificuldades

A participação no projeto proporcionou aprendizado sobre desenvolvimento de interfaces gráficas com JavaFX, estruturação de arquivos FXML e integração entre telas e controllers.

Uma das principais dificuldades foi acompanhar a mudança da proposta inicial de aplicação web para desktop e, posteriormente, integrar as interfaces ao código desenvolvido pelos demais integrantes. Também foi necessário lidar com conflitos e diferenças entre versões do repositório, o que exigiu atenção ao utilizar Git, branches e pull requests.

Outro aprendizado importante foi compreender melhor a separação de responsabilidades em uma aplicação organizada no padrão MVC. Durante a etapa final, ficou mais claro como os arquivos FXML, os controllers, a sessão do usuário, os serviços e os repositórios se relacionam para permitir o funcionamento dos fluxos da aplicação.

## 8. Considerações finais

Ao final do projeto, minha contribuição envolveu tanto a construção das interfaces gráficas quanto ajustes de integração e navegação necessários para conectá-las às funcionalidades disponíveis no sistema.

A experiência permitiu aplicar conhecimentos de programação orientada a objetos em um projeto desenvolvido em equipe, além de ampliar meu contato com JavaFX, Scene Builder, FXML, BlueJ e ferramentas de versionamento.

Considero que a etapa final foi importante porque exigiu ir além da criação visual das telas: foi necessário compreender os fluxos do sistema, localizar os controllers responsáveis por cada ação e realizar ajustes para que a interface se comunicasse corretamente com a aplicação. Dessa forma, pude acompanhar a evolução do ProSaúde desde a construção inicial das telas até a integração de parte delas ao funcionamento do sistema.

---

## 9. Referências do projeto

As informações deste relatório foram organizadas com base nos materiais e arquivos do próprio repositório do Grupo 2:

- [Repositório ProSaúde — GitHub](https://github.com/POO-EC-2026-2/grupo2)
- `README.md` — descrição do sistema, requisitos, arquitetura, execução e situação dos requisitos;
- `src/view/` — arquivos FXML das interfaces;
- `src/controller/` — controllers responsáveis pela navegação e integração das telas;
- `src/model/` — entidades, persistência e serviços do sistema;
- `docs/UML/` — diagramas e documentação da modelagem;
- `docs/relatorios/RELATÓRIO INDIVIDUAL Bruna.md` — primeiro relatório individual, referente à etapa inicial do projeto.
