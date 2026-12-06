# Casos de Uso — Sistema Prosaude

Esta seção reúne o diagrama de casos de uso e as descrições textuais das funcionalidades do sistema **Prosaude**, alinhadas ao código implementado em Java (`src/`), às telas JavaFX (`src/view/`) e ao planejamento da equipe.

---

## 1. Atores do Sistema

| Ator | Descrição |
| :--- | :--- |
| **Paciente** | Usuário que consulta horários disponíveis, agenda, acompanha e cancela consultas, gerencia seus dados cadastrais e preenche informações prévias de atendimento (pré-consulta). |
| **Medico** | Profissional responsável por cadastrar e gerenciar sua disponibilidade semanal, visualizar sua agenda e pacientes do dia, consultar a pré-consulta, registrar anotações/diagnóstico/prescrição (pós-consulta) e cancelar atendimentos quando necessário. |
| **Diretoria** | Perfil administrativo responsável pelo cadastro geral de médicos e pacientes e pelo agendamento assistido de consultas para pacientes. |

---

## 2. Diagrama de Casos de Uso

![Diagrama de Casos de Uso - Sistema Prosaude](casos-de-uso.png)

Código-fonte PlantUML: [casos-de-uso.puml](casos-de-uso.puml)

---

## 3. Visão Geral dos Casos de Uso (`UC01`–`UC12`)

