# Casos de Uso — Sistema Prosaude

Esta seção reúne o diagrama de casos de uso e as descrições textuais das funcionalidades do sistema **Prosaude**, alinhadas ao código implementado em Java (`src/` e `Model/`), às telas JavaFX (`view/`) e ao planejamento da equipe.

---

## 1. Atores do Sistema

| Ator | Descrição |
| :--- | :--- |
| **Paciente** | Usuário que consulta horários disponíveis, agenda, acompanha e cancela consultas, gerencia seus dados cadastrais e preenche informações prévias de atendimento. |
| **Medico** | Profissional responsável por cadastrar e gerenciar sua disponibilidade semanal, visualizar sua agenda e pacientes do dia, consultar informações prévias, registrar anotações da consulta e cancelar atendimentos quando necessário. |
| **Diretoria** | Perfil administrativo responsável pelo cadastro geral e listagem de médicos e pacientes no sistema. |

---

## 2. Diagrama de Casos de Uso

![Diagrama de Casos de Uso - Sistema Prosaude](casos-de-uso.png)

Código-fonte PlantUML: [casos-de-uso.puml](casos-de-uso.puml)

---

## 3. Visão Geral dos Casos de Uso (`UC01`–`UC12`)

| ID | Caso de Uso | Ator(es) | Situação no Projeto |
| :--- | :--- | :--- | :--- |
| **UC01** | Autenticar no Sistema | Paciente, Medico, Diretoria | Telas de login desenhadas (`login*.fxml`); lógica/controller pendente |
| **UC02** | Gerenciar Dados Cadastrais | Paciente | CRUD implementado em `PacienteRepository`; telas prontas; controller pendente |
| **UC03** | Consultar Horários Disponíveis | Paciente | Implementado em `AgendamentoService.listarHorariosDisponiveis(...)` |
| **UC04** | Agendar Consulta | Paciente | Implementado em `AgendamentoService.agendar(...)` |
| **UC05** | Preencher Pré-Atendimento | Paciente | Campos adicionados na tela (`frontend-2`); persistência Java pendente |
| **UC06** | Visualizar Consultas | Paciente | Implementado em `AgendamentoService.consultasDoPaciente(...)` |
| **UC07** | Cancelar Consulta | Paciente, Medico | Implementado em `AgendamentoService.cancelar(...)` |
| **UC08** | Gerenciar Disponibilidade | Medico | Implementado em `AgendamentoService` (`adicionar`, `listar`, `remover`) |
| **UC09** | Consultar Agenda e Pacientes | Medico | Implementado em `AgendamentoService.consultasDoMedico(...)` + telas (`frontend-2`) |
| **UC10** | Registrar Anotações da Consulta | Medico | Tela desenhada (`anotaçoes paciente MEDICOS.fxml`); persistência Java pendente |
| **UC11** | Cadastrar e Listar Médicos | Diretoria | Telas desenhadas (`view/DIRETORIA/`); `MedicoRepository` pendente |
| **UC12** | Cadastrar e Listar Pacientes | Diretoria | CRUD implementado em `PacienteRepository` + telas (`view/DIRETORIA/`) |

---

## 4. Descrições Textuais Detalhadas

### UC01 — Autenticar no Sistema
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC01 - Autenticar no Sistema |
| **Ator Principal** | Paciente, Medico, Diretoria |
| **Descrição** | O usuário seleciona seu perfil de acesso e informa suas credenciais (CPF/login e senha) para entrar na área correspondente do sistema. |
| **Pré-condições** | O usuário deve possuir cadastro prévio com senha definida. |
| **Pós-condições** | A sessão do usuário é iniciada e o sistema exibe o menu inicial do respectivo perfil. |
| **Fluxo Principal** | 1. O usuário abre a tela inicial e seleciona o perfil (`Paciente`, `Médico` ou `Diretoria`).<br>2. Informa CPF/login e senha e aciona *Entrar*.<br>3. O sistema valida as credenciais e libera acesso ao painel do perfil. |
| **Alternativas** | 3a. Credenciais inválidas ou campos em branco: o sistema informa erro de autenticação e mantém o usuário na tela de login. |

### UC02 — Gerenciar Dados Cadastrais
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC02 - Gerenciar Dados Cadastrais |
| **Ator Principal** | Paciente |
| **Descrição** | Permite ao paciente visualizar seus dados cadastrais (nome, CPF, data de nascimento, idade, sexo e endereço) e atualizar informações permitidas. |
| **Pré-condições** | O paciente deve estar autenticado no sistema. |
| **Pós-condições** | Os dados atualizados são persistidos no banco via `PacienteRepository.update(...)`. |
| **Fluxo Principal** | 1. O sistema carrega os dados do paciente (`PacienteRepository.loadFromId`).<br>2. O paciente seleciona *Alterar*, edita os campos permitidos e clica em *Salvar*.<br>3. O sistema atualiza o registro no banco SQLite e exibe confirmação. |
| **Alternativas** | 2a. Dados inválidos ou nulos: o sistema recusa a alteração e solicita correção. |

