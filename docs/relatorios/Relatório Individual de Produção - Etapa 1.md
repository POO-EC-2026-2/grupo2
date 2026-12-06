# Relatório Individual de Produção – Pedro Augusto

05/12/2026 · Pedro Augusto

## Identificação

| Campo | Informação |
| --- | --- |
| Nome | Pedro Augusto |
| Usuário GitHub | pedro-astronomy |
| Grupo | grupo2 |
| Repositório | POO-EC-2026-2 / grupo2 |
| Ramo de trabalho | Backend- |
| Papel no projeto | Back-end: entidades, repositórios, persistência e organização do projeto no BlueJ |
| Projeto | Sistema de interface para hospital em Java ProSaúde (MVC + banco de dados SQL com ORMLite) |

## Resumo da participação

Na Etapa 1, trabalhei no back-end do sistema: criei as entidades Médico, Paciente, Diretor e Usuário (abstrata), com atributos específicos em Paciente (enfermidade, admissão e retorno). Criei a camada de acesso a dados com os repositórios **MedicoRepository** e **DiretorRepository**, no mesmo padrão do PacienteRepository. Também reorganizei o código dos modelos em pacotes seguindo o padrão MVC (Model/Entities, Model/Repositories e Model/Persistence) e removi o front-end desatualizado do ramo de back-end. No início do projeto, criei as primeiras classes (Database, Paciente e PacienteRepository) e gerei a documentação Javadoc.

## Commits produzidos

Os commits abaixo são de minha autoria no repositório do grupo, do mais recente ao mais antigo. Cada código pode ser aberto em `https://github.com/POO-EC-2026-2/grupo2/commit/[código]`.

| Data | Commit | Mensagem | O que foi feito |
| --- | --- | --- | --- |
| 05/12/2026 | 9b978dd | Adicionados entidade Diretor e Repósitorios para Médico e Diretor. | Criei MedicoRepository e DiretorRepository (criar, atualizar, excluir, buscar por id e listar todos), com busca de médico por CRM e UF. Criei a entidade Diretor. Corrigi Medico para salvar CRM e UF no banco (`@DatabaseTable` e `@DatabaseField`). Adicionei atributos específicos em Paciente: enfermidade, admissão e retorno. |
| 05/12/2026 | df31b54 | (sem mensagem) | Renomeei o pacote Model.Persistencia para Model.Persistence e ajustei a classe Database |
| 05/12/2026 | 85fa248 | Organização dos pacotes no padrão MVC. | Movi Medico, Paciente, Usuario, Database e PacienteRepository para os pacotes Model.Entities, Model.Repositories e Model.Persistencia, adicionei as linhas package e import e organizei os arquivos gerados pelo BlueJ quando ele reconheceu os pacotes das classes (um package.bluej em cada pacote) |
| 24/11/2026 | 5ec16b0 | Remover frontend outdated | Removi a tela antiga "pagina de cadastro.fxml" do ramo de back-end |
| 24/11/2026 | 8bb0361 | (sem mensagem) | Continuação da limpeza do front-end desatualizado |
| 24/11/2026 | 3b9a0f2 | Remoção de frontend outdated | Removi arquivos de interface que não seriam mais usados |
| 24/11/2026 | d563d61 | Separação de projetos no BlueJ para evitar confusões | Separei o back-end e o front-end em projetos distintos no BlueJ |
| 24/11/2026 | 6a6195f | teste de commit | Teste do fluxo de commit e envio pelo Sourcetree |
| 24/11/2026 | 6416b6c | Merge remote-tracking branch 'origin/hospital' | Integrei o ramo hospital ao ramo principal de trabalho |
| 24/11/2026 | eb0a09f | Update README.md | Atualizei a documentação inicial do projeto |
| 17/11/2026 | 0c9d4f6 | Entidade médico adicionada | Criei a classe Médico com seus atributos e métodos, a classe abstrata Usuario e a documentação Javadoc (pasta doc) |
| 03/11/2026 | 339c1a1 | teste | Teste da configuração do git no repositório do grupo |
| 03/11/2026 | 5926e58 | config git | Configurei o git e criei as primeiras classes do back-end: Database, Paciente e PacienteRepository, além do banco hospital.db |

## Contribuições por objetivo da etapa

| Objetivo | O que eu fiz | Commits |
| --- | --- | --- |
| Domínio do ambiente e ferramentas | Usei git, GitHub e Sourcetree para criar ramos, fazer merge, enviar commits e abrir pull request. Configurei o projeto no BlueJ e a biblioteca ORMLite. | 5926e58, 339c1a1, 6a6195f, 6416b6c, d563d61 |
| Domínio da linguagem Java | Criei as entidades Médico, Diretor e Paciente (com atributos específicos) e os repositórios de pacientes, médicos e diretores com ORMLite. Usei herança (Usuario abstrata) e organizei as classes em pacotes com `package` e `import`. | 0c9d4f6, 85fa248, df31b54, 9b978dd, 5926e58 |
| Domínio da modelagem | Implementei as classes seguindo o diagrama de classes do grupo, separando Model, View e Controller. | 0c9d4f6, d563d61 |
| Domínio da documentação | Atualizei o README.md do repositório e gerei a documentação Javadoc das classes (pasta doc). | eb0a09f, 0c9d4f6 |

## Dificuldades e soluções

| Dificuldade | Solução |
| --- | --- |
| O BlueJ recriava os arquivos na pasta raiz depois que o projeto foi reorganizado em pastas. | Adicionei a linha `package` com o caminho completo em cada classe (por exemplo, `package Model.Entities;`). |
| O PacienteRepository não compilava porque não encontrava Paciente e Database. | Adicionei os `import` das classes de outros pacotes e mantive as classes como `public`. Assim, as classes se enxergam mesmo não estando no mesmo pacote. |
| Arquivos de front-end antigos estavam misturados com o back-end. | Separei os projetos no BlueJ e removi a tela desatualizada do ramo de back-end. |
| O médico seria salvo sem CRM e UF, porque esses campos não tinham a anotação do ORMLite. | Adicionei @DatabaseTable na classe Medico e @DatabaseField nos campos crm e ufcrm. |
| Um getter de Medico devolvia JPanel em vez de Date (erro "incompatible types"). | Troquei o tipo de retorno para Date e removi o import do Swing, já que uma entidade do Model não deve depender da tela. |
| Não existia classe Diretor para o repositório usar. | Criei a entidade Diretor herdando de Usuario, com o atributo cargo. |

## Próximos passos

- [x] Criar os repositórios das demais entidades (Médico, Diretor) seguindo o padrão do PacienteRepository
- [ ] Mover Consulta para Model.Entities e criar o ConsultaRepository
- [ ] Tornar os novos atributos do Paciente (enfermidade, admissão e retorno) private, com @DatabaseField e getters/setters, para que sejam salvos no banco
- [ ] Conferir com o grupo os arquivos removidos do ramo Backend- (AgendamentoService, ConsultaRepository, DisponibilidadeMedico e DisponibilidadeRepository) antes do merge na main
- [ ] Integrar os repositórios com os controllers e as telas do front-end
- [ ] Escrever mensagens de commit mais descritivas e ligar cada commit a uma issue do quadro kanban
- [ ] Contribuir com os diagramas de sequência das operações de cadastro
