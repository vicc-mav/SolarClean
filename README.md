# SolarClean Android

Aplicativo Android (Kotlin + Jetpack Compose) do **SolarClean**, serviço de limpeza de placas solares.
É a interface móvel do sistema do Trabalho Interdisciplinar: usa a **mesma API PHP** e o **mesmo banco MySQL** do site.

| Item | Valor |
|---|---|
| Android Studio | Rabbit 1 (2026.2.1); o projeto também abre no Ladybug ou em versões mais novas |
| Linguagem / UI | Kotlin 2.0.21 + Jetpack Compose (Material 3) |
| Gradle / AGP | Gradle 8.9 / Android Gradle Plugin 8.7.3 |
| SDK | minSdk 26 (Android 8.0) · targetSdk/compileSdk 35 |
| Back-end | PHP + MySQL no USBWebServer 8.6 (pasta `solarclean`, ver `LEIA-ME.txt` do site) |

---

## 1. Como executar

### 1.1 Servidor (USBWebServer)
1. Copie a pasta `solarclean` para `USBWebserver\root\solarclean`.
2. Abra o `usbwebserver.exe` (Apache e MySQL verdes).
3. Em `http://localhost:8080/phpmyadmin/` (root / usbw), importe o **`solarclean.sql`**.
   Opcional: importe também o **`dados_demo.sql`** (conta de demonstração).
4. Teste: `http://localhost:8080/solarclean/api/mobile/status.php` deve mostrar `{"ok":true,...}`.

### 1.2 Aplicativo
1. Android Studio > **Open** > pasta `SolarCleanAndroid`.
2. Aguarde o **Gradle Sync** (precisa de internet na primeira vez para baixar as bibliotecas).
3. Escolha o emulador (ex.: Pixel 4) e clique em **Run ▶**.
4. Não aceite o "AGP Upgrade Assistant" antes da apresentação: a versão atual já compila.

### 1.3 Endereço da API (precisa apontar para o mesmo servidor do site)

| Onde o app roda | Endereço do servidor no app |
|---|---|
| Emulador do Android Studio (padrão) | `http://10.0.2.2:8080/solarclean/` |
| Celular físico no mesmo Wi-Fi | `http://IP-DO-PC:8080/solarclean/` (veja o IP com `ipconfig`) |

* O padrão fica em `app/build.gradle` → `buildConfigField 'String', 'API_URL_PADRAO', ...`
* Para trocar sem recompilar: **Menu (☰) > Servidor**, digite o endereço e toque em **Salvar e testar conexão**.
  O app monta sozinho o caminho da API: `<endereço>/api/mobile/`.
* `10.0.2.2` é como o emulador enxerga o `localhost` do PC. No navegador do PC o mesmo site é `http://localhost:8080/solarclean/`.

### 1.4 Credenciais de demonstração
Depois de importar o `dados_demo.sql`: **demo@solarclean.com.br / 123456**.
Também é possível criar uma conta nova pelo app (tela **Criar conta**).

---

## 2. Funcionalidades (ligadas aos requisitos do sistema)

| Funcionalidade | Tela | Requisição |
|---|---|---|
| Criar conta | Criar conta | `POST cadastro.php` |
| Entrar / manter login | Entrar | `POST login.php` + token salvo no DataStore |
| Ver serviços, preços e regras | Início, Serviços | `GET servicos.php` (com cache offline) |
| Simular perda de energia e custo | Simulador | `GET servicos.php` + cálculo local |
| Consultar valor e vagas da data | Agendar | `GET preco.php` (a cada alteração, com debounce) |
| Agendar limpeza | Agendar | `POST agendamentos.php` |
| Listar e filtrar agendamentos | Meus serviços | `GET agendamentos.php` |
| Cancelar agendamento | Meus serviços | `PATCH agendamentos.php?id=` |
| Ver e alterar perfil / senha | Conta | `GET/PUT perfil.php`, `PUT senha.php` |
| Enviar mensagem | Contato | `POST contato.php` |
| Testar conexão com o servidor | Servidor | `GET status.php` |