### UC03 — Consultar Horários Disponíveis
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC03 - Consultar Horários Disponíveis |
| **Ator Principal** | Paciente |
| **Descrição** | Lista os dias e horários livres de um médico dentro de um intervalo de datas, excluindo horários já ocupados ou no passado. |
| **Pré-condições** | O paciente deve estar autenticado e o médico possuir blocos de disponibilidade cadastrados. |
| **Pós-condições** | O sistema exibe os horários agrupados por data (`Map<LocalDate, List<LocalTime>>`). |
| **Fluxo Principal** | 1. O paciente seleciona o médico e informa o período de busca (`de`, `ate`).<br>2. O sistema consulta a disponibilidade e as consultas ativas (`AgendamentoService.listarHorariosDisponiveis`).<br>3. O sistema calcula os slots livres e exibe ao paciente. |
| **Alternativas** | 2a. Data final anterior à data inicial: operação inválida.<br>3a. Nenhum horário livre encontrado no período: exibe lista vazia/aviso de indisponibilidade. |

### UC04 — Agendar Consulta
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC04 - Agendar Consulta |
| **Ator Principal** | Paciente |
| **Descrição** | O paciente escolhe o médico, data e um horário livre da agenda e confirma o agendamento da consulta. |
| **Pré-condições** | O paciente deve estar autenticado e o horário selecionado deve pertencer a um slot válido e livre da agenda do médico. |
| **Pós-condições** | A consulta é criada no banco SQLite com status `AGENDADA` (`Consulta`) e o horário deixa de aparecer como disponível. |
| **Fluxo Principal** | 1. O paciente acessa a tela de agendamento e consulta os horários livres (UC03).<br>2. Seleciona um horário disponível e confirma.<br>3. O sistema valida o bloco, o horário futuro e ausência de conflitos (`AgendamentoService.agendar`).<br>4. O sistema persiste a consulta via `ConsultaRepository.create` e confirma o agendamento. |
| **Alternativas** | 3a. Horário no passado ou fora da grade do médico: lança `IllegalArgumentException`.<br>3b. Horário ocupado por outro paciente: lança `IllegalStateException`. |

### UC05 — Preencher Pré-Atendimento
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC05 - Preencher Pré-Atendimento |
| **Ator Principal** | Paciente |
| **Descrição** | O paciente registra previamente informações sobre o motivo da consulta, sintomas apresentados e medicamentos em uso. |
| **Pré-condições** | O paciente deve possuir uma consulta com status `AGENDADA`. |
| **Pós-condições** | As informações prévias ficam vinculadas à consulta para visualização do médico. |
| **Fluxo Principal** | 1. O paciente abre os detalhes de uma consulta agendada.<br>2. Preenche o campo de motivo/sintomas e medicamentos já ingeridos.<br>3. Confirma o envio, salvando o registro associado à consulta. |
| **Alternativas** | 2a. O paciente pode optar por não preencher observações adicionais antes da consulta. |

### UC06 — Visualizar Consultas
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC06 - Visualizar Consultas |
| **Ator Principal** | Paciente |
| **Descrição** | Permite ao paciente consultar tanto suas consultas futuras/agendadas quanto o histórico de consultas anteriores. |
| **Pré-condições** | O paciente deve estar autenticado no sistema. |
| **Pós-condições** | O sistema exibe as consultas recuperadas por `AgendamentoService.consultasDoPaciente(pacienteId)`. |
| **Fluxo Principal** | 1. O paciente acessa *Consultas agendadas* ou *Consultas anteriores*.<br>2. O sistema busca as consultas ordenadas por data/hora (`ConsultaRepository.loadDoPaciente`).<br>3. O sistema exibe médico, data/horário e status de cada consulta. |
| **Alternativas** | 2a. Paciente sem consultas registradas: exibe lista vazia. |

### UC07 — Cancelar Consulta
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC07 - Cancelar Consulta |
| **Ator Principal** | Paciente, Medico |
| **Descrição** | Cancela uma consulta previamente agendada, liberando o horário novamente na agenda do médico. |
| **Pré-condições** | A consulta deve existir e estar com status `AGENDADA` (`isAtiva() == true`). |
| **Pós-condições** | O status da consulta muda para `CANCELADA` no banco e o horário volta a ficar livre. |
| **Fluxo Principal** | 1. O usuário seleciona uma consulta agendada.<br>2. Aciona a opção *Cancelar consulta*.<br>3. O sistema executa `AgendamentoService.cancelar(consulta)` -> `consulta.cancelar()` -> `ConsultaRepository.update(consulta)` e confirma. |
| **Alternativas** | 3a. Consulta nula ou já cancelada: o sistema impede o cancelamento. |

