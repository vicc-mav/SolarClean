# Rascunho: seções 9 a 12 do template interdisciplinar (Mobile)

> Base para o grupo adaptar com as próprias palavras. Onde aparece **[PRINT]**, coloque a captura
> de tela do emulador (no Android Studio: ícone de câmera no painel do emulador).

---

## 9. Protótipos das interfaces do aplicativo

| Tela | Objetivo | Principais elementos | Ações do usuário | Navega para |
|---|---|---|---|---|
| **Início** | Apresentar o serviço e levar ao agendamento | Banner com saudação, passos do serviço, cartões de preço vindos da API | Agendar limpeza, Calcular minha perda, Ver serviços | Agendar, Simulador, Serviços |
| **Serviços** | Mostrar tipos, preços e regras | Cartões por tipo (preço/placa, o que inclui), regras de preço e de agendamento | Calcular, Agendar | Simulador, Agendar |
| **Simulador** | Estimar a energia perdida e o custo da limpeza | Campos numéricos, potência (chips), nível de sujeira (rádio), tipo, telhado alto, resultados | Alterar dados, Agendar | Agendar |
| **Entrar** | Autenticar o cliente | E-mail, senha (mostrar/ocultar), mensagens de erro | Entrar, Criar conta | Tela que pediu o login, Criar conta |
| **Criar conta** | Cadastrar o cliente | Nome, e-mail, senha | Criar conta, Entrar | Tela que pediu o login, Entrar |
| **Agendar** | Registrar uma limpeza | Calendário (só a partir de amanhã), disponibilidade, tipo, quantidade, telhado alto, endereço, resumo do valor | Escolher data, preencher, Confirmar | Meus serviços |
| **Meus serviços** | Acompanhar e cancelar | Filtros com contadores, cartões com selo de situação, valor e endereço | Filtrar, Cancelar (com confirmação), Ver no mapa, Adicionar à agenda, Atualizar | Agendar, Mapas, Agenda |
| **Conta** | Ver e alterar dados | Resumo do cliente, alterar nome, alterar senha, sair | Salvar nome, Alterar senha, Sair | Entrar (após sair) |
| **Contato** | Falar com a equipe | Nome, e-mail, assunto, mensagem (contador), canais vindos da API | Enviar | — |
| **Dúvidas** | Responder perguntas frequentes | Perguntas que abrem e fecham | Expandir pergunta, Falar com a SolarClean | Contato |
| **Servidor** | Configurar o endereço da API | Campo do endereço, dicas emulador/celular | Salvar e testar, Restaurar padrão | — |
| **Menu** | Acesso às telas secundárias | Lista de opções conforme o login | Abrir opção | Todas as acima |

Navegação: barra inferior com as 4 tarefas principais (**Início, Serviços, Meus serviços, Conta**),
menu (☰) para as secundárias e botão voltar nas telas internas. Telas que exigem conta mostram
"Entre na sua conta" com os botões **Entrar** e **Criar conta**; depois do login o app volta para a tela de origem.

**[PRINT de cada tela]**

---

## 10. Experiência do usuário (UX) e decisões de interface

