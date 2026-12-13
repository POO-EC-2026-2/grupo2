# Relatório Individual de Produção – Pedro Augusto (Final)

12/12/2026 · Pedro Augusto

## Identificação

| Campo | Informação |
| --- | --- |
| Nome | Pedro Augusto |
| Usuário no GitHub | pedro-astronomy |
| Grupo | grupo2 — sistema ProSaúde (Java, MVC, SQLite com ORMLite, JavaFX) |
| Repositório | [POO-EC-2026-2/grupo2](https://github.com/POO-EC-2026-2/grupo2) |
| Papel | Back-end: entidades, validações, persistência e regras de negócio |
| Ramo de trabalho | Backend- (integrado à main pelos PRs) |

**Último commit a ser considerado (repositório):** [8f6a19a](https://github.com/POO-EC-2026-2/grupo2/commit/8f6a19a6403267d2529eea69a4fb9e0e7f36b7d0) — Merge pull request #42 (correção de diagramas), 12/12/2026 21:47.

**Meu último commit:** [43be10f](https://github.com/POO-EC-2026-2/grupo2/commit/43be10ff6b75e8b0342beca5c703786650a1edb7) — "fix: validações de cadastro e repositórios (UC02, UC11, UC12)", 10/12/2026 19:45, integrado à main pelo merge [5637d3b](https://github.com/POO-EC-2026-2/grupo2/commit/5637d3b5202a8edaf0074905b5b1e5bf77a7c297).

## Resumo da participação

Trabalhei no back-end do ProSaúde do início ao fim do projeto. Em 24/11, criei a base da agenda e do agendamento: as classes `Consulta`, `DisponibilidadeMedico`, `ConsultaRepository`, `DisponibilidadeRepository` e `AgendamentoService` (432 linhas), depois ampliadas pelo líder com pré e pós-consulta. Também criei as entidades `Medico`, `Usuario` (abstrata) e `Diretor`, e organizei o código em pacotes no padrão MVC.

Na reta final, implementei as validações exigidas pelos casos de uso (UC01, UC02, UC11 e UC12): CPF pelos dígitos verificadores, nome, data de nascimento com idade mínima, CRM, UF, especialidade e sexo; senha com hash SHA-256 (RNF01) e troca de senha; e o repositório genérico `UsuarioRepository<T>` com login por CPF. Meus commits fizeram 14 testes do QA passarem, sem quebrar nenhum outro. Todo o meu trabalho está na `main`.

## Commits produzidos

Todos os commits abaixo são meus e estão na `main`, do mais recente ao mais antigo. Cada código abre o commit no GitHub.

| Data | Commit | Mensagem | O que foi feito |
| --- | --- | --- | --- |
| 10/12 19:45 | [43be10f](https://github.com/POO-EC-2026-2/grupo2/commit/43be10ff6b75e8b0342beca5c703786650a1edb7) | fix: validações de cadastro e repositórios (UC02, UC11, UC12) | Repositórios recusam `update` sem nome e `update`/`delete` de registro inexistente; sexo só Masculino, Feminino ou Outro; diretor com idade mínima de 18 anos (9 testes do QA corrigidos) |
| 10/12 14:54 | [7fc93d9](https://github.com/POO-EC-2026-2/grupo2/commit/7fc93d9f25a2f154b8f2f6edcda519ae00cb6a71) | feat: troca de senha com verificação da senha atual | Método `alterarSenha(atual, nova)` em `Usuario`, que exige a senha atual e reaproveita a validação e o hash |
| 10/12 12:25 | [392e8fe](https://github.com/POO-EC-2026-2/grupo2/commit/392e8fe0a10ee3b8554595962edc6c66027199b4) | feat: bloqueia médico com CRM+UF repetido no cadastro e na edição (ct294) | `create` e `update` sobrescritos no `MedicoRepository`, usando o `loadFromCrm` |
| 10/12 10:44 | [04bb4a8](https://github.com/POO-EC-2026-2/grupo2/commit/04bb4a85759dcfc90aaf071f95a7a96c9296aa7b) | feat: validações das entidades e repositórios com CPF único no update | Adaptação das minhas entidades e repositórios à estrutura `src/model`; CRM, UF, especialidade, endereço, datas do paciente e cargo validados; `UsuarioRepository<T>` com `loadByCPF` e `loadFromCrm` (13 arquivos, +744 linhas) |
| 10/12 | [dbeecd3](https://github.com/POO-EC-2026-2/grupo2/commit/dbeecd35ce8bfdfadf79fbb2818345120896949a), [8ad2f5a](https://github.com/POO-EC-2026-2/grupo2/commit/8ad2f5a9a3ede6e696e322c1f7820daaae565504), [0e240d2](https://github.com/POO-EC-2026-2/grupo2/commit/0e240d2), [5637d3b](https://github.com/POO-EC-2026-2/grupo2/commit/5637d3b5202a8edaf0074905b5b1e5bf77a7c297) | Merges dos meus PRs | Integração de cada entrega do ramo Backend- à main |
| 07/12 14:22 | [124b1be](https://github.com/POO-EC-2026-2/grupo2/commit/124b1be5e3e9fb0c67880d03b2628f4a51c44651) | feat: senha do usuário com hash SHA-256 | `setSenha` guarda só o hash e `verificarSenha` compara (RNF01) |
| 07/12 13:50 | [3a5d988](https://github.com/POO-EC-2026-2/grupo2/commit/3a5d988477292f235b85c32ac6547bb5e7b7f365) | feat: valida CPF, nome e data de nascimento em Usuario | `normalizarCPF` com dígitos verificadores; nome sem números; nascimento com `idadeMinima()` sobrescrito no médico (18 anos) |
| 07/12 11:13 | [fa7ba15](https://github.com/POO-EC-2026-2/grupo2/commit/fa7ba159bda1dd3b58bcb7baa89d4bfadf2cdda9) | Centraliza atributos e métodos em Usuario | Getters e setters levados para a superclasse; `id` como chave; `getIdade()` calculado a partir da data |
| 05/12 22:51 | [9b978dd](https://github.com/POO-EC-2026-2/grupo2/commit/9b978dd4f471f7c99039b1024fdba9ed8646b635) | Adicionados entidade Diretor e repositórios para Médico e Diretor | Entidade `Diretor`, `MedicoRepository` e `DiretorRepository`; anotações ORMLite no `Medico` |
| 05/12 23:08–23:17 | [772d943](https://github.com/POO-EC-2026-2/grupo2/commit/772d9431a60b0712864f7a1a8121a6f77fe1f7b1) e mais 6 | Relatório de Produção Etapa 1 / README | Relatório individual da etapa 1 em Markdown e ajustes no README |
| 05/12 12:49 | [85fa248](https://github.com/POO-EC-2026-2/grupo2/commit/85fa248dc7f46851f0a1da89e874a08ede425bba), [df31b54](https://github.com/POO-EC-2026-2/grupo2/commit/df31b544d89bb7463662e17aee87f001c13cf81d) | Organização dos pacotes no padrão MVC | Pacotes `Model.Entities`, `Model.Repositories` e `Model.Persistence`, com `package` e `import` |
| 24/11 14:48 | [8bb0361](https://github.com/POO-EC-2026-2/grupo2/commit/8bb03615c3ae6e75625467f84b87bb6619786f7f) | (sem mensagem) | **Criei `Consulta`, `DisponibilidadeMedico`, `ConsultaRepository`, `DisponibilidadeRepository` e `AgendamentoService` (+432 linhas)**, base da agenda e do agendamento |
| 24/11 | [d563d61](https://github.com/POO-EC-2026-2/grupo2/commit/d563d61f954a3e3daf1eadca226456fad970894b), [3b9a0f2](https://github.com/POO-EC-2026-2/grupo2/commit/3b9a0f2a73b60cc4784fb7f4a4065b661de5868b), [5ec16b0](https://github.com/POO-EC-2026-2/grupo2/commit/5ec16b06de08d30cab7374932ff081a4dbb434e0) | Separação de projetos no BlueJ / remoção do front-end antigo | Back-end e front-end separados; telas desatualizadas removidas do ramo de back-end |
| 24/11 13:55 | [eb0a09f](https://github.com/POO-EC-2026-2/grupo2/commit/eb0a09f59362a7530aceee2fdc03328cb7235035) | Update README.md | Documentação inicial do projeto |
| 17/11 15:38 | [0c9d4f6](https://github.com/POO-EC-2026-2/grupo2/commit/0c9d4f645fe13120395632232bfa31154ecdca46) | Entidade médico adicionada | Classes `Medico` e `Usuario` (abstrata) e documentação Javadoc |
| 03/11 | [5926e58](https://github.com/POO-EC-2026-2/grupo2/commit/5926e588aa833f05ad0bbc59de69bbe674e5c023), [339c1a1](https://github.com/POO-EC-2026-2/grupo2/commit/339c1a1ff5edd9caa34f86bc4142abc76b4d1663) | config git / teste | Configuração do git e primeiras classes: `Database`, `Paciente` e `PacienteRepository` |

## Contribuições por objetivo da etapa

| Objetivo | O que eu fiz | Commits |
| --- | --- | --- |
| Domínio do ambiente e ferramentas | Usei git, GitHub, Sourcetree e BlueJ: ramos, commits, pull, push, resolução de recusa de push, sincronização do meu ramo com a estrutura nova da main, pull requests e merges | 5926e58, d563d61, 85fa248, merges dbeecd3, 8ad2f5a, 0e240d2, 5637d3b |
| Domínio da linguagem Java | Herança (`Usuario` abstrata e três perfis), polimorfismo (`idadeMinima()` sobrescrito em `Medico` e `Diretor`), generics (`UsuarioRepository<T extends Usuario>`), exceções (`IllegalArgumentException` nas validações), pacotes e encapsulamento | fa7ba15, 3a5d988, 124b1be, 04bb4a8, 43be10f |
| Domínio da modelagem | Classes implementadas de acordo com o diagrama de classes (`Usuario`, `Medico`, `UsuarioRepository<T>` com `loadByCPF`) e com os casos de uso UC01 (login por CPF), UC02, UC11 e UC12 (validações de cadastro) | 8bb0361, 04bb4a8, 43be10f |
| Domínio da documentação | Relatório individual da etapa 1 em Markdown, README, Javadoc das classes e mensagens de commit no padrão Conventional Commits citando casos de uso e testes | 772d943, eb0a09f, 0c9d4f6 |

## Qualidade: testes do QA corrigidos

Antes de cada commit, rodei a suíte JUnit do QA (Kesley) para garantir que nenhum teste que passava deixasse de passar. Meus commits corrigiram 14 defeitos documentados pelo QA, sem introduzir nenhuma falha nova; nos testes de `model`, os aprovados passaram de 156 para 165 no dia 10/12.

| Commit | Testes que passaram a funcionar | Regra |
| --- | --- | --- |
| 04bb4a8 | ct88, ct111 | Senha só com espaços é recusada |
| 04bb4a8 | ct102, ct358 | CPF de outra pessoa não pode ser usado no `update` |
| 392e8fe | ct294 | Dois médicos não podem ter o mesmo CRM na mesma UF |
| 43be10f | ct103, ct148, ct191, ct361 | `update`/`delete` de registro inexistente lança erro |
| 43be10f | ct122, ct190, ct359 | `update` sem nome é recusado |
| 43be10f | ct233 | Sexo só Masculino, Feminino ou Outro |
| 43be10f | ct109 | Diretor com idade mínima de 18 anos |

Alguns testes do QA cobram regras que não estão nos casos de uso; esses eu não implementei. Um deles (ct240, que proíbe o mesmo CPF em perfis diferentes) contradiz a regra "CPF único por perfil" do UC11.

## Dificuldades e soluções

| Dificuldade | Solução |
| --- | --- |
| O BlueJ recriava os arquivos na raiz depois da reorganização em pastas | Declarei o `package` completo em cada classe e importei as classes de outros pacotes; uma classe fora de pacote não pode ser importada |
| Getters e setters repetidos em `Paciente`, `Medico` e `Diretor` | Levei tudo para a superclasse `Usuario`; cada filho ficou só com o que é seu |
| Três repositórios com o mesmo CRUD copiado | Criei o `UsuarioRepository<T>` genérico; os filhos ficaram com o construtor e o que é exclusivo (`loadFromCrm`) |
| Push recusado porque o GitHub tinha um commit que eu não tinha | Puxei antes de enviar; adotei o hábito de puxar antes de começar a trabalhar |
| Conflitos de caminho entre meu ramo (`Model/`) e a main reorganizada (`src/model/`) | Após a sincronização feita pelo líder, descartei as alterações antigas, puxei a estrutura nova e readaptei minhas classes aos pacotes `model.entidades` e `model.persistencia` |
| Minhas versões das classes quebravam testes que passavam na main | Rodei a suíte do QA, comparei com a main e ajustei as validações até não haver nenhuma falha nova |

## Colaboração e uso de IA

Usei o assistente Claude como apoio para entender conceitos (herança, generics, exceções, git), conferir regras nos casos de uso e revisar o código. 
