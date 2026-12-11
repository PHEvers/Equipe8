# Radar (NOVACODE) — Flutter + Dart

Painel de iniciativas, sobreposições, riscos, projetos e entregas. **Front e back em Dart.**

```
front/flutter/
├── apps/radar_app/        Flutter (Android, web e desktop) — Riverpod, go_router, dio
├── apps/radar_api/        API em Dart (Shelf) — autenticação própria, IA, conectores, relatórios
├── packages/radar_core/   Regras compartilhadas (perfis, permissões, política de senha, etapas de projeto)
├── docker-compose.yml     Postgres opcional
└── tool/                  bootstrap e verificadores
```

O workspace fica em `front/flutter/`. A API Dart atende o aplicativo Flutter em desenvolvimento, e o pacote `radar_core` é compartilhado entre os dois. O Angular permanece na raiz de `front/`.

## Como as peças conversam

```
Flutter (web/desktop) ──HTTPS/JSON──▶ API Shelf ──▶ armazenamento (arquivo JSON  ou  Postgres)
        │  dio + token JWT (15 min)        │──▶ e-mail (SMTP)   ──▶ Google/Apple/Microsoft (login social)
        │  refresh automático (30 dias)    │──▶ IA (local | Gemini | OpenAI-compatível)
        ▼                                  └──▶ GitHub (PRs) · ingestão Jira/Planilha
 Riverpod (estado) + go_router (rotas)
```

- **Estado:** Riverpod 3 (`Notifier`, `FutureProvider`). Sem geração de código.
- **Rotas:** go_router com redirecionamento por login e por permissão.
- **Autenticação:** própria (não usa Firebase). Login por usuário ou e-mail; 3 erros bloqueiam 15 min; access token JWT (HS256, 15 min);
  refresh token opaco com rotação e detecção de reuso; recuperação por código de 6 dígitos; convites de 7 dias; senha com bcrypt.
- **Login social (Google/Apple/Microsoft):** feito **no servidor** (fluxo OAuth com código). Os segredos ficam só na API; o app recebe um código de uso
  único e troca por tokens. Com `ALLOW_OPEN_SIGNUP=true`, quem entra pela primeira vez pelo login social ganha uma conta e o app pede o
  telefone na tela **Complete seu cadastro**. **Não há 2FA** nesta versão.