| Princípio / técnica | Onde | Justificativa |
|---|---|---|
| **Prevenção de erros** | Calendário do Agendar só deixa escolher datas a partir de amanhã | Mesma regra do servidor: o usuário não consegue escolher uma data inválida |
| **Prevenção de erros** | Diálogo "Cancelar agendamento?" | Cancelar não pode ser desfeito pelo app |
| **Prevenção de erros** | Botão Cancelar só aparece quando o servidor informa `pode_cancelar` | Evita tentar algo que a regra (1 dia de antecedência) não permite; o motivo aparece em texto |
| **Feedback imediato** | Resumo do valor e vagas da data atualizados enquanto o usuário digita | Usuário vê o preço real (calculado no servidor) antes de confirmar |
| **Estados de carregamento** | Indicador "Calculando no servidor...", "Buscando seus agendamentos..." e botões com "Aguarde..." | Deixa claro que o app está trabalhando e impede envio duplicado |
| **Estado vazio** | Meus serviços sem agendamentos: ícone, explicação e botão "Agendar limpeza" | A tela vazia orienta o próximo passo |
| **Mensagens de erro úteis** | Sem conexão, 404, banco fora, dados inválidos | Cada falha tem uma mensagem que diz o que fazer, nunca um código técnico |
| **Validação no campo** | Mensagem abaixo do campo (nome, e-mail, senha, quantidade, endereço), só depois do primeiro envio | Mostra exatamente onde está o problema sem "brigar" com quem ainda está digitando |
| **Redução da carga cognitiva** | Agendar dividido em 1. Data, 2. Instalação, 3. Resumo; nome e e-mail já preenchidos no Contato | Menos coisas para lembrar e digitar |
| **Consistência** | Componentes únicos (`BotaoAcao`, `CampoTexto`, `FaixaMensagem`) e mesmas cores do site | Mesmo comportamento em todas as telas |
| **Hierarquia visual** | Títulos grandes, valor total em destaque, botão principal amarelo e secundário azul-marinho | A ação principal é a mais visível |
| **Acessibilidade: contraste** | Cinza de texto trocado de #637487 (4,46:1) para #52667A (5,52:1) | Atinge o mínimo de 4,5:1 da WCAG AA |
| **Acessibilidade: leitor de tela** | Títulos marcados como `heading`, avisos como `liveRegion`, ícones de ação com `contentDescription` ("Mostrar senha", "Voltar") | O TalkBack anuncia títulos, mensagens e botões corretamente |
| **Acessibilidade: cor não é a única pista** | Selos "Agendado/Concluído/Cancelado" e avisos têm texto e ícone além da cor | Funciona para quem não distingue cores |
| **Área de toque** | Linhas inteiras clicáveis em checkbox/rádio e botões com no mínimo 48 dp | Facilita o toque |
| **Permissão explicada** | Cartão "Quer receber a confirmação como notificação?" antes de pedir a permissão | O usuário entende por que a permissão é pedida |

---

## 11. Integração do aplicativo mobile com a API back-end

* **Bibliotecas:** Retrofit 2.11 (requisições HTTP), OkHttp 4.12 (cliente e log), Gson (JSON), Kotlin Coroutines (chamadas sem travar a tela).
* **Endereço-base nos testes:** `http://10.0.2.2:8080/solarclean/api/mobile/` (emulador → USBWebServer do PC).
  No navegador do PC: `http://localhost:8080/solarclean/api/mobile/`.
* **Autenticação:** o login devolve um token; o app guarda no DataStore e envia no cabeçalho `X-Token`.

| Funcionalidade | Método | Endpoint | Envia | Recebe | Uso no app |
|---|---|---|---|---|---|
| Catálogo | GET | `servicos.php` | — | `servicos[]`, `regras`, `contato` | Preços em Início/Serviços/Simulador, tipos no Agendar, canais no Contato |
| Preço e vagas | GET | `preco.php?tipo&qtd&alto&data` | parâmetros | `base, adicional, desconto, total, data{disponivel, vagas, msg}` | Resumo do valor e disponibilidade no Agendar |
| Cadastro | POST | `cadastro.php` | `nome, email, senha` | `token, usuario` (201) | Cria a conta e já entra |
| Login | POST | `login.php` | `email, senha` | `token, usuario` | Salva a sessão |
| Listar | GET | `agendamentos.php` | `X-Token` | `agendamentos[]`, `resumo` | Lista, filtros e contadores |
| Agendar | POST | `agendamentos.php` | `data_servico, tipo, qtd_placas, telhado_alto, endereco` | `agendamento` (201) | Confirmação + notificação |
| Cancelar | PATCH | `agendamentos.php?id=` | `status: "cancelado"` | `agendamento` | Atualiza a lista |
| Perfil | GET / PUT | `perfil.php` | `nome` (PUT) | `usuario, estatisticas` | Tela Conta |
| Senha | PUT | `senha.php` | `senha_atual, senha_nova, senha_conf` | `ok, msg` | Tela Conta |
| Contato | POST | `contato.php` | `nome, email, assunto, mensagem` | `ok, msg` (201) | Tela Contato |
| Teste | GET | `status.php` | — | `ok, versao_php` | Tela Servidor |