| ID | Caso de Uso | Ator(es) | Situação no Projeto (`main` pós-PR #11) |
| :--- | :--- | :--- | :--- |
| **UC01** | Autenticar no Sistema | Paciente, Medico, Diretoria | Implementado (`LoginController` + subclasses + `Usuario.verificarSenha` com SHA-256; autocadastro de Paciente via `LoginPacienteController.criarConta()`) |
| **UC02** | Gerenciar Dados Cadastrais | Paciente | Implementado (`DadosPacienteController` nas telas de agendamento + `CadastroDialog` + `PacienteRepository`) |
| **UC03** | Consultar Horários Disponíveis | Paciente | Implementado (`AgendamentoService.listarHorariosDisponiveis` + `ConcluirAgendamentoController`) |
| **UC04** | Agendar Consulta | Paciente, Diretoria | Implementado (`AgendamentoService.agendarComPreConsulta` + `PreConsultaDialog`) |
| **UC05** | Preencher Pré-Atendimento | Paciente | Implementado (`Consulta.registrarPreConsulta` + `AgendamentoService.atualizarPreConsulta`) |
| **UC06** | Visualizar Consultas | Paciente | Implementado (`ConsultasAgendadasController` / `ConsultasAntigasController`) |
| **UC07** | Cancelar Consulta | Paciente, Medico | Implementado (`AgendamentoService.cancelar` + `VerificarConsultaController` / `MedicoHomeController`) |
| **UC08** | Gerenciar Disponibilidade | Medico | Implementado (`AgendamentoService` + `MedicoHomeController`) |
| **UC09** | Consultar Agenda e Pacientes | Medico | Implementado (`AgendamentoService.consultasDoMedico` + `MedicoHomeController`) |
| **UC10** | Registrar Anotações da Consulta | Medico | Implementado (`Consulta.registrarPosConsulta` + `AgendamentoService.registrarPosConsulta`) |
| **UC11** | Cadastrar e Listar Médicos | Diretoria | Parcial: cadastro completo em `DiretoriaHomeController` (`CadastroDialog`); listagem via `App.medicos.loadAll()` usada nos fluxos de agendamento (sem tela isolada de listagem) |
| **UC12** | Cadastrar e Listar Pacientes | Diretoria | Parcial: cadastro completo em `DiretoriaHomeController` (`CadastroDialog`); listagem via `App.pacientes.loadAll()` usada no agendamento assistido (sem tela isolada de listagem) |

---

## 4. Descrições Textuais Detalhadas

### UC01 — Autenticar no Sistema
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC01 - Autenticar no Sistema |
| **Ator Principal** | Paciente, Medico, Diretoria |
| **Descrição** | O usuário seleciona seu perfil de acesso e informa CPF e senha para entrar na área correspondente do sistema (Pacientes também podem criar conta própria na tela de login). |
| **Pré-condições** | O usuário deve possuir cadastro prévio com senha definida (SHA-256), ou utilizar o autocadastro no perfil `Paciente`. |
| **Pós-condições** | A sessão do usuário é iniciada (`App.*Logado`) e o sistema exibe a tela inicial do respectivo perfil. |
| **Fluxo Principal** | 1. O usuário abre a tela inicial (`PaginaInicialController`) e seleciona o perfil (`Paciente`, `Médico` ou `Diretoria`).<br>2. Informa CPF e senha e aciona *Entrar* (`LoginController.entrar()`).<br>3. O sistema busca o usuário no repositório (`buscar(cpf)` → `loadByCPF`), valida o hash (`Usuario.verificarSenha`) e abre o painel do perfil (`abrirInicio(u)`). |
| **Alternativas** | 2a. No login de Paciente, o usuário aciona *Criar conta* (`LoginController.criarConta()`), preenche `CadastroDialog` e entra automaticamente.<br>3a. CPF não encontrado ou senha incorreta: o sistema exibe erro e mantém o usuário na tela de login. |

### UC02 — Gerenciar Dados Cadastrais
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC02 - Gerenciar Dados Cadastrais |
| **Ator Principal** | Paciente |
| **Descrição** | Permite ao paciente visualizar seus dados básicos (nome, CPF, sexo, data de nascimento e idade) e atualizar nome, sexo e data de nascimento nas telas de agendamento (endereço é informado no cadastro inicial via `CadastroDialog`). |
| **Pré-condições** | O paciente deve estar autenticado no sistema. |
| **Pós-condições** | Os dados validados e atualizados são persistidos no banco via `App.pacientes.update(...)`. |
| **Fluxo Principal** | 1. O sistema carrega os dados de `App.pacienteLogado` no quadro de `DadosPacienteController`.<br>2. O paciente seleciona *Alterar*, edita Nome, Sexo ou Data de nascimento (`dd/mm/aaaa`) e clica em *Salvar*.<br>3. Os setters de `Usuario` validam os valores antes de atualizar `pacienteLogado` e persistir no SQLite. |
| **Alternativas** | 3a. Dados inválidos (ex.: nome com números ou data inválida): lança `IllegalArgumentException` e mantém o objeto da sessão intacto. |

### UC03 — Consultar Horários Disponíveis
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC03 - Consultar Horários Disponíveis |
| **Ator Principal** | Paciente |
| **Descrição** | Lista os dias e horários livres de um médico dentro de um intervalo de datas, excluindo horários já ocupados ou no passado. |
| **Pré-condições** | O paciente deve estar autenticado e o médico possuir blocos de disponibilidade cadastrados. |
| **Pós-condições** | O sistema exibe os horários agrupados por data (`Map<LocalDate, List<LocalTime>>`). |
| **Fluxo Principal** | 1. O paciente seleciona o médico (`SelecionarMedicoController`) e consulta os horários (`AgendamentoService.listarHorariosDisponiveis`).<br>2. O sistema cruza `DisponibilidadeRepository` com as consultas `AGENDADA` de `ConsultaRepository`.<br>3. O sistema exibe apenas os slots futuros e livres. |
| **Alternativas** | 1a. Período inválido (`ate < de`): lança `IllegalArgumentException`.<br>3a. Nenhum horário livre encontrado no período: exibe lista vazia/aviso. |

### UC04 — Agendar Consulta
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC04 - Agendar Consulta |
| **Ator Principal** | Paciente (e Diretoria) |
| **Descrição** | Escolhe médico, data e horário livre, preenche o pré-formulário obrigatório e confirma o agendamento da consulta. |
| **Pré-condições** | O horário selecionado deve pertencer a um slot válido, futuro e livre da agenda do médico. |
| **Pós-condições** | A consulta é criada no banco SQLite com status `AGENDADA` e pré-consulta preenchida. |
| **Fluxo Principal** | 1. O paciente escolhe o horário livre (`ConcluirAgendamentoController`).<br>2. Preenche os dados obrigatórios do pré-formulário (`PreConsultaDialog`).<br>3. O sistema valida e grava via `AgendamentoService.agendarComPreConsulta(...)` e exibe confirmação. |
| **Alternativas** | 3a. Horário no passado ou fora da grade: lança `IllegalArgumentException`.<br>3b. Horário já ocupado: lança `IllegalStateException`. |

### UC05 — Preencher Pré-Atendimento
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC05 - Preencher Pré-Atendimento |
| **Ator Principal** | Paciente |
| **Descrição** | O paciente registra sintomas, início dos sintomas, medicamentos em uso, alergias e observações vinculadas à consulta. |
| **Pré-condições** | A consulta deve estar ativa (`AGENDADA`). |
| **Pós-condições** | Os campos ficam persistidos em `Consulta` e visíveis ao médico. |
| **Fluxo Principal** | 1. No agendamento ou na tela de detalhes da consulta, o paciente abre `PreConsultaDialog`.<br>2. Informa sintomas, início dos sintomas e campos opcionais.<br>3. O sistema chama `Consulta.registrarPreConsulta(...)` / `AgendamentoService.atualizarPreConsulta(...)` e salva no banco. |
| **Alternativas** | 2a. Sintomas ou início em branco: lança `IllegalArgumentException`.<br>3a. Consulta cancelada: lança `IllegalStateException`. |

### UC06 — Visualizar Consultas
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC06 - Visualizar Consultas |
| **Ator Principal** | Paciente |
| **Descrição** | Permite ao paciente consultar suas consultas futuras/agendadas e o histórico de consultas anteriores (incluindo pós-consulta quando registrado). |
| **Pré-condições** | O paciente deve estar autenticado no sistema. |
| **Pós-condições** | O sistema exibe as consultas recuperadas por `AgendamentoService.consultasDoPaciente(pacienteId)`. |
| **Fluxo Principal** | 1. O paciente acessa *Consultas agendadas* (`ConsultasAgendadasController`) ou *Consultas anteriores* (`ConsultasAntigasController`).<br>2. O sistema busca as consultas ordenadas por data/hora (`ConsultaRepository.loadDoPaciente`).<br>3. O sistema exibe médico, data/horário, status e detalhes. |
| **Alternativas** | 2a. Paciente sem consultas registradas: exibe lista vazia. |

### UC07 — Cancelar Consulta
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC07 - Cancelar Consulta |
| **Ator Principal** | Paciente, Medico |
| **Descrição** | Cancela uma consulta previamente agendada, liberando o horário novamente na agenda do médico. |
| **Pré-condições** | A consulta deve existir e estar com status `AGENDADA` (`isAtiva() == true`). |
| **Pós-condições** | O status da consulta muda para `CANCELADA` no banco e o horário volta a ficar livre. |
| **Fluxo Principal** | 1. O usuário seleciona uma consulta agendada.<br>2. Aciona o cancelamento (`VerificarConsultaController` ou `MedicoHomeController`).<br>3. O sistema executa `AgendamentoService.cancelar(consulta)` -> `consulta.cancelar()` -> `ConsultaRepository.update(consulta)`. |
| **Alternativas** | 3a. Consulta nula ou já cancelada: lança exceção (`IllegalArgumentException` / `IllegalStateException`). |

### UC08 — Gerenciar Disponibilidade
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC08 - Gerenciar Disponibilidade |
| **Ator Principal** | Medico |
| **Descrição** | O médico cadastra, lista ou remove blocos semanais de horários de atendimento com duração de consulta e período de validade. |
| **Pré-condições** | O médico deve estar autenticado no sistema. |
| **Pós-condições** | O bloco (`DisponibilidadeMedico`) é persistido ou removido no banco via `DisponibilidadeRepository`. |
| **Fluxo Principal** | 1. O médico acessa a gestão de horários em `MedicoHomeController`.<br>2. Informa dia da semana, hora início, hora fim, duração em minutos e validade.<br>3. O sistema valida parâmetros e verifica sobreposição (`AgendamentoService.adicionarDisponibilidade`).<br>4. O sistema salva o bloco e atualiza a listagem (`listarDisponibilidades`). |
| **Alternativas** | 3a. Horário sobreposto, hora fim <= início, duração <= 0 ou período invertido: lança `IllegalArgumentException`.<br>4a. Para remoção, aciona `removerDisponibilidade`. |

### UC09 — Consultar Agenda e Pacientes
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC09 - Consultar Agenda e Pacientes |
| **Ator Principal** | Medico |
| **Descrição** | O médico visualiza sua agenda semanal organizada por dia, os horários marcados e os pacientes agendados. |
| **Pré-condições** | O médico deve estar autenticado no sistema. |
| **Pós-condições** | O sistema exibe as consultas obtidas via `AgendamentoService.consultasDoMedico(medicoId)`. |
| **Fluxo Principal** | 1. O médico seleciona *Consultar agenda* em `MedicoHomeController`.<br>2. O sistema agrupa as consultas por dia da semana.<br>3. O médico navega entre semanas e abre a consulta desejada. |
| **Alternativas** | 2a. Sem consultas na semana: exibe agenda vazia. |

### UC10 — Registrar Anotações da Consulta
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC10 - Registrar Anotações da Consulta |
| **Ator Principal** | Medico |
| **Descrição** | Ao abrir uma consulta do paciente, o médico lê a pré-consulta e registra anotações clínicas, diagnóstico e prescrição (pós-consulta). |
| **Pré-condições** | A consulta deve existir e estar ativa (`AGENDADA`). |
| **Pós-condições** | As informações de pós-consulta ficam salvas em `Consulta` no banco SQLite. |
| **Fluxo Principal** | 1. Na agenda, o médico abre os detalhes da consulta.<br>2. Lê os dados do paciente e da pré-consulta (`temPreConsulta()`).<br>3. Preenche anotações (obrigatórias), diagnóstico e prescrição (opcionais) e salva via `AgendamentoService.registrarPosConsulta(...)`. |
| **Alternativas** | 3a. Anotações em branco ou consulta cancelada: o sistema bloqueia o registro. |

### UC11 — Cadastrar e Listar Médicos
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC11 - Cadastrar e Listar Médicos |
| **Ator Principal** | Diretoria |
| **Descrição** | A diretoria cadastra novos médicos (com idade >= 18 anos, CRM, UF e especialidade); a listagem via `MedicoRepository.loadAll()` alimenta a seleção de médicos no agendamento assistido (`DiretoriaHomeController`) e na tela do paciente (`SelecionarMedicoController`). |
| **Pré-condições** | O usuário deve estar autenticado com perfil `Diretoria`. |
| **Pós-condições** | O novo médico é salvo na tabela `Medico` via `MedicoRepository.create(...)`. |
| **Fluxo Principal** | 1. A diretoria aciona *Cadastro geral* em `DiretoriaHomeController` (`CadastroDialog`).<br>2. Seleciona perfil Médico, preenche nome, CPF, nascimento, sexo, endereço, CRM, UF, especialidade e senha.<br>3. O sistema valida os campos (`Medico` + `Usuario`) e salva no SQLite. |
| **Alternativas** | 3a. CPF duplicado, idade < 18 anos, CRM/UF ou especialidade inválidos: lança `IllegalArgumentException`. |

### UC12 — Cadastrar e Listar Pacientes
| Campo | Descrição |
| :--- | :--- |
| **Nome** | UC12 - Cadastrar e Listar Pacientes |
| **Ator Principal** | Diretoria |
| **Descrição** | A diretoria cadastra pacientes pelo cadastro geral (ou durante o agendamento assistido) e consulta os pacientes cadastrados via `PacienteRepository.loadAll()` no seletor de agendamento assistido. |
| **Pré-condições** | O usuário deve estar autenticado com perfil `Diretoria`. |
| **Pós-condições** | O paciente é salvo via `PacienteRepository.create(...)` ou listado com `loadAll()`. |
| **Fluxo Principal** | 1. A diretoria abre `CadastroDialog` a partir de `DiretoriaHomeController` (em *Cadastro geral* ou *Cadastrar paciente* dentro de *Agendar consulta*).<br>2. Preenche nome, CPF, nascimento, sexo, endereço e senha.<br>3. O sistema valida os dados e persiste o paciente no SQLite. |
| **Alternativas** | 3a. CPF duplicado ou inválido: o sistema impede o cadastro e informa o erro. |