---

## 3. Arquitetura

```
app/src/main/java/br/com/solarclean/app/
├── MainActivity.kt            → abre a interface (setContent)
├── SolarCleanApplication.kt   → cria o AppContainer e o canal de notificação
├── AppContainer.kt            → injeção de dependências manual (1 instância de cada repositório)
├── data/
│   ├── remote/                → comunicação com a API
│   │   ├── SolarCleanApi.kt   → rotas (Retrofit: @GET @POST @PUT @PATCH)
│   │   ├── Dtos.kt            → modelos do JSON (Gson)
│   │   ├── ApiProvider.kt     → cria o Retrofit com o endereço salvo
│   │   └── ChamadaSegura.kt   → transforma sucesso/erro/sem internet em Resultado
│   ├── local/SessaoStore.kt   → persistência local (DataStore)
│   └── repository/            → Auth, Agendamento, Catalogo, Contato, Servidor
├── dominio/                   → regras puras: CalculadoraSolar, Validacoes
├── dispositivo/               → recursos do celular: Notificacoes, AcoesDispositivo (mapa/agenda)
├── util/Formatos.kt           → R$ e datas no padrão brasileiro
└── ui/
    ├── navegacao/             → Rotas e NavHost (SolarCleanApp.kt)
    ├── componentes/           → componentes reutilizáveis (botões, campos, estados)
    ├── theme/                 → cores e tema
    └── telas/<tela>/          → TelaX.kt (Compose) + XViewModel.kt (estado e ações)
```

**Fluxo de dados:** `Tela (Compose)` → `ViewModel` → `Repository` → `Retrofit` → **API PHP** → **MySQL**.
A resposta volta como `Resultado.Sucesso` ou `Resultado.Falha`, e o ViewModel publica um `EstadoTela`
(`Carregando`, `Sucesso`, `Vazio` ou `Erro`) que a tela desenha.

## 4. Persistência: onde ficam os dados e por quê

| Dado | Onde | Por quê |
|---|---|---|
| Contas, agendamentos, mensagens | **MySQL** (servidor), via API | Dados compartilhados com o site e a equipe; o celular não é a fonte oficial |
| Token e nome/e-mail do usuário | **DataStore** (aparelho) | Manter o login ao fechar o app |
| Endereço do servidor | **DataStore** | Trocar entre emulador e celular sem recompilar |
| Cópia do catálogo de preços | **DataStore** (cache) | Mostrar preços mesmo sem conexão, com aviso |

## 5. Recurso do dispositivo
* **Notificação local** quando o agendamento é confirmado. No Android 13+ a permissão
  `POST_NOTIFICATIONS` é pedida em tempo de execução, com uma explicação antes do pedido (tela Agendar).
* **Intents implícitas** (sem permissão): abrir o endereço no app de **mapas** e criar o evento na **agenda** do celular (tela Meus serviços).

## 6. Testes
* `app/src/test/.../CalculadoraSolarTest.kt`: confere se o app calcula o preço igual ao PHP
  (valores da tabela de exemplos do site) e testa as validações.
  Execute com o botão direito no arquivo > **Run 'CalculadoraSolarTest'**.

## 7. Problemas comuns

| Mensagem no app | Causa / solução |
|---|---|
| "Sem conexão com o servidor" | USBWebServer fechado ou endereço errado (Menu > Servidor). No celular: IP do PC + liberar porta 8080 no firewall |
| "API não encontrada (404)" | A pasta não se chama `solarclean` ou não está em `USBWebserver\root` |
| "Banco de dados indisponível" | MySQL parado ou `solarclean.sql` não importado |
| "Formato inesperado" | O endereço aponta para outro site, ou o PHP exibiu um erro em HTML |