**Por que esses métodos:** GET só consulta; POST cria (conta, agendamento, mensagem → 201 Created);
PUT substitui um dado do perfil; PATCH altera só o campo `status` do agendamento (o cancelamento não apaga o registro).

**Trechos de código para explicar:**
* `data/remote/SolarCleanApi.kt`: declaração das rotas com `@GET`, `@POST`, `@PUT`, `@PATCH`, `@Header("X-Token")`.
* `data/remote/ChamadaSegura.kt` → `chamarApi { }`: todo resultado vira `Resultado.Sucesso` ou `Resultado.Falha`:
  * 2xx → sucesso;
  * 4xx/5xx → lê o JSON de erro `{ok:false, msg, erros[]}` da API e mostra a `msg`;
  * `IOException` → "Sem conexão com o servidor...";
  * resposta que não é JSON → "formato inesperado".
* `data/repository/RepositorioBase.kt` → `autenticada { }`: envia o token; se a API responder **401**, encerra a sessão e o app volta para "Entre na sua conta".
* `ui/telas/agendar/AgendarViewModel.kt` → `recalcular()`: espera 400 ms sem digitação (debounce) antes de chamar `preco.php`.

**Estados tratados:** carregando (indicadores), sucesso (dados/mensagem verde), ausência de dados (estado vazio),
dados inválidos (422 com lista de erros e validação nos campos), conflito (409: e-mail já cadastrado, data lotada, já cancelado),
não autorizado (401), falha de comunicação (sem conexão / tempo esgotado), resposta inválida.

**[PRINT]** de: agendamento confirmado, data lotada, servidor desligado (USBWebServer fechado), lista vazia, phpMyAdmin com o registro criado pelo app.

---

## 12. Uso de inteligência artificial e domínio técnico

> Preencha com o uso REAL do grupo. Abaixo, fatos deste projeto que podem ser citados.

* **Ferramentas:** (ex.: ChatGPT / Claude / Gemini / Copilot: informar quais o grupo usou).
* **Principais usos:** gerar a primeira versão das telas Compose, criar a API REST em PHP, explicar erros de compilação,
  revisar regras de negócio e documentação.
* **Exemplo de prompt:** "Estou com dificuldade de rodar o projeto Kotlin no Android Studio... me ajude a consertar esse erro
  e seguir os requisitos pedidos pelo professor... vou usar o banco de dados local do phpMyAdmin do USBWebServer".
* **Situações em que a resposta da IA precisou ser corrigida:**
  1. A primeira versão do `MainActivity.kt` gerada com IA **não compilava**: usava `NavHostController` sem
     `import androidx.navigation.NavHostController` (12 erros "Unresolved reference"). O import `androidx.navigation.compose.*`
     não inclui essa classe. Depois o projeto foi reorganizado e as telas passaram a receber lambdas em vez do NavController.
  2. A regra "agendar a partir de amanhã" do PHP aceitava a data de **hoje**: `DateTime::createFromFormat('Y-m-d')`
     preenche a hora atual. A correção foi usar `'!Y-m-d'`.
  3. `getSystemService(...)` pode devolver `null`, e o código gerado chamava o método direto. Foi trocado por `?.`.
  4. O cinza de texto do layout original não atingia o contraste mínimo da WCAG (4,46:1) e foi escurecido.
  5. O script de dados de demonstração gravou acentos errados ("DemonstraÃ§Ã£o") quando importado pelo terminal.
     Foi incluído `SET NAMES utf8mb4`.
* **Regra de ouro:** cada integrante deve saber explicar: fluxo Tela → ViewModel → Repository → Retrofit → PHP → MySQL;
  por que GET/POST/PUT/PATCH; como o token funciona; onde cada dado é persistido; como a permissão de notificação é pedida.