### UC08 — Gerenciar Disponibilidade
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC08 - Gerenciar Disponibilidade |
| **Ator Principal** | Medico |
| **Descrição** | O médico cadastra, lista ou remove blocos semanais de horários de atendimento com duração de consulta e período de validade. |
| **Pré-condições** | O médico deve estar autenticado no sistema. |
| **Pós-condições** | O bloco (`DisponibilidadeMedico`) é persistido ou removido no banco via `DisponibilidadeRepository`. |
| **Fluxo Principal** | 1. O médico acessa o gerenciamento de agenda.<br>2. Informa dia da semana, hora início, hora fim, duração em minutos e datas de validade (opcional).<br>3. O sistema valida parâmetros e verifica sobreposição (`AgendamentoService.adicionarDisponibilidade`).<br>4. O sistema salva o bloco e atualiza a listagem (`listarDisponibilidades`). |
| **Alternativas** | 3a. Horário sobreposto a outro bloco do mesmo médico, hora fim <= início, duração <= 0 ou período invertido: lança `IllegalArgumentException`.<br>4a. Para remoção, o médico seleciona um bloco existente e aciona `removerDisponibilidade`. |

### UC09 — Consultar Agenda e Pacientes
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC09 - Consultar Agenda e Pacientes |
| **Ator Principal** | Medico |
| **Descrição** | O médico visualiza sua agenda organizada por dia, a quantidade de atendimentos e a lista de pacientes agendados na data selecionada. |
| **Pré-condições** | O médico deve estar autenticado no sistema. |
| **Pós-condições** | O sistema exibe as consultas do médico obtidas via `AgendamentoService.consultasDoMedico(medicoId)`. |
| **Fluxo Principal** | 1. O médico seleciona *Consultar agenda*.<br>2. O sistema exibe os dias com a contagem de pacientes agendados.<br>3. O médico seleciona um dia para listar os pacientes daquela data. |
| **Alternativas** | 2a. Sem consultas agendadas: exibe agenda vazia. |

### UC10 — Registrar Anotações da Consulta
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC10 - Registrar Anotações da Consulta |
| **Ator Principal** | Medico |
| **Descrição** | Ao abrir um paciente agendado, o médico visualiza os dados extras fornecidos no pré-atendimento e registra suas anotações clínicas sobre o atendimento. |
| **Pré-condições** | Deve existir uma consulta agendada vinculada ao paciente e ao médico. |
| **Pós-condições** | As anotações clínicas ficam registradas e vinculadas à consulta/paciente. |
| **Fluxo Principal** | 1. Na agenda do dia, o médico seleciona o paciente.<br>2. Visualiza os detalhes cadastrais e as informações prévias enviadas pelo paciente (UC05).<br>3. Seleciona *Fazer anotações sobre o paciente*, escreve os registros clínicos e clica em *Salvar anotações*. |
| **Alternativas** | 2a. Caso não haja pré-atendimento preenchido, exibe apenas os dados básicos do paciente. |

### UC11 — Cadastrar e Listar Médicos
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC11 - Cadastrar e Listar Médicos |
| **Ator Principal** | Diretoria |
| **Descrição** | A diretoria consulta os médicos cadastrados (nome, especialidades, dias de atendimento) e realiza o cadastro de novos médicos no sistema. |
| **Pré-condições** | O usuário deve estar autenticado com perfil `Diretoria`. |
| **Pós-condições** | O novo médico é salvo no sistema e passa a integrar a listagem geral. |
| **Fluxo Principal** | 1. A diretoria acessa *Cadastro geral* -> *Médicos cadastrados*.<br>2. Visualiza a lista atual de médicos.<br>3. Para incluir um novo médico, aciona *Cadastrar novo médico*, preenche nome, especialidades, CRM/UF e dias de atendimento e confirma. |
| **Alternativas** | 3a. Dados inválidos ou obrigatórios ausentes: o sistema solicita correção antes de salvar. |

### UC12 — Cadastrar e Listar Pacientes
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC12 - Cadastrar e Listar Pacientes |
| **Ator Principal** | Diretoria |
| **Descrição** | A diretoria cadastra pacientes pelo formulário geral e consulta a lista de pacientes cadastrados (nome, CPF, idade, sexo, endereço e dia de atendimento). |
| **Pré-condições** | O usuário deve estar autenticado com perfil `Diretoria`. |
| **Pós-condições** | O paciente é salvo no banco via `PacienteRepository.create(...)` ou exibido na listagem (`loadAll()`). |
| **Fluxo Principal** | 1. A diretoria acessa *Cadastro geral*.<br>2. Para cadastrar, preenche nome, CPF, data de nascimento, idade e endereço e clica em *Salvar*.<br>3. Para consultar, acessa *Pacientes cadastrados* e visualiza a tabela carregada do banco. |
| **Alternativas** | 2a. O usuário pode clicar em *Limpar* para reiniciar os campos do formulário. |