- **Cadastro:** nome, e-mail, **telefone** (formato brasileiro, guardado como `+55DDDNUMERO`), usuário e senha.
- **Planilha de usuários:** a API mantém `data/usuarios.xlsx` com o cadastro, com **nome, e-mail e telefone cifrados** (AES-256-GCM) e a senha só
  como hash bcrypt (veja [Planilha de usuários](#planilha-de-usuários-xlsx-cifrada)).
- **Segredos:** nada sensível vai no app Flutter. O app só conhece `API_URL`. Chaves ficam em variáveis de ambiente / `.env` da API (ignorado pelo Git).

## Requisitos

- Flutter 3.44.0, a mesma versão usada no GitHub Actions. O SDK inclui o Dart.
- Chrome para rodar na web, ou Android SDK e um emulador para rodar no Android.
- Opcional: Docker (Postgres).

## Preparar o ambiente local

Na raiz do clone, confira o SDK com `flutter --version` e execute `flutter doctor`. Depois instale as dependências dos três pacotes.

No Linux, macOS ou Git Bash:

```bash
cd front/flutter
bash tool/bootstrap.sh
```

No PowerShell:

```powershell
Set-Location front/flutter
Push-Location packages/radar_core
dart pub get
Pop-Location
Push-Location apps/radar_api
dart pub get
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
Pop-Location
Push-Location apps/radar_app
flutter pub get
Pop-Location
```

Os pubspecs usam `any` nas dependências do servidor para o `pub` escolher versões compatíveis com o seu SDK; o `pubspec.lock` gerado fixa tudo.
Se algum pacote não resolver, envie a mensagem de erro.

## Configurar (`apps/radar_api/.env`)

Veja `apps/radar_api/.env.example` (todas as variáveis comentadas). Para desenvolver, **não precisa mudar nada**: sem `JWT_SECRET` a API usa
uma chave de desenvolvimento e avisa; sem SMTP o código de recuperação aparece no log da API; IA `local` não precisa de chave.

| Variável | Para quê |
|---|---|
| `JWT_SECRET` | Obrigatória em produção (≥ 32 caracteres). `openssl rand -base64 48` |
| `APP_URL` / `API_URL` | Endereços públicos do app e da API (links de convite, CORS, retorno do login social) |
| `DATABASE_URL` | Postgres. Vazio = arquivo `data/radar.json` |
| `SEED_DEMO` | `true` carrega dados de demonstração; em produção use `false` e `BOOTSTRAP_ADMIN_*` |
| `ALLOW_OPEN_SIGNUP` | Permite criar conta sem convite |
| `GOOGLE_*`, `APPLE_*`, `MICROSOFT_*` | Login social |
| `SOCIAL_MOCK` | Só desenvolvimento: login social **de teste** (página local que pede nome e e-mail). A API não sobe em produção com ele ligado |
| `USERS_XLSX_PATH` | Planilha cifrada de usuários (padrão `data/usuarios.xlsx`; `off` desliga) |
| `USERS_XLSX_KEY` | Chave da planilha: base64 de 32 bytes (`openssl rand -base64 32`). Obrigatória em produção |
| `SMTP_*`, `MAIL_FROM` | E-mails |
| `AI_PROVIDER`, `GEMINI_*`, `OPENAI_*` | IA |
| `GITHUB_TOKEN`, `INGEST_API_KEY` | Conectores |

### Como obter credenciais

- **Google:** [console.cloud.google.com](https://console.cloud.google.com) → APIs e serviços → Credenciais → *ID do cliente OAuth* (aplicativo da Web).
  URI de redirecionamento autorizado: `<API_URL>/v1/auth/google/callback`. Copie ID e segredo para `GOOGLE_CLIENT_ID/SECRET`.
- **Apple:** exige conta Apple Developer paga e **HTTPS** público. Crie um *Services ID* (Sign in with Apple), uma *Key* e anote Team ID e Key ID;
  retorno: `<API_URL>/v1/auth/apple/callback`. Cole a chave `.p8` em `APPLE_PRIVATE_KEY` (use `\n` no lugar das quebras de linha).
- **Microsoft:** [portal.azure.com](https://portal.azure.com) → *Microsoft Entra ID* → *Registros de aplicativo* (App registrations) → *Novo registro*.
  Em "Tipos de conta" escolha quem pode entrar (qualquer conta Microsoft = `MICROSOFT_TENANT=common`; só sua empresa = ID do diretório).
  URI de redirecionamento: plataforma **Web**, `<API_URL>/v1/auth/microsoft/callback`. Depois, em *Certificados e segredos* → *Novo segredo do
  cliente*. Copie o *ID do aplicativo (cliente)* para `MICROSOFT_CLIENT_ID` e o **valor** do segredo para `MICROSOFT_CLIENT_SECRET`
  (o segredo expira: anote a data). Permissões: `openid`, `email`, `profile` (já vêm por padrão).
  Contas de empresa só são **vinculadas a uma conta já existente pelo e-mail** se o token trouxer `xms_edov` (em *Configuração de token* →
  *Adicionar declaração opcional* → ID → `xms_edov`); contas pessoais (Outlook/Hotmail) não precisam.
- **Testar login social sem credenciais:** no `.env` de desenvolvimento ponha `SOCIAL_MOCK=true` (e `ALLOW_OPEN_SIGNUP=true` para criar contas).
  Os botões aparecem e abrem uma página **MODO DE TESTE** da própria API que pede nome e e-mail; o resto do caminho (state, callback, criação/vínculo
  de conta, código de troca) é o mesmo do login real. Provedores com credenciais reais continuam usando o provedor de verdade.
- **Gemini (IA gratuita):** [aistudio.google.com](https://aistudio.google.com) → *Get API key* → `GEMINI_API_KEY` e `AI_PROVIDER=gemini`.
  Os limites do plano gratuito mudam; confira na tela de limites do AI Studio. No plano gratuito o Google pode usar os dados enviados para melhorar produtos.
  O Radar envia só números de KPIs, nomes de iniciativas e unidades (nunca nomes de pessoas ou e-mails). Se a chamada falhar, cai para a IA local.
- **Alternativas:** Groq/OpenRouter/Ollama via `AI_PROVIDER=openai` + `OPENAI_BASE_URL`, `OPENAI_API_KEY`, `OPENAI_MODEL`.
- **GitHub:** Settings → Developer settings → Fine-grained token, somente leitura de *Pull requests* → `GITHUB_TOKEN`.
- **SMTP:** qualquer provedor (Gmail com senha de app, Brevo, Mailgun…) → `SMTP_*`.
- **Jira / Planilha:** sem integração nativa; envie as entregas para `POST /v1/ingest/deliveries` com o cabeçalho `x-api-key: <INGEST_API_KEY>`
  (via Automation do Jira, Apps Script do Google Sheets, etc.).

### Planilha de usuários (.xlsx cifrada)

A API grava `USERS_XLSX_PATH` (padrão `apps/radar_api/data/usuarios.xlsx`), aba `Usuarios`, colunas
`id, usuario, nome, email, email_indice, telefone, senha_hash, perfil, provedores, criado_em, atualizado_em`.

- `nome`, `email` e `telefone` ficam **cifrados** (AES-256-GCM, formato `v1:<nonce>:<cifrado>`); abrir o arquivo no Excel não revela nada.
- `email_indice` é um HMAC do e-mail (dá para procurar um e-mail sem decifrar). `senha_hash` é o hash bcrypt (irreversível) — vazio para quem
  só entra com Google/Apple/Microsoft. A senha em texto **nunca** é gravada.
- A planilha é atualizada a cada cadastro, convite aceito, login social que cria/vincula conta, mudança de perfil/senha e alteração feita pela
  diretoria. Se o arquivo não existir, a API recria a partir do banco ao iniciar. Falhas na planilha vão para o log e não afetam o app.
- A diretoria baixa o arquivo (ainda cifrado) em `GET /v1/admin/users.xlsx`.
- Para ler no seu computador (com a mesma `USERS_XLSX_KEY` do servidor no `.env` ou no ambiente):

  ```bash
  cd apps/radar_api
  dart run bin/users_xlsx.dart decrypt usuarios.csv
  ```

  Gera um CSV (UTF-8, separado por `;`, abre direto no Excel) **sem** a coluna `senha_hash`. Ele tem dados pessoais em texto puro: apague depois.
- **Guarde a chave** num cofre de senhas: sem ela a planilha não pode ser lida; trocar a chave faz a API regravar a planilha com a nova.

## Rodar

Comece cada terminal na pasta `front/flutter/`. A API Dart e o Spring Boot usam a porta `8080` por padrão. Libere essa porta para a API Dart antes do teste.

Terminal 1 — API (porta 8080):

```bash
cd apps/radar_api
dart run bin/server.dart
```

Terminal 2 — app na web. Use a porta 3000 (é o `APP_URL` padrão, usado no CORS):

```bash
cd apps/radar_app
flutter run -d chrome --web-port 3000 --dart-define=API_URL=http://localhost:8080
```

No emulador Android, confira o dispositivo com `flutter devices` e rode `flutter run -d <id-do-emulador> --dart-define=API_URL=http://10.0.2.2:8080` na pasta `apps/radar_app`. Você também pode instalar o APK de teste em `apk/radar.apk`.

Windows desktop: `flutter run -d windows --dart-define=API_URL=http://localhost:8080`.

**Logins de demonstração** (senha `Radar@2026!`, ou o valor de `DEMO_PASSWORD`):
`ana.lima` (Diretoria), `carla.mendes` (Gestão), `bruno.souza` e `marcos.lima` (PO), `rafael.dias` (Desenvolvedor).
Também aceita o e-mail `<usuario>@novacode.com.br`.

Postgres (opcional): `docker compose up -d` e ponha `DATABASE_URL=postgres://radar:radar@localhost:5432/radar` no `.env`.

## Testar

```bash
(cd packages/radar_core && dart test)
(cd apps/radar_api      && dart test)
(cd apps/radar_app      && flutter analyze --no-fatal-infos && flutter test)
```

O workflow **Flutter CI** instala o mesmo SDK e executa essas verificações quando há mudanças no workspace Flutter.

## Publicar

1. **API:** `cd apps/radar_api && dart compile exe bin/server.dart -o radar_api` e rode o binário em um servidor (Render, Railway, Fly, VPS)
   atrás de HTTPS. Defina `APP_ENV=production`, `JWT_SECRET`, `APP_URL`, `API_URL`, `DATABASE_URL`, `USERS_XLSX_KEY` (ou `USERS_XLSX_PATH=off`),
   `SEED_DEMO=false` e deixe `SOCIAL_MOCK` desligado
   (a API recusa subir com configuração insegura). Use Postgres em produção — o arquivo JSON serve para uma instância só.
2. **App web:** `flutter build web --release --dart-define=API_URL=https://api.suaempresa.com.br` e publique `build/web` (Firebase Hosting, Netlify,
   Vercel, Cloudflare Pages…). O app usa rotas com `#` (padrão do Flutter web), então não precisa de regra de rewrite.
   Ponha o endereço do app em `APP_URL`/`CORS_ORIGINS` da API.
3. **Desktop:** `flutter build windows --release --dart-define=API_URL=...`.
4. **Android:** gere o APK apontando para a API:

   ```bash
   cd apps/radar_app
   flutter build apk --release --dart-define=API_URL=http://10.0.2.2:8080
   ```

   O arquivo fica em `apps/radar_app/build/app/outputs/flutter-apk/app-release.apk`.
   `10.0.2.2` é o endereço da máquina anfitriã visto pelo emulador Android.
   Para um celular físico, use o endereço IP da máquina na rede local ou uma URL HTTPS pública.
   O APK pronto para teste está em `apk/radar.apk`; ele usa a chave de depuração do Android.
   Antes de publicar em uma loja, troque `SharedPrefsTokenStore` por uma implementação com `flutter_secure_storage`
   (interface `TokenStore`) e configure uma chave de assinatura própria.

## O que é diferente do Figma / limites conhecidos

- Gráficos desenhados com `CustomPainter` (sem pacote de gráficos).
- Relatórios em **CSV e PDF** (o único `.xlsx` é a planilha cifrada de usuários).
- Sem 2FA. Apple só funciona com HTTPS e conta paga.
- Jira e Planilhas entram por ingestão; só o GitHub tem conector ativo. Sem token, a tela mostra **modo demonstração**.
- Os números de demonstração vêm de dados semeados e calculados pela API, não dos valores exatos do PDF.
- Para perfis sem permissão de gestão, a tela "Entregas dos devs" mostra o feed da equipe; desenvolvedores veem "Minhas entregas".
